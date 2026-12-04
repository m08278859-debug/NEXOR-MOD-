# Shuttle cockpit, orbital base and research missions

The rocket/shuttle model is already integrated; this change set does not replace it.

## Orbital base
- The cockpit deploy action creates a fixed orbital base in the deep-space dimension.
- The habitat has a sealed glass pressure shell, roof, interior lighting, storage, crafting station and a NEXOR research computer.
- Four fixed solar-panel arrays provide the station silhouette.
- A reinforced docking deck and fixed approach arm lead toward the parked shuttle. Nothing orbits or moves around the planets.
- The base coordinates and parked-shuttle coordinates are saved to player persistent data.
- The lectern at the habitat exit is the return terminal. It sends the player to the existing Earth orbital arrival module.
- Shift-use of the space navigator from the Overworld returns the player to the saved base.

## Research mission chain
1. Repair the three stationary satellite relays.
2. Scan the four currently implemented asteroid/resource categories.
3. Deploy the orbital base from the shuttle cockpit.
4. Use the base return terminal to verify the Earth-orbit route.

The research computer checks each stage and grants the existing anomaly/data rewards. New planet models, creatures and asteroid models are intentionally deferred until the user supplies those assets and names.

## Not verified
The repository edits are committed, but a successful Forge build and an in-game test have not yet been confirmed. The latest GitHub Actions run is queued; earlier recent runs did not provide usable build-step logs.
