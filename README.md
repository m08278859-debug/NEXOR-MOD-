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
