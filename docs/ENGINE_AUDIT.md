# XPLAY engine integration audit

Status: source selection and integration planning. No emulation core is integrated yet.

## Priority: PS2 + PSP
PS2 and PSP are co-primary targets. Do not ship a PSP-only product or leave PS2 as an indefinite placeholder. Build and validate both as independent internal modules, then connect them to the shared library and input layer.

## PS2: ARMSX2
- Upstream: https://github.com/ARMSX2/ARMSX2
- Open-source PS2 emulator based on PCSX2. The current upstream repository declares GPL-3.0. Its Android tree is a complete application project (platforms/android/:app), not a ready-made Android library module. Its Android README documents :app:assembleGithubDebug.
- Android project/build documentation: https://github.com/ARMSX2/ARMSX2/tree/master/platforms/android
- Required: user-supplied PS2 BIOS dump from a console they own.
- Audit exact revision, license files, submodules, native dependencies, Android build scripts, ABI outputs and APK size before integrating.
- The upstream Android project is an application, not a plug-in library. Do not include its launcher APK as an external-app dependency. Extracting/rebuilding its native core as an embeddable library requires a dedicated fork/adapter and a separate native build target; this is not yet implemented.
- Device test matrix must include low-resolution/software or low-cost graphics paths where supported, conservative EE/VU settings, frame pacing and audio sync.
- Do not promise full-speed PS2 on the Infinix X6515. Test a small set of lightweight games and report actual compatibility, speed, heat and audio results.

## PSP: PPSSPP
- Upstream: https://github.com/hrydgard/ppsspp
- License: GPL-2.0-or-later.
- Native C++ emulator with ARM64 JIT and Android build instructions.
- The upstream Android Gradle project builds a full application with its own manifest, flavors and CMake target. It is not currently consumable as a library by XPLAY. A proper port needs a native-core-only CMake target plus a host-facing JNI layer; this is not yet implemented.
- Keep upstream notices, license text, source offer and modifications available in the repository/release.

## PS3: ARMSX3 (experimental, deferred)
- Upstream: https://github.com/ARMSX2/ARMSX3
- Android ARM64 port based on RPCS3; repository identifies GPL-2.0-only.
- Keep outside the primary build until PS2 and PSP are working.
- Audit submodules, build requirements, dependencies and redistribution obligations before integration.
- Disable on devices that fail capability checks. PS3 performance on the X6515 is not expected to be practical.

## Licensing boundary
The candidates do not all use the same GPL terms. PPSSPP is GPL-2.0-or-later, ARMSX2 must be audited at the selected revision, and ARMSX3 identifies GPL-2.0-only. Do not combine source or link cores until compatibility is reviewed. Preserve each core's notices and corresponding source. Do not bundle BIOS, firmware, keys, or commercial games.

## Integration order
1. Pin and audit both upstream source trees, including their distinct GPL obligations and Android build entry points. PS2 is not postponed behind PSP.
2. Extract an embeddable native-core target from each upstream Android application. The current upstream projects are full apps, not drop-in libraries.
3. Add the common core adapter and verify file selection, launch, pause, input, audio and save-state boundaries for each core.
4. Connect the per-console HUDs to each core's actual input API.
5. Connect touch-look and optional gyroscope to game camera/right-stick input where supported.
6. Implement local game scanning, metadata, thumbnails and unified launch routing.
7. Keep ARMSX3 experimental and deferred until the two primary cores are stable.

## Device-aware defaults
Detect ABI, RAM, available graphics APIs, supported sensors and Android thermal status. Choose conservative per-core defaults and never promise software settings can overcome hardware limits. Preserve audio timing and pitch; reduce rendering load before compromising audio. Test the lowest internal resolution and safe speed hacks only where each core documents them and game compatibility is measured.
