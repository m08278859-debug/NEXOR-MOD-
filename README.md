# NEXOR: THE WATCHER

Minecraft Java Edition **1.20.1**, Forge **47.2.0**, Java 17.

## Build
GitHub Actions builds the mod on every push to `main` and uploads the JAR as a workflow artifact. You can also run:

```bash
gradle build
```

## Current implementation
- The Watcher boss entity with melee pursuit AI, high health and damage.
- Random false-scare effects and sound.
- Non-Watcher mobs have their AI disabled during the night.
- The day/night clock can shift unpredictably.
- Forge 1.20.1 build pipeline.

The first automated build is a compile check. Further content (custom models/textures, structures, God Sword, full HUD and expanded events) still needs implementation and in-game testing before this can be called a finished release.




## The Watcher encrypted chat
- Talk to the Watcher in chat with `!watcher <message>`; ordinary player chat remains unchanged.
- The Watcher answers with a different cipher from the previous message: Caesar, Atbash, Vigenere, a Bill-inspired symbol substitution, or Morse.
- The Watcher can also send occasional unsolicited encrypted messages, more often at night or while it is nearby.
- Cipher names are shown in the chat prefix so players know which decoding method to investigate. Replies are local authored dialogue, not a live AI service.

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
