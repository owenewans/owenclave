package io.nekohasekai.sagernet.ui.compose.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.compose.components.EmptyState
import io.nekohasekai.sagernet.ui.compose.components.ExpressiveDialog
import io.nekohasekai.sagernet.ui.compose.components.ExpressiveTextField
import io.nekohasekai.sagernet.ui.compose.components.OwenclaveTopAppBar

data class AssetItem(
    val name: String,
    val status: String,
    val url: String?,
    val builtin: Boolean,
    val hasLocalFile: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AssetsScreen(
    assets: List<AssetItem>,
    working: Boolean,
    updating: String?,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onImport: () -> Unit,
    onSaveUrl: (String, String, Boolean) -> Unit,
    onDelete: (AssetItem) -> Unit,
    onUpdate: (AssetItem) -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }
    var editingUrl by remember { mutableStateOf(false) }
    var editedAsset by remember { mutableStateOf<AssetItem?>(null) }
    var deletingAsset by remember { mutableStateOf<AssetItem?>(null) }
    if (editingUrl) {
        val asset = editedAsset
        var name by remember { mutableStateOf(asset?.name.orEmpty()) }
        var url by remember { mutableStateOf(asset?.url.orEmpty()) }
        ExpressiveDialog(onDismissRequest = { editingUrl = false }) {
            Text(
                text = stringResource(if (asset == null) R.string.route_asset_add_url else R.string.route_asset_settings),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (asset == null) {
                ExpressiveTextField(name, { name = it }, label = stringResource(R.string.route_asset_name))
            } else Text(name)
            ExpressiveTextField(url, { url = it }, label = stringResource(R.string.route_asset_url))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { editingUrl = false }) { Text(stringResource(android.R.string.cancel)) }
                TextButton(enabled = name.isNotBlank() && url.isNotBlank(), onClick = {
                    onSaveUrl(name.trim(), url.trim(), asset != null)
                    editingUrl = false
                }) { Text(stringResource(android.R.string.ok)) }
            }
        }
    }
    deletingAsset?.let { asset ->
        ExpressiveDialog(onDismissRequest = { deletingAsset = null }) {
            Text(asset.name, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.route_asset_delete_prompt))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { deletingAsset = null }) { Text(stringResource(android.R.string.cancel)) }
                TextButton(onClick = {
                    onDelete(asset)
                    deletingAsset = null
                }) { Text(stringResource(android.R.string.ok)) }
            }
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            OwenclaveTopAppBar(
                title = "Route Assets",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(enabled = !working, onClick = onImport) {
                        Icon(Icons.Filled.UploadFile, contentDescription = stringResource(R.string.action_import_file))
                    }
                    IconButton(enabled = !working, onClick = {
                        editedAsset = null
                        editingUrl = true
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.route_asset_add_url))
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues)) {
            if (assets.isEmpty()) {
                if (working) LinearWavyProgressIndicator(Modifier.fillMaxWidth()) else EmptyState(
                    message = "No assets. Import a file or add a URL.",
                    icon = Icons.Filled.Add,
                )
            } else {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(assets, key = { it.name }) { asset ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        ) {
                            if (asset.name == updating) {
                                LinearWavyProgressIndicator(Modifier.fillMaxWidth())
                            }
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(asset.name, style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(asset.status, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (asset.builtin || asset.url != null) {
                                    IconButton(enabled = !working, onClick = { onUpdate(asset) }) {
                                        Icon(Icons.Filled.Refresh, contentDescription = "Update", modifier = Modifier.size(20.dp))
                                    }
                                }
                                if (!asset.builtin && asset.url != null) {
                                    IconButton(enabled = !working, onClick = {
                                        editedAsset = asset
                                        editingUrl = true
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(20.dp))
                                    }
                                }
                                if (asset.hasLocalFile || asset.url != null) {
                                    IconButton(enabled = !working, onClick = { deletingAsset = asset }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
