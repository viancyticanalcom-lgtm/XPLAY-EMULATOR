# XPLAY implementation status

Updated: 2026-12-24

## Implemented in the Android host
- Native landscape library screen with PSP, PS2, PS3 and all-platform tabs.
- Neon/dark visual direction and digital HUD preview panels.
- Reusable digital HUD overlay scaffold with D-pad, face buttons, shoulder buttons, system buttons and virtual-stick touch input.
- Camera input controller scaffold supporting touch-drag look and optional gyroscope events.
- Separate conservative PS2 and PSP device-profile presets for low-memory ARM64 phones.
- Landscape touch HUD spacing: PSP uses one analog stick and L/R shoulders; PS2/PS3 use two separated sticks and four shoulders. Touch buttons track their active pointer to reduce accidental releases during multitouch.

## Primary core targets
- PS2 (ARMSX2) and PSP (PPSSPP) are co-primary integration targets.
- PS2 is explicitly not deferred behind PSP.
- PS3 (ARMSX3) remains experimental and deferred.

## X6515 calibration policy (host-side only; not yet applied to native cores)
- Target device: Infinix X6515, Android 12, ARM64, 4 GB physical RAM class.
- PS2 starts in ECO mode at native 1x, with texture filtering and post-processing disabled, no forced frame skip, and audio synchronization enabled as the intended policy.
- PS2 renderer policy: probe Vulkan and OpenGL support independently, then select the backend that proves stable on the PowerVR GE8320. Do not assume Vulkan wins merely because it works well in PPSSPP.
- PSP starts at native 1x and prefers Vulkan with an OpenGL fallback, based on the user's successful PPSSPP test with God of War: Chains of Olympus on this device.
- Gyroscope remains optional and disabled by default; runtime sensor detection determines availability.
- These are starting policies, not measured performance guarantees. Thermal behavior, frame pacing, memory pressure and audio stability require on-device testing with real games.

## Native integration findings
- ARMSX2's pinned Android project is a complete application frontend plus native PCSX2-derived build, not a ready-made Android library module.
- Its pinned Android app requires minSdk 26, compileSdk/targetSdk 37, arm64-v8a, NDK 29.0.14206865 by default and CMake 3.31.6. XPLAY currently uses minSdk 23 and compileSdk 35, so direct inclusion is not compatible as-is.
- ARMSX2 has its own application namespace, manifest, activities, resources, settings and storage implementation. A Gradle project include alone would not merge it into one XPLAY app.
- Integration strategy: use ARMSX2's Android frontend/native build as the PS2 donor and refactor the required runtime boundaries into the single XPLAY app; integrate PPSSPP as the PSP engine behind the same XPLAY library and HUD.
- No speculative JNI adapter was added. The native APIs and lifecycle must be mapped from the pinned source before implementation.

## Not yet integrated or verified
- No emulator core is currently linked into the XPLAY Android app. Device presets are not yet translated into ARMSX2/PPSSPP core settings.
- Renderer probing/selection is declarative only; runtime GPU probing and fallback have not been implemented.
- HUD callbacks are adapter hooks; they are not yet mapped to PPSSPP/ARMSX2 native input APIs.
- Camera deltas are not yet connected to a running game's right-stick/camera input.
- Library cards are visual placeholders; local game scanning, metadata, thumbnails and launch routing remain to be implemented.
- No combined APK with working PSP and PS2 emulation has been built or device-tested.

## Core integration constraints
- ARMSX2 requires a legally dumped PS2 BIOS supplied by the user.
- PPSSPP Android source build requires Android SDK, NDK, CMake and recursive submodules; preserve GPL-2.0-or-later obligations.
- ARMSX2's GPL-3.0 and third-party notices must be retained for redistribution.
- Never bundle commercial games, BIOS, firmware or keys.
- The user's ARM64 low-memory device is the target for conservative defaults; real performance requires on-device tests.
