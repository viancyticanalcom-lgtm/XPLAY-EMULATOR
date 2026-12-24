# XPLAY engine integration audit

Status: upstream source repositories are pinned as Git submodules. They are source imports, not yet linked native libraries.

## Pinned primary engines

| Console | Engine | Upstream | Pinned revision | License |
|---|---|---|---|---|
| PSP | PPSSPP | https://github.com/hrydgard/ppsspp | 4795d7b915a2bfff3ec6337ddb98cfca0edf43b1 | GPL-2.0-or-later |
| PS2 | ARMSX2 | https://github.com/ARMSX2/ARMSX2 | 6ce63faf30ccf47a8aeac2cf170bbf0a97e8fd1b | GPL-3.0 (retain upstream and third-party notices) |

Submodule paths: `engines/ppsspp`, `engines/armsx2`. Clone with recursive submodules.

## Integration decision (2026-12-24)

**Do not treat ARMSX2 as a drop-in C++ library or Android Gradle library.** The pinned source contains a full Android application frontend and a substantial native PCSX2-derived build. Its Android app config specifies:
- `minSdk 26`, `compileSdk 37`, `targetSdk 37`;
- `arm64-v8a` only;
- NDK `29.0.14206865` by default;
- CMake `3.31.6`;
- native CMake entrypoint at `platforms/android/app/src/main/cpp/CMakeLists.txt`;
- app namespace `com.armsx2`, with its own activities, manifest, resources, settings and storage flows.

XPLAY currently specifies minSdk 23 and compileSdk 35. A direct Gradle inclusion would therefore create SDK/toolchain and application-manifest conflicts, and would not by itself expose an embeddable emulator API.

**Chosen route:** keep XPLAY as one installed application, but treat ARMSX2's Android frontend/native build as the PS2 integration donor. First map its activity, native library, surface, input, audio and storage boundaries. Then merge/refactor the needed PS2 runtime into XPLAY's single app process and route both consoles through XPLAY's library and shared shell. PPSSPP remains the PSP engine. Do not ship or launch a second emulator APK as a workaround.

This is a source-level integration project, not a one-file JNI hookup. Preserve the pinned upstream revisions until the integration is reproducible.

## Current integration boundary

- Both upstream repositories are pinned in XPLAY.
- Neither core is currently linked into XPLAY's APK or exposed through a working XPLAY JNI adapter.
- `XplayCore` is a host contract only.
- The UI, HUD and device profiles are scaffolding/policy, not proof of running emulation.
- No claim of PS2 or PSP gameplay is valid until the combined APK launches real user-supplied games and is tested on device.

## PSP: PPSSPP

- Upstream: https://github.com/hrydgard/ppsspp
- License: GPL-2.0-or-later.
- Android source build requires Android SDK, NDK, CMake and recursive submodules.
- PPSSPP uses HLE and does not require a user BIOS file.
- Preserve copyright notices, GPL text, source availability and modifications.

## PS2: ARMSX2

- Upstream: https://github.com/ARMSX2/ARMSX2
- The Android frontend and native build are maintained in the upstream repository.
- Requires a legally dumped PS2 BIOS supplied by the user.
- Audit the pinned tree's license files and third-party notices before redistribution.
- Do not promise full speed on the Infinix X6515. Measure compatibility, frame pacing, heat and audio.

## PS3

ARMSX3 remains experimental and deferred. It is not part of the primary build.

## Legal and device constraints

- Do not bundle commercial games, BIOS, firmware or encryption keys.
- Keep each upstream license and notices with its corresponding source.
- The target is a low-memory ARM64 phone. Conservative settings help, but cannot remove hardware limits.
- Preserve audio synchronization; reduce rendering load before degrading audio quality.

## Next integration sequence

1. Map ARMSX2's Android entry activity, JNI/native library entrypoints, render surface, audio, input and storage flows at the pinned revision.
2. Map PPSSPP's Android entrypoints and identify the smallest supported embeddable core boundary.
3. Choose a shared XPLAY application/manifest strategy and reconcile the upstream SDK, NDK and CMake requirements.
4. Implement native lifecycle, surface, audio, file access, buttons, analog axes and settings adapters against actual upstream APIs.
5. Route local game and PS2 BIOS selection through XPLAY's storage/library UI.
6. Build both native cores in CI and package a single APK.
7. Verify install, launch, controls, audio, frame pacing and thermal behavior on the X6515 before claiming either console playable.
