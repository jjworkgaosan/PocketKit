package com.pocketkit.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val label: String) {
    MEASURE("测量"),
    DAILY("日常"),
    TEXT("文本与数据"),
    FILE("文件与图片"),
    DEVICE("设备")
}

data class ToolMeta(
    val id: String,
    val title: String,
    val description: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val keywords: String = ""
)

private fun t(
    id: String, title: String, desc: String, category: ToolCategory,
    icon: ImageVector, keywords: String = ""
) = ToolMeta(id, title, desc, category, icon, keywords)

val ALL_TOOLS = listOf(
    // ── 测量 ───────────────────────────────────────────────
    t("level", "水平仪", "加速度计 · 倾斜校准", ToolCategory.MEASURE, Icons.Filled.Tune, "倾斜 水平"),
    t("compass", "指南针", "磁力计 · 方位角", ToolCategory.MEASURE, Icons.Filled.Explore, "方向 磁场"),
    t("ruler", "屏幕尺子", "cm / inch 标尺", ToolCategory.MEASURE, Icons.Filled.Straighten, "长度 测量"),
    t("flashlight", "手电筒", "相机闪光灯", ToolCategory.MEASURE, Icons.Filled.FlashlightOn, "照明 闪光灯"),
    t("accel", "加速度计", "三轴实时读数", ToolCategory.MEASURE, Icons.Filled.Sensors, "加速度 三轴"),
    t("magneto", "磁力计", "三轴磁场强度", ToolCategory.MEASURE, Icons.Filled.Sensors, "磁场"),
    t("barometer", "气压计", "环境气压 hPa", ToolCategory.MEASURE, Icons.Filled.Speed, "气压 海拔"),
    t("lightmeter", "光照计", "环境照度 lux", ToolCategory.MEASURE, Icons.Filled.LightMode, "亮度 光照"),
    t("proximity", "距离传感器", "接近状态检测", ToolCategory.MEASURE, Icons.Filled.Sensors, "接近 距离"),
    t("thermometer", "环境温度", "传感器温度读数", ToolCategory.MEASURE, Icons.Filled.DeviceThermostat, "温度"),
    t("hygrometer", "湿度计", "相对湿度读数", ToolCategory.MEASURE, Icons.Filled.WaterDrop, "湿度"),
    t("stepcounter", "计步器", "系统累计步数", ToolCategory.MEASURE, Icons.Filled.DirectionsWalk, "步数"),
    t("heartrate", "心率计", "心率传感器读数", ToolCategory.MEASURE, Icons.Filled.Favorite, "心率 脉搏"),
    t("soundmeter", "分贝计", "麦克风声级估算", ToolCategory.MEASURE, Icons.Filled.GraphicEq, "噪音 分贝"),
    t("vibration", "振动测试", "自定义振动节奏", ToolCategory.MEASURE, Icons.Filled.Vibration, "震动 马达"),
    t("screentest", "屏幕检测", "纯色与坏点检查", ToolCategory.MEASURE, Icons.Filled.DisplaySettings, "坏点 纯色"),

    // ── 日常 ───────────────────────────────────────────────
    t("calculator", "计算器", "表达式解析计算", ToolCategory.DAILY, Icons.Filled.Calculate, "计算 算式"),
    t("stopwatch", "秒表", "多圈计时", ToolCategory.DAILY, Icons.Filled.Timer, "计时 秒表"),
    t("countdown", "倒计时", "指定时长提醒", ToolCategory.DAILY, Icons.Filled.Alarm, "倒计时"),
    t("qrcode", "二维码生成", "文本 / 网址本地编码", ToolCategory.DAILY, Icons.Filled.QrCode, "二维码"),
    t("barcode", "条形码生成", "Code128 / EAN-13", ToolCategory.DAILY, Icons.Filled.QrCode2, "条码"),
    t("random", "随机数", "区间随机整数", ToolCategory.DAILY, Icons.Filled.Numbers, "随机 数字"),
    t("dice", "骰子", "1-6 面投掷", ToolCategory.DAILY, Icons.Filled.Casino, "骰子"),
    t("draw", "抽签", "按行随机抽取", ToolCategory.DAILY, Icons.Filled.Shuffle, "抽签"),
    t("password", "密码生成器", "SecureRandom 本地生成", ToolCategory.DAILY, Icons.Filled.Password, "密码"),
    t("pwdcheck", "密码强度检测", "熵值与字典检查", ToolCategory.DAILY, Icons.Filled.VerifiedUser, "强度 安全"),
    t("bill", "分账计算器", "AA 制 · 小费", ToolCategory.DAILY, Icons.Filled.ReceiptLong, "分账 aa"),
    t("discount", "折扣计算", "折扣 · 折后价", ToolCategory.DAILY, Icons.Filled.Sell, "打折 折扣"),
    t("loan", "房贷计算", "等额本息 / 本金", ToolCategory.DAILY, Icons.Filled.Home, "贷款 月供"),
    t("datediff", "日期间隔", "两个日期相差天数", ToolCategory.DAILY, Icons.Filled.DateRange, "日期 天数"),
    t("age", "年龄计算", "精确到年月日", ToolCategory.DAILY, Icons.Filled.Cake, "年龄 生日"),
    t("daysuntil", "倒数日", "距离目标日期天数", ToolCategory.DAILY, Icons.Filled.Event, "倒数日 纪念日"),
    t("timestamp", "时间戳转换", "Unix 时间戳 ↔ 日期", ToolCategory.DAILY, Icons.Filled.Schedule, "时间戳 unix"),
    t("worldclock", "世界时钟", "多时区本地时间", ToolCategory.DAILY, Icons.Filled.Public, "时区 世界时间"),
    t("uuid", "UUID 生成", "批量生成 UUID", ToolCategory.DAILY, Icons.Filled.Fingerprint, "uuid"),
    t("lottery", "彩票选号", "随机号码组合", ToolCategory.DAILY, Icons.Filled.ConfirmationNumber, "彩票 选号"),
    t("toner", "频率发声器", "ToneGenerator 本地发声", ToolCategory.DAILY, Icons.Filled.Audiotrack, "蜂鸣 频率"),
    t("whitenoise", "白噪音", "本地生成白噪 / 粉噪", ToolCategory.DAILY, Icons.Filled.Waves, "噪音 助眠"),
    t("bmi", "BMI 计算", "体重指数与体型参考", ToolCategory.DAILY, Icons.Filled.MonitorHeart, "bmi 体重"),
    t("tip", "小费计算", "按比例算小费与总额", ToolCategory.DAILY, Icons.Filled.Money, "小费 消费"),
    t("fuel", "油耗计算", "百公里油耗与费用", ToolCategory.DAILY, Icons.Filled.LocalGasStation, "油耗 加油"),
    t("pomodoro", "番茄钟", "25 分钟专注计时", ToolCategory.DAILY, Icons.Filled.Timer, "番茄 专注"),
    t("unitconvert", "单位换算", "长度重量温度等", ToolCategory.DAILY, Icons.Filled.SwapHoriz, "单位 换算"),

    // ── 文本与数据 ──────────────────────────────────────────
    t("hash", "哈希计算", "MD5 · SHA-1/256/512", ToolCategory.TEXT, Icons.Filled.Tag, "哈希 md5 sha"),
    t("base64", "Base64 编解码", "文本 ↔ Base64", ToolCategory.TEXT, Icons.Filled.Code, "base64 编码"),
    t("radix", "进制转换", "二 / 八 / 十 / 十六", ToolCategory.TEXT, Icons.Filled.Numbers, "进制 二进制"),
    t("text", "文本工具箱", "大小写 · 计数 · 去重", ToolCategory.TEXT, Icons.Filled.TextFields, "文本 大小写"),
    t("color", "颜色工具", "HEX / RGB / HSV", ToolCategory.TEXT, Icons.Filled.Palette, "颜色 色值"),
    t("finance", "利息计算", "单利 · 复利", ToolCategory.TEXT, Icons.Filled.TrendingUp, "利息 复利"),
    t("morse", "摩斯电码", "文本 ↔ 摩斯码", ToolCategory.TEXT, Icons.Filled.MailOutline, "摩斯 morse"),
    t("urlencode", "URL 编解码", "百分号编码转换", ToolCategory.TEXT, Icons.Filled.Link, "url 编码"),
    t("htmlentity", "HTML 实体", "实体 ↔ 字符", ToolCategory.TEXT, Icons.Filled.Html, "html 实体"),
    t("unicode", "Unicode 转义", "\\uXXXX 互转", ToolCategory.TEXT, Icons.Filled.Translate, "unicode 转义"),
    t("json", "JSON 格式化", "压缩与缩进预览", ToolCategory.TEXT, Icons.Filled.DataObject, "json 格式化"),
    t("regex", "正则测试", "匹配与捕获组", ToolCategory.TEXT, Icons.Filled.FindReplace, "正则 regex"),
    t("aes", "AES 加解密", "口令派生 · GCM 模式", ToolCategory.TEXT, Icons.Filled.Lock, "加密 解密 aes"),
    t("idcard", "身份证校验", "18 位校验码验证", ToolCategory.TEXT, Icons.Filled.Badge, "身份证 校验"),
    t("luhn", "银行卡校验", "Luhn 算法验证", ToolCategory.TEXT, Icons.Filled.CreditCard, "银行卡 luhn"),
    t("ipcalc", "IP 子网计算", "掩码 · 网络地址", ToolCategory.TEXT, Icons.Filled.Lan, "ip 子网 掩码"),
    t("gcd", "GCD / LCM", "最大公约数与最小公倍数", ToolCategory.TEXT, Icons.Filled.Functions, "公约数 倍数"),
    t("prime", "质数检测", "质数与分解", ToolCategory.TEXT, Icons.Filled.Numbers, "质数 素数"),
    t("fraction", "分数计算", "分数四则运算", ToolCategory.TEXT, Icons.Filled.Calculate, "分数 运算"),
    t("permcomb", "排列组合", "P(n,m) 与 C(n,m)", ToolCategory.TEXT, Icons.Filled.Calculate, "排列 组合"),
    t("csv", "CSV 预览", "逗号分隔文本转表格", ToolCategory.TEXT, Icons.Filled.TableChart, "csv 表格"),
    t("markdown", "Markdown 预览", "源码转排版预览", ToolCategory.TEXT, Icons.Filled.Article, "markdown md"),
    t("lorem", "占位文本生成", "Lorem ipsum 段落", ToolCategory.TEXT, Icons.Filled.Subject, "lorem 占位"),
    t("slugify", "Slug 生成", "标题转 URL 友好串", ToolCategory.TEXT, Icons.Filled.LinkOff, "slug url"),
    t("caseconvert", "命名法转换", "驼峰 / 蛇形 / 烤肉", ToolCategory.TEXT, Icons.Filled.TextFormat, "驼峰 下划线"),
    t("numwords", "数字转中文", "金额大写 / 汉字数字", ToolCategory.TEXT, Icons.Filled.Translate, "大写 金额"),
    t("phonetic", "汉字转拼音", "常见字拼音标注", ToolCategory.TEXT, Icons.Filled.RecordVoiceOver, "拼音 汉字"),
    t("timerconvert", "时区换算", "城市时区对照", ToolCategory.TEXT, Icons.Filled.Schedule, "时区 换算"),
    t("percent", "百分比计算", "增长率 / 占比", ToolCategory.TEXT, Icons.Filled.Percent, "百分比 增长"),

    // ── 文件与图片 ─────────────────────────────────────────
    t("filebrowser", "文件浏览", "浏览本机文件与目录", ToolCategory.FILE, Icons.Filled.Folder, "文件 目录 浏览"),
    t("filesearch", "文件搜索", "按名称查找文件", ToolCategory.FILE, Icons.Filled.Search, "文件 搜索"),
    t("filesize", "文件大小", "格式化字节数换算", ToolCategory.FILE, Icons.Filled.DataUsage, "文件大小 字节"),
    t("imagecompress", "图片压缩", "选图压缩并保存", ToolCategory.FILE, Icons.Filled.Compress, "图片 压缩"),
    t("imagetopdf", "图片转 PDF", "多图合成 PDF", ToolCategory.FILE, Icons.Filled.PictureAsPdf, "图片 pdf"),
    t("imageresize", "图片尺寸", "缩放与比例调整", ToolCategory.FILE, Icons.Filled.PhotoSizeSelectLarge, "图片 缩放"),
    t("imagecrop", "图片裁剪", "按长宽比裁剪", ToolCategory.FILE, Icons.Filled.Crop, "图片 裁剪"),
    t("imagerotate", "图片旋转", "90 度旋转与翻转", ToolCategory.FILE, Icons.Filled.Rotate90DegreesCcw, "图片 旋转"),
    t("imgmetadata", "图片信息", "尺寸格式与 EXIF 基础", ToolCategory.FILE, Icons.Filled.Info, "图片 信息"),
    t("colorpick", "取色器", "从图片取色值", ToolCategory.FILE, Icons.Filled.Colorize, "取色 色值"),
    t("qrcodescan", "二维码扫描", "相机扫码解析", ToolCategory.FILE, Icons.Filled.QrCodeScanner, "扫码 二维码"),
    t("vcard", "名片生成", "联系人 vCard 文本", ToolCategory.FILE, Icons.Filled.Contacts, "名片 vcard"),
    t("wifitxt", "WiFi 二维码", "生成 WiFi 分享码", ToolCategory.FILE, Icons.Filled.Wifi, "wifi 二维码"),

    // ── 设备 ───────────────────────────────────────────────
    t("device", "设备信息", "硬件 · 系统 · 存储", ToolCategory.DEVICE, Icons.Filled.PhoneAndroid, "设备 系统"),
    t("sensors", "传感器列表", "全部可用传感器", ToolCategory.DEVICE, Icons.Filled.Sensors, "传感器 列表"),
    t("apps", "应用列表", "已安装应用概览", ToolCategory.DEVICE, Icons.Filled.Apps, "应用 安装包"),
    t("battery", "电池信息", "电量 · 充电状态", ToolCategory.DEVICE, Icons.Filled.BatteryChargingFull, "电池 电量"),
    t("permissions", "权限清单", "应用声明的权限", ToolCategory.DEVICE, Icons.Filled.Shield, "权限 声明"),
    t("audio", "音频信息", "音量与音频特性", ToolCategory.DEVICE, Icons.Filled.VolumeUp, "音频 音量"),
    t("buildinfo", "构建信息", "Build 字段全览", ToolCategory.DEVICE, Icons.Filled.Build, "build 版本"),
    t("clipboard", "剪贴板暂存", "离线文本收纳", ToolCategory.DEVICE, Icons.Filled.ContentPaste, "剪贴板 暂存"),
    t("format", "文字排版", "全角半角 · 空格", ToolCategory.DEVICE, Icons.Filled.FormatAlignJustify, "排版 全角"),
    t("notes", "离线便签", "本机私有存储", ToolCategory.DEVICE, Icons.Filled.Note, "便签 笔记"),
    t("storage", "存储占用", "内部存储空间", ToolCategory.DEVICE, Icons.Filled.Storage, "存储 空间"),
    t("network", "网络信息", "WiFi / 连接状态", ToolCategory.DEVICE, Icons.Filled.NetworkCheck, "网络 wifi"),
    t("recorder", "录音机", "本地录音与回放", ToolCategory.DEVICE, Icons.Filled.Mic, "录音 音频"),
    t("screeninfo", "屏幕信息", "分辨率 · 密度", ToolCategory.DEVICE, Icons.Filled.Smartphone, "屏幕 分辨率")
)

val TOOL_BY_ID: Map<String, ToolMeta> = ALL_TOOLS.associateBy { it.id }
