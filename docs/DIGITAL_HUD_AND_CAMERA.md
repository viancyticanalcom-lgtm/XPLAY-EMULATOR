# XPLAY digital HUD and camera-input specification

## HUD presets
Use touch overlays, not images of physical controllers. Keep each console's factory input layout and map every visible control to the core's actual input API.

### PSP
- D-pad on the left.
- One virtual analog stick.
- Triangle, Circle, Cross and Square cluster on the right.
- L and R shoulder controls.
- Select and Start.
- Optional pause/menu button.

### PS2
- D-pad left; two virtual analog sticks; Triangle, Circle, Cross, Square right.
- L1/L2 and R1/R2 shoulder controls.
- Start and Select.
- Pressure-sensitive input where the selected core and game support it.

### PS3
- Same broad DualShock 3 digital layout as PS2, with PS button added.
- Keep PS2 and PS3 presets visually related but separately mapped and configurable.

## Touch camera system for shooters and camera-heavy games
- Reserve a configurable right-side camera touch surface. Dragging anywhere inside it rotates the in-game camera horizontally and vertically; it is not a second classic analog-stick widget.
- Support one-finger look, adjustable sensitivity, acceleration curve, dead zone, inversion, and optional two-finger fine-aim mode.
- Allow the camera surface to coexist with fire/aim buttons using multi-touch pointer tracking.
- Offer an optional device gyroscope mode for motion aiming/look, with independent horizontal and vertical sensitivity, calibration, recenter action, smoothing and inversion.
- Gyroscope is optional: detect the physical sensor at runtime. If absent or unreliable, keep touch-drag camera control fully functional.
- Provide per-game profiles and a quick toggle for gyro, touch-look and aim sensitivity.
- Do not hijack all screen touches. The game must retain normal button interaction and UI navigation.
- Later game-specific mapping must support games whose camera is controlled by right stick, shoulder buttons, or unusual layouts.

## UX principle
The player should be able to turn and aim without reaching for a separate on-screen camera stick. Keep the look zone broad, responsive and configurable, while preserving the original console button semantics.
