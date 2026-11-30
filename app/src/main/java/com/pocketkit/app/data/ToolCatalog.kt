package com.pocketkit.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.pocketkit.app.ui.theme.Brand
import com.pocketkit.app.ui.theme.Clay
import com.pocketkit.app.ui.theme.Navy
import com.pocketkit.app.ui.theme.Teal

enum class ToolCategory(val label: String, val short: String) {
    MEASURE("测量与感应", "测量"),
    DAILY("日常效率", "效率"),
    TEXT("文本与数据", "文本"),
    DEVICE("设备与系统", "设备")
}

data class ToolMeta(
    val id: String,
    val title: String,
    val description: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val accent: Color,
    val keywords: String = "",
    val isNew: Boolean = false
)

private fun t(
    id: String, title: String, desc: String, category: ToolCategory,
    icon: ImageVector, accent: Color, keywords: String = "", isNew: Boolean = false
) = ToolMeta(id, title, desc, category, icon, accent, keywords, isNew)

val ALL_TOOLS = listOf(
    // ── 测量与感应 ─────────────────────────────────────────────
    t("level", "水平仪", "加速度计 · 倾斜校准", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "倾斜 水平 bubble"),
    t("compass", "指南针", "磁力计 · 方位角", ToolCategory.MEASURE, Icons.Filled.Explore, Brand, "方向 磁场 compass"),
    t("ruler", "屏幕尺子", "cm / inch 标尺", ToolCategory.MEASURE, Icons.Filled.Straighten, Brand, "长度 测量 ruler"),
    t("flashlight", "手电筒", "相机闪光灯", ToolCategory.MEASURE, Icons.Filled.FlashlightOn, Brand, "照明 闪光灯"),
    t("accel", "加速度计", "三轴实时读数", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "加速度 三轴 运动", true),
    t("magneto", "磁力计", "三轴磁场强度", ToolCategory.MEASURE, Icons.Filled.Explore, Brand, "磁场 磁力计", true),
    t("barometer", "气压计", "环境气压 hPa", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "气压 海拔", true),
    t("lightmeter", "光照计", "环境照度 lux", ToolCategory.MEASURE, Icons.Filled.FlashlightOn, Brand, "亮度 光照 lux", true),
    t("proximity", "距离传感器", "接近状态检测", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "接近 距离", true),
    t("thermometer", "环境温度", "传感器温度读数", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "温度 气温", true),
    t("hygrometer", "湿度计", "相对湿度读数", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "湿度 相对", true),
    t("stepcounter", "计步器", "系统累计步数", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "步数 计步", true),
    t("heartrate", "心率计", "心率传感器读数", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "心率 脉搏", true),
    t("soundmeter", "分贝计", "麦克风声级估算", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "噪音 分贝", true),
    t("vibration", "振动测试", "自定义振动节奏", ToolCategory.MEASURE, Icons.Filled.Tune, Brand, "震动 马达", true),
    t("screentest", "屏幕检测", "纯色与坏点检查", ToolCategory.MEASURE, Icons.Filled.Palette, Brand, "坏点 纯色 显示", true),

    // ── 日常效率 ───────────────────────────────────────────────
    t("qrcode", "二维码生成", "文本 / 网址本地编码", ToolCategory.DAILY, Icons.Filled.QrCode, Teal, "二维码 qr"),
    t("barcode", "条形码生成", "Code128 / EAN-13", ToolCategory.DAILY, Icons.Filled.QrCode, Teal, "条码 barcode", true),
    t("calculator", "计算器", "表达式解析计算", ToolCategory.DAILY, Icons.Filled.Calculate, Teal, "计算 算式"),
    t("stopwatch", "秒表", "多圈计时", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "计时 秒表"),
    t("countdown", "倒计时", "指定时长提醒", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "倒计时 计时", true),
    t("random", "随机数", "区间随机整数", ToolCategory.DAILY, Icons.Filled.Numbers, Teal, "随机 数字"),
    t("dice", "骰子", "1-6 面投掷", ToolCategory.DAILY, Icons.Filled.Casino, Teal, "骰子 随机"),
    t("draw", "抽签", "按行随机抽取", ToolCategory.DAILY, Icons.Filled.Casino, Teal, "抽签 抽取"),
    t("password", "密码生成器", "SecureRandom 本地生成", ToolCategory.DAILY, Icons.Filled.Password, Teal, "密码 随机"),
    t("pwdcheck", "密码强度检测", "熵值与字典检查", ToolCategory.DAILY, Icons.Filled.Password, Teal, "强度 安全", true),
    t("bill", "分账计算器", "AA 制 · 小费", ToolCategory.DAILY, Icons.Filled.ReceiptLong, Teal, "分账 aa"),
    t("discount", "折扣计算", "折扣 · 折后价", ToolCategory.DAILY, Icons.Filled.Money, Teal, "打折 折扣", true),
    t("loan", "房贷计算", "等额本息 / 本金", ToolCategory.DAILY, Icons.Filled.Money, Teal, "贷款 月供", true),
    t("datediff", "日期间隔", "两个日期相差天数", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "日期 天数", true),
    t("age", "年龄计算", "精确到年月日", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "年龄 生日", true),
    t("daysuntil", "倒数日", "距离目标日期天数", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "倒数日 纪念日", true),
    t("timestamp", "时间戳转换", "Unix 时间戳 ↔ 日期", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "时间戳 unix", true),
    t("worldclock", "世界时钟", "多时区本地时间", ToolCategory.DAILY, Icons.Filled.Timer, Teal, "时区 世界时间", true),
    t("uuid", "UUID 生成", "批量生成 UUID", ToolCategory.DAILY, Icons.Filled.Numbers, Teal, "uuid guid", true),
    t("lottery", "彩票选号", "随机号码组合", ToolCategory.DAILY, Icons.Filled.Casino, Teal, "彩票 选号", true),
    t("toner", "频率发声器", " ToneGenerator 本地发声", ToolCategory.DAILY, Icons.Filled.Tune, Teal, "蜂鸣 频率 声音", true),
    t("whitenoise", "白噪音", "本地生成白噪 / 粉噪", ToolCategory.DAILY, Icons.Filled.Tune, Teal, "噪音 助眠", true),

    // ── 文本与数据 ─────────────────────────────────────────────
    t("converter", "单位换算", "7 大类常用单位", ToolCategory.TEXT, Icons.Filled.SwapHoriz, Clay, "单位 换算"),
    t("hash", "哈希计算", "MD5 · SHA-1/256/512", ToolCategory.TEXT, Icons.Filled.Tag, Clay, "哈希 md5 sha"),
    t("base64", "Base64 编解码", "文本 ↔ Base64", ToolCategory.TEXT, Icons.Filled.Code, Clay, "base64 编码"),
    t("radix", "进制转换", "二 / 八 / 十 / 十六", ToolCategory.TEXT, Icons.Filled.Numbers, Clay, "进制 二进制"),
    t("text", "文本工具箱", "大小写 · 计数 · 去重", ToolCategory.TEXT, Icons.Filled.TextFields, Clay, "文本 大小写"),
    t("color", "颜色工具", "HEX / RGB / HSV", ToolCategory.TEXT, Icons.Filled.Palette, Clay, "颜色 色值"),
    t("finance", "利息计算", "单利 · 复利", ToolCategory.TEXT, Icons.Filled.Money, Clay, "利息 复利"),
    t("morse", "摩斯电码", "文本 ↔ 摩斯码", ToolCategory.TEXT, Icons.Filled.Code, Clay, "摩斯 morse", true),
    t("urlencode", "URL 编解码", "百分号编码转换", ToolCategory.TEXT, Icons.Filled.Code, Clay, "url 编码", true),
    t("htmlentity", "HTML 实体", "实体 ↔ 字符", ToolCategory.TEXT, Icons.Filled.Code, Clay, "html 实体", true),
    t("unicode", "Unicode 转义", "\\uXXXX 互转", ToolCategory.TEXT, Icons.Filled.Code, Clay, "unicode 转义", true),
    t("json", "JSON 格式化", "压缩与缩进预览", ToolCategory.TEXT, Icons.Filled.Code, Clay, "json 格式化", true),
    t("regex", "正则测试", "匹配与捕获组", ToolCategory.TEXT, Icons.Filled.Code, Clay, "正则 regex", true),
    t("aes", "AES 加解密", "口令派生 · GCM 模式", ToolCategory.TEXT, Icons.Filled.Password, Clay, "加密 解密 aes", true),
    t("idcard", "身份证校验", "18 位校验码验证", ToolCategory.TEXT, Icons.Filled.Tag, Clay, "身份证 校验", true),
    t("luhn", "银行卡校验", "Luhn 算法验证", ToolCategory.TEXT, Icons.Filled.Money, Clay, "银行卡 luhn", true),
    t("ipcalc", "IP 子网计算", "掩码 · 网络地址", ToolCategory.TEXT, Icons.Filled.AccountTree, Clay, "ip 子网 掩码", true),
    t("gcd", "GCD / LCM", "最大公约数与最小公倍数", ToolCategory.TEXT, Icons.Filled.Numbers, Clay, "公约数 倍数", true),
    t("prime", "质数检测", "质数与分解", ToolCategory.TEXT, Icons.Filled.Numbers, Clay, "质数 素数", true),
    t("fraction", "分数计算", "分数四则运算", ToolCategory.TEXT, Icons.Filled.Calculate, Clay, "分数 运算", true),
    t("permcomb", "排列组合", "P(n,m) 与 C(n,m)", ToolCategory.TEXT, Icons.Filled.Calculate, Clay, "排列 组合", true),
    t("csv", "CSV 预览", "逗号分隔文本转表格", ToolCategory.TEXT, Icons.Filled.FormatColorText, Clay, "csv 表格", true),

    // ── 设备与系统 ─────────────────────────────────────────────
    t("device", "设备信息", "硬件 · 系统 · 存储", ToolCategory.DEVICE, Icons.Filled.Info, Navy, "设备 系统"),
    t("sensors", "传感器列表", "全部可用传感器", ToolCategory.DEVICE, Icons.Filled.AccountTree, Navy, "传感器 列表"),
    t("apps", "应用列表", "已安装应用概览", ToolCategory.DEVICE, Icons.Filled.AccountTree, Navy, "应用 安装包", true),
    t("battery", "电池信息", "电量 · 充电状态", ToolCategory.DEVICE, Icons.Filled.Info, Navy, "电池 电量", true),
    t("permissions", "权限清单", "应用声明的权限", ToolCategory.DEVICE, Icons.Filled.Info, Navy, "权限 声明", true),
    t("audio", "音频信息", "音量与音频特性", ToolCategory.DEVICE, Icons.Filled.Info, Navy, "音频 音量", true),
    t("buildinfo", "构建信息", "Build 字段全览", ToolCategory.DEVICE, Icons.Filled.Info, Navy, "build 版本", true),
    t("clipboard", "剪贴板暂存", "离线文本收纳", ToolCategory.DEVICE, Icons.Filled.ContentPaste, Navy, "剪贴板 暂存"),
    t("format", "文字排版", "全角半角 · 空格", ToolCategory.DEVICE, Icons.Filled.FormatColorText, Navy, "排版 全角"),
    t("notes", "离线便签", "本机私有存储", ToolCategory.DEVICE, Icons.Filled.ContentPaste, Navy, "便签 笔记", true)
)

val TOOL_BY_ID: Map<String, ToolMeta> = ALL_TOOLS.associateBy { it.id }
