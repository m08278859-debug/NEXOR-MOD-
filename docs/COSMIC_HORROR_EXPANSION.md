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

## First four cosmic expansion tasks — current branch implementation
- Added the `nexorwatcher:deep_space` dimension and its dimension type, using a void/flat base so the cosmic map is separate from the Overworld.
- First-entry world setup creates three small spherical, block-built worlds: Astra (rock/moss), Cryon (ice), and Ferrum (red sandstone). Each has a landing pad.
- Added the Space Shuttle Navigator item. Normal use toggles a simple look-directed flight mode; sneak-use runs an autopilot hop between the three landing pads and back to the orbital station.
- Added one block-built relay satellite beside each planet, with solar-panel wings and a repairable antenna. Each relay costs 3 copper ingots and 2 redstone; restoring all three completes the communications advancement.
- Deep-space outdoor areas use the existing oxygen reserve. The first visit initializes five minutes of oxygen, and satellite solar panels can recharge it.
- These are a functional first pass, not a finished high-detail spacecraft or realistic planetary terrain. Planet surfaces are currently compact block-built spheres; the shuttle is player-controlled movement rather than a separate animated vehicle entity. The new dimension and gameplay still need a successful Forge build and in-game testing.

## Second four cosmic expansion tasks — first implementation pass
- Added a dedicated research computer to each planet landing platform. It offers a two-stage mission chain: restore all three satellite relays, then scan all four cosmic resource categories. Rewards are anomaly shards and a data log; completion grants a research advancement.
- Visual-detail pass: the space-station and laboratory computers now use multi-part 3D workstation silhouettes instead of plain cubes; the solar-panel block has a raised frame and cell dividers. These models still reuse the current computer/panel texture maps; bespoke replacement PNG textures and new creature skins remain outstanding.
- Planet pass: Astra, Cryon, and Ferrum now receive distinct surface landmarks and small impact-crater rims using planet-appropriate materials. This adds local points of interest, but does not yet replace the compact spherical terrain with full biome-based planetary generation.
- Added two peaceful space species, the Void Drifter and Crystal Crawler. They can appear occasionally near explored planet surfaces and wander without attacking the player.
- Added a rare spatial anomaly event with portal/end-rod particles, a short slow-fall pulse, and an audio cue. It is intentionally harmless and infrequent so space remains exploration-focused.
- Added a layered 3D creature model with animated fins, side armour plates, tail fin, head tracking, pulsing core, and crystal dorsal spines for the crystal variant.
- Added individual original pixel-art skins for the Void Drifter and Crystal Mite, a dedicated space-terminal screen texture, and a separate framed solar-panel texture.
- Added three original synthesized OGG sounds: quiet deep-space ambience, an orbital scanner ping, and a soft creature call. The sounds are registered and connected to space exploration events. These are a first audio/texture pass, not a final high-resolution asset library.
- Static checks and the build/test queue are in progress. A successful Forge build and actual client/server playtest are still required; do not label the cosmic chapter release-ready until those pass.

## Earth chapter — first implementation pass
- Extended the first laboratory with a connected security room and maintenance workshop, using reinforced wall/floor/ceiling blocks.
- Added security consoles, camera props, a security network terminal, a storage crate with camera batteries and basic supplies, and a repair workshop with a screwdriver cabinet.
- Added a vent entrance in the main laboratory's outer wall and connected it to the maintenance duct network. Duct clearance is now one block high so the player must crawl through it.
- This is only the first Earth-area pass. The full three-location progression, 25/40/100 task sequence, all later vent routes, R9 story sequence, and complete enemy/boss content are still outstanding.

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

## Tone separation — important production rule
- The cosmic chapter is exploration/adventure science fiction, not the main horror chapter. Space should feel vast, quiet, beautiful, and occasionally dangerous because of environmental systems (oxygen, navigation, power), but it must not constantly attack or frighten the player.
- Do not add routine jumpscares, stalking monsters, oppressive horror fog, or constant threat music to the ordinary space-exploration section.
- The horror identity belongs to the mod as a whole and should become strongest in the Earth laboratory, containment areas, abandoned corridors, ventilation routes, and the parallel-reality horror chapter.
- Horror must be built from readable original creature silhouettes, detailed custom textures, convincing movement/animation, sound design, lighting, pacing, and story clues—not from random loud flashes alone.
- Space visuals should use clean functional sci-fi materials, readable control panels, realistic-looking equipment textures, and restrained cinematic lighting. The orbital station should be a safe staging point.

## Cosmic chapter completion checklist (not yet complete)
- [ ] Replace the current inventory-only rocket parts check and block-stack lift with a real assembled rocket structure: hull pieces placed in a defined layout, engine mounted at the base, stabilizers attached at the lower sides, fuel loaded into a tank, and a launch console that validates every component in-world.
- [ ] Make the rocket visually identifiable as one coherent craft with a custom model/texture set; do not pass off a moving stack of vanilla blocks as the final rocket.
- [ ] Add a multi-step preflight sequence with clear system readouts, fuel/engine/stabilizer checks, countdown, exhaust effects, and a controlled transition to the orbital destination.
- [ ] Complete orbital exploration: station interior/exterior, solar power interaction, oxygen-safe areas, equipment storage, and a clear return/exit route.
- [ ] Verify oxygen behavior in exposed space versus sealed station interiors; show a readable oxygen status and avoid damaging players in protected interiors.
- [ ] Add space-specific ambient audio and visual polish without turning routine space travel into a horror sequence.
- [ ] Check all cosmic item models, block textures, recipes, loot placement, translations, and creative inventory entries; no missing texture placeholders.
- [ ] Run the Forge 1.20.1 build and server smoke test, then test the actual client gameplay before calling the chapter finished.

The checklist is a work queue, not a statement that these features are already present.


## Latest terrain pass
- Added three jagged, planet-specific mountain formations to Astra, Cryon, and Ferrum, using distinct surface materials and summit details.
- Still pending: real 3D shuttle entity/flight presentation, animated orbiting satellite entities, and a more cinematic Earth-destruction sequence. Build and in-game verification remain required.


## Controllable 3D shuttle — first implementation
- Added a dedicated `SpaceShuttleEntity` vehicle with a custom 3D mesh, fuselage, swept wings, cockpit canopy, twin rear thrusters and tail fins.
- Registered the vehicle and its client renderer/model layer.
- Space Navigator now spawns the shuttle, seats the player, and steers it using camera direction; using the navigator again dismounts and removes the shuttle. Shift-use keeps the existing autopilot destination selection.
- The current renderer uses Minecraft's iron-block texture as a temporary metallic material. A dedicated bespoke shuttle texture and in-game validation are still outstanding.
- Build and playtest are required before calling the vehicle complete.


## Additional 3D model pass — December 2026
- Replaced the simple redstone-lamp cube used by the signal relay with a multi-part satellite-relay silhouette: reinforced pedestal, mast, crossbar, paired solar wings, sensor/dish housing, and status element. Powered and unpowered states keep the same geometry but use different status textures.
- Replaced the plain cube lab-generator models with a layered equipment housing: raised base, central reactor cabinet, front display, side service rails, upper cap, and four conduit connections. Active and inactive states use distinct display/status textures.
- Existing custom geometry for the Watcher, space creatures, shuttle, orbital computer, location computer, and solar panel is preserved; the rocket model and its texture are unchanged.
- This is a geometry/model pass using the current resource-pack texture set. Dedicated high-resolution material atlases for the new relay/generator parts, plus Forge client visual validation, remain outstanding. Do not mark the assets release-ready until the branch builds and the models are checked in-game.
