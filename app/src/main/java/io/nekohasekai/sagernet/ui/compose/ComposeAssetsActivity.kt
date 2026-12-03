package io.nekohasekai.sagernet.ui.compose

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.AssetEntity
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.ktx.getArray
import io.nekohasekai.sagernet.ktx.getString
import io.nekohasekai.sagernet.ktx.isHTTPorHTTPSURL
import io.nekohasekai.sagernet.ktx.parseJson
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.validateGeoData
import io.nekohasekai.sagernet.ui.compose.screens.AssetItem
import io.nekohasekai.sagernet.ui.compose.screens.AssetsScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import libexclavecore.Libexclavecore
import java.io.File
import java.security.DigestInputStream
import java.security.MessageDigest
import java.text.DateFormat
import java.util.Date

private const val GEOIP = "geoip.dat"
private const val GEOSITE = "geosite.dat"
private val builtinAssets = listOf(GEOIP, GEOSITE)
private val otherAssets = setOf("index.html", "index.js", "root_store.certs")

class ComposeAssetsActivity : ComponentActivity() {
    private val operations = Mutex()
    private var items by mutableStateOf<List<AssetItem>>(emptyList())
    private var working by mutableStateOf(false)
    private var updating by mutableStateOf<String?>(null)
    private var message by mutableStateOf<String?>(null)
    private val directory get() = app.externalAssets
    private val dao get() = SagerDatabase.assetDao
    private val chooseFile = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runOperation { importAsset(uri); getString(R.string.route_asset_updated) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runOperation { null }
        setContent {
            OwenclaveTheme {
                AssetsScreen(
                    assets = items,
                    working = working,
                    updating = updating,
                    message = message,
                    onMessageShown = { message = null },
                    onBack = { finish() },
                    onImport = { chooseFile.launch("*/*") },
                    onSaveUrl = { name, url, editing -> runOperation { saveUrl(name, url, editing); null } },
                    onDelete = { item -> runOperation { deleteAsset(item.name); null } },
                    onUpdate = { item -> runOperation(item.name) { updateAsset(item) } },
                )
            }
        }
    }

    private fun runOperation(name: String? = null, operation: () -> String?) {
        lifecycleScope.launch {
            operations.withLock {
                working = true
                updating = name
                try {
                    val result = withContext(Dispatchers.IO) { operation() to loadAssets() }
                    items = result.second
                    message = result.first
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    message = e.readableMessage
                } finally {
                    working = false
                    updating = null
                }
            }
        }
    }

    private fun loadAssets(): List<AssetItem> {
        val managed = dao.getAll().filter { validName(it.name) && it.name.endsWith(".dat") }.associateBy { it.name }
        val local = directory.listFiles().orEmpty().filter { it.isFile && validName(it.name) }.map { it.name }
        val bundled = assets.list("owenclave-core").orEmpty()
        return (builtinAssets + (managed.keys + local).sorted()).distinct().map { name ->
            val file = directory.resolve(name)
            val hasLocalFile = file.isFile
            val version = when {
                hasLocalFile -> versionFile(file).takeIf { it.isFile }?.readText()?.trim()
                    ?: DateFormat.getDateInstance().format(Date(file.lastModified()))
                name in bundled -> "Bundled"
                else -> "<unknown>"
            }
            AssetItem(
                name = name,
                status = getString(R.string.route_asset_status, version),
                url = managed[name]?.url,
                builtin = name in builtinAssets,
                hasLocalFile = hasLocalFile,
            )
        }
    }

    private fun validName(name: String): Boolean = name.length <= 255 &&
        (name.endsWith(".dat") || name in otherAssets) &&
        name.none { it < ' ' || it == '\u007f' || it in "\"*/:<>?\\|" }

    private fun destination(name: String): File {
        require(validName(name)) { getString(R.string.route_asset_invalid_filename, name) }
        val file = directory.resolve(name)
        require(file.canonicalFile == directory.canonicalFile.resolve(name)) {
            getString(R.string.route_asset_invalid_filename, name)
        }
        return file
    }

    private fun importAsset(uri: Uri) {
        val name = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: uri.lastPathSegment.orEmpty().substringAfterLast('/').substringAfterLast(':')
        val file = destination(name)
        installAsset(file) { staged ->
            checkNotNull(contentResolver.openInputStream(uri)).use { input ->
                staged.outputStream().use { input.copyTo(it) }
            }
        }
        versionFile(file).delete()
    }

