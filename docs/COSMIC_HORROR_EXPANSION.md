# NEXOR: THE WATCHER — Cosmic Horror Expansion

Target: Minecraft Java 1.20.1, Forge 47.2.0, Java 17.
This document is the implementation brief for the next content branch. It is not a claim that the listed gameplay systems are already implemented.

## Visual direction
- Grounded, cinematic science-fiction horror; avoid cartoon proportions, flat plastic materials, neon outlines, and placeholder textures.
- Creature textures should use restrained roughness, layered surface detail, believable wear, and readable silhouettes in low light.
- Fog and rare visual anomalies should be atmospheric and performance-aware. Avoid permanent full-screen effects.
- Watcher eye apparitions are a separate cosmic phenomenon: distant, brief, varied colors, drifting motion, then fading out.

## The Watcher / Вечер
- Day: distant observation and occasional sightings; do not initiate a full chase.
- Night: dangerous pursuit behavior with clear but unsettling telegraphing.
- Phantom scare events should visually resemble the game's ordinary scare presentation but must not deal damage or falsely report a death.
- Add rare fog surges and environmental anomalies with cooldowns.

## Cosmic exploration
- Add a separate parallel-reality dimension with procedurally generated terrain and exploration in all directions within Minecraft's world-height and world-border limits. Truly infinite vertical height is not supported by vanilla Minecraft's world format.
- Add new original cosmic creatures with individual models, textures, sounds, and AI.
- Add space suits, oxygen equipment, durable food supplies, station hull modules, solar power, station core, and a ship computer interface.
- The ship computer should provide a station-construction workflow. Planet-destruction missions belong to a later, clearly separated progression stage.

## Part-one ending
When the player completes the orbital Earth-destruction sequence:
1. Fade to black.
2. Show: «РЕАЛЬНОСТЬ НЕРЕАЛЬНА».
3. Display subtitle-only dialogue between researchers (no voice recording required):
   - «Доктор, подтверждены ли остальные реальности?»
   - «Да. Их несколько. Но только одна из них — исходная.»
   - «Тогда почему пропал человек из исходной реальности?»
   - «Потому что он не исчез. Он перешёл на другую сторону.»
4. End on a quiet unresolved beat to set up Part Two.
5. Award the advancement «Уничтожение параллельной Земли» only once, after the ending sequence completes.

## Compatibility and performance
- Keep the project on Forge 1.20.1 / Java 17.
- Do not require optional visual mods to launch. Optional shaders/resource packs may improve presentation but must never be hard dependencies.
- Avoid promising compatibility with OptiFine or shader loaders until tested against exact versions.
- Keep the existing mod content and player worlds intact; additions should be additive and migration-safe.

## Release gate
Do not call the expansion complete until the Java code, registries, models, textures, sounds, loot, recipes, advancement trigger, and world generation are implemented; the JAR builds in CI; and the mod is tested in an actual Forge 1.20.1 client and dedicated/integrated server.
