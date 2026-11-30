package com.pocketkit.app.tools.file

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.core.graphics.createBitmap
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

@Composable
fun ImageToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "imagecompress" -> ImageCompressTool(onBack)
        "imgmetadata" -> ImageInfoTool(onBack)
        "imagerotate" -> ImageRotateTool(onBack)
        "imageresize" -> ImageResizeTool(onBack)
        "imagecrop" -> ImageCropTool(onBack)
        "imagetopdf" -> ImageToPdfTool(onBack)
        "colorpick" -> ColorPickTool(onBack)
    }
}

@Composable
private fun pickImage(onPicked: (Uri) -> Unit) = rememberLauncherForActivityResult(
    ActivityResultContracts.GetContent()
) { uri: Uri? -> if (uri != null) onPicked(uri) }

@Composable
private fun ImageCompressTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableFloatStateOf(0.6f) }
    var srcBytes by remember { mutableIntStateOf(0) }
    val launcher = pickImage { uri ->
        val b = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        if (b != null) { bitmap = b; srcBytes = estimateSize(b) }
    }
    ToolScreen("图片压缩", onBack) {
        SectionCard(title = "选择图片") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        bitmap?.let { bmp ->
            SectionCard(title = "压缩质量：${(quality * 100).toInt()}%") {
                Slider(value = quality, onValueChange = { quality = it }, valueRange = 0.1f..1f)
                val out = ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.JPEG, (quality * 100).toInt(), it) }
                val outBytes = out.size()
                Text("原始约 ${formatSize(srcBytes)} → 压缩后 ${formatSize(outBytes)}", style = MaterialTheme.typography.bodyMedium)
                Text("节省 ${if (srcBytes > 0) (100 - outBytes * 100 / srcBytes) else 0}%", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
                Button(onClick = {
                    val name = "PocketKit_${System.currentTimeMillis()}.jpg"
                    saveImage(context, name, out.toByteArray())
                    showToast(context, "已保存到相册/Pictures")
                }, modifier = Modifier.fillMaxWidth()) { Text("保存到相册") }
            }
        }
    }
}

@Composable
private fun ImageInfoTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var info by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    val launcher = pickImage { uri ->
        val b = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        if (b != null) {
            val name = uri.lastPathSegment ?: "未知"
            val mime = context.contentResolver.getType(uri) ?: "未知"
            info = listOf(
                "文件名" to name, "类型" to mime,
                "宽度" to "${b.width} px", "高度" to "${b.height} px",
                "格式" to (if (b.hasAlpha()) "含透明通道 (PNG/WebP)" else "不透明 (JPEG)"),
                "像素总数" to "${b.width * b.height}"
            )
        }
    }
    ToolScreen("图片信息", onBack) {
        SectionCard(title = "选择图片") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        if (info.isNotEmpty()) {
            SectionCard(title = "详情") {
                info.forEach { (k, v) -> Row(Modifier.fillMaxWidth()) {
                    Text(k, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(v, Modifier.weight(1.4f), style = MaterialTheme.typography.bodyMedium)
                } }
            }
        }
    }
}

@Composable
private fun ImageRotateTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var rotation by remember { mutableIntStateOf(0) }
    val launcher = pickImage { uri ->
        bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
    ToolScreen("图片旋转", onBack) {
        SectionCard(title = "选择图片") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        bitmap?.let { bmp ->
            SectionCard(title = "旋转") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { rotation = (rotation + 90) % 360 }) { Text("↻ 90°") }
                    OutlinedButton(onClick = { rotation = 0 }) { Text("复位") }
                }
                Text("当前角度：$rotation°", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = {
                    val m = Matrix().apply { postRotate(rotation.toFloat()) }
                    val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
                    val out = ByteArrayOutputStream().also { rotated.compress(Bitmap.CompressFormat.JPEG, 92, it) }
                    saveImage(context, "PocketKit_rot_${System.currentTimeMillis()}.jpg", out.toByteArray())
                    showToast(context, "已保存旋转后的图片")
                }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
            }
        }
    }
}

@Composable
private fun ImageResizeTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(0.5f) }
    val launcher = pickImage { uri ->
        bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
    ToolScreen("图片尺寸", onBack) {
        SectionCard(title = "选择图片") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        bitmap?.let { bmp ->
            SectionCard(title = "缩放比例：${(scale * 100).toInt()}%") {
                Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.1f..2f)
                val nw = (bmp.width * scale).toInt(); val nh = (bmp.height * scale).toInt()
                Text("${bmp.width}×${bmp.height} → ${nw}×${nh}", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = {
                    val resized = Bitmap.createScaledBitmap(bmp, nw, nh, true)
                    val out = ByteArrayOutputStream().also { resized.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                    saveImage(context, "PocketKit_resize_${System.currentTimeMillis()}.jpg", out.toByteArray())
                    showToast(context, "已保存缩放后的图片")
                }, modifier = Modifier.fillMaxWidth()) { Text("保存") }
            }
        }
    }
}

