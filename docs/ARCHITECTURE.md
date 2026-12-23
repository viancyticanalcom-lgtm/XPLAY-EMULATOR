# XPLAY architecture

## App shell
The Android application owns navigation, game discovery, document picking, metadata, per-game settings, input mapping, diagnostics and user-facing compatibility reports.

## Core boundary
Each emulation core is an internal module behind a stable interface. The app selects a core based on the detected game format and an explicit user override. Core-specific native libraries remain isolated; one core must not crash the library or settings UI.

## Planned modules
- PSP: first integration candidate, pending version and license audit.
- PS2: candidate research only until Android build and redistribution terms are verified.
- PS3: experimental research module, disabled by default on unsupported devices.

## Performance and audio
The app should measure available memory, ABI, graphics APIs and thermal state where Android exposes them. Profiles may adjust resolution, rendering options and frame pacing, but must never claim to remove hardware limits. Audio timing and pitch must not be sacrificed to fake a higher frame rate.

## Offline-first
Game scanning and launching must work without network access. Network access is reserved for optional metadata or update checks, never required to play local files.

## Device target
Baseline compatibility: Android 12, arm64-v8a. Older or 32-bit devices may be considered later if core dependencies allow.
