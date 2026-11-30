package com.pocketkit.app.tools.file

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

private fun generateQr(content: String, size: Int = 512): Bitmap? = try {
    val hints = mapOf(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.MARGIN to 1
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) for (y in 0 until size) {
        bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
    }
    bitmap
} catch (e: Exception) { null }

@Composable
fun ShareCodeToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "vcard" -> VCardTool(onBack)
        "wifitxt" -> WifiQrTool(onBack)
    }
}

@Composable
private fun VCardTool(onBack: () -> Unit) {
    var name by remember { mutableStateOf("张三") }
    var phone by remember { mutableStateOf("13800138000") }
    var email by remember { mutableStateOf("zhangsan@example.com") }
    var org by remember { mutableStateOf("") }
    val vcard = "BEGIN:VCARD\nVERSION:3.0\nN:;$name;;;\nFN:$name\nORG:$org\nTEL;TYPE=CELL:$phone\nEMAIL:$email\nEND:VCARD"
    val bitmap = remember(vcard) { generateQr(vcard) }
    ToolScreen("名片生成", onBack) {
        SectionCard(title = "联系人信息") {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("姓名") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("电话") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("邮箱") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("公司（可选）") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "vCard 二维码（扫码存联系人）") {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                bitmap?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(220.dp)) }
            }
            CopyButton(vcard)
        }
    }
}

@Composable
private fun WifiQrTool(onBack: () -> Unit) {
    var ssid by remember { mutableStateOf("MyWiFi") }
    var password by remember { mutableStateOf("password123") }
    var encryption by remember { mutableStateOf("WPA") }
    val payload = "WIFI:T:$encryption;S:$ssid;P:$password;;"
    val bitmap = remember(payload) { generateQr(payload) }
    ToolScreen("WiFi 二维码", onBack) {
        SectionCard(title = "WiFi 信息") {
            OutlinedTextField(value = ssid, onValueChange = { ssid = it }, label = { Text("网络名称 SSID") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("密码") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = encryption, onValueChange = { encryption = it }, label = { Text("加密方式 WPA/WEP/nopass") }, modifier = Modifier.fillMaxWidth())
        }
        SectionCard(title = "扫码即可连接") {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                bitmap?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.size(220.dp)) }
            }
            Text("提示：分享密码需注意隐私，二维码在本机生成，不上传。",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))
        }
    }
}
