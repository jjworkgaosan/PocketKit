package com.pocketkit.app.tools.measure

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import com.pocketkit.app.ui.components.showToast

@Composable
fun FlashlightScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val cameraManager = remember {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }
    val cameraId = remember {
        cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }
    var isOn by remember { mutableStateOf(false) }

    val requestPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) showToast(context, "需要相机权限才能控制闪光灯")
    }

    fun setTorch(on: Boolean) {
        if (cameraId == null) {
            showToast(context, "此设备没有闪光灯")
            return
        }
        try {
            @Suppress("MissingPermission")
            cameraManager.setTorchMode(cameraId, on)
            isOn = on
        } catch (e: Exception) {
            showToast(context, "闪光灯控制失败：${e.message ?: "未知错误"}")
        }
    }

    fun toggle() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermission.launch(Manifest.permission.CAMERA)
            return
        }
        setTorch(!isOn)
    }

    ToolScreen("手电筒", onBack) {
        SectionCard(title = "仅调用本地硬件，不联网、不上传任何数据") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { toggle() },
                    modifier = Modifier.size(width = 200.dp, height = 56.dp)
                ) {
                    Icon(
                        if (isOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = null
                    )
                    Text(if (isOn) "  关闭手电筒" else "  打开手电筒", fontWeight = FontWeight.SemiBold)
                }
                Text(
                    text = if (cameraId == null) "未检测到可用闪光灯" else if (isOn) "当前状态：开启" else "当前状态：关闭",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "部分机型在相机被其他应用占用时无法打开闪光灯。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
