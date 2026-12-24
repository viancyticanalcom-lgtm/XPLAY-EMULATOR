# XPLAY engine integration audit

Status: upstream source repositories are now pinned in this repository as Git submodules. They are source imports, not yet linked native libraries.

## Pinned primary engines

| Console | Engine | Upstream | Pinned revision | License |
|---|---|---|---|---|
| PSP | PPSSPP | https://github.com/hrydgard/ppsspp | 4795d7b915a2bfff3ec6337ddb98cfca0edf43b1 | GPL-2.0-or-later |
| PS2 | ARMSX2 | https://github.com/ARMSX2/ARMSX2 | 6ce63faf30ccf47a8aeac2cf170bbf0a97e8fd1b | GPL-3.0 (verify exact pinned tree notices before redistribution) |

Submodule paths:
- `engines/ppsspp`
- `engines/armsx2`

The submodules are deliberately pinned to immutable commits. Updating either engine must be an explicit reviewed revision change. Clone with recursive submodules to materialize the source trees.

## Integration status and boundary

- The two upstream repositories are included as source dependencies in XPLAY's Git tree.
- Neither core is yet compiled into XPLAY's APK or exposed through XPLAY JNI.
- Their Android projects are full application frontends, not ready-made Android library modules. Do not launch their standalone APKs as a substitute for in-process integration.
- The next engineering task is to isolate each native core build target and expose a small JNI boundary for lifecycle, rendering surface, audio, file access, buttons, analog axes and performance configuration.
- The current XPLAY `XplayCore` interface remains a host contract only. It is not evidence that either emulator is running.

## PSP: PPSSPP

- Upstream: https://github.com/hrydgard/ppsspp
- License: GPL-2.0-or-later.
- Android source build requires recursive submodules, Android SDK, NDK and CMake.
- PPSSPP is an HLE emulator and does not require a user BIOS file.
- Preserve copyright notices, GPL text, source availability and modifications.

## PS2: ARMSX2

- Upstream: https://github.com/ARMSX2/ARMSX2
- Android frontend and native build are maintained in the upstream repository.
- Requires a legally dumped PS2 BIOS supplied by the user.
- Audit selected revision's license files and third-party notices before packaging.
- Do not promise full speed on the Infinix X6515. Measure compatibility, frame pacing, heat and audio.

## PS3

ARMSX3 remains experimental and deferred. It is not added to the primary build.

## Legal and device constraints

- Do not bundle commercial games, BIOS, firmware or encryption keys.
- Keep each upstream license and notices with its corresponding source.
- The user's ARM64 low-memory device is the target for conservative defaults, but hardware limitations cannot be solved by configuration alone.
- Preserve audio synchronization; reduce rendering load before degrading audio quality.

## Next integration sequence

1. Configure CI to fetch the pinned submodules for engine-specific build jobs.
2. Build and inspect each native Android target independently.
3. Create separate embeddable native-core targets and JNI adapters; avoid conflicting app manifests, activities and duplicate libraries.
4. Connect XPLAY's shared core lifecycle, surface, audio, file and input APIs.
5. Wire the PSP and PS2 HUDs to actual native input calls.
6. Add SAF game/BIOS selection and local library routing.
7. Verify the combined APK and test on the X6515 before claiming either console playable.
