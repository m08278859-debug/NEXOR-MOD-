# NEXOR: THE WATCHER

Minecraft Java Edition **1.20.1**, Forge **47.2.0**, Java 17.

## Build
GitHub Actions builds the mod on every push to `main` and uploads the JAR as a workflow artifact. You can also run:

```bash
gradle build
```

## Current implementation
- The Watcher boss entity with melee pursuit AI, high health and damage.
- Three persistent player lives; after the third defeat the player is switched to spectator mode.
- Random false-scare effects and sound.
- Non-Watcher mobs have their AI disabled during the night.
- The day/night clock can shift unpredictably.
- Forge 1.20.1 build pipeline.

The first automated build is a compile check. Further content (custom models/textures, structures, God Sword, full HUD and expanded events) still needs implementation and in-game testing before this can be called a finished release.



## NEXOR laboratory AI
The lab terminal contains one dedicated offline module: **NEXOR LAB AI**.
- Answers questions about Experiment 872, the parallel-dimension research, the Watcher archive, ventilation, security access, cameras, gas pipes, generators and the rocket project.
- Reads live local player/terminal coordinates and scans nearby lab blocks.
- Uses authored in-mod research notes and current world data; it does not call a cloud service, require Ollama, download a model, or need an API key.
- Unknown or undocumented topics are reported as unknown rather than invented.


## Survival needs
- Server-authoritative hydration and body temperature simulation in the Overworld, the Other Side and deep space.
- Heat and sprinting accelerate water consumption; biome climate, rain, water, fire and exposed altitude affect body temperature.
- The HUD shows water and temperature, with cold/heat warnings.
- Berry juice, cooling soda, hot tea and electrolyte drinks have individual hydration and temperature effects.
