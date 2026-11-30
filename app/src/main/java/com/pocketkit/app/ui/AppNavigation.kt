package com.pocketkit.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import com.pocketkit.app.data.ALL_TOOLS
import com.pocketkit.app.data.ToolPrefs
import com.pocketkit.app.tools.daily.AudioToolScreen
import com.pocketkit.app.tools.daily.BarcodeScreen
import com.pocketkit.app.tools.daily.BillSplitterScreen
import com.pocketkit.app.tools.daily.CalculatorScreen
import com.pocketkit.app.tools.daily.DateToolScreen
import com.pocketkit.app.tools.daily.ExtraCalcToolScreen
import com.pocketkit.app.tools.daily.GeneratorToolScreen
import com.pocketkit.app.tools.daily.PasswordScreen
import com.pocketkit.app.tools.daily.PwdCheckScreen
import com.pocketkit.app.tools.daily.QrCodeScreen
import com.pocketkit.app.tools.daily.RandomScreen
import com.pocketkit.app.tools.daily.StopwatchScreen
import com.pocketkit.app.tools.file.FileBrowserTool
import com.pocketkit.app.tools.file.FileSearchTool
import com.pocketkit.app.tools.file.ImageToolScreen
import com.pocketkit.app.tools.file.QrScanTool
import com.pocketkit.app.tools.file.RecorderTool
import com.pocketkit.app.tools.file.ShareCodeToolScreen
import com.pocketkit.app.tools.info.ClipboardScreen
import com.pocketkit.app.tools.info.DeviceInfoScreen
import com.pocketkit.app.tools.info.ExtraInfoToolScreen
import com.pocketkit.app.tools.info.FormatScreen
import com.pocketkit.app.tools.info.InfoToolScreen
import com.pocketkit.app.tools.info.NotesScreen
import com.pocketkit.app.tools.info.SensorsScreen
import com.pocketkit.app.tools.measure.CompassScreen
import com.pocketkit.app.tools.measure.FlashlightScreen
import com.pocketkit.app.tools.measure.LevelScreen
import com.pocketkit.app.tools.measure.ScreenTestScreen
import com.pocketkit.app.tools.measure.VibrationScreen
import com.pocketkit.app.tools.measure.RulerScreen
import com.pocketkit.app.tools.measure.SensorToolScreen
import com.pocketkit.app.tools.measure.SoundMeterScreen
import com.pocketkit.app.tools.text.AesScreen
import com.pocketkit.app.tools.text.Base64Screen
import com.pocketkit.app.tools.text.CheckScreen
import com.pocketkit.app.tools.text.ColorToolsScreen
import com.pocketkit.app.tools.text.CsvScreen
import com.pocketkit.app.tools.text.ExtraTextToolScreen
import com.pocketkit.app.tools.text.JsonScreen
import com.pocketkit.app.tools.text.RegexScreen
import com.pocketkit.app.tools.text.FinanceScreen
import com.pocketkit.app.tools.text.HashScreen
import com.pocketkit.app.tools.text.IpCalcScreen
import com.pocketkit.app.tools.text.MathToolScreen
import com.pocketkit.app.tools.text.RadixScreen
import com.pocketkit.app.tools.text.TextToolsScreen
import com.pocketkit.app.tools.text.TextTransformScreen
import com.pocketkit.app.tools.text.UnitConverterScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onOpenTool = { id -> navController.navigate(id) })
        }
        ALL_TOOLS.forEach { tool ->
            composable(tool.id) {
                val context = LocalContext.current
                LaunchedEffect(tool.id) { ToolPrefs.recordUse(context, tool.id) }
                val back: () -> Unit = { navController.popBackStack() }
                when (tool.id) {
                    // 测量
                    "level" -> LevelScreen(back)
                    "compass" -> CompassScreen(back)
                    "ruler" -> RulerScreen(back)
                    "flashlight" -> FlashlightScreen(back)
                    "accel", "magneto", "barometer", "lightmeter", "proximity",
                    "thermometer", "hygrometer", "stepcounter", "heartrate" -> SensorToolScreen(tool.id, back)
                    "soundmeter" -> SoundMeterScreen(back)
                    "vibration" -> VibrationScreen(back)
                    "screentest" -> ScreenTestScreen(back)
                    // 日常
                    "calculator" -> CalculatorScreen(back)
                    "stopwatch", "countdown", "pomodoro" -> if (tool.id == "pomodoro") ExtraCalcToolScreen(tool.id, back) else StopwatchScreen(back)
                    "qrcode" -> QrCodeScreen(back)
                    "barcode" -> BarcodeScreen(back)
                    "random" -> RandomScreen(back)
                    "dice", "draw", "uuid", "lottery" -> GeneratorToolScreen(tool.id, back)
                    "password" -> PasswordScreen(back)
                    "pwdcheck" -> PwdCheckScreen(back)
                    "bill" -> BillSplitterScreen(back)
                    "discount", "loan" -> MathToolScreen(tool.id, back)
                    "bmi", "tip", "fuel" -> ExtraCalcToolScreen(tool.id, back)
                    "datediff", "age", "daysuntil", "timestamp", "worldclock" -> DateToolScreen(tool.id, back)
                    "toner", "whitenoise" -> AudioToolScreen(tool.id, back)
                    "unitconvert" -> UnitConverterScreen(back)
                    // 文本与数据
                    "hash" -> HashScreen(back)
                    "base64" -> Base64Screen(back)
                    "radix" -> RadixScreen(back)
                    "text" -> TextToolsScreen(back)
                    "color" -> ColorToolsScreen(back)
                    "finance" -> FinanceScreen(back)
                    "morse", "urlencode", "htmlentity", "unicode" -> TextTransformScreen(tool.id, back)
                    "json" -> JsonScreen(back)
                    "regex" -> RegexScreen(back)
                    "aes" -> AesScreen(back)
                    "idcard", "luhn" -> CheckScreen(tool.id, back)
                    "ipcalc" -> IpCalcScreen(back)
                    "gcd", "prime", "fraction", "permcomb" -> MathToolScreen(tool.id, back)
                    "csv" -> CsvScreen(back)
                    "markdown", "lorem", "slugify", "caseconvert", "numwords", "phonetic", "percent", "filesize" -> ExtraTextToolScreen(tool.id, back)
                    // 文件与图片
                    "filebrowser" -> FileBrowserTool(back)
                    "filesearch" -> FileSearchTool(back)
                    "imagecompress", "imgmetadata", "imagerotate", "imageresize", "imagecrop", "imagetopdf", "colorpick" -> ImageToolScreen(tool.id, back)
                    "qrcodescan" -> QrScanTool(back)
                    "recorder" -> RecorderTool(back)
                    "vcard", "wifitxt" -> ShareCodeToolScreen(tool.id, back)
                    // 设备
                    "device" -> DeviceInfoScreen(back)
                    "sensors" -> SensorsScreen(back)
                    "apps", "battery", "permissions", "audio", "buildinfo" -> InfoToolScreen(tool.id, back)
                    "clipboard" -> ClipboardScreen(back)
                    "format" -> FormatScreen(back)
                    "notes" -> NotesScreen(back)
                    "storage", "network", "screeninfo" -> ExtraInfoToolScreen(tool.id, back)
                }
            }
        }
    }
}
