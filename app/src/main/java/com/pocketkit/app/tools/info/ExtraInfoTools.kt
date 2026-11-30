package com.pocketkit.app.tools.info

import android.app.ActivityManager
import android.content.Context
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.StatFs
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.ResultLine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScreen

@Composable
fun ExtraInfoToolScreen(mode: String, onBack: () -> Unit) {
    when (mode) {
        "storage" -> StorageTool(onBack)
        "network" -> NetworkTool(onBack)
        "screeninfo" -> ScreenInfoTool(onBack)
    }
}

@Composable
private fun StorageTool(onBack: () -> Unit) {
    val context = LocalContext.current
    val internal = context.filesDir
    val stat = StatFs(internal.path)
    val total = stat.blockCountLong * stat.blockSizeLong
    val available = stat.availableBlocksLong * stat.blockSizeLong
    val used = total - available
    ToolScreen("存储占用", onBack) {
        SectionCard(title = "内部存储") {
            ResultLine("总容量", formatBytes(total))
            ResultLine("已使用", formatBytes(used))
            ResultLine("可用", formatBytes(available))
            ResultLine("使用率", "${used * 100 / total}%")
        }
    }
}

private fun formatBytes(b: Long): String = when {
    b >= 1024L * 1024 * 1024 -> "%.2f GB".format(b / 1024.0 / 1024 / 1024)
    b >= 1024L * 1024 -> "%.2f MB".format(b / 1024.0 / 1024)
    b >= 1024L -> "%.2f KB".format(b / 1024.0)
    else -> "$b B"
}

@Composable
private fun NetworkTool(onBack: () -> Unit) {
    val context = LocalContext.current
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork
    val caps = network?.let { cm.getNetworkCapabilities(it) }
    val connected = caps != null
    val transport = when {
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WiFi"
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "移动数据"
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "以太网"
        else -> "无"
    }
    ToolScreen("网络信息", onBack) {
        SectionCard(title = "当前连接") {
            ResultLine("已连接", if (connected) "是" else "否")
            ResultLine("类型", transport)
            ResultLine("Internet", if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true) "可用" else "不可用")
            ResultLine("验证", if (caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true) "已验证" else "未验证")
        }
        SectionCard(title = "说明") {
            Text("本工具只读取系统网络状态，不发起任何网络连接。应用本身没有 INTERNET 权限。",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ScreenInfoTool(onBack: () -> Unit) {
    val context = LocalContext.current
    val metrics = context.resources.displayMetrics
    val densityDpi = metrics.densityDpi
    val densityBucket = when {
        densityDpi <= 120 -> "ldpi"
        densityDpi <= 160 -> "mdpi"
        densityDpi <= 240 -> "hdpi"
        densityDpi <= 320 -> "xhdpi"
        densityDpi <= 480 -> "xxhdpi"
        else -> "xxxhdpi"
    }
    val orientation = if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) "横屏" else "竖屏"
    ToolScreen("屏幕信息", onBack) {
        SectionCard(title = "显示参数") {
            ResultLine("分辨率", "${metrics.widthPixels} × ${metrics.heightPixels}")
            ResultLine("密度", "${"%.2f".format(metrics.density)} (${densityDpi} dpi)")
            ResultLine("密度分级", densityBucket)
            ResultLine("字体缩放", "${context.resources.configuration.fontScale}")
            ResultLine("方向", orientation)
            ResultLine("刷新率", if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val d = context.display
                if (d != null) "${"%.1f".format(d.refreshRate)} Hz" else "未知"
            } else "未知")
        }
    }
}
