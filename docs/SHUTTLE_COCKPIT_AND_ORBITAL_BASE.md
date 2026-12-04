# Shuttle cockpit, orbital base and research missions

The rocket/shuttle model is already integrated; this change set does not replace it.

## Orbital base
- The cockpit deploy action creates a fixed orbital base in the deep-space dimension.
- The habitat has a sealed glass pressure shell, roof, interior lighting, storage, crafting station and a NEXOR research computer.
- The expanded station-kit outpost also receives a command wing with its own research computer, plus a crew/medical wing with beds, storage and lighting.
- Four fixed solar-panel arrays and fixed relay beacons are part of the station silhouette. They do not orbit or animate.
- A reinforced docking deck and fixed approach arm lead toward the parked shuttle.
- The base coordinates and parked-shuttle coordinates are saved to player persistent data.
- The lectern at the deep-space base exit is a working return terminal: it sends the player to the fixed Earth-orbit arrival habitat after base registration.
- Shift-use of the space navigator from the Overworld returns the player to the saved base.

## Research mission chain
1. Repair the three stationary satellite relays.
2. Scan the four currently implemented asteroid/resource categories.
3. Deploy the orbital base from the shuttle cockpit and register it at the base research computer.
4. Use the base return terminal to travel back to the fixed Earth-orbit arrival habitat.

The research computer checks each stage and grants the existing anomaly/data rewards. New planet models, creatures and asteroid models are intentionally deferred until the user supplies those assets and names.

## Not verified
The repository edits are committed, but a successful Forge build and an in-game test have not yet been confirmed. The latest GitHub Actions run is queued; earlier recent runs did not provide usable build-step logs.
