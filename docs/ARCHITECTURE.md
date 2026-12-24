# XPLAY architecture

## App shell
The Android application owns navigation, game discovery, document picking, metadata, per-game settings, input mapping, diagnostics and user-facing compatibility reports.

## Core boundary
Each emulation core is an internal module behind a stable interface. The app selects a core based on the detected game format and an explicit user override. Core-specific native libraries remain isolated; one core must not crash the library or settings UI.

## Planned modules
- PSP: PPSSPP native engine, pending Android entrypoint and embeddable-core audit.
- PS2: ARMSX2/PCSX2-derived native engine, pending Android frontend/native boundary extraction.
- PS3: experimental research module, disabled by default on unsupported devices.

## Single-app integration strategy
XPLAY remains one installed Android application. ARMSX2's pinned Android project is not a plug-in module: it has its own app manifest, activities, resources and native build. The integration path is to reuse and refactor the required PS2 runtime pieces into XPLAY's app, not launch a second app or pretend a Gradle include is native integration. PPSSPP is integrated as the second engine behind the same XPLAY shell.

Before writing JNI code, map the actual upstream native entrypoints and lifecycle for both cores. The stable XPLAY boundary must cover:
- create/destroy and pause/resume lifecycle;
- Android render surface attach/detach and resize;
- audio output and synchronization;
- local game/BIOS file access;
- digital buttons and analog axes;
- per-game settings and renderer selection;
- error/status reporting back to the library UI.

## Performance and audio
The app should measure available memory, ABI, graphics APIs and thermal state where Android exposes them. Profiles may adjust resolution, rendering options and frame pacing, but must never claim to remove hardware limits. Audio timing and pitch must not be sacrificed to fake a higher frame rate.

## Offline-first
Game scanning and launching must work without network access. Network access is reserved for optional metadata or update checks, never required to play local files.

## Device target
Baseline compatibility: Android 12, arm64-v8a. Older or 32-bit devices may be considered later if core dependencies allow.
