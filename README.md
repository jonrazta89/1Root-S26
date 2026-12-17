# 1Root-S26 (CVE-2026-99491)

Universal 1Root app for supported **Samsung Galaxy** devices (S26 family / A36) based on **CVE-2026-99491**.

> [!IMPORTANT]
> For authorized security testing / research on devices you own only.

## Supported devices / builds

| Device | Model | Build | Android | One UI | Status |
|---|---|---|---:|---|---|
| Galaxy S26 Ultra | SM-S948 | `S948USQS7BZL5` | 17 | One UI 9.0 | Tested |
| Galaxy S26 Ultra | SM-S948 | `S948BXXS7BZL3` | 17 | One UI 9.0 | Tested |
| Galaxy S26 Ultra | SM-S948 | `S948USQU7ZZLC` | 17 | One UI 9.5 Beta 3 | Tested |
| Galaxy S26 Ultra | SM-S948 | `S948BXXU7ZZLC` | 17 | One UI 9.5 Beta 3 | Tested |
| Galaxy S26+ | SM-S947 | `S947BXXU7ZZLC` | 17 | One UI 9.5 Beta 3 | Not tested |
| Galaxy S26 | SM-S942 | `S942BXXU7ZZLC` | 17 | One UI 9.5 Beta 3 | Not tested |
| Galaxy S26 FE | SM-S741 | `S741USQS4AZL3` | 17 | One UI 9.0 | Not tested |
| Galaxy S24+ | SM-S926 | `S926BXXSJEZK1` | 17 | One UI 9.0 | Not tested |
| Galaxy A55 | SM-A556E | `6.1.162-android14-11` | 14 | (TBD) | Not tested |
| Galaxy A36 | SM-A366 | `A366EXXSDDZK4` | 17 | One UI 9.0 | Not tested |

> The app auto-matches the device by `uname -r`, using the device model to disambiguate profiles that share a kernel release. If your build is not listed, do not use a mismatched profile.

## Download

- APK: see the repository **Releases** page (`1Root-S26.apk`).

## How to use

1. Install/start **Shizuku**.
2. Open **1Root-S26** and confirm the **Device profile** (auto-matched or select manually).
3. Grant **Shizuku access**.
4. (Recommended) use **Download OneSU Manager** in the app and install OneSU.
5. Select **OneSU** as the SU manager.
6. Tap **Deploy payload**.
7. Tap **Run/Start exploit** and wait for logs.
8. Open **OneSU Manager**.
9. If needed, do a **soft reboot** to activate modules/root state.

Full guide: [`docs/1Root-S26-how-to-use.md`](docs/1Root-S26-how-to-use.md)

## Notes

- Use **OneSU** manager only.
- Auto soft reboot is **OFF** by default.
- Offsets/profiles are per-build; use the matching profile for your exact `uname -r`.
- If it fails, check the Console and collect `/sdcard/cve99491.log`.

## Build from source

```sh
# Build exploit binary
cd poc/99491
./build.sh

# Stage payload assets for the APK
cd app
./build_apk.sh

# Build APK (requires Android SDK/NDK + Gradle 9.x)
gradle assembleRelease
```

## Project layout

- `poc/99491/app/` — Android app (1Root-S26)
- `poc/99491/src/` — CVE-2026-99491 exploit source
- `poc/99491/app/assets/profiles/` — per-build runtime profiles / ko-syms
- `docs/` — release notes and how-to guide

## Credits

- **woshigenm** — CVE-2026-99491 original PoC
- **gsmchen** — CVE-2026-99491 Samsung S25 (SM-S936U) PoC
- **jonrazta89** — OneSU, S26U port, and app integration

**Thank You:** @fahadalijaved @wr3cckl3ss & @Vikramaditya015

Licensed under the MIT License (see [`LICENSE`](LICENSE)).
