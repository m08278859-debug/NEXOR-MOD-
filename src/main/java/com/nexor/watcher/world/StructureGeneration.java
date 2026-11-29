package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Function;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class StructureGeneration {
    private StructureGeneration() {}

    private static final String DATA_ID = "nexorwatcher_one_super_tower";

    public static final class TowerWorldData extends SavedData {
        private boolean generated;
        public TowerWorldData() {}
        private TowerWorldData(CompoundTag tag) { generated = tag.getBoolean("generated"); }
        public static TowerWorldData load(CompoundTag tag) { return new TowerWorldData(tag); }
        public static SavedData.Factory<TowerWorldData> factory() {
            return new SavedData.Factory<>(TowerWorldData::new, TowerWorldData::load, DataFixTypes.LEVEL);
        }
        @Override public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("generated", generated);
            return tag;
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;

        ChunkPos pos = chunk.getPos();
        RandomSource random = RandomSource.create(level.getSeed() ^ pos.toLong() * 0x9E3779B97F4A7C15L);
        int x = pos.getMinBlockX() + 8;
        int z = pos.getMinBlockZ() + 8;
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);

        // A very rare, world-wide one-time structure. The flag is saved in the Overworld data.
        TowerWorldData data = level.getServer().overworld().getDataStorage()
            .computeIfAbsent(TowerWorldData.factory(), DATA_ID);
        if (!data.generated && random.nextInt(12000) == 0 && surface > level.getMinBuildHeight() + 45) {
            buildSuperTower(level, x, surface + 1, z);
            data.generated = true;
            data.setDirty();
            return;
        }

        // Underground sites are selected deterministically per chunk, so reloading cannot duplicate them.
        int labY = Math.max(level.getMinBuildHeight() + 8, surface - 24);
        BlockPos marker = new BlockPos(x, labY, z);
        if (!level.getBlockState(marker).is(Blocks.STONE)) return;

        int roll = random.nextInt(10000);
        if (roll < 18) {
            buildLaboratory(level, x, labY, z);
        } else if (roll >= 18 && roll < 26) {
            buildBuriedDungeon(level, x, labY, z);
        }
    }

    private static void buildSuperTower(ServerLevel level, int x, int y, int z) {
        for (int dy = 0; dy <= 34; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                    boolean corner = Math.abs(dx) == 5 && Math.abs(dz) == 5;
                    BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0 || dy == 8 || dy == 16 || dy == 24 || dy == 34) {
                        if (dy == 0 || dy == 34 || (dx != 0 || dz != 0)) {
                            level.setBlock(p, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                        }
                    } else if (edge) {
                        if (corner) level.setBlock(p, Blocks.OBSIDIAN.defaultBlockState(), 3);
                        else if (dy % 8 == 4) level.setBlock(p, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                        else level.setBlock(p, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        // Main entrance and a climbable inner shaft.
        for (int dy = 1; dy <= 3; dy++) {
            level.setBlock(new BlockPos(x, y + dy, z + 5), Blocks.AIR.defaultBlockState(), 3);
        }
        for (int dy = 1; dy < 34; dy++) {
            BlockPos ladder = new BlockPos(x, y + dy, z - 4);
            level.setBlock(ladder, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), 3);
        }
        level.setBlock(new BlockPos(x, y + 30, z), Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(new BlockPos(x, y + 30, z)) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.GOD_SWORD.get()));
            chest.setItem(1, new ItemStack(Blocks.GOLD_BLOCK));
            chest.setChanged();
        }
        // A beacon-like crown makes the landmark visible from a distance.
        for (int dy = 35; dy <= 38; dy++) {
            level.setBlock(new BlockPos(x, y + dy, z), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x, y + 39, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
    }

    private static void buildLaboratory(ServerLevel level, int x, int y, int z) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = 0; dy <= 6; dy++) {
                    boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                    BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0 || dy == 6) {
                        level.setBlock(p, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                    } else if (edge) {
                        if (dy == 3 && (dx == 0 || dz == 0)) {
                            level.setBlock(p, Blocks.IRON_BARS.defaultBlockState(), 3);
                        } else {
                            level.setBlock(p, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                        }
                    } else {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        for (int dy = 1; dy <= 2; dy++) {
            level.setBlock(new BlockPos(x, y + dy, z + 5), Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x - 3, y + 1, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 2, y + 2, z - 2), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 1, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 2, z - 2), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 4, y + 5, z - 4), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 4, y + 5, z + 4), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        BlockPos chestPos = new BlockPos(x, y + 1, z - 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Blocks.IRON_INGOT, 8));
            chest.setItem(1, new ItemStack(Blocks.REDSTONE, 12));
            chest.setChanged();
        }
    }

    private static void buildBuriedDungeon(ServerLevel level, int x, int y, int z) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                    BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0 || dy == 4 || edge) {
                        level.setBlock(p, (dx + dz) % 3 == 0
                            ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()
                            : Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
                    } else {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        BlockPos chestPos = new BlockPos(x, y + 1, z);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Blocks.GOLD_INGOT, 4));
            chest.setItem(1, new ItemStack(Blocks.IRON_INGOT, 10));
            chest.setChanged();
        }
        level.setBlock(new BlockPos(x, y + 3, z), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
    }
}
