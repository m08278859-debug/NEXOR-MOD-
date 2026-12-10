package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.block.CoolantPipeBlock;
import com.nexor.watcher.block.CoolantPipeCornerBlock;
import com.nexor.watcher.block.LabAccessDoorBlock;
import com.nexor.watcher.block.LabGeneratorBlock;
import com.nexor.watcher.block.SignalRelayBlock;
import com.nexor.watcher.block.SecurityCameraBlock;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Items;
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
    // Let the client finish joining before sending the structure's block updates.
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
            // Place the first-time player inside the completed, sealed facility.
            if (PENDING_LAB && PENDING_LEVEL != null && PENDING_PLAYER != null) {
                ServerPlayer joining = PENDING_LEVEL.getServer().getPlayerList().getPlayer(PENDING_PLAYER);
                if (joining != null) {
                    BlockPos worldSpawn = PENDING_LEVEL.getSharedSpawnPos();
                    int labX = worldSpawn.getX() + 14;
                    int labZ = worldSpawn.getZ();
                    int roofY = PENDING_LEVEL.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, labX, labZ);
                    int interiorY = roofY - 6;
                    joining.teleportTo(PENDING_LEVEL, labX + 0.5D, interiorY, labZ + 0.5D,
                        joining.getYRot(), joining.getXRot());
                }
            }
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


    private static void spawnDisplayCorpse(ServerLevel level, BlockPos pos, float yaw, String role, int color, boolean soldier) {
        // Use a real textured living-entity model instead of an ArmorStand wearing armor.
        // The sleeping pose lays the personnel model on the floor; no AI or despawning.
        Zombie body = new Zombie(EntityType.ZOMBIE, level);
        body.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
        body.setNoAi(true);
        body.setPersistenceRequired();
        body.setSilent(true);
        body.setInvulnerable(true);
        body.setCanPickUpLoot(false);
        body.setCustomName(Component.literal(role));
        body.setCustomNameVisible(false);
        body.startSleeping(pos);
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

    // Both plan construction and block placement now happen after login has completed.
    // This prevents the join event itself from holding the client at 0% while thousands
    // of block operations are prepared.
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
        // A compact launch pad and a block-built rocket silhouette.
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++)
            place(level, new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                place(level, new BlockPos(x + dx, y + dy, z + dz),
                    dy == 5 ? Blocks.RED_CONCRETE.defaultBlockState() : ModBlocks.ROCKET_HULL.get().defaultBlockState(), 3);
        }
        place(level, new BlockPos(x, y + 9, z), ModBlocks.ROCKET_HULL.get().defaultBlockState(), 3);
        place(level, new BlockPos(x, y + 10, z), Blocks.POINTED_DRIPSTONE.defaultBlockState(), 3);
        // Engine and four stabilizers are installed only after the player brings the parts.
        // Their block models have solid collision, so the assembled rocket is not decorative-only.
        place(level, new BlockPos(x, y + 1, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        for (int dx : new int[]{-5, 5}) for (int dz : new int[]{-5, 5})
            for (int dy = 1; dy <= 4; dy++)
                place(level, new BlockPos(x + dx, y + dy, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        placeTerminal(level, new BlockPos(x, y + 1, z + 5), "ROCKET CONTROL",
            "NEXOR LAUNCH CONTROL\\n\\n1. Insert three fuel cells.\\n2. Authenticate with the launch key.\\n3. Start launch sequence.\\n\\nAfter reaching orbit, the orbital laser system can be activated.");
        // Three physical launch-panel buttons: assembly, key authorization, ignition.
        // Buttons face west and are mounted on a reinforced iron control column.
        for (int dy = 1; dy <= 3; dy++) {
            place(level, new BlockPos(x + 3, y + dy, z + 5), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(x + 2, y + dy, z + 5),
                Blocks.STONE_BUTTON.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.ButtonBlock.FACE,
                        net.minecraft.world.level.block.state.properties.AttachFace.WALL)
                    .setValue(net.minecraft.world.level.block.ButtonBlock.FACING, Direction.WEST), 3);
        }
        place(level, new BlockPos(x + 3, y + 4, z + 5), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        // The launch key is deliberately not stored at the launch pad.
        // Players must discover the sealed underground research vault first.
        BlockPos fuelBarrel = new BlockPos(x + 4, y + 1, z + 4);
        place(level, fuelBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(fuelBarrel) instanceof Container barrel) {
                barrel.setItem(0, new ItemStack(ModItems.FUEL_CELL.get(), 3));
                barrel.setItem(1, new ItemStack(ModItems.OXYGEN_CANISTER.get(), 2));
            }
        });
    }

    private static void buildFuelDepot(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -3; dz <= 3; dz++) {
            place(level, new BlockPos(x + dx, y, z + dz), Blocks.GRAY_CONCRETE.defaultBlockState(), 3);
            if (Math.abs(dx) == 4 || Math.abs(dz) == 3) {
                place(level, new BlockPos(x + dx, y + 1, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                place(level, new BlockPos(x + dx, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        place(level, new BlockPos(x, y + 1, z), Blocks.BARREL.defaultBlockState(), 3);
        place(level, new BlockPos(x - 2, y + 1, z), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        place(level, new BlockPos(x + 2, y + 1, z), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        BlockPos fuelBarrel = new BlockPos(x, y + 1, z);
        afterPlacement(() -> {
            if (level.getBlockEntity(fuelBarrel) instanceof Container container) {
                container.setItem(0, new ItemStack(ModItems.FUEL_CELL.get(), 3));
                container.setItem(1, new ItemStack(ModItems.OXYGEN_CANISTER.get(), 2));
            }
        });
        BlockPos partsBarrel = new BlockPos(x + 2, y + 1, z);
        place(level, partsBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(partsBarrel) instanceof Container parts) {
                if (x < level.getSharedSpawnPos().getX() + 52) {
                    parts.setItem(0, new ItemStack(ModItems.ROCKET_ENGINE.get()));
                    parts.setItem(1, new ItemStack(ModItems.ROCKET_FINS.get(), 2));
                } else {
                    parts.setItem(0, new ItemStack(ModItems.ROCKET_FINS.get(), 2));
                }
            }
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
                        place(level, pos, ModBlocks.LAB_FLOOR.get().defaultBlockState(), 3);
                    } else if (dy == 7) {
                        place(level, pos, ModBlocks.LAB_CEILING.get().defaultBlockState(), 3);
                    } else if (edge) {
                        if (dy >= 2 && dy <= 5 && (dx == -9 || dx == 9) && Math.abs(dz) <= 2) {
                            place(level, pos, Blocks.TINTED_GLASS.defaultBlockState(), 3);
                        } else if (dx == -9 && dz == 0 && dy <= 3) {
                            if (dy == 1) {
                                place(level, pos, Blocks.IRON_DOOR.defaultBlockState()
                                    .setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.EAST)
                                    .setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                                        net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 3);
                            } else if (dy == 2) {
                                place(level, pos, Blocks.IRON_DOOR.defaultBlockState()
                                    .setValue(net.minecraft.world.level.block.DoorBlock.FACING, Direction.EAST)
                                    .setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                                        net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 3);
                            } else {
                                place(level, pos, ModBlocks.CONTAINMENT_WALL.get().defaultBlockState(), 3);
                            }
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

        // Four wall-mounted security cameras watch the entrance and the central lab.
        place(level, new BlockPos(x + 8, y + 5, z), ModBlocks.SECURITY_CAMERA.get().defaultBlockState()
            .setValue(SecurityCameraBlock.FACING, Direction.WEST), 3);
        place(level, new BlockPos(x - 8, y + 5, z), ModBlocks.SECURITY_CAMERA.get().defaultBlockState()
            .setValue(SecurityCameraBlock.FACING, Direction.EAST), 3);
        place(level, new BlockPos(x, y + 5, z - 6), ModBlocks.SECURITY_CAMERA.get().defaultBlockState()
            .setValue(SecurityCameraBlock.FACING, Direction.SOUTH), 3);
        place(level, new BlockPos(x, y + 5, z + 6), ModBlocks.SECURITY_CAMERA.get().defaultBlockState()
            .setValue(SecurityCameraBlock.FACING, Direction.NORTH), 3);

        // Manual floor button releases the reinforced entrance door.
        place(level, new BlockPos(x - 10, y, z), ModBlocks.LAB_PANEL.get().defaultBlockState(), 3);
        place(level, new BlockPos(x - 10, y + 1, z), Blocks.STONE_BUTTON.defaultBlockState()
            .setValue(net.minecraft.world.level.block.ButtonBlock.FACE,
                net.minecraft.world.level.block.state.properties.AttachFace.FLOOR), 3);

        // Console banks: lecterns act as readable terminals with incident reports.
        // A small physical comms chain powers the terminal: the relay is initially off,
        // so the player must restore the link before the assistant reaches full signal.
        place(level, new BlockPos(x + 5, y + 1, z - 4), ModBlocks.SIGNAL_RELAY.get().defaultBlockState(), 3);
        place(level, new BlockPos(x + 6, y + 1, z - 4), ModBlocks.SIGNAL_CABLE.get().defaultBlockState(), 3);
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
            if (level.getBlockEntity(archiveChest) instanceof Container archive) {
                archive.setItem(0, new ItemStack(ModItems.CASSETTE_01.get()));
                ItemStack accessMemo = new ItemStack(Items.WRITTEN_BOOK);
                CompoundTag memoTag = accessMemo.getOrCreateTag();
                memoTag.putString("title", "СЛУЖЕБНАЯ ЗАПИСКА — ДОСТУП");
                memoTag.putString("author", "Техник NEXOR");
                ListTag memoPages = new ListTag();
                memoPages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                    "Если терминал снова заблокируется, используй номер главного инцидента.\n\nКод доступа: 872.\n\nНе записывай его на панели — руководство проверяет журналы доступа."))));
                memoTag.put("pages", memoPages);
                archive.setItem(1, accessMemo);
                ItemStack evacuation = new ItemStack(Items.WRITTEN_BOOK);
                CompoundTag evacuationTag = evacuation.getOrCreateTag();
                evacuationTag.putString("title", "ЭКСТРЕННАЯ ЛИСТОВКА — ЭВАКУАЦИЯ");
                evacuationTag.putString("author", "Штаб безопасности NEXOR");
                ListTag evacuationPages = new ListTag();
                evacuationPages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                    "ВНИМАНИЕ: СЕКТОР 872 ЗАКРЫТ.\n\nСотрудникам следует пройти к западному эвакуационному коридору. Не пользоваться лифтами при аварийном освещении. Не открывать двери с синей маркировкой без разрешения службы безопасности.\n\nОбъявление выпущено до потери связи с центральным постом."))));
                evacuationTag.put("pages", evacuationPages);
                archive.setItem(2, evacuation);

                ItemStack photoReport = new ItemStack(Items.WRITTEN_BOOK);
                CompoundTag photoTag = photoReport.getOrCreateTag();
                photoTag.putString("title", "ФОТОАРХИВ — ЭКСПЕРИМЕНТ 872");
                photoTag.putString("author", "Отдел визуальной документации");
                ListTag photoPages = new ListTag();
                photoPages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                    "КАДР 01: камера наблюдения фиксирует силуэт за стеклом камеры содержания.\n\nКАДР 02: на полу обнаружены следы перемещения оборудования.\n\nКАДР 03: изображение испорчено помехами; в отражении заметны два ярких глаза.\n\nПримечание: оригинальные фотопластины изъяты службой безопасности. Ищите их в архивном отделе."))));
                photoTag.put("pages", photoPages);
                archive.setItem(3, photoReport);

                ItemStack newspaper = new ItemStack(Items.WRITTEN_BOOK);
                CompoundTag newsTag = newspaper.getOrCreateTag();
                newsTag.putString("title", "NEXOR DAILY — ПОСЛЕДНИЙ ВЫПУСК");
                newsTag.putString("author", "Редакция комплекса");
                ListTag newsPages = new ListTag();
                newsPages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                    "КОМПЛЕКС NEXOR ПРИОСТАНОВИЛ ЭКСПЕРИМЕНТЫ\n\nРуководство объявило временное закрытие исследовательского крыла после серии технических сбоев. Официальная причина — неисправность системы питания.\n\nВнизу страницы от руки приписано: «Это не из-за электричества. Они что-то скрывают»."))));
                newsTag.put("pages", newsPages);
                archive.setItem(4, newspaper);
                archive.setItem(5, new ItemStack(ModItems.ACCESS_CARD_BLUE.get()));
            }
        });
        // A separate field note is deliberately placed in the service desk, not hidden in the archive chest.
        BlockPos fieldNoteBarrel = new BlockPos(x + 7, y + 1, z - 1);
        place(level, fieldNoteBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(fieldNoteBarrel) instanceof Container desk) {
                ItemStack fieldNote = new ItemStack(Items.WRITTEN_BOOK);
                CompoundTag noteTag = fieldNote.getOrCreateTag();
                noteTag.putString("title", "ПОСЛЕДНЯЯ ЗАПИСКА СМЕНЫ");
                noteTag.putString("author", "Инженер смены");
                ListTag notePages = new ListTag();
                notePages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(
                    "Если ты нашёл эту запись, значит эвакуация не состоялась.\\n\\nКамеры отключаются не одновременно: сначала пропадает изображение у восточного коридора, затем у камеры содержания. Не доверяй мониторам, если на них нет отметки времени.\\n\\nМедные трубы охлаждения ведут к сервисному узлу. Там должен быть запасной предохранитель и схема вентиляции."))));
                noteTag.put("pages", notePages);
                desk.setItem(0, fieldNote);
            }
        });

        BlockPos serviceBarrel = new BlockPos(x + 7, y + 1, z + 5);
        place(level, serviceBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(serviceBarrel) instanceof Container service)
                service.setItem(0, new ItemStack(ModItems.SCREWDRIVER.get()));
        });

        place(level, new BlockPos(x, y + 1, z + 6), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);

        // Stylized blood-scene dressing using scattered red carpet patches.
        for (BlockPos stain : new BlockPos[]{
            new BlockPos(x - 5, y + 1, z + 1), new BlockPos(x - 4, y + 1, z + 1),
            new BlockPos(x + 2, y + 1, z + 5), new BlockPos(x + 3, y + 1, z + 5),
            new BlockPos(x + 5, y + 1, z + 1)
        }) place(level, stain, Blocks.RED_CARPET.defaultBlockState(), 3);

        // Distinct non-graphic personnel remains for story scenes.
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x - 5, y + 1, z + 1), 35.0F,
            "RESEARCH STAFF", 0xE8E8E8, false));
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x + 2, y + 1, z + 5), 125.0F,
            "SECURITY STAFF", 0x30343A, false));
        afterPlacement(() -> spawnDisplayCorpse(level, new BlockPos(x + 5, y + 1, z + 1), 215.0F,
            "FIELD SOLDIER", 0x566044, true));

        // Survivor graffiti and a crude blue-eye mural on the laboratory walls.
        drawWallArt(level, x, y, z);
        buildVentMaze(level, x, y, z);
        buildEarthServiceWing(level, x, y, z);
        buildUndergroundKeyVault(level, x, y, z);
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
                        place(level, new BlockPos(x + cursor + col, y + 2 + (4 - row), z + 6),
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
                place(level, new BlockPos(x + 8, y + 2 + (4 - row), z - 4 + col), block.defaultBlockState(), 3);
            }
        }

        String[] hand = {"..R..", ".RRR.", ".RRR.", "..R..", ".R.R."};
        for (int row = 0; row < hand.length; row++) {
            for (int col = 0; col < hand[row].length(); col++) {
                if (hand[row].charAt(col) == 'R')
                    place(level, new BlockPos(x - 2 + col, y + 2 + (4 - row), z - 6),
                        Blocks.RED_CONCRETE.defaultBlockState(), 3);
            }
        }
    }

    private static void buildObservationRoom(ServerLevel level, int x, int y, int z) {
        // Glass viewing room: the control button is inside, facing the distant sky display.
        for (int dx = 10; dx <= 18; dx++) for (int dz = -2; dz <= 12; dz++) {
            place(level, new BlockPos(x + dx, y, z + dz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 3);
            place(level, new BlockPos(x + dx, y + 8, z + dz), Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
        }
        for (int dy = 1; dy < 8; dy++) {
            for (int dz = -2; dz <= 12; dz++) {
                place(level, new BlockPos(x + 10, y + dy, z + dz),
                    dy >= 2 && dy <= 7 && dz >= 1 && dz <= 10
                        ? Blocks.GLASS.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState(), 3);
                place(level, new BlockPos(x + 18, y + dy, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
            for (int dx = 10; dx <= 18; dx++) {
                if (dx == 14 || dx == 15) continue;
                place(level, new BlockPos(x + dx, y + dy, z - 2), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                place(level, new BlockPos(x + dx, y + dy, z + 12), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        place(level, new BlockPos(x + 14, y + 1, z + 6), Blocks.QUARTZ_BLOCK.defaultBlockState(), 3);
        place(level, new BlockPos(x + 14, y + 2, z + 6),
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
                    place(level, new BlockPos(cx + dx, cy + dy, cz + dz), block.defaultBlockState(), 3);
                }
    }

    private static void buildVentMaze(ServerLevel level, int x, int y, int z) {
        // Main entrance vent: the grille replaces a block in the outer wall and opens into a one-block-high duct.
        BlockPos entranceGrille = new BlockPos(x - 9, y + 2, z + 4);
        place(level, entranceGrille, Blocks.IRON_TRAPDOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, Direction.EAST)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);
        for (int i = 0; i <= 16; i++) ventCell(level, x - 8 + i, y + 2, z + 4);
        for (int i = 0; i <= 16; i++) {
            place(level, new BlockPos(x - 8 + i, y + 2, z + 3), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(x - 8 + i, y + 2, z + 5), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        // The duct continues through the side wall into the existing branching maintenance maze.
        for (int i = 0; i <= 12; i++) ventCell(level, x + 9 + i, y + 2, z + 4);
        for (int i = 1; i <= 4; i++) ventCell(level, x + 14, y + 2, z + 4 + i);
        for (int i = 1; i <= 4; i++) ventCell(level, x + 20, y + 2, z + 4 + i);
        for (int i = 5; i <= 10; i++) ventCell(level, x + 9 + i, y + 2, z + 8);
        // Build duct walls around the path without sealing the junctions.
        for (int i = 0; i <= 12; i++) {
            place(level, new BlockPos(x + 9 + i, y + 2, z + 3), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (i != 5 && i != 11)
                place(level, new BlockPos(x + 9 + i, y + 2, z + 5), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        for (int dz = 5; dz <= 8; dz++) {
            place(level, new BlockPos(x + 13, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (dz != 8) place(level, new BlockPos(x + 15, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(x + 19, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            if (dz != 8) place(level, new BlockPos(x + 21, y + 2, z + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        for (int dx = 15; dx <= 19; dx++) {
            place(level, new BlockPos(x + dx, y + 2, z + 9), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
        place(level, new BlockPos(x + 21, y + 2, z + 8), Blocks.IRON_TRAPDOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, Direction.EAST)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);
    }

    private static void buildEarthServiceWing(ServerLevel level, int x, int y, int z) {
        // A connected security wing and maintenance workshop extend the first laboratory.
        int securityX = x + 22;
        int securityZ = z - 5;

        // Two-block-high corridor from the main lab into the security room.
        for (int cx = x + 10; cx <= securityX - 6; cx++) {
            place(level, new BlockPos(cx, y, securityZ), ModBlocks.LAB_FLOOR.get().defaultBlockState(), 3);
            place(level, new BlockPos(cx, y + 4, securityZ), ModBlocks.LAB_CEILING.get().defaultBlockState(), 3);
            for (int dy = 1; dy <= 3; dy++) {
                place(level, new BlockPos(cx, y + dy, securityZ - 1), ModBlocks.CONTAINMENT_WALL.get().defaultBlockState(), 3);
                place(level, new BlockPos(cx, y + dy, securityZ + 1), ModBlocks.CONTAINMENT_WALL.get().defaultBlockState(), 3);
            }
        }
        buildRoomShell(level, securityX, y, securityZ, 5, 4, 5);
        placeAccessDoor(level, new BlockPos(x + 9, y + 1, securityZ), Direction.EAST,
            ModBlocks.LAB_ACCESS_DOOR_1.get());
        placeDoor(level, new BlockPos(securityX - 5, y + 1, securityZ), Direction.EAST);

        // Reinforced observation windows, security monitors and wall-mounted camera props.
        for (int dy = 2; dy <= 3; dy++) {
            place(level, new BlockPos(securityX + 5, y + dy, securityZ - 2), Blocks.TINTED_GLASS.defaultBlockState(), 3);
            place(level, new BlockPos(securityX + 5, y + dy, securityZ + 2), Blocks.TINTED_GLASS.defaultBlockState(), 3);
        }
        place(level, new BlockPos(securityX - 2, y + 1, securityZ - 3), ModBlocks.LOCATION_COMPUTER.get().defaultBlockState(), 3);
        place(level, new BlockPos(securityX + 2, y + 1, securityZ - 3), ModBlocks.LOCATION_COMPUTER.get().defaultBlockState(), 3);
        place(level, new BlockPos(securityX, y + 4, securityZ - 4),
            Blocks.OBSERVER.defaultBlockState().setValue(net.minecraft.world.level.block.ObserverBlock.FACING, Direction.SOUTH), 3);
        place(level, new BlockPos(securityX + 4, y + 3, securityZ + 4),
            Blocks.LIGHTNING_ROD.defaultBlockState().setValue(net.minecraft.world.level.block.LightningRodBlock.FACING, Direction.NORTH), 3);
        placeTerminal(level, new BlockPos(securityX, y + 1, securityZ - 2), "SECURITY NETWORK",
            "SECURITY NETWORK / CAMERA GRID\n\nCamera feeds are unstable in the eastern corridor.\nOne maintenance route is hidden behind the entrance vent.\n\nThe repair workshop is north of this room. Restore the camera power there.");

        BlockPos securityCrate = new BlockPos(securityX + 3, y + 1, securityZ + 1);
        place(level, securityCrate, Blocks.CHEST.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(securityCrate) instanceof Container crate) {
                crate.setItem(0, new ItemStack(ModItems.CAMERA_BATTERY.get(), 4));
                crate.setItem(1, new ItemStack(Items.IRON_INGOT, 8));
                crate.setItem(2, new ItemStack(Items.REDSTONE, 10));
                crate.setItem(3, new ItemStack(Items.COOKED_BEEF, 4));
            }
        });

        // Short north corridor connects security to the repair workshop.
        int workshopZ = z - 17;
        for (int cz = securityZ - 4; cz >= workshopZ + 4; cz--) {
            place(level, new BlockPos(securityX, y, cz), ModBlocks.LAB_FLOOR.get().defaultBlockState(), 3);
            place(level, new BlockPos(securityX, y + 4, cz), ModBlocks.LAB_CEILING.get().defaultBlockState(), 3);
            for (int dy = 1; dy <= 3; dy++) {
                place(level, new BlockPos(securityX - 1, y + dy, cz), ModBlocks.CONTAINMENT_WALL.get().defaultBlockState(), 3);
                place(level, new BlockPos(securityX + 1, y + dy, cz), ModBlocks.CONTAINMENT_WALL.get().defaultBlockState(), 3);
            }
        }
        buildRoomShell(level, securityX, y, workshopZ, 4, 4, 5);
        placeDoor(level, new BlockPos(securityX, y + 1, securityZ - 4), Direction.NORTH);
        placeAccessDoor(level, new BlockPos(securityX, y + 1, workshopZ + 4), Direction.NORTH,
            ModBlocks.LAB_CODE_DOOR.get());

        place(level, new BlockPos(securityX - 2, y + 1, workshopZ - 2), ModBlocks.LOCATION_COMPUTER.get().defaultBlockState(), 3);
        place(level, new BlockPos(securityX + 2, y + 1, workshopZ - 2), Blocks.ANVIL.defaultBlockState(), 3);
        // Working power station in the maintenance workshop. The relay starts online;
        // every six-minute fault cycle can knock it offline until the player repairs it.
        BlockPos generatorPos = new BlockPos(securityX + 2, y + 1, workshopZ + 2);
        BlockPos relayPos = new BlockPos(securityX - 1, y + 1, workshopZ + 2);
        place(level, generatorPos, ModBlocks.LAB_GENERATOR.get().defaultBlockState()
            .setValue(LabGeneratorBlock.ACTIVE, true), 3);
        place(level, relayPos, ModBlocks.SIGNAL_RELAY.get().defaultBlockState()
            .setValue(SignalRelayBlock.ACTIVE, true), 3);
        for (int cx = securityX; cx <= securityX + 1; cx++)
            place(level, new BlockPos(cx, y + 1, workshopZ + 2), ModBlocks.SIGNAL_CABLE.get().defaultBlockState(), 3);
        place(level, new BlockPos(securityX - 3, y + 1, workshopZ + 2),
            ModBlocks.LAB_PANEL.get().defaultBlockState(), 3);

        // A visible overhead coolant/conduit run physically connects the generator
        // through the service corridor and security wing to the main lab terminal.
        // Three elbow manifolds keep the overhead run physically connected at every turn.
        place(level, new BlockPos(securityX, y + 3, workshopZ + 2),
            ModBlocks.COOLANT_PIPE_CORNER.get().defaultBlockState()
                .setValue(CoolantPipeCornerBlock.FACING, Direction.NORTH), 3);
        for (int cx = securityX + 1; cx <= securityX + 2; cx++)
            place(level, new BlockPos(cx, y + 3, workshopZ + 2),
                ModBlocks.COOLANT_PIPE.get().defaultBlockState().setValue(CoolantPipeBlock.FACING, Direction.EAST), 3);
        for (int cz = workshopZ + 3; cz < securityZ; cz++)
            place(level, new BlockPos(securityX, y + 3, cz),
                ModBlocks.COOLANT_PIPE.get().defaultBlockState().setValue(CoolantPipeBlock.FACING, Direction.SOUTH), 3);
        place(level, new BlockPos(securityX, y + 3, securityZ),
            ModBlocks.COOLANT_PIPE_CORNER.get().defaultBlockState()
                .setValue(CoolantPipeCornerBlock.FACING, Direction.SOUTH), 3);
        for (int cx = securityX - 1; cx >= x + 8; cx--)
            place(level, new BlockPos(cx, y + 3, securityZ),
                ModBlocks.COOLANT_PIPE.get().defaultBlockState().setValue(CoolantPipeBlock.FACING, Direction.WEST), 3);
        place(level, new BlockPos(x + 7, y + 3, securityZ),
            ModBlocks.COOLANT_PIPE_CORNER.get().defaultBlockState()
                .setValue(CoolantPipeCornerBlock.FACING, Direction.NORTH), 3);
        place(level, new BlockPos(x + 7, y + 3, z - 4), Blocks.COPPER_BLOCK.defaultBlockState(), 3);

        placeTerminal(level, new BlockPos(securityX, y + 1, workshopZ - 3), "MAINTENANCE WORKSHOP",
            "MAINTENANCE / SERVICE BAY\n\nScrewdrivers are stored in the marked tool cabinet.\nCamera batteries can be installed at the security console.\n\nVent panels must be opened from the service side.");
        BlockPos toolBarrel = new BlockPos(securityX - 2, y + 1, workshopZ + 1);
        place(level, toolBarrel, Blocks.BARREL.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(toolBarrel) instanceof Container tools) {
                tools.setItem(0, new ItemStack(ModItems.SCREWDRIVER.get()));
                tools.setItem(1, new ItemStack(ModItems.CAMERA_BATTERY.get(), 3));
                tools.setItem(2, new ItemStack(Items.IRON_INGOT, 6));
            }
        });
        BlockPos supplyCrate = new BlockPos(securityX + 2, y + 1, workshopZ + 1);
        place(level, supplyCrate, Blocks.CHEST.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(supplyCrate) instanceof Container supplies) {
                supplies.setItem(0, new ItemStack(Items.BREAD, 5));
                supplies.setItem(1, new ItemStack(Items.COOKED_BEEF, 3));
                supplies.setItem(2, new ItemStack(Items.TORCH, 8));
            }
        });
    }

    private static void buildRoomShell(ServerLevel level, int cx, int y, int cz,
                                       int halfX, int halfZ, int height) {
        for (int dx = -halfX; dx <= halfX; dx++) {
            for (int dz = -halfZ; dz <= halfZ; dz++) {
                boolean edge = Math.abs(dx) == halfX || Math.abs(dz) == halfZ;
                place(level, new BlockPos(cx + dx, y, cz + dz), ModBlocks.LAB_FLOOR.get().defaultBlockState(), 3);
                place(level, new BlockPos(cx + dx, y + height, cz + dz), ModBlocks.LAB_CEILING.get().defaultBlockState(), 3);
                for (int dy = 1; dy < height; dy++) {
                    place(level, new BlockPos(cx + dx, y + dy, cz + dz),
                        edge ? ModBlocks.CONTAINMENT_WALL.get().defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    private static void placeDoor(ServerLevel level, BlockPos lower, Direction facing) {
        place(level, lower, Blocks.IRON_DOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.DoorBlock.FACING, facing)
            .setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER), 3);
        place(level, lower.above(), Blocks.IRON_DOOR.defaultBlockState()
            .setValue(net.minecraft.world.level.block.DoorBlock.FACING, facing)
            .setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 3);
    }

    private static void placeAccessDoor(ServerLevel level, BlockPos lower, Direction facing, Block door) {
        BlockState state = door.defaultBlockState()
            .setValue(LabAccessDoorBlock.FACING, facing);
        place(level, lower, state, 3);
        place(level, lower.above(), state, 3);
    }

    private static void ventCell(ServerLevel level, int x, int y, int z) {
        BlockPos floor = new BlockPos(x, y - 1, z);
        place(level, floor, Blocks.IRON_BLOCK.defaultBlockState(), 3);
        // One-block crawl clearance forces the player into Minecraft's crawl pose.
        place(level, new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        place(level, new BlockPos(x, y + 1, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        // Side walls are laid out by buildVentMaze after every junction has been carved.
    }


    private static void buildUndergroundKeyVault(ServerLevel level, int x, int y, int z) {
        // Hidden research vault beneath the first laboratory. The ladder shaft starts
        // behind the service area; the launch key is only placed in the vault chest.
        int shaftX = x + 7;
        int shaftZ = z + 5;
        int vaultY = y - 17;
        for (int dy = -16; dy <= -1; dy++) {
            place(level, new BlockPos(shaftX, y + dy, shaftZ), Blocks.AIR.defaultBlockState(), 3);
            place(level, new BlockPos(shaftX + 1, y + dy, shaftZ), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(shaftX, y + dy, shaftZ + 1), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(shaftX, y + dy, shaftZ - 1), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            place(level, new BlockPos(shaftX, y + dy, shaftZ),
                Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.WEST), 3);
        }
        place(level, new BlockPos(shaftX, y, shaftZ), Blocks.AIR.defaultBlockState(), 3);
        place(level, new BlockPos(shaftX, y + 1, shaftZ),
            Blocks.IRON_TRAPDOOR.defaultBlockState()
                .setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, Direction.WEST)
                .setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true), 3);

        // Reinforced 11x9x5 underground chamber.
        for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
            place(level, new BlockPos(shaftX + dx, vaultY, shaftZ + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
            place(level, new BlockPos(shaftX + dx, vaultY + 5, shaftZ + dz), Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
        }
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                place(level, new BlockPos(shaftX + dx, vaultY + dy, shaftZ - 4), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                place(level, new BlockPos(shaftX + dx, vaultY + dy, shaftZ + 4), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
            for (int dz = -3; dz <= 3; dz++) {
                place(level, new BlockPos(shaftX - 5, vaultY + dy, shaftZ + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                place(level, new BlockPos(shaftX + 5, vaultY + dy, shaftZ + dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
            }
        }
        for (int dx = -4; dx <= 4; dx++) for (int dz = -3; dz <= 3; dz++)
            for (int dy = 1; dy <= 4; dy++)
                place(level, new BlockPos(shaftX + dx, vaultY + dy, shaftZ + dz), Blocks.AIR.defaultBlockState(), 3);

        place(level, new BlockPos(shaftX - 3, vaultY + 1, shaftZ - 2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        place(level, new BlockPos(shaftX + 3, vaultY + 1, shaftZ - 2), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        place(level, new BlockPos(shaftX - 3, vaultY + 1, shaftZ + 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 3);
        place(level, new BlockPos(shaftX + 3, vaultY + 1, shaftZ + 2), Blocks.REDSTONE_TORCH.defaultBlockState(), 3);

        BlockPos keyChest = new BlockPos(shaftX + 3, vaultY + 1, shaftZ + 1);
        place(level, keyChest, Blocks.CHEST.defaultBlockState(), 3);
        afterPlacement(() -> {
            if (level.getBlockEntity(keyChest) instanceof Container chest)
                chest.setItem(0, new ItemStack(ModItems.LAUNCH_KEY.get()));
        });
        placeTerminal(level, new BlockPos(shaftX - 3, vaultY + 1, shaftZ - 1),
            "VAULT 872 — RESTRICTED",
            "UNDERGROUND RESEARCH VAULT\n\nThe launch authorization key has been secured here.\nOnly the surface rocket console accepts it.\n\nIf you found this room, the evacuation plan is still possible. Return to the launch site.");
    }

    private static void placeTerminal(ServerLevel level, BlockPos pos, String title, String text) {
        place(level, pos, Blocks.LECTERN.defaultBlockState()
            .setValue(LecternBlock.FACING, Direction.SOUTH), 3);
        afterPlacement(() -> {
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
        });
    }
}