    private fun saveUrl(name: String, url: String, editing: Boolean) {
        destination(name)
        require(name.endsWith(".dat") && name !in builtinAssets) {
            getString(R.string.route_asset_reserved_filename, name)
        }
        require(isHTTPorHTTPSURL(url) && url.none { it == '\r' || it == '\n' }) {
            getString(R.string.route_asset_invalid_url, url)
        }
        val previous = dao.get(name)
        require(editing || previous == null) { getString(R.string.route_asset_duplicate_filename, name) }
        dao.update(AssetEntity(id = previous?.id ?: 0L, name = name, url = url))
    }

    private fun deleteAsset(name: String) {
        val file = destination(name)
        check(!file.exists() || file.delete()) { "Could not delete $name" }
        versionFile(file).delete()
        dao.delete(name)
    }

    private fun updateAsset(item: AssetItem): String {
        val file = destination(item.name)
        val version = versionFile(file)
        val client = Libexclavecore.newHttpClient().apply {
            keepAlive()
            if (SagerNet.started && DataStore.startedProfile > 0) {
                useUDS(SagerNet.deviceStorage.noBackupFilesDir.resolve("ipc.sock").path)
            }
        }
        try {
            val provider = DataStore.rulesProvider
            if (!item.builtin || provider == 3) {
                val url = item.url.takeUnless { item.builtin } ?: when (item.name) {
                    GEOIP -> DataStore.rulesGeoipUrl
                    GEOSITE -> DataStore.rulesGeositeUrl
                    else -> error("Missing URL for ${item.name}")
                }
                val response = client.newRequest().apply { setURL(url) }.execute()
                installAsset(file) { response.writeTo(it.canonicalPath) }
                version.delete()
            } else {
                val (repo, name) = presetAsset(provider, item.name)
                val response = client.newRequest().apply {
                    setURL("https://api.github.com/repos/$repo/releases/latest")
                }.execute()
                val release = parseJson(response.contentString).asJsonObject
                val tag = release.getString("tag_name") ?: error("Missing release tag for $repo")
                val asset = release.getArray("assets")?.find { it.getString("name") == name }
                    ?: error("$name not found in $repo release $tag")
                val url = asset.getString("browser_download_url") ?: error("Missing download URL for $name")
                val digest = asset.getString("digest")?.takeIf { it.startsWith("sha256:") }
                    ?.removePrefix("sha256:")?.hexToByteArray()?.takeIf { it.size == 32 }
                    ?: error("Missing or invalid SHA-256 checksum for $name")
                if (file.isFile && version.isFile && version.readText().trim() == tag &&
                    digest.contentEquals(file.sha256())
                ) {
                    return getString(R.string.route_asset_no_update)
                }
                val download = client.newRequest().apply { setURL(url) }.execute()
                installAsset(file, digest) { download.writeTo(it.canonicalPath) }
                version.writeText(tag)
            }
        } finally {
            client.close()
        }
        return getString(R.string.route_asset_updated)
    }

    private fun versionFile(file: File) = file.resolveSibling("${file.nameWithoutExtension}.version.txt")
}

private fun presetAsset(provider: Int, name: String): Pair<String, String> = when (provider) {
    0 -> if (name == GEOIP) "v2fly/geoip" to name else "v2fly/domain-list-community" to "dlc.dat"
    1 -> "Loyalsoldier/v2ray-rules-dat" to name
    2 -> "Chocolate4U/Iran-v2ray-rules" to name
    4 -> "runetfreedom/russia-v2ray-rules-dat" to name
    5 -> "XTLS/Xray-rules-dat" to if (name == GEOIP) "geoip-lite.dat" else name
    else -> error("Invalid route assets provider: $provider")
}

private fun installAsset(file: File, digest: ByteArray? = null, write: (File) -> Unit) {
    val directory = checkNotNull(file.parentFile)
    check(directory.isDirectory || directory.mkdirs()) { "Could not create the asset directory" }
    val staged = File.createTempFile("asset-", ".tmp", directory)
    try {
        write(staged)
        if (digest != null) {
            check(digest.contentEquals(staged.sha256())) { "Checksum mismatch for ${file.name}" }
        }
        if (file.extension == "dat") {
            try {
                staged.validateGeoData()
            } catch (e: IllegalArgumentException) {
                throw IllegalStateException("Invalid geodata file: ${file.name}", e)
            }
        }
        check(staged.renameTo(file)) { "Could not install ${file.name}" }
    } finally {
        staged.delete()
    }
}

private fun File.sha256(): ByteArray {
    val digest = MessageDigest.getInstance("SHA-256")
    DigestInputStream(inputStream(), digest).use { input ->
        val buffer = ByteArray(8192)
        while (input.read(buffer) != -1) {}
    }
    return digest.digest()
}
