# NEXOR placeable rocket integration

- The supplied seven-part, 50-cube heavy rocket model is rendered by the Forge 1.20.1 client entity model `HeavyRocketModel`.
- The dedicated 512×512 atlas remains at `textures/entity/heavy_rocket.png` and is used by `SpaceShuttleRenderer`.
- Added the `rocket_vehicle` item, shown in the NEXOR creative tab as **NEXOR Rocket**. Its item icon is a dedicated rocket sprite.
- Using the item on the top face of a polished-blackstone launch pad places the complete, upright, rideable rocket entity. Placement is rejected if the launch site is obstructed or is not a launch-pad surface.
- The placed rocket uses the same `SpaceShuttleEntity` as the existing controllable craft. Right-clicking the rocket boards the pilot; the existing shuttle keybinds control its engines, throttle, ascent and descent.
- The entity collision dimensions and passenger seat height are sized for the full rocket model. The renderer offsets the model so its lower engine/fins meet the launch-pad surface.
- Legacy rocket hull/engine/fin block registrations are retained for compatibility with existing worlds, but are no longer listed as the primary rocket in the creative tab or required by the launch sequence.

## Launch sequence

1. Place the complete rocket on the polished-blackstone launch pad.
2. Use the launch console or its stage buttons. The first stage verifies the placed rocket and consumes three fuel cells.
3. The next stage authorizes the launch key recovered from the complex.
4. The final stage checks the oxygen supply, runs the countdown and moves the placed rocket entity upward with exhaust particles.
5. The orbital arrival module and existing story progression are preserved.

The item placement, entity registration, launch checks and entity movement were checked in the repository source. A Forge build and an in-game visual/physics test have **not** yet been confirmed; the current commit has no GitHub Actions run recorded.
