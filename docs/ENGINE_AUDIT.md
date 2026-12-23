# XPLAY engine integration audit

Status: source selection and integration planning. No emulation core is integrated yet.

## PSP: PPSSPP
- Upstream: https://github.com/hrydgard/ppsspp
- License: GPL-2.0-or-later.
- Native C++ emulator with ARM64 JIT and Android build instructions.
- First integration target. Build as an internal native module, package required assets, expose a narrow JNI adapter to the Android host.
- Keep upstream notices, license text, source offer and modifications available in the repository/release.

## PS2: ARMSX2
- Upstream: https://github.com/ARMSX2/ARMSX2
- Based on PCSX2 and focused on ARM64 Android/mobile.
- Candidate only. Audit the exact checked-out revision, all bundled dependencies, Android build path and license files before copying or linking it.
- Treat it as a separate core module. Do not assume it will run acceptably on the X6515.

## PS3: ARMSX3
- Upstream: https://github.com/ARMSX2/ARMSX3
- Android ARM64 port based on RPCS3; repository identifies GPL-2.0-only.
- Experimental candidate. Audit submodules, build requirements, dependencies and redistribution obligations before integration.
- Keep disabled on devices that fail capability checks. PS3 performance on the X6515 is not expected to be practical.

## Licensing boundary
The candidates do not all use the same GPL terms. PPSSPP is GPL-2.0-or-later, ARMSX2 must be audited at the selected revision, and ARMSX3 identifies GPL-2.0-only. Do not combine source or link cores until compatibility is reviewed. Preserve each core's notices and corresponding source. Do not bundle BIOS, firmware, keys, or commercial games.

## Integration order
1. Build and validate PPSSPP ARM64 on the Android CI runner.
2. Add the common core adapter and verify file selection, launch, pause, input, audio and save-state boundaries.
3. Audit and build ARMSX2 as an independent module.
4. Audit and build ARMSX3 as an experimental independent module.
5. Only then enable the unified library launcher to route games to the matching installed internal core.

## Device-aware defaults
The app must detect ABI, RAM, available graphics APIs, supported sensors and Android thermal status. Choose conservative per-core defaults and never promise that software settings can overcome hardware limits. Preserve audio timing and pitch; reduce rendering load before compromising audio.
