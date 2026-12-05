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


## NEXOR AI terminal modules
The laboratory terminal has two separate assistant modules:
- **NEXOR LAB CORE** — local in-game module. Reads the current player/terminal coordinates and scans nearby lab blocks (cameras, generators, gas pipes, relays and terminals). It does not call an external service.
- **NEXOR GENERAL AI** — general text Q&A through a local Ollama server. Default model: `smollm2:135m`. This is a small, free model; the player must install Ollama and pull the model separately. The mod does not download models or require an API key.

Quick setup on the computer running Minecraft:
```bash
ollama pull smollm2:135m
ollama serve
```
Then open the terminal and select **КОМАНДНЫЙ РЕЖИМ**. The client config is generated at `config/nexorwatcher-client.toml`; it contains `ollamaUrl`, `model`, and `enableGeneralChat`. If Ollama is unavailable, the in-game laboratory module continues to work.
