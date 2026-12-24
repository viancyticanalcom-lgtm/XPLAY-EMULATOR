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

## Not yet integrated or verified
- No emulator core is currently linked into the Android app. Device presets are not yet translated into ARMSX2/PPSSPP core settings because native adapters are not integrated.
- The renderer probe/selection policy is declarative only; runtime GPU probing and fallback have not been implemented.
- HUD callbacks are adapter hooks; they are not yet mapped to PPSSPP/ARMSX2 native input APIs.
- Camera deltas are not yet connected to a running game's right-stick/camera input.
- Library cards are visual placeholders; local game scanning, metadata, thumbnails and launch routing remain to be implemented.
- The generated visual concept artwork is not yet packaged as an app background asset.
- No new APK containing the latest UI/HUD changes has been built and device-tested.

## Core integration constraints
- ARMSX2 is the PS2 primary candidate. Its Android build scripts, exact revision, dependency licenses and output size must be audited before bundling. A legally obtained PS2 BIOS dump must be supplied by the user.
- PPSSPP is the PSP primary candidate. Its Android build requires Android SDK, NDK, CMake and recursive submodules; preserve GPL-2.0-or-later obligations.
- ARMSX3 needs Android NDK r27+, CMake 3.30+, JDK 17, recursive submodules and two additional third-party checkouts; its README reports an unstripped native core around 1.3 GB. It also requires user-supplied PS3 firmware. It remains experimental and outside the primary build.
- Never bundle commercial games, BIOS, firmware or keys.
