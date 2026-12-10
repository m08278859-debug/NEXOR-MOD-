package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.block.CoolantPipeBlock;
import com.nexor.watcher.block.CoolantPipeCornerBlock;
import com.nexor.watcher.block.LabGeneratorBlock;
import com.nexor.watcher.block.SignalRelayBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class StructureGeneration {
    private static final String DATA_ID = "nexorwatcher_one_super_tower";
    private record PendingChunk(ServerLevel level, ChunkPos pos) {}
    private static final ArrayDeque<PendingChunk> QUEUE = new ArrayDeque<>();
    private static final Set<Long> QUEUED = new HashSet<>();

    private StructureGeneration() {}

    public static final class TowerWorldData extends SavedData {
        private boolean generated;
        public TowerWorldData() {}
        private TowerWorldData(CompoundTag tag) { generated = tag.getBoolean("generated"); }
        public static TowerWorldData load(CompoundTag tag) { return new TowerWorldData(tag); }
        @Override public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("generated", generated);
            return tag;
        }
    }

    // Chunk-load events only enqueue work. Actual block placement happens later on the server tick,
    // never recursively inside chunk initialization.
    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (!(event.getChunk() instanceof LevelChunk chunk)) return;
        ChunkPos pos = chunk.getPos();
        long key = pos.toLong();
        if (QUEUED.add(key)) QUEUE.addLast(new PendingChunk(level, pos));
    }

    @SubscribeEvent
    public static void processQueue(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || QUEUE.isEmpty()) return;
        PendingChunk pending = QUEUE.removeFirst();
        QUEUED.remove(pending.pos().toLong());
        ServerLevel level = pending.level();
        ChunkPos pos = pending.pos();
        if (!level.getChunkSource().hasChunk(pos.x, pos.z)) return;
        generateForChunk(level, pos);
    }

    private static void generateForChunk(ServerLevel level, ChunkPos pos) {
        int x = pos.getMinBlockX() + 8;
        int z = pos.getMinBlockZ() + 8;
        BlockPos center = new BlockPos(x, level.getMinBuildHeight(), z);
        if (!level.getBiome(center).unwrapKey().map(key -> key.location().getPath().contains("plains")).orElse(false)) return;

        int minSurface = Integer.MAX_VALUE, maxSurface = Integer.MIN_VALUE;
        for (int dx = -5; dx <= 5; dx += 2) {
            for (int dz = -5; dz <= 5; dz += 2) {
                int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, x + dx, z + dz);
                minSurface = Math.min(minSurface, h);
                maxSurface = Math.max(maxSurface, h);
            }
        }
        // Avoid half-buried or floating structures on steep terrain.
        if (maxSurface - minSurface > 3) return;
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        RandomSource random = RandomSource.create(level.getSeed() ^ pos.toLong() * 0x9E3779B97F4A7C15L);

        TowerWorldData data = level.getServer().overworld().getDataStorage()
            .computeIfAbsent(TowerWorldData::load, TowerWorldData::new, DATA_ID);
        if (!data.generated && random.nextInt(5000) == 0 && surface > level.getMinBuildHeight() + 45) {
            buildSuperTower(level, x, surface + 1, z);
            data.generated = true;
            data.setDirty();
            return;
        }

        int labY = Math.max(level.getMinBuildHeight() + 8, surface - 24);
        BlockPos marker = new BlockPos(x, labY, z);
        if (!level.getBlockState(marker).is(Blocks.STONE)) return;
        int roll = random.nextInt(5000);
        if (roll < 8) buildLaboratory(level, x, labY, z);
        else if (roll < 14) buildBuriedDungeon(level, x, labY, z);
    }

    private static void buildSuperTower(ServerLevel level, int x, int y, int z) {
        for (int dy = 0; dy <= 34; dy++) for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
            boolean corner = Math.abs(dx) == 5 && Math.abs(dz) == 5;
            BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
            if (dy == 0 || dy == 8 || dy == 16 || dy == 24 || dy == 34) {
                if (dy == 0 || dy == 34 || dx != 0 || dz != 0)
                    level.setBlock(p, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            } else if (edge) {
                if (corner) level.setBlock(p, Blocks.OBSIDIAN.defaultBlockState(), 3);
                else if (dy % 8 == 4) level.setBlock(p, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                else level.setBlock(p, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), 3);
            } else level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        for (int dy = 1; dy <= 3; dy++)
            level.setBlock(new BlockPos(x, y + dy, z + 5), Blocks.AIR.defaultBlockState(), 3);
        for (int dy = 1; dy < 34; dy++) {
            BlockPos ladder = new BlockPos(x, y + dy, z - 4);
            level.setBlock(ladder, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH), 3);
        }
        BlockPos chestPos = new BlockPos(x, y + 30, z);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.GOD_SWORD.get()));
            chest.setItem(1, new ItemStack(Blocks.GOLD_BLOCK));
            chest.setChanged();
        }
        for (int dy = 35; dy <= 38; dy++)
            level.setBlock(new BlockPos(x, y + dy, z), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, y + 39, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
    }

    private static void buildLaboratory(ServerLevel level, int x, int y, int z) {
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) for (int dy = 0; dy <= 6; dy++) {
            boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 5;
            BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
            if (dy == 0 || dy == 6) level.setBlock(p, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            else if (edge) level.setBlock(p, dy == 3 && (dx == 0 || dz == 0)
                ? Blocks.IRON_BARS.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            else level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        for (int dy = 1; dy <= 2; dy++)
            level.setBlock(new BlockPos(x, y + dy, z + 5), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 3, y + 1, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 2, y + 2, z - 2), Blocks.GLASS.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 1, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 3, y + 2, z - 2), Blocks.GLASS.defaultBlockState(), 3);

        // Every generated research lab has a real service chain: generator -> relay -> terminal.
        BlockPos generator = new BlockPos(x - 3, y + 1, z - 2);
        BlockPos relay = new BlockPos(x + 3, y + 1, z - 2);
        level.setBlock(generator, ModBlocks.LAB_GENERATOR.get().defaultBlockState()
            .setValue(LabGeneratorBlock.ACTIVE, true), 3);
        level.setBlock(relay, ModBlocks.SIGNAL_RELAY.get().defaultBlockState()
            .setValue(SignalRelayBlock.ACTIVE, true), 3);
        for (int cx = x - 2; cx <= x + 2; cx++)
            level.setBlock(new BlockPos(cx, y + 1, z - 2), ModBlocks.SIGNAL_CABLE.get().defaultBlockState(), 3);

        // Visible ceiling conduits continue from the power unit to a coolant junction,
        // rather than ending as isolated decorative pipe pieces.
        for (int cx = x - 3; cx < x + 3; cx++)
            level.setBlock(new BlockPos(cx, y + 4, z - 2),
                ModBlocks.COOLANT_PIPE.get().defaultBlockState().setValue(CoolantPipeBlock.FACING, Direction.EAST), 3);
        // The elbow has one arm toward the generator and one toward the service junction.
        level.setBlock(new BlockPos(x + 3, y + 4, z - 2),
            ModBlocks.COOLANT_PIPE_CORNER.get().defaultBlockState()
                .setValue(CoolantPipeCornerBlock.FACING, Direction.NORTH), 3);
        for (int cz = z - 1; cz < z + 2; cz++)
            level.setBlock(new BlockPos(x + 3, y + 4, cz),
                ModBlocks.COOLANT_PIPE.get().defaultBlockState().setValue(CoolantPipeBlock.FACING, Direction.SOUTH), 3);
        // Cap the overhead coolant run with a visible copper service junction at the same height.
        level.setBlock(new BlockPos(x + 3, y + 4, z + 2), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 4, y + 2, z - 2), ModBlocks.LAB_PANEL.get().defaultBlockState(), 3);

        level.setBlock(new BlockPos(x - 4, y + 5, z - 4), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 4, y + 5, z + 4), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        BlockPos chestPos = new BlockPos(x, y + 1, z - 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.IRON_INGOT, 8));
            chest.setItem(1, new ItemStack(Items.REDSTONE, 12));
            chest.setChanged();
        }
    }

    private static void buildBuriedDungeon(ServerLevel level, int x, int y, int z) {
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = 0; dy <= 4; dy++) {
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            BlockPos p = new BlockPos(x + dx, y + dy, z + dz);
            if (dy == 0 || dy == 4 || edge)
                level.setBlock(p, (dx + dz) % 3 == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            else level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        BlockPos chestPos = new BlockPos(x, y + 1, z);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.GOLD_INGOT, 4));
            chest.setItem(1, new ItemStack(Items.IRON_INGOT, 10));
            chest.setChanged();
        }
        level.setBlock(new BlockPos(x, y + 3, z), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
    }
}