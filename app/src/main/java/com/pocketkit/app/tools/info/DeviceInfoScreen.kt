package com.pocketkit.app.tools.info

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pocketkit.app.ui.components.CopyButton
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen
import java.util.Locale

private data class InfoRow(val label: String, val value: String)

@Composable
fun DeviceInfoScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
    val metrics = context.resources.displayMetrics
    val stat = StatFs(Environment.getDataDirectory().path)
    val storageTotal = stat.blockCountLong * stat.blockSizeLong
    val storageAvailable = stat.availableBlocksLong * stat.blockSizeLong

    val deviceRows = listOf(
        InfoRow("品牌", Build.BRAND),
        InfoRow("型号", Build.MODEL),
        InfoRow("厂商", Build.MANUFACTURER),
        InfoRow("设备", Build.DEVICE),
        InfoRow("主板", Build.BOARD),
        InfoRow("硬件", Build.HARDWARE),
        InfoRow("Android 版本", Build.VERSION.RELEASE),
        InfoRow("API 等级", Build.VERSION.SDK_INT.toString()),
        InfoRow("支持架构", Build.SUPPORTED_ABIS.joinToString(", "))
    )
    val hardwareRows = listOf(
        InfoRow("屏幕密度", "${metrics.densityDpi} dpi"),
        InfoRow("分辨率", "${metrics.widthPixels} × ${metrics.heightPixels}"),
        InfoRow("总内存", formatBytes(memInfo.totalMem)),
        InfoRow("可用内存", formatBytes(memInfo.availMem)),
        InfoRow("存储空间", formatBytes(storageTotal)),
        InfoRow("可用存储", formatBytes(storageAvailable)),
        InfoRow("CPU 架构", Build.SUPPORTED_ABIS.joinToString(", "))
    )
    val allText = (deviceRows + hardwareRows).joinToString("\n") { "${it.label}：${it.value}" }

    ToolScreen("设备信息", onBack) {
        SectionCard(title = "设备与系统") {
            deviceRows.forEach { InfoLine(it) }
        }
        SectionCard(title = "硬件与存储") {
            hardwareRows.forEach { InfoLine(it) }
        }
        SectionCard {
            CopyButton(allText, label = "复制全部信息")
        }
    }
}

@Composable
private fun InfoLine(row: InfoRow) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            row.label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(row.value, modifier = Modifier.weight(1.4f), style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatBytes(bytes: Long): String {
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var index = 0
    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }
    return String.format(Locale.US, "%.1f %s", value, units[index])
}
