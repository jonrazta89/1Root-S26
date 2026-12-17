# 1Root-S26 v1.2 — Release Notes

## Highlights
- **Universal 1Root-S26 app** (CVE-2026-99491) with **runtime device profiles** — one APK supports multiple supported builds.
- **Auto profile match** by device `uname -r`, with manual profile selection in-app.
- Added support for **S948BXXS7BZL3** (S26 Ultra), **S942BXXU7ZZLC** (S26 FE), **S741USQS4AZL3** (Galaxy S24 FE), **S926BXXSJEZK1** (Galaxy S24+), **A366EXXSDDZK4** (Galaxy A36), and **SM-A556E** (Galaxy A55, 6.1.162-android14-11).

## Supported / bundled profiles (v1.2)
- **S26 Ultra (SM-S948)** · Android 17 · One UI 9.0 · `S948USQS7BZL5` — *Verified*
- **S26 Ultra (SM-S948)** · Android 17 · One UI 9.0 · `S948BXXS7BZL3` — *Verified*
- **S26 Ultra (SM-S948)** · Android 17 · One UI 9.5 Beta 3 · `S948USQU7ZZLC` — *Verified*
- **S26 Ultra (SM-S948)** · Android 17 · One UI 9.5 Beta 3 · `S948BXXU7ZZLC` — *Verified*
- **S26+ (SM-S947)** · Android 17 · One UI 9.5 Beta 3 · `S947BXXU7ZZLC` — *Not verified*
- **S26 (SM-S942)** · Android 17 · One UI 9.5 Beta 3 · `S942BXXU7ZZLC` — *Not verified*
- **S26 FE (SM-S741)** · Android 17 · One UI 9.0 · `S741USQS4AZL3` — *Not verified (experimental)*
- **Galaxy S24+ (SM-S926)** · Android 17 · One UI 9.0 · `S926BXXSJEZK1` — *Not verified (experimental)*
- **Galaxy A36 (SM-A366)** · Android 17 · One UI 9.0 · `A366EXXSDDZK4` — *Not verified (experimental)*
- **Galaxy A55 (SM-A556E)** · Android 14 · `6.1.162-android14-11` — *Not verified (experimental)*

## App changes
- Rebranded app to **1Root-S26**.
- Added **Device profile** picker (family/Android/One UI/build/badges).
- Added **Download OneSU Manager** button (downloads the pinned OneSU APK and opens installer).
- Added **live theme settings** (multiple palettes + Dark/AMOLED/Mono, saved).
- Auto soft reboot is **OFF by default**.
- Updated SU manager warning to use **OneSU**.
- Added **Credits** section in Info tab.
- Profile status badges: **✓ Verified** (green) / **✕ Not verified** (red).

## Notes
- Requires the matching build profile for your exact kernel build (`uname -r`).
- If an exploit run fails, collect `/sdcard/cve99491.log` for debugging.
