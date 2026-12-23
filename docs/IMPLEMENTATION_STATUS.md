# XPLAY implementation status

Updated: 2026-12-23

## Implemented in the Android host
- Native landscape library screen with PSP, PS2, PS3 and all-platform tabs.
- Neon/dark visual direction and digital HUD preview panels.
- Reusable digital HUD overlay scaffold with D-pad, face buttons, shoulder buttons, system buttons and virtual-stick touch input.
- Camera input controller scaffold supporting touch-drag look and optional gyroscope events.

## Not yet integrated or verified
- No emulator core is currently linked into the Android app.
- HUD callbacks are adapter hooks; they are not yet mapped to PPSSPP/ARMSX2/ARMSX3 native input APIs.
- Camera deltas are not yet connected to a running game's right-stick/camera input.
- Library cards are visual placeholders; local game scanning, metadata, thumbnails and launch routing remain to be implemented.
- The generated visual concept artwork is not yet packaged as an app background asset.

## Core integration constraints
- PPSSPP is the first realistic integration target. Upstream Android builds require Android SDK, NDK and CMake and use recursive submodules.
- ARMSX2 requires a PS2 BIOS dump supplied by the user. Its exact source revision and dependency licenses must be audited before bundling.
- ARMSX3 needs Android NDK r27+, CMake 3.30+, JDK 17, recursive submodules and two additional third-party checkouts; its README reports an unstripped native core around 1.3 GB. It also requires user-supplied PS3 firmware. This is not a viable build target for the user's 4 GB low-end phone and should remain an experimental optional module.
- Never bundle commercial games, BIOS, firmware or keys.
