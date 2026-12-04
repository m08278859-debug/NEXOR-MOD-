# Shuttle cockpit and deployable orbital base

The controllable rocket now has a non-pausing cockpit screen that opens when the player mounts it. Mouse look continues to steer the craft; clickable cockpit controls toggle engines, adjust five throttle levels, and engage vertical ascent/descent. A deploy-base control is shown in the same panel.

The base deploy action is server-authoritative, restricted to the deep-space dimension and altitude above 130, and costs 1 station core, 4 solar panels, and 24 hull sections (creative mode is exempt). It creates a small pressurized habitat, docking deck and solar wings, then stores the base coordinates in player persistent data to prevent duplicate deployment. The stored coordinates are groundwork for future return/docking and launch routes; those future route features are not implemented yet.

Not yet verified in a Forge build or in-game session.