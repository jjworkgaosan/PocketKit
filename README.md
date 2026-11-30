<div align="center">

# PocketKit · 口袋工具箱

**99 个离线安卓工具。没有网络权限，没有广告，没有统计，没有账号。**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-green.svg)](#构建)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Material%203-4285F4.svg)](#技术栈)
[![Offline](https://img.shields.io/badge/Network-0%20INTERNET%20permission-orange.svg)](#完全离线)

[English](README_EN.md) · [贡献指南](CONTRIBUTING.md) · [更新日志](CHANGELOG.md)

### 📥 下载安装包

[![下载 APK v2.0.0](https://img.shields.io/badge/⬇_下载APK-v2.0.0_·_19MB-e65100.svg?style=for-the-badge)](https://raw.githubusercontent.com/jjworkgaosan/PocketKit/main/downloads/PocketKit-v2.0.0.apk)

[Release 页面](https://github.com/jjworkgaosan/PocketKit/releases) · 首次安装请允许「安装未知来源应用」。

</div>

---

## 界面

用 **Jetpack Compose Material 3** 构建，遵循 Material You 规范：Android 12+ 自动跟随系统壁纸配色，标准 TopAppBar、搜索栏、分类筛选、列表项与底部导航。没有花哨的装饰性设计，就是一个正经的工具箱应用。

<div align="center">
  <img src="docs/preview.png" alt="PocketKit 界面预览" width="760">
</div>

## 工具清单（99 个）

### 测量 · 16
水平仪、指南针、屏幕尺子、手电筒、加速度计、磁力计、气压计、光照计、距离传感器、环境温度、湿度计、计步器、心率计、分贝计、振动测试、屏幕坏点检测

### 日常 · 27
计算器、秒表、倒计时、番茄钟、二维码生成、条形码生成、随机数、骰子、抽签、密码生成器、密码强度检测、分账计算器、折扣计算、房贷计算、BMI 计算、小费计算、油耗计算、单位换算、日期间隔、年龄计算、倒数日、时间戳转换、世界时钟、UUID 生成、彩票选号、频率发声器、白噪音

### 文本与数据 · 29
哈希计算、Base64 编解码、进制转换、文本工具箱、颜色工具、利息计算、摩斯电码、URL 编解码、HTML 实体、Unicode 转义、JSON 格式化、正则测试、AES 加解密、身份证校验、银行卡校验、IP 子网计算、GCD/LCM、质数检测、分数计算、排列组合、CSV 预览、Markdown 预览、占位文本生成、Slug 生成、命名法转换、数字转中文大写、汉字转拼音、百分比计算、文件大小换算

### 文件与图片 · 13
文件浏览、文件搜索、图片压缩、图片转 PDF、图片缩放、图片裁剪、图片旋转、图片信息、取色器、二维码扫描、名片生成、WiFi 二维码

### 设备 · 14
设备信息、传感器列表、应用列表、电池信息、权限清单、音频信息、构建信息、剪贴板暂存、文字排版、离线便签、存储占用、网络信息、录音机、屏幕信息

## 完全离线

合并后的 Manifest 中 **INTERNET 权限为 0**。应用不会、也没有能力联网。

只申请完成功能所必需的本地硬件权限：

| 权限 | 用途 |
|---|---|
| `CAMERA` | 手电筒、二维码扫描（可选） |
| `RECORD_AUDIO` | 分贝计、录音机（可选） |
| `READ_MEDIA_IMAGES` | 图片处理工具（可选） |
| `VIBRATE` | 振动测试 |

文件访问通过与系统文件选择器（SAF）交互完成，绝大多数功能无需存储权限。没有统计 SDK、广告 SDK、账号系统或云上传。

## 构建

```bash
# 需要 JDK 17 + Android SDK 35
./gradlew assembleDebug
# 输出：app/build/outputs/apk/debug/app-debug.apk
```

## 技术栈

- Kotlin 2.0 + Jetpack Compose + Material 3
- Navigation Compose、Lifecycle、ZXing（二维码）、CameraX（扫码）
- 全部算法本地实现，无网络请求

## 为什么做这个

参考了 Termux、Material Files、Amaze File Manager、Simple Mobile Tools 等开源项目的共同优点：**隐私优先、离线可用、Material 设计、轻量、一站式**。功能数量不是目的，能真正离线干活才是。

## 许可证

MIT — 详见 [LICENSE](LICENSE)
