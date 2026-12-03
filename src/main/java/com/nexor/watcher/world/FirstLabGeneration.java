package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.block.ModBlocks;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Rotations;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class FirstLabGeneration {
    private static final String DATA_ID = "nexorwatcher_first_spawn_lab";
    private static final int BLOCKS_PER_TICK = 32;
    private static final int JOIN_SETTLE_TICKS = 100;
    private static int pendingDelayTicks;
    private static final ArrayDeque<Runnable> PENDING_BLOCKS = new ArrayDeque<>();
    private static List<Runnable> BUILD_PLAN;
    private static LabData PENDING_DATA;
    private static boolean PENDING_LAB;
    private static boolean PENDING_LAUNCH;
    private static boolean PENDING_PLAN_BUILT;
    private static ServerLevel PENDING_LEVEL;
    private static UUID PENDING_PLAYER;
    private FirstLabGeneration() {}

    private static void place(ServerLevel level, BlockPos pos, BlockState state, int flags) {
        Runnable action = () -> level.setBlock(pos, state, flags & ~1);
        if (BUILD_PLAN != null) BUILD_PLAN.add(action);
        else action.run();
    }

    private static void afterPlacement(Runnable action) {
        if (BUILD_PLAN != null) BUILD_PLAN.add(action);
        else action.run();
    }

    private static void spawnDisplayCorpse(ServerLevel level, BlockPos pos, float yaw, String role, int color, boolean soldier) {
        ArmorStand body = new ArmorStand(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        body.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        body.setShowArms(true);
        body.setNoBasePlate(true);
        body.setNoGravity(true);
        body.setInvulnerable(true);
        body.setCustomName(Component.literal(role));
        body.setCustomNameVisible(false);
        body.setHeadPose(new Rotations(0.0F, 0.0F, 72.0F));
        body.setBodyPose(new Rotations(0.0F, 0.0F, 88.0F));
        body.setLeftArmPose(new Rotations(0.0F, 0.0F, 115.0F));
        body.setRightArmPose(new Rotations(0.0F, 0.0F, -105.0F));
        body.setLeftLegPose(new Rotations(0.0F, 0.0F, 76.0F));
        body.setRightLegPose(new Rotations(0.0F, 0.0F, -78.0F));
        if (soldier) {
            body.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            body.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            body.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.CHAINMAIL_LEGGINGS));
            body.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        } else {
            ItemStack coat = new ItemStack(Items.LEATHER_CHESTPLATE);
            ((DyeableLeatherItem) coat.getItem()).setColor(coat, color);
            ItemStack pants = new ItemStack(Items.LEATHER_LEGGINGS);
            ((DyeableLeatherItem) pants.getItem()).setColor(pants, color);
            ItemStack cap = new ItemStack(Items.LEATHER_HELMET);
            ((DyeableLeatherItem) cap.getItem()).setColor(cap, color);
            body.setItemSlot(EquipmentSlot.HEAD, cap);
            body.setItemSlot(EquipmentSlot.CHEST, coat);
            body.setItemSlot(EquipmentSlot.LEGS, pants);
            body.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        }
        level.addFreshEntity(body);
    }

    private static final class LabData extends SavedData {
        private boolean generated;
        private boolean launchSiteGenerated;
        private boolean generationInProgress;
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
    public static void processGenerationQueue(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING_DATA == null) return;
        if (pendingDelayTicks > 0) {
            pendingDelayTicks--;
            return;
        }
        if (!PENDING_PLAN_BUILT) preparePendingPlan();
        int processed = 0;
        while (processed < BLOCKS_PER_TICK && !PENDING_BLOCKS.isEmpty()) {
            PENDING_BLOCKS.removeFirst().run();
            processed++;
        }
        if (PENDING_BLOCKS.isEmpty()) {
            if (PENDING_LAB) PENDING_DATA.generated = true;
            if (PENDING_LAUNCH) PENDING_DATA.launchSiteGenerated = true;
            PENDING_DATA.setDirty();
            PENDING_DATA.generationInProgress = false;
            PENDING_DATA = null;
            pendingDelayTicks = 0;
            PENDING_LAB = false;
            PENDING_LAUNCH = false;
            PENDING_PLAN_BUILT = false;
            PENDING_LEVEL = null;
            PENDING_PLAYER = null;
        }
    }

    @SubscribeEvent
    public static void onFirstJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel overworld = player.server.getLevel(Level.OVERWORLD);
        if (overworld == null) return;
        LabData data = overworld.getDataStorage().computeIfAbsent(LabData::load, LabData::new, DATA_ID);
        if (data.generationInProgress || PENDING_DATA == data) return;
        boolean firstWorldStart = !data.generated;
        boolean launchSiteNeeded = !data.launchSiteGenerated;
        if (!firstWorldStart && !launchSiteNeeded) return;
        PENDING_DATA = data;
        PENDING_LEVEL = overworld;
        PENDING_PLAYER = player.getUUID();
        pendingDelayTicks = JOIN_SETTLE_TICKS;
        PENDING_LAB = firstWorldStart;
        PENDING_LAUNCH = launchSiteNeeded;
        PENDING_PLAN_BUILT = false;
        data.generationInProgress = true;
    }

    private static void preparePendingPlan() {
        ServerLevel level = PENDING_LEVEL;
        if (level == null || PENDING_DATA == null) return;
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(PENDING_PLAYER);
        List<Runnable> plan = new ArrayList<>();
        BUILD_PLAN = plan;
        try {
            if (PENDING_LAB) {
                BlockPos spawn = level.getSharedSpawnPos();
                int x = spawn.getX() + 14;
                int z = spawn.getZ();
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                buildLaboratory(level, x, y, z);
                if (player != null) {
                    player.getPersistentData().putBoolean("nexor_intro_seen", true);
                    player.getPersistentData().putInt("nexor_intro_timer", 1);
                    player.displayClientMessage(Component.literal("NEXOR RESEARCH FACILITY  |  INCIDENT 872"), true);
                }
            }
            if (PENDING_LAUNCH) {
                BlockPos spawn = level.getSharedSpawnPos();
                int launchX = spawn.getX() + 52;
                int launchZ = spawn.getZ();
                int launchY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, launchX, launchZ);
                buildLaunchSite(level, launchX, launchY, launchZ);
                buildObservationRoom(level, launchX, launchY, launchZ);
                buildEarthModel(level, launchX, launchY, launchZ);
                buildFuelDepot(level, launchX - 34, launchZ + 18);
                buildFuelDepot(level, launchX + 34, launchZ + 18);
            }
        } finally {
            BUILD_PLAN = null;
        }
        PENDING_BLOCKS.addAll(plan);
        PENDING_PLAN_BUILT = true;
    }

    private static void buildLaunchSite(ServerLevel level, int x, int y, int z) {
        // A compact block-built launch pad and rocket silhouette.
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++)
            place(level, new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                place(level, new BlockPos(x + dx, y + dy, z + dz),
                    dy == 5 ? Blocks.RED_CONCRETE.defaultBlockState() : ModBlocks.ROCKET_HULL.get().defaultBlockState(), 3);
        }
        place(level, new BlockPos(x, y + 9, z), ModBlocks.ROCKET_HULL.get().defaultBlockState(), 3);
        place(level, new BlockPos(x, y + 10, z), Blocks.POINTED_DRIPSTONE.defaultBlockState(), 3);
        place(level, new BlockPos(x, y + 1, z), Blocks.BLAST_FURNACE.defaultBlockState(), 3);
        for (int dy = 1; dy <= 4; dy++) {
            place(level, new BlockPos(x - 2, y + dy, z), Blocks.RED_CONCRETE.defaultBlockState(), 3);
            place(level, new BlockPos(x + 2, y + dy, z), Blocks.RED_CONCRETE.defaultBlockState(), 3);
        }
        for (int dx : new int[]{-5, 5}) for (int dz : new int[]{-5, 5})
            for (int dy = 1; dy <= 4; dy++)
                place(level, new BlockPos(x + dx, y + dy, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        placeTerminal(level, new BlockPos(x, y + 1, z + 5), "ROCKET CONTROL",
            "NEXOR LAUNCH CONTROL\\n\\n1. Insert three fuel cells.\\n2. Authenticate with the launch key.\\n3. Start launch sequence.\\n\\nAfter reaching orbit, the orbital laser system can be activated.");
        BlockPos keyChest = new BlockPos(x - 4, y + 1, z + 4);
        place(level, keyChest, Blocks.CHEST.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(keyChest) instanceof Container chest)
                chest.setItem(0, new ItemStack(ModItems.LAUNCH_KEY.get()));
        });
    }

    private static void buildLaboratory(ServerLevel level, int x, int y, int z) {
        // A compact 19x15 laboratory, positioned beside the world's original spawn.
        for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                for (int dy = 0; dy <= 7; dy++) {
                    boolean edge = Math.abs(dx) == 9 || Math.abs(dz) == 7;
                    BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                    if (dy == 0) {
                        place(level, pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                    } else if (dy == 7) {
                        place(level, pos, Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
                    } else if (edge) {
                        if (dy >= 2 && dy <= 5 && (dx == -9 || dx == 9) && Math.abs(dz) <= 2) {
                            place(level, pos, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                        } else if (dx == -9 && dz == 0 && dy <= 3) {
                            place(level, pos, Blocks.AIR.defaultBlockState(), 3);
                        } else {
                            place(level, pos, Blocks.IRON_BLOCK.defaultBlockState(), 3);
                        }
                    } else {
                        place(level, pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Entrance frame, warning lights and ceiling lamps.
        for (int dy = 1; dy <= 4; dy++) {
            place(level, new BlockPos(x - 9, y + dy, z - 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
            place(level, new BlockPos(x - 9, y + dy, z + 3), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        }
        for (int dx : new int[]{-6, 0, 6}) {
            place(level, new BlockPos(x + dx, y + 6, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }

        // Console banks: lecterns act as readable terminals with incident reports.
        place(level, new BlockPos(x + 7, y + 1, z - 4), ModBlocks.LOCATION_COMPUTER.get().defaultBlockState(), 3);
        placeTerminal(level, new BlockPos(x - 4, y + 1, z - 4),
            "SUBJECT 872", "SUBJECT 872 / INTERNAL REPORT\n\nThe organism reacts to observation.\nIts eyes emit a blue glow in darkness.\nDo not approach the glass after the alarm.\n\nARCHIVE ADDENDUM: A sealed launch facility is listed in the old evacuation map. The rocket there may be humanity's only way off Earth.");
        placeTerminal(level, new BlockPos(x, y + 1, z - 4),
            "CONTAINMENT LOG", "CONTAINMENT LOG / 03:17\n\nContainment field unstable.\nPersonnel report movement in sealed corridors.\nAll doors must remain locked.\n\nFUEL LOG: Reserve rocket fuel was moved to surface depots and service stations. Search laboratory storage rooms and abandoned fuel stations.");
        placeTerminal(level, new BlockPos(x + 4, y + 1, z - 4),
            "INCIDENT 872", "INCIDENT 872 / CLASSIFIED\n\nThe subject has learned the facility layout.\nCameras lose signal when it is nearby.\nIf the alarm sounds, evacuate immediately.\n\nFLIGHT NOTE: The orbital laser control remains locked until the rocket reaches orbit. The launch checklist and fuel records are incomplete.");

        // Observation glass and a sealed experiment chamber.
        for (int dy = 2; dy <= 5; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                place(level, new BlockPos(x + dx, y + dy, z + 2),
                    Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        place(level, new BlockPos(x, y + 1, z + 3), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        BlockPos archiveChest = new BlockPos(x - 7, y + 1, z + 5);
        place(level, archiveChest, Blocks.CHEST.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(archiveChest) instanceof Container archive)
                archive.setItem(0, new ItemStack(ModItems.CASSETTE_01.get()));
        });
        BlockPos serviceBarrel = new BlockPos(x + 7, y + 1, z + 5);
        place(level, serviceBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(serviceBarrel) instanceof Container service)
                service.setItem(0, new ItemStack(ModItems.SCREWDRIVER.get()));
        });
        place(level, new BlockPos(x, y + 1, z + 6), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);

        // Blood-like scene dressing: small red carpet patches are deliberately stylized.
        for (BlockPos stain : new BlockPos[]{
            new BlockPos(x - 5, y + 1, z + 1), new BlockPos(x - 4, y + 1, z + 1),
            new BlockPos(x + 2, y + 1, z + 5), new BlockPos(x + 3, y + 1, z + 5),
            new BlockPos(x + 5, y + 1, z + 1)
        }) place(level, stain, Blocks.RED_CARPET.defaultBlockState(), 3);

        // Three posed personnel displays: scientist, security guard and soldier.
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x - 5, y + 1, z + 1), 35.0F,
            "RESEARCH STAFF", 0xE8E8E8, false));
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x + 2, y + 1, z + 5), 125.0F,
            "SECURITY STAFF", 0x30343A, false));
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x + 5, y + 1, z + 1), 215.0F,
            "FIELD SOLDIER", 0x566044, true));

        drawWallArt(level, x, y, z);
        buildVentMaze(level, x, y, z);
        placeTerminal(level, new BlockPos(x - 7, y + 1, z + 1),
            "HELP ME", "HELP ME.\\n\\nIf you can read this, the lights have failed again.\\nIt watches from behind the glass.\\nDo not stay here after dark.");
    }
}