# XPLAY implementation status

Updated: 2026-12-23

## Implemented in the Android host
- Native landscape library screen with PSP, PS2, PS3 and all-platform tabs.
- Neon/dark visual direction and digital HUD preview panels.
- Reusable digital HUD overlay scaffold with D-pad, face buttons, shoulder buttons, system buttons and virtual-stick touch input.
- Camera input controller scaffold supporting touch-drag look and optional gyroscope events.
- Added separate conservative PS2 and PSP device-profile presets for low-memory ARM64 phones: native 1x baseline, no post-processing, no forced frame skipping, synchronized audio, compatible renderer selection, optional gyro and compact HUD scale.
- Reworked the touch HUD spacing for landscape phones: PSP uses its single analog stick and L/R shoulders; PS2/PS3 use two separated sticks and four shoulders. Touch buttons track their active pointer to reduce accidental releases during multitouch.

## Primary core targets
- PS2 (ARMSX2) and PSP (PPSSPP) are co-primary integration targets.
- PS2 is explicitly not deferred behind PSP.
- PS3 (ARMSX3) remains experimental and deferred.

## X6515 calibration policy (host-side, not yet applied to native cores)\n- Target device: Infinix X6515 / Android 12 / ARM64 / 4 GB physical RAM class. Official regional specifications list no gyroscope, so gyro remains optional and disabled by default; runtime sensor detection overrides the model assumption.\n- PSP and PS2 start at native 1x rendering, with post-processing and texture filtering disabled, no forced frame skip, and synchronized audio as the intended policy.\n- Both engines use an automatic compatible renderer selection until actual GPU/driver probing and per-core renderer validation exist. No Vulkan or vendor-specific backend is forced.\n- PS2 is marked ECO on X6515; PSP uses the same conservative rendering baseline. These are starting presets, not measured performance guarantees.\n- Thermal behavior, frame pacing, memory pressure and audio stability still require on-device testing with real games.\n\n## Not yet integrated or verified
- No emulator core is currently linked into the Android app. Device presets are prepared in XPLAY but are not yet translated into ARMSX2/PPSSPP core settings because those adapters are not integrated.
- HUD callbacks are adapter hooks; they are not yet mapped to PPSSPP/ARMSX2 native input APIs.
- Camera deltas are not yet connected to a running game's right-stick/camera input.
- Library cards are visual placeholders; local game scanning, metadata, thumbnails and launch routing remain to be implemented.
- The generated visual concept artwork is not yet packaged as an app background asset.
- The profile values are safe starting defaults, not measured per-game calibration. No new APK containing the latest UI/HUD changes has been built or device-tested.

## Core integration constraints
- ARMSX2 is the PS2 primary candidate. Its Android build scripts, exact revision, dependency licenses and output size must be audited before bundling. A legally obtained PS2 BIOS dump must be supplied by the user.
- PPSSPP is the PSP primary candidate. Its Android build requires Android SDK, NDK, CMake and recursive submodules; preserve GPL-2.0-or-later obligations.
- ARMSX3 needs Android NDK r27+, CMake 3.30+, JDK 17, recursive submodules and two additional third-party checkouts; its README reports an unstripped native core around 1.3 GB. It also requires user-supplied PS3 firmware. It remains experimental and outside the primary build.
- Never bundle commercial games, BIOS, firmware or keys.
