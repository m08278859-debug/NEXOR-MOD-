package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class FirstLabGeneration {
    // v2 makes existing worlds receive the larger redesigned first laboratory once.
    private static final String DATA_ID = "nexorwatcher_first_spawn_lab_v3";
    private static final Map<ServerLevel, Integer> PENDING = new HashMap<>();
    private FirstLabGeneration() {}

    private static final class LabData extends SavedData {
        private boolean generated;
        private LabData() {}
        private LabData(CompoundTag tag) { generated = tag.getBoolean("generated"); }
        public static LabData load(CompoundTag tag) { return new LabData(tag); }
        @Override public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("generated", generated);
            return tag;
        }
    }

    @SubscribeEvent
    public static void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) return;
        LabData data = overworld.getDataStorage().computeIfAbsent(LabData::load, LabData::new, DATA_ID);
        if (!data.generated) PENDING.put(overworld, 40);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        var iterator = PENDING.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            ServerLevel level = entry.getKey();
            int wait = entry.getValue() - 1;
            if (wait > 0) { entry.setValue(wait); continue; }

            LabData data = level.getDataStorage().computeIfAbsent(LabData::load, LabData::new, DATA_ID);
            if (data.generated) { iterator.remove(); continue; }

            BlockPos spawn = level.getSharedSpawnPos();
            int x = spawn.getX() + 14;
            int z = spawn.getZ();
            // 29x23 footprint. Check all required chunks without forcing any to load.
            int minChunkX = Math.floorDiv(x - 14, 16);
            int maxChunkX = Math.floorDiv(x + 14, 16);
            int minChunkZ = Math.floorDiv(z - 11, 16);
            int maxChunkZ = Math.floorDiv(z + 11, 16);
            boolean areaLoaded = true;
            for (int cx = minChunkX; cx <= maxChunkX; cx++) {
                for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                    if (level.getChunkSource().getChunkNow(cx, cz) == null) areaLoaded = false;
                }
            }
            if (!areaLoaded) { entry.setValue(40); continue; }

            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            buildLaboratory(level, x, y, z);
            data.generated = true;
            data.setDirty();
            iterator.remove();
        }
        if (PENDING.isEmpty()) PENDING.clear();
    }

    private static void buildLaboratory(ServerLevel level, int x, int y, int z) {
        // Larger 25x19 facility with three wings and an observation chamber.
        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                for (int dy = 0; dy <= 8; dy++) {
                    boolean edge = Math.abs(dx) == 14 || Math.abs(dz) == 11;
                    BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0) level.setBlock(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                    else if (dy == 8) level.setBlock(pos, Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
                    else if (edge) {
                        if (dy >= 2 && dy <= 6 && (dx == -14 || dx == 14) && Math.abs(dz) <= 2)
                            level.setBlock(pos, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                        else if (dx == -14 && dz == 0 && dy <= 4)
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        else level.setBlock(pos, Blocks.IRON_BLOCK.defaultBlockState(), 3);
                    } else level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }

        // Internal walls divide the facility into a control wing and two experiment rooms.
        for (int dx = -13; dx <= 13; dx++) {
            for (int dy = 1; dy <= 6; dy++) {
                if (Math.abs(dx) > 1)
                    level.setBlock(new BlockPos(x + dx, y + dy, z - 2), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            }
        }
        for (int dz = 3; dz <= 8; dz++) {
            for (int dy = 1; dy <= 6; dy++) {
                if (dz < 5 || dz > 6)
                    level.setBlock(new BlockPos(x, y + dy, z + dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 3);
            }
        }
        // Reinforced doors/openings and warning strips.
        for (int dy = 1; dy <= 4; dy++) {
            level.setBlock(new BlockPos(x - 12, y + dy, z - 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x - 12, y + dy, z + 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x, y + dy, z - 2), Blocks.IRON_BARS.defaultBlockState(), 3);
        }
        for (int dx : new int[]{-8, -3, 3, 8}) {
            level.setBlock(new BlockPos(x + dx, y + 7, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Control room: three separate research terminals and a bank of equipment.
        placeTerminal(level, new BlockPos(x - 8, y + 1, z - 5), "SUBJECT 872", """
            SUBJECT 872 / INTERNAL REPORT

            The organism reacts to observation.
            Its eyes emit a blue glow in darkness.
            Do not approach the glass after the alarm.
            """);
        placeTerminal(level, new BlockPos(x - 3, y + 1, z - 5), "CONTAINMENT LOG", """
            CONTAINMENT LOG / 03:17

            Containment field unstable.
            Personnel report movement in sealed corridors.
            All doors must remain locked.
            """);
        placeTerminal(level, new BlockPos(x + 3, y + 1, z - 5), "INCIDENT 872", """
            INCIDENT 872 / CLASSIFIED

            The subject has learned the facility layout.
            Cameras lose signal when it is nearby.
            If the alarm sounds, evacuate immediately.
            """);
        placeTerminal(level, new BlockPos(x + 8, y + 1, z - 5), "STAFF NOTE", """
            STAFF NOTE

            Do not work alone after midnight.
            The cameras show an extra figure.
            No employee is assigned to that corridor.
            """);

        // Machinery props and work benches.
        level.setBlock(new BlockPos(x - 10, y + 1, z - 7), Blocks.BLAST_FURNACE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 9, y + 1, z - 7), Blocks.OBSERVER.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 8, y + 1, z - 7), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 7, y + 1, z - 7), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 8, y + 1, z - 7), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 9, y + 1, z - 7), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 10, y + 1, z - 7), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 9, y + 1, z + 6), Blocks.FURNACE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 8, y + 1, z + 6), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 7, y + 1, z + 6), Blocks.CAULDRON.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 6, y + 1, z + 6), Blocks.HOPPER.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 5, y + 1, z + 6), Blocks.COPPER_BLOCK.defaultBlockState(), 3);

        // Observation chamber: glass enclosure, warning frame and a specimen platform.
        for (int dy = 2; dy <= 6; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                level.setBlock(new BlockPos(x + dx, y + dy, z + 5), Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        for (int dy = 1; dy <= 5; dy++) {
            level.setBlock(new BlockPos(x - 4, y + dy, z + 5), Blocks.IRON_BARS.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + 4, y + dy, z + 5), Blocks.IRON_BARS.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x, y + 1, z + 6), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 5, y + 1, z + 7), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 5, y + 1, z + 7), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        BlockPos tapeChest = new BlockPos(x + 10, y + 1, z + 5);
        level.setBlock(tapeChest, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(tapeChest) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.INCIDENT_TAPE.get()));
            chest.setItem(1, new ItemStack(Items.REDSTONE, 8));
            chest.setChanged();
        }
        level.setBlock(new BlockPos(x - 10, y + 1, z + 5), Blocks.BARREL.defaultBlockState(), 3);

        // Suspended lights and security-camera props.
        for (int dx : new int[]{-10, -5, 0, 5, 10}) {
            level.setBlock(new BlockPos(x + dx, y + 6, z + 1), Blocks.LANTERN.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 5, z - 1), Blocks.OBSERVER.defaultBlockState(), 3);
        }
        // Additional lived-in research details: storage, maintenance, power and warning systems.
        for (int dx : new int[]{-11, -7, 7, 11}) {
            for (int dz : new int[]{-7, 7}) {
                level.setBlock(new BlockPos(x + dx, y + 1, z + dz), Blocks.BARREL.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x + dx, y + 2, z + dz), Blocks.CHAIN.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x + dx, y + 3, z + dz), Blocks.SOUL_LANTERN.defaultBlockState(), 3);
            }
        }
        // Maintenance benches and spare equipment crates.
        level.setBlock(new BlockPos(x - 10, y + 1, z + 2), Blocks.ANVIL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 9, y + 1, z + 2), Blocks.GRINDSTONE.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 8, y + 1, z + 2), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 8, y + 1, z + 2), Blocks.SMOKER.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 9, y + 1, z + 2), Blocks.CHEST.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 10, y + 1, z + 2), Blocks.COPPER_BLOCK.defaultBlockState(), 3);
        // Security-monitor wall: observers face the corridor, with redstone lamps as status panels.
        for (int dx : new int[]{-6, -4, 4, 6}) {
            level.setBlock(new BlockPos(x + dx, y + 3, z - 8), Blocks.OBSERVER.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 4, z - 8), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 1, z - 8), Blocks.IRON_BARS.defaultBlockState(), 3);
        }
        // Suspended conduits, cable runs and emergency lighting.
        for (int dx = -10; dx <= 10; dx += 2) {
            level.setBlock(new BlockPos(x + dx, y + 7, z + 1), Blocks.CHAIN.defaultBlockState(), 3);
            if (dx % 4 == 0) level.setBlock(new BlockPos(x + dx, y + 6, z + 1), Blocks.LANTERN.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 1, z - 1), Blocks.REDSTONE_WIRE.defaultBlockState(), 3);
        }
        // Containment warning frame and specimen restraints.
        for (int dx : new int[]{-3, 3}) {
            level.setBlock(new BlockPos(x + dx, y + 7, z + 5), Blocks.CHAIN.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 6, z + 5), Blocks.LANTERN.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x, y + 1, z + 8), Blocks.CRYING_OBSIDIAN.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 2, y + 1, z + 8), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 2, y + 1, z + 8), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        // Evidence corner: cobwebs, books and a damaged-looking work area.
        level.setBlock(new BlockPos(x - 10, y + 1, z - 1), Blocks.BOOKSHELF.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 10, y + 2, z - 1), Blocks.COBWEB.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 10, y + 1, z - 1), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 10, y + 2, z - 1), Blocks.COBWEB.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 11, y + 1, z + 1), Blocks.IRON_DOOR.defaultBlockState(), 3);
    }

    private static void placeTerminal(ServerLevel level, BlockPos pos, String title, String text) {
        level.setBlock(pos, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH), 3);
        if (!(level.getBlockEntity(pos) instanceof LecternBlockEntity lectern)) return;
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", "NEXOR RESEARCH SYSTEM");
        ListTag pages = new ListTag();
        pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(text))));
        tag.put("pages", pages);
        lectern.setBook(book);
        lectern.setChanged();
    }
}