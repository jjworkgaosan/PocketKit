<div align="center">

# PocketKit

**70 fully offline Android utilities. No INTERNET permission, no ads, no analytics, no account.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-green.svg)](#build)
[![Offline](https://img.shields.io/badge/Network-0%20INTERNET%20permission-orange.svg)](#why-offline)

[简体中文](README.md) · [Contributing](CONTRIBUTING.md)

### 📥 Download

[![Download APK v1.1.0](https://img.shields.io/badge/⬇_Download_APK-v1.1.0_·_17MB-e65100.svg?style=for-the-badge)](https://raw.githubusercontent.com/jjworkgaosan/PocketKit/main/downloads/PocketKit-v1.1.0.apk)

[Release page](https://github.com/jjworkgaosan/PocketKit/releases/tag/v1.1.0) · Or grab it directly from the `downloads/` folder. Allow "install unknown apps" on first install.

<div align="center">
  <img src="docs/preview.png" alt="PocketKit preview" width="740">
  <p><sub>UI preview (design mockup)</sub></p>
</div>

</div>

---

## What it is

A toolbox that looks like a **toolbox**, not a generic template app: warm paper, ink black, industrial orange, monospace labels, dense 3-column grid, bottom navigation, favorites and recent list. 70 utilities that actually work — all on-device.

## Inspiration

Termux (local-first capability), Material Files (rigorous Material Design), Amaze (feature density), UotanToolboxNT (one-stop platform), OneBox (tool organization), Omni (Material 3 and minimal permissions), SimpleMobileTools (privacy first). We kept the strengths and removed ads, push services, cloud features and AI dependencies.

## 70 tools

- **Measure & sensors (16)**: level, compass, ruler, flashlight, accelerometer, magnetometer, barometer, light, proximity, temperature, humidity, step counter, heart rate, sound meter, vibration, display test.
- **Daily (22)**: QR code, barcode, expression calculator, stopwatch, countdown, random numbers, dice, draw, password generator, password strength, bill split, discount, mortgage, date difference, age, days-until, timestamp, world clock, UUID, lottery, tone generator, white noise.
- **Text & data (22)**: unit converter, hashes, Base64, radix, text toolkit, color tools, interest, Morse, URL encode, HTML entities, Unicode escape, JSON format, regex, AES-GCM, ID card check, Luhn, IP subnet, GCD/LCM, prime, fractions, permutations, CSV preview.
- **Device (10)**: device info, sensor list, installed apps, battery, permissions, audio, build info, scratchpad, text formatting, offline notes.

## Why offline

```bash
grep -r "android.permission.INTERNET" app/src/main/   # 0 results
```

Only `CAMERA` (flashlight) and `RECORD_AUDIO` (sound meter) are requested, and both are optional. QR/barcode use local ZXing; passwords use `SecureRandom`; AES uses `javax.crypto`; the rest uses platform standard libraries. No OkHttp, Retrofit, Firebase, analytics, crash reporting or accounts.

## Build

```bash
git clone https://github.com/jjworkgaosan/PocketKit.git
cd PocketKit
./gradlew assembleDebug
```

## License

[MIT](LICENSE) © PocketKit Contributors
