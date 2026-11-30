<div align="center">

# PocketKit · 口袋工具箱

**70 个完全单机的安卓工具。没有网络权限、没有广告、没有统计、没有账号。**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-green.svg)](#构建)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg)](#技术栈)
[![Offline](https://img.shields.io/badge/Network-0%20INTERNET%20permission-orange.svg)](#为什么敢说全单机)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

[English](README_EN.md) · [贡献指南](CONTRIBUTING.md) · [更新日志](CHANGELOG.md)

### 📥 下载安装包

[![下载 APK v1.1.0](https://img.shields.io/badge/⬇_下载APK-v1.1.0_·_17MB-e65100.svg?style=for-the-badge)](https://raw.githubusercontent.com/jjworkgaosan/PocketKit/main/downloads/PocketKit-v1.1.0.apk)

[<img src="https://img.shields.io/github/downloads/jjworkgaosan/PocketKit/total?label=下载量&color=orange" alt="downloads">](https://github.com/jjworkgaosan/PocketKit/releases) · [Release 页面](https://github.com/jjworkgaosan/PocketKit/releases/tag/v1.1.0) · 也可直接到仓库 `downloads/` 目录下载。首次安装请允许「安装未知来源应用」。

<div align="center">
  <img src="docs/preview.png" alt="PocketKit 界面预览" width="740">
  <p><sub>界面预览（设计示意，实际 UI 以应用为准）</sub></p>
</div>

</div>

---

## 这到底是什么

一个像**工具箱**而不是「AI 模板 App」的安卓实用工具集合：暖纸底色、工业橙、等宽字体、密集网格、底部导航、收藏与最近使用。它不是把 20 个玩具页面塞进一个壳，而是 70 个真正能干活的工具，全部在本机运行。

## 借鉴了谁，又改了什么

| 借鉴对象 | Star | 我们拿走了什么 | 我们改掉了什么 |
| --- | :--- | --- | --- |
| [termux/termux-app](https://github.com/termux/termux-app) | 66k+ | 本地能力、可扩展思路 | 不需要 Linux 环境与联网安装 |
| [zhanghai/MaterialFiles](https://github.com/zhanghai/MaterialFiles) | 9.6k+ | 严谨的 Material Design | 不做文件管理，专注工具 |
| [TeamAmaze/AmazeFileManager](https://github.com/TeamAmaze/AmazeFileManager) | 6.4k+ | 功能密度 | 去掉广告位与推送 |
| [Uotan-Dev/UotanToolboxNT](https://github.com/Uotan-Dev/UotanToolboxNT) | 2.8k+ | 一站式平台 | 不做刷机，不依赖外部二进制 |
| [wangzhishou/OneBox](https://github.com/wangzhishou/OneBox) | 1.2k+ | 工具集合的组织方式 | 不接 AI、不上传任何内容 |
| [FoedusProgramme/Omni](https://github.com/FoedusProgramme/Omni) | 295+ | Material 3、极简权限 | 用更克制的工业风配色 |
| [SimpleMobileTools](https://github.com/SimpleMobileTools) | — | 隐私优先、离线可用 | 全部功能装进一个 App |

## 70 个工具，四大类

<details>
<summary><b>测量与感应（16）</b></summary>

水平仪、指南针、屏幕尺子、手电筒、加速度计、磁力计、气压计、光照计、距离传感器、环境温度、湿度计、计步器、心率计、分贝计、振动测试、屏幕检测。

</details>

<details>
<summary><b>日常效率（22）</b></summary>

二维码生成、条形码生成、表达式计算器、秒表、倒计时、随机数、骰子、抽签、密码生成器、密码强度检测、分账计算器、折扣计算、房贷计算、日期间隔、年龄计算、倒数日、时间戳转换、世界时钟、UUID 生成、彩票选号、频率发声器、白噪音。

</details>

<details>
<summary><b>文本与数据（22）</b></summary>

单位换算、哈希计算、Base64 编解码、进制转换、文本工具箱、颜色工具、利息计算、摩斯电码、URL 编解码、HTML 实体、Unicode 转义、JSON 格式化、正则测试、AES 加解密、身份证校验、银行卡校验、IP 子网计算、GCD/LCM、质数检测、分数计算、排列组合、CSV 预览。

</details>

<details>
<summary><b>设备与系统（10）</b></summary>

设备信息、传感器列表、应用列表、电池信息、权限清单、音频信息、构建信息、剪贴板暂存、文字排版、离线便签。

</details>

## 为什么敢说"全单机"

这不是口号，可以直接验证：

```bash
grep -r "android.permission.INTERNET" app/src/main/   # 0 条结果
```

- 清单里**没有 INTERNET 权限**，系统层面杜绝联网。
- 唯一的硬件权限是 `CAMERA`（手电筒）和 `RECORD_AUDIO`（分贝计），均为可选功能，不授权也能用其余 68 个工具。
- 二维码/条形码用本地 ZXing 编码；密码用 `SecureRandom`；AES 用 `javax.crypto`；哈希、Base64、进制用平台标准库。
- 没有 OkHttp、Retrofit、Firebase、统计 SDK、崩溃上报、账号系统。
- 收藏、最近使用、便签全部存在应用私有目录。

## 设计取向

- 不用默认紫色 Material 模板，采用**暖纸 + 墨黑 + 工业橙**。
- 3 列密集工具网格，等宽字体标注 `NEW`，一眼看出新增能力。
- 底部四页签：工具箱 / 收藏 / 最近 / 设置；详情页可星标收藏。
- 工具按用途分组，而不是把 70 个图标平铺成一面墙。

## 技术栈

- **语言**：Kotlin 2.0
- **UI**：Jetpack Compose + Material 3 + Navigation Compose
- **构建**：Gradle Kotlin DSL + Version Catalog
- **最低版本**：Android 7.0（API 24）
- **目标版本**：Android 15（API 35）
- **第三方库**：仅 ZXing Core（二维码/条形码编码）

## 构建

```bash
git clone https://github.com/jjworkgaosan/PocketKit.git
cd PocketKit
./gradlew assembleDebug
# 输出：app/build/outputs/apk/debug/app-debug.apk
```

也可以直接用 Android Studio 打开。CI 工作流会在每次 Push / PR 时构建并上传 APK。

## 路线图

- [ ] 本地二维码扫描（不联网）
- [ ] 图片压缩与格式转换
- [ ] 文件哈希与文本 diff
- [ ] 更多传感器与单位
- [ ] 单元测试与截图测试

## 贡献

欢迎 Issue 与 PR，详见 [CONTRIBUTING.md](CONTRIBUTING.md)。觉得有用请点 ⭐ —— 这是对我最大的鼓励。

## License

[MIT](LICENSE) © PocketKit Contributors
