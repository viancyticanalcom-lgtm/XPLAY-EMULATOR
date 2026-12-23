# XPLAY EMULATOR

**One app. Three generations.** An Android-first, offline-capable emulator frontend intended to host legally distributable PSP, PS2 and PS3 emulation cores in one application.

> Status: early foundation. This repository is not yet a working emulator and does not currently contain emulation cores.

## Goals
- One Android app with a unified game library and settings.
- Modular internal cores for PSP, PS2 and experimental PS3.
- ARM64-first builds, with Android 12 compatibility as a baseline.
- Customizable touch controls and per-game profiles.
- Stability-first performance modes and clean, synchronized audio.
- Offline gameplay using files stored on the device.

## Development stages
The Android shell comes first. Each core must pass source, license, Android/NDK, ABI, build-size and device-compatibility audits before integration.

PSP is the first practical target. PS2 is exploratory and device-dependent. PS3 is experimental and is not expected to run acceptably on low-end hardware such as an Infinix X6515 with 4 GB RAM.

## Legal
Users must provide their own legally obtained games and any required BIOS/firmware. Bundled cores must retain license notices and comply with source-distribution and attribution obligations. No proprietary BIOS, firmware or game content is included.
