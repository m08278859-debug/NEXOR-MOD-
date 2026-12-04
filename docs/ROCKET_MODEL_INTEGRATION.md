# Supplied heavy rocket model integration

- Ported the supplied rocket's seven-part hierarchy and 50 geometry cubes into the Forge 1.20.1 client model `HeavyRocketModel`.
- The existing controllable `SpaceShuttleEntity` renders this rocket-shaped craft, oriented along its flight direction.
- Added a dedicated 512x512 RGBA texture atlas at `textures/entity/heavy_rocket.png`: graphite/steel panels, seams, fasteners, pale technical markings, and orange caution accents.
- Connected `SpaceShuttleRenderer` to the dedicated atlas instead of the temporary vanilla iron-block texture.
- This is a first-pass custom material atlas. Minecraft's standard cube UV mapping remains an approximation of the source Bedrock per-face UV layout, and the render still needs a real Forge client visual check.


## Physical launch control panel

The launch site now includes a reinforced three-button panel beside the ROCKET CONTROL lectern:

1. **Assembly** — validates the hull and consumes the three fuel cells, engine and four stabilizers, then installs the engine and fins.
2. **Key authorization** — accepts the launch key recovered from the underground complex.
3. **Ignition** — runs the pre-flight checks, requires a charged oxygen canister, and starts the five-second countdown.

The buttons are stage-gated: a later control cannot be used before its prerequisite is complete. The lectern remains as the text terminal and fallback interaction. The rocket remains the existing block-built launch vehicle; its staged lift and orbital arrival sequence are preserved.

Build and in-game verification are still pending; the previous Actions attempts ended before exposing build steps, so this change must not be treated as a verified Forge build yet.
