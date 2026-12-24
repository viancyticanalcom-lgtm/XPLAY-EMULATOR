# Native engine build validation

The `Native engine validation` workflow compiles the pinned upstream Android applications from source using their declared Android SDK, NDK, CMake and Gradle toolchains.

It produces two short-lived diagnostic artifacts:
- `XPLAY-PS2-ARMSX2-validation`: upstream ARMSX2 Android application containing the PS2 native core.
- `XPLAY-PSP-PPSSPP-validation`: upstream PPSSPP Android application containing the PSP native core.

**These are engine validation builds, not the final combined XPLAY application.** They retain their upstream application frontends and package identities. They are used to establish whether each pinned native source tree can compile into a real Android APK before extracting and integrating both cores behind XPLAY's single library, HUD, settings and launcher.

The final XPLAY APK must contain both engines in one application process. It must not require either validation APK to be installed and must not launch either donor app externally.

Workflow: `.github/workflows/native-engines.yml`.
