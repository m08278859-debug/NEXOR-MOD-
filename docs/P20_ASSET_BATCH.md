# P20 — first visual asset batch

Forge 1.20.1 resource batch for NEXOR: THE WATCHER.

- Replaced 20 tiny placeholder-like PNGs with individually generated original 64x64 RGBA textures.
- Each texture has its own material palette and pixel-level surface pattern: panel seams, fasteners, metallic grain, computer/screen indicators, glass framing, planetary bands and rocket/engine accents.
- All PNGs are intentionally lightweight and comfortably below the requested ~300 KB per-texture ceiling.
- Existing block/item model JSON paths, registry IDs and game logic are preserved. The current block models already point at these resource locations, so this batch upgrades their appearance without changing gameplay.
- No third-party model or texture files were copied.

Textures: containment wall, lab ceiling, lab floor, lab panel, location computer, five planet block surfaces, reinforced glass, rocket engine, rocket fin, rocket hull, solar panel, space terminal, and four environment surfaces (Astra, Cryon, Earth, Ferrum).
