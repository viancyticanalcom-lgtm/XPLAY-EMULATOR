# XPLAY EMULATOR

**One app. Three generations.** An Android-first, offline-capable emulator frontend intended to host legally distributable PSP, PS2 and experimental PS3 emulation cores in one application.

> Status: active integration work. The Android host builds, the PSP and PS2 upstream Android builds pass independently, and the host now has an offline SAF-based game library. JNI adapters and shared-surface gameplay are not yet integrated.

## Goals
- One Android app with a unified game library and settings.
- Modular internal cores for PS2 and PSP as co-primary targets, plus experimental PS3.
- ARM64-first builds, with Android 12 compatibility as a baseline.
- Customizable touch controls and per-game profiles.
- Offline local game library using persistent Android document URIs.
- Stability-first performance modes and clean, synchronized audio.
- Offline gameplay using files stored on the device.

## Development priorities
PS2 (ARMSX2) and PSP (PPSSPP) are co-primary targets. PS2 is not postponed behind PSP. Each core must pass source, license, Android/NDK, ABI, build-size and device-compatibility audits before integration. Passing an upstream APK build does not mean the core is already embedded or launchable from XPLAY.

PS3 (ARMSX3) is experimental and deferred. Performance on low-end hardware such as an Infinix X6515 with 4 GB RAM is not expected to be practical for PS3, and PS2 performance must be measured game by game rather than promised.

## Legal
Users must provide their own legally obtained games and any required BIOS/firmware. Bundled cores must retain license notices and comply with source-distribution and attribution obligations. No proprietary BIOS, firmware or game content is included.
