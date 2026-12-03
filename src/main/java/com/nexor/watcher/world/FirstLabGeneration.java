package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.world.Container;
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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class FirstLabGeneration {
    private static final String DATA_ID = "nexorwatcher_first_spawn_lab";
    private FirstLabGeneration() {}

    private static final class LabData extends SavedData {
        private boolean generated;
        private boolean launchSiteGenerated;
        private LabData() {}
        private LabData(CompoundTag tag) { generated = tag.getBoolean("generated"); launchSiteGenerated = tag.getBoolean("launchSiteGenerated"); }
        public static LabData load(CompoundTag tag) { return new LabData(tag); }
        @Override public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("generated", generated);
            tag.putBoolean("launchSiteGenerated", launchSiteGenerated);
            return tag;
        }
    }

    @SubscribeEvent
    public static void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) return;

        LabData data = overworld.getDataStorage().computeIfAbsent(LabData::load, LabData::new, DATA_ID);
        boolean firstWorldStart = !data.generated;
        if (firstWorldStart) {
            BlockPos spawn = overworld.getSharedSpawnPos();
            int x = spawn.getX() + 14;
            int z = spawn.getZ();
            int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            buildLaboratory(overworld, x, y, z);
            data.generated = true;
            data.setDirty();

            // The incident intro is a one-time world event, not a per-player login scene.
            player.getPersistentData().putBoolean("nexor_intro_seen", true);
            player.getPersistentData().putInt("nexor_intro_timer", 1);
            player.displayClientMessage(Component.literal("NEXOR RESEARCH FACILITY  |  INCIDENT 872"), true);
        }
        if (!data.launchSiteGenerated) {
            BlockPos spawn = overworld.getSharedSpawnPos();
            int launchX = spawn.getX() + 52;
            int launchZ = spawn.getZ();
            int launchY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, launchX, launchZ);
            buildLaunchSite(overworld, launchX, launchY, launchZ);
            buildObservationRoom(overworld, launchX, launchY, launchZ);
            buildEarthModel(overworld, launchX, launchY, launchZ);
            buildFuelDepot(overworld, launchX - 34, launchZ + 18);
            buildFuelDepot(overworld, launchX + 34, launchZ + 18);
            data.launchSiteGenerated = true;
            data.setDirty();
        }
    }

    private static void buildLaunchSite(ServerLevel level, int x, int y, int z) {
        // A compact launch pad and a block-built rocket silhouette.
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++)
            level.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                level.setBlock(new BlockPos(x + dx, y + dy, z + dz),
                    dy == 5 ? Blocks.RED_CONCRETE.defaultBlockState() : Blocks.QUARTZ_BLOCK.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x, y + 9, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, y + 10, z), Blocks.POINTED_DRIPSTONE.defaultBlockState(), 3);
        for (int dy = 1; dy <= 4; dy++) {
            level.setBlock(new BlockPos(x - 2, y + dy, z), Blocks.RED_CONCRETE.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + 2, y + dy, z), Blocks.RED_CONCRETE.defaultBlockState(), 3);
        }
        for (int dx : new int[]{-5, 5}) for (int dz : new int[]{-5, 5})
            for (int dy = 1; dy <= 4; dy++)
                level.setBlock(new BlockPos(x + dx, y + dy, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        placeTerminal(level, new BlockPos(x, y + 1, z + 5), "ROCKET CONTROL",
            "NEXOR LAUNCH CONTROL\\n\\n1. Insert three fuel cells.\\n2. Authenticate with the launch key.\\n3. Start launch sequence.\\n\\nAfter reaching orbit, the orbital laser system can be activated.");
        BlockPos keyChest = new BlockPos(x - 4, y + 1, z + 4);
        level.setBlock(keyChest, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(keyChest) instanceof Container chest)
            chest.setItem(0, new ItemStack(ModItems.LAUNCH_KEY.get()));
        BlockPos fuelBarrel = new BlockPos(x + 4, y + 1, z + 4);
        level.setBlock(fuelBarrel, Blocks.BARREL.defaultBlockState(), 3);
        if (level.getBlockEntity(fuelBarrel) instanceof Container barrel)
            barrel.setItem(0, new ItemStack(ModItems.FUEL_CELL.get(), 3));
    }

    private static void buildFuelDepot(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -3; dz <= 3; dz++) {
            level.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 3);
            if (Math.abs(dx) == 4 || Math.abs(dz) == 3) {
                level.setBlock(new BlockPos(x + dx, y + 1, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x + dx, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(x, y + 1, z), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x - 2, y + 1, z), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 2, y + 1, z), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        BlockPos fuelBarrel = new BlockPos(x, y + 1, z);
        if (level.getBlockEntity(fuelBarrel) instanceof Container container)
            container.setItem(0, new ItemStack(ModItems.FUEL_CELL.get(), 3));
    }

    private static void buildLaboratory(ServerLevel level, int x, int y, int z) {
        // A compact 19x15 laboratory, positioned beside the world's original spawn.
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int dy = 0; dy <= 7; dy++) {
                    boolean edge = Math.abs(dx) == 9 || Math.abs(dz) == 7;
                    BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0) {
                        level.setBlock(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                    } else if (dy == 7) {
                        level.setBlock(pos, Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
                    } else if (edge) {
                        if (dy >= 2 && dy <= 5 && (dx == -9 || dx == 9) && Math.abs(dz) <= 2) {
                            level.setBlock(pos, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                        } else if (dx == -9 && dz == 0 && dy <= 3) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        } else {
                            level.setBlock(pos, Blocks.IRON_BLOCK.defaultBlockState(), 3);
                        }
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Entrance frame, warning lights and ceiling lamps.
        for (int dy = 1; dy <= 4; dy++) {
            level.setBlock(new BlockPos(x - 9, y + dy, z - 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x - 9, y + dy, z + 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        }
        for (int dx : new int[]{-6, 0, 6}) {
            level.setBlock(new BlockPos(x + dx, y + 6, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Console banks: lecterns act as readable terminals with incident reports.
        placeTerminal(level, new BlockPos(x - 4, y + 1, z - 4),
            "SUBJECT 872", "SUBJECT 872 / INTERNAL REPORT\n\nThe organism reacts to observation.\nIts eyes emit a blue glow in darkness.\nDo not approach the glass after the alarm.\n\nARCHIVE ADDENDUM: A sealed launch facility is listed in the old evacuation map. The rocket there may be humanity's only way off Earth.");
        placeTerminal(level, new BlockPos(x, y + 1, z - 4),
            "CONTAINMENT LOG", "CONTAINMENT LOG / 03:17\n\nContainment field unstable.\nPersonnel report movement in sealed corridors.\nAll doors must remain locked.\n\nFUEL LOG: Reserve rocket fuel was moved to surface depots and service stations. Search laboratory storage rooms and abandoned fuel stations.");
        placeTerminal(level, new BlockPos(x + 4, y + 1, z - 4),
            "INCIDENT 872", "INCIDENT 872 / CLASSIFIED\n\nThe subject has learned the facility layout.\nCameras lose signal when it is nearby.\nIf the alarm sounds, evacuate immediately.\n\nFLIGHT NOTE: The orbital laser control remains locked until the rocket reaches orbit. The launch checklist and fuel records are incomplete.");

        // Observation glass and a sealed experiment chamber.
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                level.setBlock(new BlockPos(x + dx, y + dy, z + 2),
                    Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(x, y + 1, z + 3), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        BlockPos archiveChest = new BlockPos(x - 7, y + 1, z + 5);
        level.setBlock(archiveChest, Blocks.CHEST.defaultBlockState(), 3);
        if (level.getBlockEntity(archiveChest) instanceof Container archive)
            archive.setItem(0, new ItemStack(ModItems.CASSETTE_01.get()));
        BlockPos serviceBarrel = new BlockPos(x + 7, y + 1, z + 5);
        level.setBlock(serviceBarrel, Blocks.BARREL.defaultBlockState(), 3);
        if (level.getBlockEntity(serviceBarrel) instanceof Container service)
            service.setItem(0, new ItemStack(ModItems.SCREWDRIVER.get()));
        level.setBlock(new BlockPos(x, y + 1, z + 6), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);

        // Survivor graffiti and a crude blue-eye mural on the laboratory walls.
        drawWallArt(level, x, y, z);
        buildVentMaze(level, x, y, z);
        placeTerminal(level, new BlockPos(x - 7, y + 1, z + 1),
            "HELP ME", "HELP ME.\\n\\nIf you can read this, the lights have failed again.\\nIt watches from behind the glass.\\nDo not stay here after dark.");
    }

    private static void drawWallArt(ServerLevel level, int x, int y, int z) {
        String[] help = {
            "101 111 100 110",
            "101 100 100 101",
            "111 110 100 110",
            "101 100 100 100",
            "101 111 111 100"
        };
        for (int row = 0; row < help.length; row++) {
            String[] letters = help[row].split(" ");
            int cursor = -7;
            for (String letter : letters) {
                for (int col = 0; col < 3; col++) {
                    if (letter.charAt(col) == '1')
                        level.setBlock(new BlockPos(x + cursor + col, y + 2 + (4 - row), z + 6),
                            Blocks.RED_CONCRETE.defaultBlockState(), 3);
                }
                cursor += 4;
            }
        }

        String[] eye = {"..BBBBB..", ".BWWWWWB.", "BWWBBWWWB", ".BWWWWWB.", "..BBBBB.."};
        for (int row = 0; row < eye.length; row++) {
            for (int col = 0; col < eye[row].length(); col++) {
                char pixel = eye[row].charAt(col);
                if (pixel == '.') continue;
                var block = pixel == 'B' ? Blocks.BLUE_CONCRETE
                    : pixel == 'W' ? Blocks.WHITE_CONCRETE : Blocks.BLACK_CONCRETE;
                level.setBlock(new BlockPos(x + 8, y + 2 + (4 - row), z - 4 + col), block.defaultBlockState(), 3);
            }
        }

        String[] hand = {"..R..", ".RRR.", ".RRR.", "..R..", ".R.R."};
        for (int row = 0; row < hand.length; row++) {
            for (int col = 0; col < hand[row].length(); col++) {
                if (hand[row].charAt(col) == 'R')
                    level.setBlock(new BlockPos(x - 2 + col, y + 2 + (4 - row), z - 6),
                        Blocks.RED_CONCRETE.defaultBlockState(), 3);
            }
        }
    }

    private static void buildObservationRoom(ServerLevel level, int x, int y, int z) {
        // Glass viewing room: the control button is inside, facing the distant sky display.
        for (int dx = 10; dx <= 18; dx++) for (int dz = -2; dz <= 12; dz++) {
            level.setBlock(new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + dx, y + 8, z + dz), Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
        }
        for (int dy = 1; dy < 8; dy++) {
            for (int dz = -2; dz <= 12; dz++) {
                level.setBlock(new BlockPos(x + 10, y + dy, z + dz),
                    dy >= 2 && dy <= 7 && dz >= 1 && dz <= 10
                        ? Blocks.GLASS.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x + 18, y + dy, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
            for (int dx = 10; dx <= 18; dx++) {
                if (dx == 14 || dx == 15) continue;
                level.setBlock(new BlockPos(x + dx, y + dy, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x + dx, y + dy, z + 12), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        level.setBlock(new BlockPos(x + 14, y + 1, z + 6), Blocks.QUARTZ_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x + 14, y + 2, z + 6),
            Blocks.STONE_BUTTON.defaultBlockState()
                .setValue(net.minecraft.world.level.block.ButtonBlock.FACE,
                    net.minecraft.world.level.block.state.properties.AttachFace.FLOOR), 3);
        placeTerminal(level, new BlockPos(x + 16, y + 1, z + 6), "ORBITAL LASER",
            "OBSERVATION CONTROL\\n\\nStand by the glass.\\nPress the stone button to activate the orbital laser.\\nThe launch sequence is irreversible.");
    }

    private static void buildEarthModel(ServerLevel level, int x, int y, int z) {
        int cx = x - 64, cy = y + 25, cz = z + 6, radius = 8;
        for (int dx = -radius; dx <= radius; dx++)
            for (int dy = -radius; dy <= radius; dy++)
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx*dx + dy*dy + dz*dz > radius*radius) continue;
                    boolean land = (dx > 0 && dz < 1 && dy > -2) || (dx < -3 && dz > 2)
                        || (dx > 2 && dz > 3 && dy < 2);
                    var block = land ? Blocks.GREEN_TERRACOTTA : Blocks.BLUE_CONCRETE;
                    level.setBlock(new BlockPos(cx + dx, cy + dy, cz + dz), block.defaultBlockState(), 3);
                }
    }

    private static void buildVentMaze(ServerLevel level, int x, int y, int z) {
        // Low, one-block-wide maintenance passages branch behind wall-mounted vent grilles.
        BlockPos grille = new BlockPos(x + 8, y + 3, z + 4);
        level.setBlock(grille, Blocks.IRON_TRAPDOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, Direction.WEST)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);
        for (int i = 0; i <= 12; i++) ventCell(level, x + 9 + i, y + 2, z + 4);
        for (int i = 1; i <= 4; i++) ventCell(level, x + 14, y + 2, z + 4 + i);
        for (int i = 1; i <= 4; i++) ventCell(level, x + 20, y + 2, z + 4 + i);
        for (int i = 5; i <= 10; i++) ventCell(level, x + 9 + i, y + 2, z + 8);
        // Build duct walls around the path without sealing the junctions.
        for (int i = 0; i <= 12; i++) {
            level.setBlock(new BlockPos(x + 9 + i, y + 2, z + 3), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (i != 5 && i != 11)
                level.setBlock(new BlockPos(x + 9 + i, y + 2, z + 5), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        for (int dz = 5; dz <= 8; dz++) {
            level.setBlock(new BlockPos(x + 13, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (dz != 8) level.setBlock(new BlockPos(x + 15, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            level.setBlock(new BlockPos(x + 19, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (dz != 8) level.setBlock(new BlockPos(x + 21, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        for (int dx = 15; dx <= 19; dx++) {
            level.setBlock(new BlockPos(x + dx, y + 2, z + 9), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        level.setBlock(new BlockPos(x + 21, y + 2, z + 8), Blocks.IRON_TRAPDOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, Direction.EAST)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);
    }

    private static void ventCell(ServerLevel level, int x, int y, int z) {
        BlockPos floor = new BlockPos(x, y - 1, z);
        level.setBlock(floor, Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, y + 1, z), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(new BlockPos(x, y + 2, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        // Side walls are laid out by buildVentMaze after every junction has been carved.
    }

    private static void placeTerminal(ServerLevel level, BlockPos pos, String title, String text) {
        level.setBlock(pos, Blocks.LECTERN.defaultBlockState()
            .setValue(LecternBlock.FACING, Direction.SOUTH), 3);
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
