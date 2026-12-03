package io.nekohasekai.sagernet.ui.compose

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.TorchState
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.lifecycle.lifecycleScope
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.qrcode.QRCodeReader
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.group.RawUpdater
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.isHTTPorHTTPSURL
import io.nekohasekai.sagernet.ui.compose.screens.ScannerScreen
import io.nekohasekai.sagernet.utils.ZxingQRCodeAnalyzer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

class ComposeScannerActivity : ComponentActivity() {
    private val analysisExecutor = Executors.newSingleThreadExecutor()
    private var camera: LifecycleCameraController? by mutableStateOf(null)
    private var streaming by mutableStateOf(false)
    private var processing = false
    private var lastCameraCode: String? = null
    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera()
    }
    private val selectImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) importCode { decodeImage(uri) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ShortcutManagerCompat.reportShortcutUsed(this, "scan")
        setContent {
            OwenclaveTheme {
                ScannerScreen(
                    controller = camera,
                    streaming = streaming,
                    onPreviewCreated = { preview ->
                        preview.previewStreamState.observe(this) { streaming = it == PreviewView.StreamState.STREAMING }
                    },
                    onBack = { finish() },
                    onImportFile = { selectImage.launch("image/*") },
                    onToggleFlash = {
                        camera?.let { it.enableTorch(it.torchState.value != TorchState.ON) }
                    },
                    onSwitchCamera = { switchCamera() },
                )
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else if (savedInstanceState == null) {
            requestPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        try {
            camera = LifecycleCameraController(this).apply {
                setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
                setImageAnalysisAnalyzer(analysisExecutor, ZxingQRCodeAnalyzer({ value ->
                    runOnUiThread {
                        if (!processing && value != lastCameraCode) {
                            lastCameraCode = value
                            importCode { value }
                        }
                    }
                }, { error -> Logs.w(error) }))
                bindToLifecycle(this@ComposeScannerActivity)
            }
        } catch (e: Exception) {
            showError(e)
        }
    }

    private fun switchCamera() {
        val controller = camera ?: return
        val next = if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else CameraSelector.DEFAULT_BACK_CAMERA
        try {
            if (controller.hasCamera(next)) controller.cameraSelector = next
        } catch (e: Exception) {
            showError(e)
        }
    }

    private fun importCode(readCode: () -> String) {
        if (processing || isFinishing || isDestroyed) return
        processing = true
        lifecycleScope.launch {
            try {
                val subscription = withContext(Dispatchers.IO) {
                    val text = readCode()
                    val profiles = RawUpdater.parseRaw(text)
                    if (!profiles.isNullOrEmpty()) {
                        val groupId = DataStore.selectedGroupForImport()
                        DataStore.selectedGroup = groupId
                        for (profile in profiles) ProfileManager.createProfile(groupId, profile)
                        null
                    } else if ('\n' !in text && '\r' !in text && isHTTPorHTTPSURL(text)) {
                        Uri.Builder().scheme("owenclave").authority("add-subscription")
                            .appendQueryParameter("url", text).build()
                    } else error("Unsupported QR code")
                }
                if (subscription != null) {
                    startActivity(Intent(Intent.ACTION_VIEW, subscription, this@ComposeScannerActivity, ComposeMainActivity::class.java))
                }
                finish()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(e)
            } finally {
                processing = false
            }
        }
    }

    private fun decodeImage(uri: Uri): String {
        val bitmap = checkNotNull(contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) })
        val source = try {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        } finally {
            bitmap.recycle()
        }
        val reader = QRCodeReader()
        val hints = mapOf(DecodeHintType.TRY_HARDER to true)
        return try {
            reader.decode(BinaryBitmap(GlobalHistogramBinarizer(source)), hints).text
        } catch (_: NotFoundException) {
            reader.decode(BinaryBitmap(GlobalHistogramBinarizer(source.invert())), hints).text
        }
    }

    private fun showError(e: Exception) {
        Logs.w(e)
        Toast.makeText(this, R.string.action_import_err, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        camera?.clearImageAnalysisAnalyzer()
        analysisExecutor.shutdown()
        super.onDestroy()
    }
}
