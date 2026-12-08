package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.SpaceNavigatorItem;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceCreatureEntity;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SpaceDimensionEvents {
    private static final int[] PLANET_X = {0, 500, 1000, -500};
    private static final String[] PLANET_NAMES = {"АСТРА", "КРИОН", "ФЕРРУМ", "ЗЕМЛЯ"};
    private SpaceDimensionEvents() {}

    /**
     * Generates only the requested destination. Building all four planets during a
     * single item-use event forced thousands of block writes and chunk loads onto
     * one server tick, which could freeze the client during dimension travel.
     */
    private static final Map<ServerLevel, Map<Integer, PlanetBuildTask>> PENDING_PLANETS = new HashMap<>();

    public static void ensurePlanet(ServerLevel level, int index) {
        if (index < 0 || index >= PLANET_X.length) return;
        BlockPos marker = new BlockPos(PLANET_X[index], 80, 0);
        if (level.getBlockState(marker).is(Blocks.BEDROCK)) {
            upgradeFixedRelay(level, index);
            return;
        }
        Map<Integer, PlanetBuildTask> tasks = PENDING_PLANETS.computeIfAbsent(level, key -> new HashMap<>());
        if (tasks.containsKey(index)) return;

        // Keep the landing area usable immediately; build the large spherical shell
        // in small slices over subsequent server ticks instead of freezing teleport.
        placeLandingPad(level, index);
        tasks.put(index, new PlanetBuildTask(index));
    }

    @SubscribeEvent
    public static void onPlanetGenerationTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        Map<Integer, PlanetBuildTask> tasks = PENDING_PLANETS.get(level);
        if (tasks == null || tasks.isEmpty()) return;
        PlanetBuildTask task = tasks.values().iterator().next();
        if (task.dx <= 20) {
            buildPlanetSlice(level, task.index, task.dx++);
            return;
        }
        int index = task.index;
        BlockPos marker = new BlockPos(PLANET_X[index], 80, 0);
        level.setBlock(marker, Blocks.BEDROCK.defaultBlockState(), 3);
        addPlanetSurfaceDetails(level, index, PLANET_X[index], 80, 0, 20);
        addMountainRanges(level, index, PLANET_X[index], 80, 0, 20);
        placeLandingPad(level, index);
        buildRelay(level, index);
        tasks.remove(index);
        if (tasks.isEmpty()) PENDING_PLANETS.remove(level);
    }

    private static final class PlanetBuildTask {
        private final int index;
        private int dx = -20;
        private PlanetBuildTask(int index) { this.index = index; }
    }

    private static void buildPlanetSlice(ServerLevel level, int index, int dx) {
        int cx = PLANET_X[index], cy = 80, cz = 0, radius = 20;
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance > radius || distance < radius - 3) continue;
                int grain = Math.floorMod(dx * 73428767 + dy * 912931 + dz * 19349663
                    + index * 83492791, 100);
                var block = index == 1 ? Blocks.PACKED_ICE
                    : index == 2 ? Blocks.RED_SANDSTONE
                    : index == 3 ? Blocks.STONE
                    : (dy > 5 ? Blocks.MOSS_BLOCK : Blocks.END_STONE);
                if (distance >= radius - 1) {
                    if (index == 0) block = com.nexor.watcher.block.ModBlocks.ASTRA_SURFACE.get();
                    else if (index == 1) block = com.nexor.watcher.block.ModBlocks.CRYON_SURFACE.get();
                    else if (index == 2) block = com.nexor.watcher.block.ModBlocks.FERRUM_SURFACE.get();
                    else if (Math.abs(dy) > 14) block = Blocks.SNOW_BLOCK;
                    else if (isEarthLand(dx, dz)) block = grain < 22 ? Blocks.STONE : com.nexor.watcher.block.ModBlocks.EARTH_LAND.get();
                    else block = com.nexor.watcher.block.ModBlocks.EARTH_OCEAN.get();
                }
                level.setBlock(new BlockPos(cx + dx, cy + dy, cz + dz), block.defaultBlockState(), 3);
            }
        }
    }

    private static void placeLandingPad(ServerLevel level, int index) {
        int cx = PLANET_X[index], cz = 0;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            level.setBlock(new BlockPos(cx + dx, 101, cz + dz),
                edge ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(cx, 102, cz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx - 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz + 2), com.nexor.watcher.block.ModBlocks.SPACE_STATION_COMPUTER.get().defaultBlockState(), 3);
    }

    private static void buildRelay(ServerLevel level, int index) {
        int sx = PLANET_X[index] + 34, sy = 126, sz = 0;
        var solar = com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean frame = Math.abs(dx) == 3 || Math.abs(dz) == 2;
            level.setBlock(new BlockPos(sx + dx, sy, sz + dz), frame ? Blocks.IRON_BLOCK.defaultBlockState() : solar, 3);
        }
        for (int side : new int[]{-1, 1}) {
            for (int dx = 5; dx <= 11; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean frame = dx == 5 || dx == 11 || dz == -3 || dz == 3;
                level.setBlock(new BlockPos(sx + side * dx, sy, sz + dz), frame ? Blocks.IRON_BLOCK.defaultBlockState() : solar, 3);
            }
            level.setBlock(new BlockPos(sx + side * 4, sy, sz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(sx + side * 2, sy + 2, sz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(sx, sy + 1, sz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz + 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz - 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 3, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 4, sz), Blocks.END_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx - 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx + 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
    }

    /** Compatibility entry point: prepare the initial Astra landing site only. */
    public static void ensureSpaceWorld(ServerLevel level) {
        ensurePlanet(level, 0);
    }

    private static void buildPlanet(ServerLevel level, int index) {
        int cx = PLANET_X[index], cy = 80, cz = 0;
        int radius = 20;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (distance > radius || distance < radius - 3) continue;
                    BlockPos pos = new BlockPos(cx + dx, cy + dy, cz + dz);
                    // Deterministic surface grain gives each spherical world a layered,
                    // planet-specific material map without random changes between visits.
                    int grain = Math.floorMod(dx * 73428767 + dy * 912931 + dz * 19349663
                        + index * 83492791, 100);
                    var block = index == 1 ? Blocks.PACKED_ICE
                        : index == 2 ? Blocks.RED_SANDSTONE
                        : index == 3 ? Blocks.STONE
                        : (dy > 5 ? Blocks.MOSS_BLOCK : Blocks.END_STONE);
                    if (distance >= radius - 1) {
                        if (index == 0) {
                            block = com.nexor.watcher.block.ModBlocks.ASTRA_SURFACE.get();
                        } else if (index == 1) {
                            block = com.nexor.watcher.block.ModBlocks.CRYON_SURFACE.get();
                        } else if (index == 2) {
                            block = com.nexor.watcher.block.ModBlocks.FERRUM_SURFACE.get();
                        } else if (Math.abs(dy) > 14) {
                            block = Blocks.SNOW_BLOCK;
                        } else if (isEarthLand(dx, dz)) {
                            block = grain < 22 ? Blocks.STONE : com.nexor.watcher.block.ModBlocks.EARTH_LAND.get();
                        } else {
                            block = com.nexor.watcher.block.ModBlocks.EARTH_OCEAN.get();
                        }
                    }
                    level.setBlock(pos, block.defaultBlockState(), 3);
                }
            }
        }
        level.setBlock(new BlockPos(cx, cy, cz), Blocks.BEDROCK.defaultBlockState(), 3);
        addPlanetSurfaceDetails(level, index, cx, cy, cz, radius);
        addMountainRanges(level, index, cx, cy, cz, radius);
        // Landing pad and a small habitat marker on each world.
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            level.setBlock(new BlockPos(cx + dx, 101, cz + dz),
                edge ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(cx, 102, cz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx - 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(cx + 2, 102, cz + 2), com.nexor.watcher.block.ModBlocks.SPACE_STATION_COMPUTER.get().defaultBlockState(), 3);
        // Fixed-orbit relay satellite: reinforced service bus with two broad solar wings.
        // Its position is intentionally stable; the player can approach and repair it.
        int sx = cx + 34, sy = 126, sz = 0;
        var solar = com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean frame = Math.abs(dx) == 3 || Math.abs(dz) == 2;
            level.setBlock(new BlockPos(sx + dx, sy, sz + dz),
                frame ? Blocks.IRON_BLOCK.defaultBlockState() : solar, 3);
        }
        // Twin photovoltaic arrays, each with a metal perimeter and separated cell rows.
        for (int side : new int[]{-1, 1}) {
            for (int dx = 5; dx <= 11; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean frame = dx == 5 || dx == 11 || dz == -3 || dz == 3;
                level.setBlock(new BlockPos(sx + side * dx, sy, sz + dz),
                    frame ? Blocks.IRON_BLOCK.defaultBlockState() : solar, 3);
            }
            level.setBlock(new BlockPos(sx + side * 4, sy, sz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(sx + side * 2, sy + 2, sz),
                Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }
        // Armoured equipment bus, blue-glass service windows and a raised communications mast.
        level.setBlock(new BlockPos(sx, sy + 1, sz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz + 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz - 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 3, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 4, sz), Blocks.END_ROD.defaultBlockState(), 3);
        // Small service antennae on the bus sides make the satellite silhouette readable at distance.
        level.setBlock(new BlockPos(sx - 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx + 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
    }

    private static void upgradeFixedRelay(ServerLevel level, int index) {
        int sx = PLANET_X[index] + 34, sy = 126, sz = 0;
        var solar = com.nexor.watcher.block.ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState();
        for (int side : new int[]{-1, 1}) {
            for (int dx = 5; dx <= 11; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean frame = dx == 5 || dx == 11 || dz == -3 || dz == 3;
                level.setBlock(new BlockPos(sx + side * dx, sy, sz + dz),
                    frame ? Blocks.IRON_BLOCK.defaultBlockState() : solar, 3);
            }
            level.setBlock(new BlockPos(sx + side * 4, sy, sz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(sx + side * 2, sy + 2, sz),
                Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }
        // Side windows and antennae are added without touching the repairable mast at y=129.
        level.setBlock(new BlockPos(sx, sy + 2, sz + 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx, sy + 2, sz - 1), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx - 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
        level.setBlock(new BlockPos(sx + 2, sy + 2, sz), Blocks.LIGHTNING_ROD.defaultBlockState(), 3);
    }

    private static boolean isEarthLand(int x, int z) {
        double westContinent = ((x + 8.0D) * (x + 8.0D)) / 105.0D + ((z + 1.0D) * (z + 1.0D)) / 58.0D;
        double eastContinent = ((x - 7.0D) * (x - 7.0D)) / 82.0D + ((z - 2.0D) * (z - 2.0D)) / 54.0D;
        double southernIsland = (x * x) / 22.0D + ((z - 13.0D) * (z - 13.0D)) / 15.0D;
        return westContinent < 1.0D || eastContinent < 1.0D || southernIsland < 1.0D;
    }

    private static void addMountainRanges(ServerLevel level, int index, int cx, int cy, int cz, int radius) {
        // Three jagged mountain formations per planet, fitted to the upper spherical surface.
        // Their footprints stay away from the central landing pad.
        int[][] peaks = {{-13, -3, 8}, {13, 4, 10}, {1, 15, 7}};
        for (int[] peak : peaks) {
            int px = peak[0];
            int pz = peak[1];
            int height = peak[2] + index * 2;
            int baseY = cy + (int) Math.floor(Math.sqrt(Math.max(0,
                radius * radius - px * px - pz * pz)));
            for (int layer = 0; layer < height; layer++) {
                int spread = Math.max(1, 5 - layer / 2);
                for (int dx = -spread; dx <= spread; dx++) {
                    for (int dz = -spread; dz <= spread; dz++) {
                        double roughness = ((Math.abs(dx * 3 + dz * 5 + index * 7) % 4) * 0.18D);
                        if (dx * dx + dz * dz > (spread + roughness) * (spread + roughness)) continue;
                        int sx = px + dx;
                        int sz = pz + dz;
                        int surfaceY = cy + (int) Math.floor(Math.sqrt(Math.max(0,
                            radius * radius - sx * sx - sz * sz)));
                        BlockPos pos = new BlockPos(cx + sx, surfaceY + 1 + layer, cz + sz);
                        var material = index == 0
                            ? com.nexor.watcher.block.ModBlocks.ASTRA_SURFACE.get()
                            : index == 1
                                ? com.nexor.watcher.block.ModBlocks.CRYON_SURFACE.get()
                                : index == 2
                                    ? (layer > height - 3 ? Blocks.BLACKSTONE : Blocks.BASALT)
                                    : com.nexor.watcher.block.ModBlocks.EARTH_LAND.get();
                        level.setBlock(pos, material.defaultBlockState(), 3);
                    }
                }
            }
            // Distinct summit marker makes each ridge recognizable from a distance.
            int summitX = cx + px;
            int summitZ = cz + pz;
            int summitY = cy + (int) Math.floor(Math.sqrt(Math.max(0,
                radius * radius - px * px - pz * pz))) + height;
            if (index == 0) level.setBlock(new BlockPos(summitX, summitY, summitZ), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 3);
            else if (index == 1) level.setBlock(new BlockPos(summitX, summitY, summitZ), Blocks.BLUE_ICE.defaultBlockState(), 3);
            else if (index == 2) level.setBlock(new BlockPos(summitX, summitY, summitZ), Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
            else level.setBlock(new BlockPos(summitX, summitY, summitZ), Blocks.EMERALD_BLOCK.defaultBlockState(), 3);
        }
    }

    private static void addPlanetSurfaceDetails(ServerLevel level, int index, int cx, int cy, int cz, int radius) {
        // Decorative landmarks are placed on the existing spherical surface, away from the landing pad.
        int[][] sites = {{11, 7}, {-12, 5}, {2, -14}, {-10, -11}};
        for (int i = 0; i < sites.length; i++) {
            int dx = sites[i][0];
            int dz = sites[i][1];
            int surfaceY = cy + (int) Math.floor(Math.sqrt(Math.max(0, radius * radius - dx * dx - dz * dz)));
            BlockPos base = new BlockPos(cx + dx, surfaceY + 1, cz + dz);

            if (index == 0) {
                // Astra: moss-covered mineral outcrops and a softly lit survey marker.
                level.setBlock(base, com.nexor.watcher.block.ModBlocks.ASTRA_SURFACE.get().defaultBlockState(), 3);
                level.setBlock(base.above(), Blocks.MOSS_BLOCK.defaultBlockState(), 3);
                level.setBlock(base.east(), com.nexor.watcher.block.ModBlocks.ASTRA_SURFACE.get().defaultBlockState(), 3);
                level.setBlock(base.west(), Blocks.END_STONE_BRICKS.defaultBlockState(), 3);
                if (i == 0 || i == 3) level.setBlock(base.above(2), Blocks.SEA_LANTERN.defaultBlockState(), 3);
            } else if (index == 1) {
                // Cryon: layered ice ridges with blue-ice tips.
                level.setBlock(base, com.nexor.watcher.block.ModBlocks.CRYON_SURFACE.get().defaultBlockState(), 3);
                level.setBlock(base.above(), Blocks.BLUE_ICE.defaultBlockState(), 3);
                level.setBlock(base.east(), com.nexor.watcher.block.ModBlocks.CRYON_SURFACE.get().defaultBlockState(), 3);
                level.setBlock(base.west(), Blocks.PACKED_ICE.defaultBlockState(), 3);
                if (i % 2 == 0) level.setBlock(base.above(2), Blocks.BLUE_ICE.defaultBlockState(), 3);
            } else if (index == 2) {
                // Ferrum: volcanic basalt deposits with exposed metal ore.
                level.setBlock(base, com.nexor.watcher.block.ModBlocks.FERRUM_SURFACE.get().defaultBlockState(), 3);
                level.setBlock(base.above(), Blocks.TUFF.defaultBlockState(), 3);
                level.setBlock(base.east(), Blocks.IRON_ORE.defaultBlockState(), 3);
                level.setBlock(base.west(), Blocks.COPPER_ORE.defaultBlockState(), 3);
                if (i == 1 || i == 3) level.setBlock(base.above(2), Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
            } else {
                // Earth: shoreline markers alternate between ocean and continent biomes.
                var surface = isEarthLand(dx, dz)
                    ? com.nexor.watcher.block.ModBlocks.EARTH_LAND.get()
                    : com.nexor.watcher.block.ModBlocks.EARTH_OCEAN.get();
                level.setBlock(base, surface.defaultBlockState(), 3);
                level.setBlock(base.above(), isEarthLand(dx, dz) ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.PRISMARINE.defaultBlockState(), 3);
                level.setBlock(base.east(), Blocks.STONE.defaultBlockState(), 3);
                level.setBlock(base.west(), Blocks.SAND.defaultBlockState(), 3);
                if (i == 0 || i == 2) level.setBlock(base.above(2), Blocks.SNOW_BLOCK.defaultBlockState(), 3);
            }
        }

        if (index == 3) addEarthLandmarks(level, cx, cy, cz, radius);

        // Small impact craters: a broken mineral rim and a darker centre on each world.
        int[][] craters = {{8, -9}, {-8, 10}, {15, 1}};
        for (int[] crater : craters) {
            int dx = crater[0];
            int dz = crater[1];
            for (int ox = -2; ox <= 2; ox++) {
                for (int oz = -2; oz <= 2; oz++) {
                    int distanceSq = ox * ox + oz * oz;
                    if (distanceSq < 3 || distanceSq > 6) continue;
                    int px = dx + ox;
                    int pz = dz + oz;
                    int surfaceY = cy + (int) Math.floor(Math.sqrt(Math.max(0, radius * radius - px * px - pz * pz)));
                    var rim = index == 1 ? Blocks.BLUE_ICE : index == 2 ? Blocks.BLACKSTONE : index == 3 ? Blocks.STONE : Blocks.TUFF;
                    level.setBlock(new BlockPos(cx + px, surfaceY + 1, cz + pz), rim.defaultBlockState(), 3);
                }
            }
        }
    }


    /**
     * Earth-only scenery built as actual multi-block 3D structures.
     * Each landmark is placed against the spherical surface so it does not float.
     */
    private static void addEarthLandmarks(ServerLevel level, int cx, int cy, int cz, int radius) {
        // Several distinct tree silhouettes: tall conifers, broad crowns and small saplings.
        int[][] trees = {{-13, -2, 0}, {-6, -4, 1}, {10, 0, 2}, {4, 7, 1}, {7, -3, 0}, {0, 0, 2}};
        for (int[] tree : trees) {
            int dx = tree[0], dz = tree[1], style = tree[2];
            if (!isEarthLand(dx, dz)) continue;
            int groundY = cy + (int)Math.floor(Math.sqrt(Math.max(0, radius * radius - dx * dx - dz * dz)));
            BlockPos base = new BlockPos(cx + dx, groundY + 1, cz + dz);
            int trunk = style == 0 ? 7 : style == 1 ? 5 : 4;
            for (int y = 0; y < trunk; y++) {
                level.setBlock(base.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), 3);
            }
            int crown = style == 0 ? 3 : 2;
            for (int y = -1; y <= crown; y++) {
                int radiusAtLayer = y == crown ? 1 : (y < 1 ? 2 : 1);
                for (int ox = -radiusAtLayer; ox <= radiusAtLayer; ox++) {
                    for (int oz = -radiusAtLayer; oz <= radiusAtLayer; oz++) {
                        if (Math.abs(ox) == radiusAtLayer && Math.abs(oz) == radiusAtLayer && y != 0) continue;
                        BlockPos leaf = base.offset(ox, trunk - 2 + y, oz);
                        if (level.isEmptyBlock(leaf)) level.setBlock(leaf, Blocks.SPRUCE_LEAVES.defaultBlockState(), 3);
                    }
                }
            }
            if (style == 1) {
                for (int side : new int[]{-1, 1}) {
                    level.setBlock(base.offset(side, 3, 0), Blocks.OAK_LEAVES.defaultBlockState(), 3);
                    level.setBlock(base.offset(0, 3, side), Blocks.OAK_LEAVES.defaultBlockState(), 3);
                }
            }
        }

        // Natural rock clusters with irregular stepped silhouettes.
        int[][] rocks = {{-10, -10}, {8, -12}, {14, 2}, {-3, 15}, {-16, -5}, {5, 10}, {-6, -4}, {10, 0}};
        for (int i = 0; i < rocks.length; i++) {
            int dx = rocks[i][0], dz = rocks[i][1];
            if (!isEarthLand(dx, dz)) continue;
            int groundY = cy + (int)Math.floor(Math.sqrt(Math.max(0, radius * radius - dx * dx - dz * dz)));
            BlockPos base = new BlockPos(cx + dx, groundY + 1, cz + dz);
            var stone = i % 2 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE;
            for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) {
                if (Math.abs(ox) + Math.abs(oz) > 2) continue;
                level.setBlock(base.offset(ox, 0, oz), stone.defaultBlockState(), 3);
            }
            level.setBlock(base.above(), (i % 2 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState(), 3);
            if (i % 3 == 0) level.setBlock(base.above(2).east(), Blocks.MOSS_CARPET.defaultBlockState(), 3);
        }

        // Abandoned field-research outpost: broken walls, a doorway and a lit console.
        int ruinX = cx + 7, ruinZ = cz + 2;
        if (isEarthLand(7, 2)) {
            int groundY = cy + (int)Math.floor(Math.sqrt(Math.max(0, radius * radius - 53)));
            BlockPos origin = new BlockPos(ruinX, groundY + 1, ruinZ);
            for (int x = 0; x < 7; x++) for (int z = 0; z < 6; z++) {
                if (x == 0 || x == 6 || z == 0 || z == 5) {
                    if (!(x == 3 && z == 0)) level.setBlock(origin.offset(x, 0, z), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3);
                }
            }
            for (int y = 1; y <= 3; y++) {
                for (int x : new int[]{0, 6}) {
                    level.setBlock(origin.offset(x, y, 0), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                    level.setBlock(origin.offset(x, y, 5), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), 3);
                }
                level.setBlock(origin.offset(0, y, 3), Blocks.STONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(origin.offset(6, y, 3), Blocks.STONE_BRICKS.defaultBlockState(), 3);
            }
            level.setBlock(origin.offset(3, 1, 2), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
            level.setBlock(origin.offset(4, 1, 2), Blocks.LANTERN.defaultBlockState(), 3);
            level.setBlock(origin.offset(2, 1, 4), Blocks.BARREL.defaultBlockState(), 3);
            level.setBlock(origin.offset(3, 4, 2), Blocks.OAK_FENCE.defaultBlockState(), 3);
        }
    }

    @SubscribeEvent
    public static void onSpaceLifeAndAnomalies(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)) return;
        ServerLevel level = player.serverLevel();
        if (level.getGameTime() % 240L == 0L) player.playSound(ModSounds.SPACE_AMBIENCE.get(), 0.16F, 1.0F);

        // Rare, harmless anomaly waves: a brief low-gravity pulse and visible spatial distortion.
        if (player.getRandom().nextInt(2400) == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.SLOW_FALLING, 80, 0, true, false));
            level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(),
                42, 2.2D, 1.4D, 2.2D, 0.08D);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(),
                12, 1.4D, 1.0D, 1.4D, 0.015D);
            player.displayClientMessage(Component.literal("§d[NEXOR ANOMALY] §fПРОСТРАНСТВЕННАЯ ВОЛНА. ГРАВИТАЦИЯ ВРЕМЕННО ИЗМЕНЕНА."), false);
            level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                net.minecraft.sounds.SoundSource.AMBIENT, 0.7F, 0.65F);
        }

        // Two peaceful native space species appear occasionally near explored planet surfaces.
        if (player.getRandom().nextInt(1800) == 0
                && level.getEntitiesOfClass(SpaceCreatureEntity.class, player.getBoundingBox().inflate(48.0D)).size() < 4) {
            int dx = player.getRandom().nextBoolean() ? 1 : -1;
            int dz = player.getRandom().nextBoolean() ? 1 : -1;
            int x = player.getBlockX() + dx * (10 + player.getRandom().nextInt(8));
            int z = player.getBlockZ() + dz * (10 + player.getRandom().nextInt(8));
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            var type = player.getRandom().nextBoolean() ? ModEntities.VOID_DRIFTER.get() : ModEntities.CRYSTAL_MITE.get();
            SpaceCreatureEntity creature = type.create(level);
            if (creature != null && y > level.getMinBuildHeight()) {
                creature.moveTo(x + 0.5D, y + 1.4D, z + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(creature);
                player.playSound(ModSounds.SPACE_CREATURE_IDLE.get(), 0.55F, creature.isCrystalVariant() ? 1.18F : 0.92F);
            }
        }
    }

    @SubscribeEvent
    public static void onSatelliteRelayRepair(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || !level.dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)) return;
        BlockPos pos = event.getPos();
        int index = -1;
        for (int i = 0; i < PLANET_X.length; i++) {
            BlockPos relay = new BlockPos(PLANET_X[i] + 34, 129, 0);
            if (pos.equals(relay) && level.getBlockState(pos).is(Blocks.LIGHTNING_ROD)) { index = i; break; }
        }
        if (index < 0) return;
        event.setCanceled(true);
        String key = "nexor_satellite_relay_" + index;
        if (player.getPersistentData().getBoolean(key)) {
            player.displayClientMessage(Component.literal("§b[NEXOR COMMS] §fРЕТРАНСЛЯТОР " + PLANET_NAMES[index] + " УЖЕ РАБОТАЕТ."), true);
            return;
        }
        if (countItem(player, net.minecraft.world.item.Items.COPPER_INGOT) < 3
                || countItem(player, net.minecraft.world.item.Items.REDSTONE) < 2) {
            player.displayClientMessage(Component.literal("§cНУЖНО ДЛЯ РЕМОНТА: 3 МЕДНЫХ СЛИТКА И 2 РЕДСТОУНА."), true);
            return;
        }
        consume(player, net.minecraft.world.item.Items.COPPER_INGOT, 3);
        consume(player, net.minecraft.world.item.Items.REDSTONE, 2);
        player.getPersistentData().putBoolean(key, true);
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
            net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.4F);
        player.displayClientMessage(Component.literal("§b[NEXOR COMMS] §fСИГНАЛ СПУТНИКА " + PLANET_NAMES[index] + " ВОССТАНОВЛЕН."), false);
        if (player.getPersistentData().getBoolean("nexor_satellite_relay_0")
                && player.getPersistentData().getBoolean("nexor_satellite_relay_1")
                && player.getPersistentData().getBoolean("nexor_satellite_relay_2")
                && player.getPersistentData().getBoolean("nexor_satellite_relay_3")) {
            player.getPersistentData().putBoolean("nexor_satellite_network_online", true);
            player.displayClientMessage(Component.literal("§a§lСПУТНИКОВАЯ СЕТЬ NEXOR ВОССТАНОВЛЕНА. СВЯЗЬ МЕЖДУ ЧЕТЫРЬМЯ ПЛАНЕТАМИ УСТАНОВЛЕНА."), false);
            var advancement = player.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(NexorWatcher.MODID, "satellite_network"));
            if (advancement != null) player.getAdvancements().award(advancement, "network_online");
        }
    }

    private static int countItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        int found = 0;
        for (var stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        return found;
    }

    private static boolean consume(ServerPlayer player, net.minecraft.world.item.Item item, int amount) {
        int found = 0;
        for (var stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        if (found < amount) return false;
        int remaining = amount;
        for (var stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        return true;
    }
}
