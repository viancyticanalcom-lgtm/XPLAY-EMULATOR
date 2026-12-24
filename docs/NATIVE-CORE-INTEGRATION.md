# Native core integration plan

## Verified build outputs (2026-12-24)

The pinned upstream revisions build successfully for Android ARM64:

- PPSSPP: `libppsspp_jni.so` (about 53 MB in the debug APK).
- ARMSX2: `libemucore.so` plus `libps2media.so`, `libps2video.so`, `libsavers.so`, `liblibrashader_capi.so`, shader/compiler and graphics support libraries (about 90 MB total native payload in the debug APK).
- Both APKs contain the same `libc++_shared.so` SHA-256, so that runtime dependency is not currently a version conflict.
- The two upstream validation APKs are complete applications, not embeddable AARs or ready-made XPLAY plugins.

## Integration boundary

The host contract in `XplayCore.kt` is the single public interface for the game host. Each implementation must own its native lifecycle and map the host's surface, audio, input, storage and performance profile into the upstream engine.

### PPSSPP

The native library exposes a Java/JNI contract in package `org.ppsspp.ppsspp.NativeApp`. The Android frontend also supplies surface lifecycle, input routing, application paths, assets, audio initialization/shutdown, and Java callbacks. Merely copying `libppsspp_jni.so` into `jniLibs` is not enough to boot a game.

### ARMSX2

The Android native library is `libemucore.so`, with supporting libraries and the JNI class `kr.co.iefriends.pcsx2.NativeApp`. Its runtime additionally coordinates a valid rendering Surface, the VM thread, BIOS/data directories, SDL controller setup, lifecycle pause/resume/shutdown and a number of Java callbacks. The upstream Android frontend is a full application and cannot safely be treated as a single native library.

## Required integration milestones

1. Keep the host app buildable and the local game library independent of either core.
2. Extract minimal, audited Android frontend contracts for each upstream engine without importing either upstream launcher Activity.
3. Add one engine adapter at a time behind `XplayCore`, with explicit native load/error reporting.
4. Route the host's active rendering Surface and lifecycle to the selected adapter; guarantee that only one core owns the surface at a time.
5. Translate the shared HUD's semantic buttons and analog axes to each core's input API; release all held inputs on pause/surface loss.
6. Validate game-file and BIOS access using Storage Access Framework URIs or app-private copies. Never bundle games, BIOS, firmware or keys.
7. Run the unified host build and a device smoke test before calling either core integrated.

## Current state

- Host APK: build validated.
- PS2 and PSP upstream Android debug builds: validated separately.
- XPLAY local game-library persistence: implemented; it stores document URIs and display names without copying game data.
- JNI adapters and shared-surface gameplay: **not yet integrated**.
- The host UI intentionally reports that the engines are build-validated, not launchable.
