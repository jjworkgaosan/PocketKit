package com.pocketkit.app.tools.info

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun InfoToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "apps" -> AppsInfo(onBack)
        "battery" -> BatteryInfo(onBack)
        "permissions" -> PermissionsInfo(onBack)
        "audio" -> AudioInfo(onBack)
        else -> BuildInfo(onBack)
    }
}

private fun titleOf(mode: String) = when (mode) {
    "apps" -> "应用列表" to "INSTALLED PACKAGES"
    "battery" -> "电池信息" to "BATTERY STATUS"
    "permissions" -> "权限清单" to "DECLARED PERMISSIONS"
    "audio" -> "音频信息" to "AUDIO STREAMS"
    else -> "构建信息" to "BUILD FIELDS"
}

@Composable
private fun AppsInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    val apps = remember {
        val pm = context.packageManager
        pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .sortedBy { it.loadLabel(pm).toString() }
            .take(80)
            .map { "${it.loadLabel(pm)}  ·  ${it.packageName}" }
    }
    val (title, subtitle) = titleOf("apps")
    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "共 ${apps.size} 个（最多显示 80）") {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(apps) { app ->
                    Text(app, style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun BatteryInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    val battery = remember {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val percent = if (level >= 0) level * 100 / scale else -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "交流电源"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "无线充电"
            else -> "未充电"
        }
        listOf("电量" to "$percent%", "状态" to if (charging) "充电中" else "放电中", "供电方式" to source)
    }
    val (title, subtitle) = titleOf("battery")
    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "当前状态") {
            battery.forEach { (k, v) -> ResultLine(k, v) }
        }
    }
}

@Composable
private fun PermissionsInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    val permissions = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions?.toList() ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }
    val (title, subtitle) = titleOf("permissions")
    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "应用声明的权限（${permissions.size}）") {
            if (permissions.isEmpty()) Text("未声明任何权限") else {
                permissions.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                CopyButton(permissions.joinToString("\n"))
            }
        }
        SectionCard {
            Text("注意：PocketKit 不申请 INTERNET 权限。", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun AudioInfo(onBack: () -> Unit) {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val rows = remember {
        listOf(
            "媒体音量" to "${manager.getStreamVolume(AudioManager.STREAM_MUSIC)}/${manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)}",
            "铃声音量" to "${manager.getStreamVolume(AudioManager.STREAM_RING)}/${manager.getStreamMaxVolume(AudioManager.STREAM_RING)}",
            "闹钟音量" to "${manager.getStreamVolume(AudioManager.STREAM_ALARM)}/${manager.getStreamMaxVolume(AudioManager.STREAM_ALARM)}",
            "通知音量" to "${manager.getStreamVolume(AudioManager.STREAM_NOTIFICATION)}/${manager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)}",
            "蓝牙 SCO" to if (manager.isBluetoothScoOn) "开启" else "关闭",
            "扬声器状态" to if (manager.isSpeakerphoneOn) "开启" else "关闭"
        )
    }
    val (title, subtitle) = titleOf("audio")
    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "音频流") {
            rows.forEach { (k, v) -> ResultLine(k, v) }
        }
    }
}

@Composable
private fun BuildInfo(onBack: () -> Unit) {
    val rows = remember {
        listOf(
            "BRAND" to Build.BRAND, "MODEL" to Build.MODEL, "MANUFACTURER" to Build.MANUFACTURER,
            "DEVICE" to Build.DEVICE, "BOARD" to Build.BOARD, "HARDWARE" to Build.HARDWARE,
            "PRODUCT" to Build.PRODUCT, "DISPLAY" to Build.DISPLAY, "ID" to Build.ID,
            "TYPE" to Build.TYPE, "TAGS" to Build.TAGS, "FINGERPRINT" to Build.FINGERPRINT,
            "RELEASE" to Build.VERSION.RELEASE, "SDK_INT" to Build.VERSION.SDK_INT.toString(),
            "CODENAME" to Build.VERSION.CODENAME, "ABIS" to Build.SUPPORTED_ABIS.joinToString(", ")
        )
    }
    val (title, subtitle) = titleOf("buildinfo")
    ToolScreen(title, onBack, subtitle = subtitle) {
        SectionCard(title = "Build 字段") {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(rows) { (k, v) ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(k, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(v, modifier = Modifier.weight(1.4f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            CopyButton(rows.joinToString("\n") { "${it.first}: ${it.second}" })
        }
    }
}
