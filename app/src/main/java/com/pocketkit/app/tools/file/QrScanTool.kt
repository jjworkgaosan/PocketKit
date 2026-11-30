package com.pocketkit.app.tools.file

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.view.SurfaceView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.concurrent.Executors

@Composable
fun QrScanTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var result by remember { mutableStateOf<String?>(null) }
    var scanned by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    ToolScreen("二维码扫描", onBack) {
        if (!hasPermission) {
            SectionCard(title = "需要相机权限") {
                Text("扫码在本机完成，图像不会上传。", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("授予相机权限") }
            }
        } else {
            SectionCard(title = "对准二维码 / 条形码") {
                Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val analyzer = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                val executor = Executors.newSingleThreadExecutor()
                                analyzer.setAnalyzer(executor) { image ->
                                    if (!scanned) {
                                        val text = decodeImage(image)
                                        if (text != null) {
                                            scanned = true
                                            result = text
                                        }
                                    }
                                    image.close()
                                }
                                try {
                                    provider.unbindAll()
                                    provider.bindToLifecycle(
                                        ctx as androidx.lifecycle.LifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview, analyzer
                                    )
                                } catch (e: Exception) {
                                    Log.e("QrScan", "bind failed", e)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxWidth().height(240.dp)
                    )
                }
                if (result != null) {
                    Text("识别结果：", style = MaterialTheme.typography.titleSmall)
                    Text(result!!, style = MaterialTheme.typography.bodyMedium)
                    CopyButton(result!!)
                    OutlinedButton(onClick = { result = null; scanned = false }) { Text("再次扫描") }
                } else {
                    Text("正在识别…", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun decodeImage(image: ImageProxy): String? {
    return try {
        val yBuffer = image.planes[0].buffer
        val ySize = yBuffer.remaining()
        val yuv = ByteArray(ySize)
        yBuffer.get(yuv)
        val source = PlanarYUVLuminanceSource(
            yuv, image.width, image.height, 0, 0, image.width, image.height, false
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        MultiFormatReader().decode(bitmap).text
    } catch (e: Exception) {
        null
    }
}
