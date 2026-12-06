package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.OtherSideCreatureEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.resources.ResourceLocation;

/** Deterministic, chunk-local ecology for the Other Side. */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class OtherSideEcologyEvents {
    private OtherSideEcologyEvents() {}

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!level.dimension().location().equals(new ResourceLocation(NexorWatcher.MODID, "other_side"))) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;

        ChunkPos cp = chunk.getPos();
        // ChunkEvent.Load also fires for previously explored chunks. Never rebuild over
        // player changes or respawn the local fauna when an old chunk is reloaded.
        if (!OtherSideGenerationData.get(level).markProcessed(cp.toLong())) return;
        long seed = level.getSeed() ^ (cp.toLong() * 0x9E3779B97F4A7C15L);
        RandomSource random = RandomSource.create(seed);

        // Stay well inside the chunk so trees and foliage never spill into unloaded neighbours.
        for (int i = 0; i < 7; i++) {
            int x = cp.getMinBlockX() + 3 + random.nextInt(10);
            int z = cp.getMinBlockZ() + 3 + random.nextInt(10);
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos ground = new BlockPos(x, surfaceY - 1, z);
            if (!isNaturalGround(level.getBlockState(ground))) continue;

            int feature = random.nextInt(100);
            String biomeName = level.getBiome(ground).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
            if (biomeName.equals("crystal_wastes")) {
                if (feature < 72) growCrystalPatch(level, ground, random);
                else growMushroomPatch(level, ground, random);
            } else if (biomeName.equals("spore_marsh")) {
                if (feature < 64) growMushroomPatch(level, ground, random);
                else if (feature < 86) growAlienTree(level, ground, 2);
                else growColorfulPatch(level, ground, random);
            } else if (biomeName.equals("violet_grove")) {
                if (feature < 42) growAlienTree(level, ground, 0);
                else if (feature < 88) growColorfulPatch(level, ground, random);
                else growMushroomPatch(level, ground, random);
            } else if (biomeName.equals("thornwood")) {
                if (feature < 52) growAlienTree(level, ground, 3);
                else if (feature < 82) growMushroomPatch(level, ground, random);
                else growCrystalPatch(level, ground, random);
            } else if (feature < 36) {
                growAlienTree(level, ground, random.nextInt(4));
            } else if (feature < 62) {
                growMushroomPatch(level, ground, random);
            } else if (feature < 86) {
                growColorfulPatch(level, ground, random);
            } else {
                growCrystalPatch(level, ground, random);
            }
        }

        // Ancient ruins are uncommon landmarks. The resonator is the centrepiece and can power nearby redstone devices.
        if (random.nextInt(100) < 7) {
            int rx = cp.getMinBlockX() + 5 + random.nextInt(6);
            int rz = cp.getMinBlockZ() + 5 + random.nextInt(6);
            int ry = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, rx, rz);
            BlockPos centre = new BlockPos(rx, ry - 1, rz);
            if (isNaturalGround(level.getBlockState(centre)) && level.isEmptyBlock(centre.above())) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                            BlockPos ruinPos = centre.offset(dx, 0, dz);
                            level.setBlock(ruinPos, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                            if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                                level.setBlock(ruinPos.above(), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), 3);
                            }
                        }
                    }
                }
                level.setBlock(centre, Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
                level.setBlock(centre.above(), com.nexor.watcher.block.ModBlocks.ANCIENT_RESONATOR.get().defaultBlockState(), 3);
                level.setBlock(centre.offset(0, 1, -2), com.nexor.watcher.block.ModBlocks.ANCIENT_GATE.get().defaultBlockState(), 3);
                level.setBlock(centre.offset(0, 0, -1), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(centre.offset(0, 0, 1), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
            }
        }

        // Very rare ancient observatories mark places where the dimension's energy gathers.
        if (random.nextInt(100) < 2) {
            int sx = cp.getMinBlockX() + 4 + random.nextInt(8);
            int sz = cp.getMinBlockZ() + 4 + random.nextInt(8);
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
            BlockPos base = new BlockPos(sx, sy - 1, sz);
            if (isNaturalGround(level.getBlockState(base))) {
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                            level.setBlock(base.offset(dx, 0, dz), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                        }
                    }
                }
                for (int dx : new int[]{-2, 2}) {
                    for (int dz : new int[]{-2, 2}) {
                        for (int dy = 1; dy <= 4; dy++) {
                            level.setBlock(base.offset(dx, dy, dz), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), 3);
                        }
                        level.setBlock(base.offset(dx, 5, dz), Blocks.CALCITE.defaultBlockState(), 3);
                    }
                }
                level.setBlock(base.above(), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
                level.setBlock(base.above(2), com.nexor.watcher.block.ModBlocks.ANCIENT_RESONATOR.get().defaultBlockState(), 3);
                level.setBlock(base.offset(0, 0, -1), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                level.setBlock(base.offset(0, 0, 1), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
            }
        }

        // A small number of fauna are introduced as chunks are first explored.
        if (random.nextInt(100) < 38) {
            int x = cp.getMinBlockX() + 4 + random.nextInt(8);
            int z = cp.getMinBlockZ() + 4 + random.nextInt(8);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawnPos = new BlockPos(x, y, z);
            if (level.getBlockState(spawnPos.below()).isSolid() && level.isEmptyBlock(spawnPos)
                && level.isEmptyBlock(spawnPos.above())) {
                String spawnBiome = level.getBiome(spawnPos).unwrapKey()
                    .map(key -> key.location().getPath()).orElse("");
                int hostileChance = switch (spawnBiome) {
                    case "violet_grove" -> 18;
                    case "spore_marsh" -> 38;
                    case "crystal_wastes" -> 52;
                    case "thornwood" -> 68;
                    default -> 42;
                };
                boolean hostile = random.nextInt(100) < hostileChance;
                var type = hostile
                    ? (random.nextBoolean() ? ModEntities.RIFT_STALKER.get() : ModEntities.THORN_CRAWLER.get())
                    : (random.nextBoolean() ? ModEntities.MOON_GRAZER.get() : ModEntities.SPORE_HARE.get());
                AABB nearby = new AABB(spawnPos).inflate(20.0D);
                if (level.getEntitiesOfClass(OtherSideCreatureEntity.class, nearby).isEmpty()) {
                    Mob mob = type.create(level);
                    if (mob != null) {
                        mob.moveTo(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null, null);
                        level.addFreshEntity(mob);
                    }
                }
            }
        }
    }

    private static boolean isNaturalGround(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
            || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM) || state.is(Blocks.MOSS_BLOCK)
            || state.is(Blocks.ROOTED_DIRT);
    }

    private static void growAlienTree(ServerLevel level, BlockPos ground, int variant) {
        Block log = switch (variant) {
            case 0, 3 -> com.nexor.watcher.block.ModBlocks.OTHER_SIDE_HEARTWOOD.get();
            case 1 -> Blocks.ACACIA_LOG;
            case 2 -> Blocks.MANGROVE_LOG;
            default -> Blocks.DARK_OAK_LOG;
        };
        Block leaves = switch (variant) {
            case 0 -> com.nexor.watcher.block.ModBlocks.OTHER_SIDE_VIOLET_LEAVES.get();
            case 3 -> com.nexor.watcher.block.ModBlocks.OTHER_SIDE_THORN_LEAVES.get();
            case 1 -> Blocks.AZALEA_LEAVES;
            case 2 -> Blocks.MANGROVE_LEAVES;
            default -> Blocks.DARK_OAK_LEAVES;
        };
        int height = 4 + (variant % 2);
        for (int dy = 1; dy <= height + 2; dy++) {
            if (!level.isEmptyBlock(ground.above(dy))) return;
        }
        for (int dy = 1; dy <= height; dy++) level.setBlock(ground.above(dy), log.defaultBlockState(), 3);
        BlockState foliage = leaves.defaultBlockState();
        if (foliage.hasProperty(LeavesBlock.PERSISTENT)) foliage = foliage.setValue(LeavesBlock.PERSISTENT, true);
        int crownY = height;
        for (int dy = -1; dy <= 2; dy++) {
            int radius = dy == 2 ? 1 : 2;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius && Math.abs(dz) == radius && (dx + dz + variant) % 2 == 0) continue;
                    BlockPos leafPos = ground.offset(dx, crownY + dy, dz);
                    if (level.isEmptyBlock(leafPos)) level.setBlock(leafPos, foliage, 3);
                }
            }
        }
    }


    private static void growColorfulPatch(ServerLevel level, BlockPos ground, RandomSource random) {
        Block[] flowers = {Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.BLUE_ORCHID,
            Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.OXEYE_DAISY,
            Blocks.PINK_TULIP, Blocks.POPPY, Blocks.DANDELION};
        if (random.nextBoolean()) level.setBlock(ground, Blocks.MOSS_BLOCK.defaultBlockState(), 3);
        for (int i = 0; i < 5; i++) {
            BlockPos pos = ground.offset(random.nextInt(5) - 2, 1, random.nextInt(5) - 2);
            if (level.isEmptyBlock(pos) && level.getBlockState(pos.below()).isSolid()) {
                Block plant = flowers[random.nextInt(flowers.length)];
                level.setBlock(pos, plant.defaultBlockState(), 3);
            }
        }
        BlockPos glow = ground.above();
        if (level.isEmptyBlock(glow) && random.nextInt(3) == 0) {
            level.setBlock(glow, Blocks.FLOWERING_AZALEA.defaultBlockState(), 3);
        }
    }

    private static void growCrystalPatch(ServerLevel level, BlockPos ground, RandomSource random) {
        level.setBlock(ground, Blocks.CALCITE.defaultBlockState(), 3);
        BlockPos crystal = ground.above();
        if (level.isEmptyBlock(crystal)) level.setBlock(crystal, Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        for (int i = 0; i < 3; i++) {
            BlockPos shard = ground.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            if (!shard.equals(ground) && isNaturalGround(level.getBlockState(shard))) {
                level.setBlock(shard, random.nextBoolean() ? Blocks.CALCITE.defaultBlockState()
                    : Blocks.TUFF.defaultBlockState(), 3);
            }
        }
    }

    private static void growMushroomPatch(ServerLevel level, BlockPos ground, RandomSource random) {
        BlockPos base = ground;
        if (random.nextBoolean()) level.setBlock(base, Blocks.MYCELIUM.defaultBlockState(), 3);
        for (int i = 0; i < 3; i++) {
            int dx = random.nextInt(5) - 2;
            int dz = random.nextInt(5) - 2;
            BlockPos pos = base.offset(dx, 1, dz);
            if (!level.isEmptyBlock(pos)) continue;
            int kind = random.nextInt(4);
            if (kind == 0) {
                level.setBlock(pos, Blocks.RED_MUSHROOM.defaultBlockState(), 3);
            } else if (kind == 1) {
                level.setBlock(pos, Blocks.BROWN_MUSHROOM.defaultBlockState(), 3);
            } else if (kind == 2) {
                level.setBlock(pos.below(), Blocks.CRIMSON_NYLIUM.defaultBlockState(), 3);
                level.setBlock(pos, Blocks.CRIMSON_FUNGUS.defaultBlockState(), 3);
            } else {
                level.setBlock(pos.below(), Blocks.WARPED_NYLIUM.defaultBlockState(), 3);
                level.setBlock(pos, Blocks.WARPED_FUNGUS.defaultBlockState(), 3);
            }
        }
    }
}
