# Supplied heavy rocket model integration

- Source model supplied as `rocket_heavy_realistic.bbmodel`, with matching Bedrock geometry and a 512x512 texture atlas.
- Ported the rocket's seven-part hierarchy and 50 geometry cubes into the Forge 1.20.1 client model `HeavyRocketModel`.
- The existing controllable `SpaceShuttleEntity` now renders this rocket-shaped craft, oriented along its flight direction.
- This is a geometry port, not a verified in-game render. Minecraft's standard cube UV mapping is an approximation of the source Bedrock per-face UV layout.
- The source PNG atlas is not yet wired into the renderer; it still uses the temporary vanilla iron-block texture. The custom texture hookup and actual Forge/client test remain outstanding.