@Composable
private fun ImageCropTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var ratio by remember { mutableIntStateOf(0) }
    val ratios = listOf("自由" to 0f, "1:1" to 1f, "4:3" to 4f/3, "16:9" to 16f/9)
    val launcher = pickImage { uri ->
        bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
    ToolScreen("图片裁剪", onBack) {
        SectionCard(title = "选择图片") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        bitmap?.let { bmp ->
            SectionCard(title = "裁剪比例") {
                ratios.forEachIndexed { i, (label, _) ->
                    OutlinedButton(onClick = { ratio = i }, modifier = Modifier.fillMaxWidth()) { Text(if (ratio == i) "✓ $label" else label) }
                }
                Button(onClick = {
                    val r = ratios[ratio].second
                    val (cw, ch) = if (r <= 0f) bmp.width to bmp.height
                    else if (bmp.width.toFloat() / bmp.height > r) (bmp.height * r).toInt() to bmp.height
                    else bmp.width to (bmp.width / r).toInt()
                    val x = (bmp.width - cw) / 2; val y = (bmp.height - ch) / 2
                    val cropped = Bitmap.createBitmap(bmp, x, y, cw, ch)
                    val out = ByteArrayOutputStream().also { cropped.compress(Bitmap.CompressFormat.JPEG, 92, it) }
                    saveImage(context, "PocketKit_crop_${System.currentTimeMillis()}.jpg", out.toByteArray())
                    showToast(context, "已按 ${ratios[ratio].first} 裁剪并保存")
                }, modifier = Modifier.fillMaxWidth()) { Text("居中裁剪并保存") }
            }
        }
    }
}

@Composable
private fun ImageToPdfTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmaps by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) {
            bitmaps = uris.mapNotNull { uri ->
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }
        }
    }
    ToolScreen("图片转 PDF", onBack) {
        SectionCard(title = "选择多张图片（按顺序）") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("选择图片") }
            if (bitmaps.isNotEmpty()) Text("已选择 ${bitmaps.size} 张", style = MaterialTheme.typography.bodyMedium)
        }
        if (bitmaps.isNotEmpty()) {
            SectionCard(title = "生成") {
                Button(onClick = {
                    try {
                        val name = "PocketKit_${System.currentTimeMillis()}.pdf"
                        savePdf(context, name, bitmaps)
                        showToast(context, "PDF 已保存到下载目录")
                    } catch (e: Exception) {
                        showToast(context, "生成失败：${e.message}")
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("生成 PDF 并保存") }
            }
        }
    }
}

@Composable
private fun ColorPickTool(onBack: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pickedColor by remember { mutableIntStateOf(0) }
    val launcher = pickImage { uri ->
        bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
    ToolScreen("取色器", onBack) {
        SectionCard(title = "选择图片后点击取色") {
            OutlinedButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("从相册选择") }
        }
        bitmap?.let { bmp ->
            SectionCard(title = "图片预览（点击取中心色）") {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                        .clickable { pickedColor = bmp.getPixel(bmp.width / 2, bmp.height / 2) }
                ) {
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = null,
                        modifier = Modifier.fillMaxSize())
                }
                val r = Color.red(pickedColor); val g = Color.green(pickedColor); val b = Color.blue(pickedColor)
                val hex = "#%06X".format(0xFFFFFF and pickedColor)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(androidx.compose.ui.graphics.Color(rgb(pickedColor))))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(hex, style = MaterialTheme.typography.titleMedium)
                        Text("R $r · G $g · B $b", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun rgb(c: Int) = android.graphics.Color.rgb(Color.red(c), Color.green(c), Color.blue(c))
private fun estimateSize(b: Bitmap): Int {
    val out = ByteArrayOutputStream(); b.compress(Bitmap.CompressFormat.JPEG, 90, out); return out.size()
}
private fun formatSize(b: Int): String = if (b >= 1024 * 1024) "%.1f MB".format(b / 1024f / 1024) else "%.1f KB".format(b / 1024f)

private fun saveImage(context: android.content.Context, name: String, bytes: ByteArray) {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PocketKit")
        }
    }
    val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
}

private fun savePdf(context: android.content.Context, name: String, bitmaps: List<Bitmap>) {
    val file = java.io.File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), name)
    java.io.FileOutputStream(file).use { out ->
        val pdf = android.graphics.pdf.PdfDocument()
        bitmaps.forEach { bmp ->
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(bmp.width, bmp.height, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawBitmap(bmp, 0f, 0f, Paint())
            pdf.finishPage(page)
        }
        pdf.writeTo(out)
        pdf.close()
    }
}
