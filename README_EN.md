<div align="center">

# PocketKit

**99 fully offline Android utilities. No INTERNET permission, no ads, no analytics, no account.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-green.svg)](#build)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Material%203-4285F4.svg)](#tech)

[简体中文](README.md) · [Contributing](CONTRIBUTING.md)

### 📥 Download

[![Download APK v2.0.0](https://img.shields.io/badge/⬇_Download_APK-v2.0.0_·_19MB-e65100.svg?style=for-the-badge)](https://raw.githubusercontent.com/jjworkgaosan/PocketKit/main/downloads/PocketKit-v2.0.0.apk)

[Releases](https://github.com/jjworkgaosan/PocketKit/releases) · Allow "install unknown apps" on first install.

</div>

---

## UI

Built with **Jetpack Compose Material 3**, following Material You: on Android 12+ the palette follows your wallpaper. Standard TopAppBar, search, category filters, list items and bottom navigation. No decorative gimmicks — just a proper toolbox.

<div align="center">
  <img src="docs/preview.png" alt="PocketKit preview" width="760">
</div>

## 99 Tools

- **Measurement (16)** — level, compass, ruler, flashlight, accelerometer, magnetometer, barometer, light meter, proximity, temperature, humidity, pedometer, heart rate, sound meter, vibration, screen test
- **Daily (27)** — calculator, stopwatch, countdown, pomodoro, QR/barcode generator, random, dice, draw, password generator & strength, bill split, discount, loan, BMI, tip, fuel, unit converter, date tools, world clock, UUID, lottery, tone generator, white noise
- **Text & Data (29)** — hash, Base64, radix, text tools, color, interest, morse, URL/HTML/Unicode encoding, JSON, regex, AES, ID card & Luhn check, IP subnet, GCD/LCM, prime, fraction, permutations, CSV, Markdown, lorem, slug, case conversion, number-to-Chinese, pinyin, percentage, file size
- **File & Image (13)** — file browser, file search, image compress, image to PDF, resize, crop, rotate, image info, color picker, QR scanner, vCard, WiFi QR
- **Device (14)** — device info, sensors, apps, battery, permissions, audio, build info, clipboard, text format, notes, storage, network, recorder, screen info

## Fully Offline

The merged manifest has **zero INTERNET permission** — the app physically cannot go online.

Only local hardware permissions are requested where needed: `CAMERA` (flashlight / QR scan), `RECORD_AUDIO` (sound meter / recorder), `READ_MEDIA_IMAGES` (image tools), `VIBRATE`. File access uses the system Storage Access Framework. No analytics, no ads, no accounts, no cloud.

## Build

```bash
# JDK 17 + Android SDK 35
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## Tech

Kotlin 2.0 · Jetpack Compose · Material 3 · Navigation Compose · ZXing · CameraX. All algorithms run locally.

## License

MIT — see [LICENSE](LICENSE)
