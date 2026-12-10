package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.item.OxygenCanisterItem;
import com.nexor.watcher.item.SpaceNavigatorItem;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.DustParticleOptions;
import org.joml.Vector3f;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SpaceProgramEvents {
    private static final String STAGE = "nexor_space_program_stage";
    private static final String SCENE_TIMER = "nexor_laser_scene_timer";
    private SpaceProgramEvents() {}

    @SubscribeEvent
    public static void onRocketConsoleUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        BlockPos spawn = level.getSharedSpawnPos();
        int x = spawn.getX() + 52;
        int z = spawn.getZ() + 5;
        int approxY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX() + 52, spawn.getZ());
        BlockPos console = null;
        for (int dy = -20; dy <= 20; dy++) {
            BlockPos candidate = new BlockPos(x, approxY + dy, z);
            if (level.getBlockState(candidate).is(Blocks.LECTERN)) { console = candidate; break; }
        }
        if (console == null || !event.getPos().equals(console)) return;
        event.setCanceled(true);
        advanceRocketConsole(player, level, console);
    }

    @SubscribeEvent
    public static void onRocketBoard(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;
        var clicked = level.getBlockState(event.getPos());
        if (!clicked.is(ModBlocks.ROCKET_HULL.get())
                && !clicked.is(ModBlocks.ROCKET_ENGINE_BLOCK.get())
                && !clicked.is(ModBlocks.ROCKET_FIN_BLOCK.get())) return;
        event.setCanceled(true);
        if (player.getPersistentData().getInt(STAGE) < 1) {
            message(player, "СНАЧАЛА СОБЕРИ РАКЕТУ НА ПУЛЬТЕ УПРАВЛЕНИЯ.");
            return;
        }
        if (player.getVehicle() != null) return;
        BlockPos spawn = level.getSharedSpawnPos();
        int rocketX = spawn.getX() + 52;
        int rocketZ = spawn.getZ();
        int padY = findLaunchPadY(level, rocketX, rocketZ);
        if (padY < 0) {
            message(player, "СТАРТОВАЯ ПЛОЩАДКА НЕ НАЙДЕНА.");
            return;
        }
        var bounds = new net.minecraft.world.phys.AABB(
            rocketX - 8.0D, padY - 2.0D, rocketZ - 8.0D,
            rocketX + 8.0D, padY + 18.0D, rocketZ + 8.0D);
        SpaceShuttleEntity vehicle = level.getEntitiesOfClass(SpaceShuttleEntity.class, bounds)
            .stream().findFirst().orElse(null);
        boolean created = false;
        if (vehicle == null) {
            vehicle = ModEntities.SPACE_SHUTTLE.get().create(level);
            if (vehicle == null) return;
            vehicle.moveTo(rocketX + 0.5D, padY + 1.0D, rocketZ + 0.5D, player.getYRot(), 0.0F);
            vehicle.setInvisible(true);
            level.addFreshEntity(vehicle);
            created = true;
        }
        if (!player.startRiding(vehicle, true)) {
            if (created) vehicle.discard();
            message(player, "НЕ УДАЛОСЬ ЗАЙТИ В КАБИНУ РАКЕТЫ.");
            return;
        }
        vehicle.setInvisible(false);
        clearBlockRocket(level, rocketX, padY, rocketZ);
        message(player, "ТЫ В КАБИНЕ. ОТКРОЙ ПАНЕЛЬ УПРАВЛЕНИЯ ДЛЯ ПРЕДПОЛЁТНОЙ ПРОВЕРКИ.");
    }

    @SubscribeEvent
    public static void onRocketPanelButton(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD
                || !level.getBlockState(event.getPos()).is(Blocks.STONE_BUTTON)) return;
        BlockPos spawn = level.getSharedSpawnPos();
        int rocketX = spawn.getX() + 52;
        int rocketZ = spawn.getZ();
        int padY = findLaunchPadY(level, rocketX, rocketZ);
        if (padY < 0) return;
        BlockPos buttonBase = new BlockPos(rocketX + 2, padY + 1, rocketZ + 5);
        int requestedStage = -1;
        for (int i = 0; i < 3; i++) {
            if (event.getPos().equals(buttonBase.above(i))) { requestedStage = i; break; }
        }
        if (requestedStage < 0) return;
        event.setCanceled(true);
        int currentStage = player.getPersistentData().getInt(STAGE);
        if (currentStage != requestedStage) {
            message(player, requestedStage == 0
                ? "ЭТА КНОПКА ЗАПУСКАЕТ МОНТАЖ. СНАЧАЛА ВЫПОЛНИ ПРЕДЫДУЩИЙ ЭТАП."
                : requestedStage == 1
                    ? "АВТОРИЗАЦИЯ ДОСТУПНА ПОСЛЕ УСТАНОВКИ ДВИГАТЕЛЯ И СТАБИЛИЗАТОРОВ."
                    : "КНОПКА ЗАПУСКА ЗАБЛОКИРОВАНА: СНАЧАЛА НУЖНО ВВЕСТИ КЛЮЧ.");
            return;
        }
        advanceRocketConsole(player, level, new BlockPos(rocketX, padY + 1, rocketZ + 5));
    }

    private static void advanceRocketConsole(ServerPlayer player, ServerLevel level, BlockPos console) {
        BlockPos spawn = level.getSharedSpawnPos();
        int stage = player.getPersistentData().getInt(STAGE);
        if (stage == 0) {
            if (countItem(player, ModItems.FUEL_CELL.get()) < 3
                    || countItem(player, ModItems.ROCKET_ENGINE.get()) < 1
                    || countItem(player, ModItems.ROCKET_FINS.get()) < 4) {
                message(player, "СБОРКА НЕ ЗАВЕРШЕНА: НУЖНЫ 3 ТОПЛИВНЫХ МОДУЛЯ, 1 ДВИГАТЕЛЬ И 4 СТАБИЛИЗАТОРА.");
                return;
            }
            // Verify the actual in-world hull before consuming the player's components.
            int rocketX = spawn.getX() + 52;
            int rocketZ = spawn.getZ();
            int rocketY = findLaunchPadY(level, rocketX, rocketZ);
            if (rocketY < 0) { message(player, "СТАРТОВАЯ ПЛОЩАДКА НЕ НАЙДЕНА."); return; }
            int hullPieces = 0;
            for (int dy = 1; dy <= 8; dy++) for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    if (level.getBlockState(new BlockPos(rocketX + dx, rocketY + dy, rocketZ + dz)).is(ModBlocks.ROCKET_HULL.get()))
                        hullPieces++;
            if (level.getBlockState(new BlockPos(rocketX, rocketY + 9, rocketZ)).is(ModBlocks.ROCKET_HULL.get())) hullPieces++;
            if (hullPieces < 64) { message(player, "КОРПУС РАКЕТЫ НЕПОЛНЫЙ: НЕ ХВАТАЕТ СЕКЦИЙ ОБШИВКИ."); return; }
            if (!consume(player, ModItems.FUEL_CELL.get(), 3)
                    || !consume(player, ModItems.ROCKET_ENGINE.get(), 1)
                    || !consume(player, ModItems.ROCKET_FINS.get(), 4)) {
                message(player, "ОШИБКА МОНТАЖА: ПРОВЕРЬ КОМПЛЕКТ ДЕТАЛЕЙ.");
                return;
            }
            // Physically install the engine and four stabilizer blocks around the hull.
            level.setBlock(new BlockPos(rocketX, rocketY + 1, rocketZ),
                ModBlocks.ROCKET_ENGINE_BLOCK.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(rocketX - 2, rocketY + 1, rocketZ),
                ModBlocks.ROCKET_FIN_BLOCK.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(rocketX + 2, rocketY + 1, rocketZ),
                ModBlocks.ROCKET_FIN_BLOCK.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(rocketX, rocketY + 1, rocketZ - 2),
                ModBlocks.ROCKET_FIN_BLOCK.get().defaultBlockState(), 3);
            level.setBlock(new BlockPos(rocketX, rocketY + 1, rocketZ + 2),
                ModBlocks.ROCKET_FIN_BLOCK.get().defaultBlockState(), 3);
            player.getPersistentData().putInt(STAGE, 1);
            message(player, "ДВИГАТЕЛЬ, СТАБИЛИЗАТОРЫ И ТОПЛИВО УСТАНОВЛЕНЫ. ТЕПЕРЬ НУЖЕН КЛЮЧ ЗАПУСКА.");
        } else if (stage == 1) {
            if (!consume(player, ModItems.LAUNCH_KEY.get(), 1)) {
                message(player, "ДОСТУП ЗАКРЫТ. НАЙДИ КЛЮЧ ЗАПУСКА В КОМПЛЕКСЕ."); return;
            }
            player.getPersistentData().putInt(STAGE, 2);
            message(player, "АВТОРИЗАЦИЯ ПРИНЯТА. КОНСОЛЬ ГОТОВА К ПРЕДПУСКОВОЙ ПРОВЕРКЕ.");
        } else if (stage == 2) {
            if (player.getPersistentData().getInt("nexor_rocket_countdown") > 0 || player.getPersistentData().getInt("nexor_rocket_flight") > 0) { message(player, "ЗАПУСК УЖЕ ВЫПОЛНЯЕТСЯ."); return; }
            int rocketX = spawn.getX() + 52;
            int rocketZ = spawn.getZ();
            int rocketY = findLaunchPadY(level, rocketX, rocketZ);
            if (rocketY < 0 || !isAssembledRocket(level, rocketX, rocketY, rocketZ)) {
                message(player, "ПРЕДПОЛЁТНАЯ ПРОВЕРКА: КОРПУС, ДВИГАТЕЛЬ И 4 СТАБИЛИЗАТОРА ДОЛЖНЫ БЫТЬ УСТАНОВЛЕНЫ.");
                return;
            }
            if (player.getPersistentData().getInt(OxygenCanisterItem.OXYGEN_KEY) <= 0) {
                message(player, "ПРЕДПОЛЁТНАЯ ПРОВЕРКА: ПОДКЛЮЧИ КИСЛОРОДНЫЙ БАЛЛОН ПЕРЕД СТАРТОМ.");
                return;
            }
            if (player.getVehicle() != null) {
                message(player, "ПЕРЕД ЗАПУСКОМ ОСВОБОДИ ТЕКУЩЕЕ МЕСТО.");
                return;
            }
            player.getPersistentData().putInt("nexor_rocket_base_y", rocketY);
            player.getPersistentData().putInt("nexor_rocket_countdown", 100);
            message(player, "ПРЕДПУСКОВАЯ ПРОВЕРКА ЗАВЕРШЕНА. ЗАПУСК ЧЕРЕЗ 5 СЕКУНД!");
            level.playSound(null, console, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.BLOCKS, 1.0F, 0.8F);
        } else {
            message(player, "РАКЕТА УЖЕ ЗАПУЩЕНА. ИДИ В СТЕКЛЯННУЮ КОМНАТУ НАБЛЮДЕНИЯ.");
        }
    }

    @SubscribeEvent
    public static void onLaserButton(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || !level.getBlockState(event.getPos()).is(Blocks.STONE_BUTTON)) return;
        BlockPos spawn = level.getSharedSpawnPos();
        int bx = spawn.getX() + 66;
        int bz = spawn.getZ() + 6;
        int launchBaseY = findLaunchPadY(level, spawn.getX() + 52, spawn.getZ());
        if (launchBaseY < 0) return;
        int by = launchBaseY + 2;
        BlockPos originalControl = new BlockPos(bx, by, bz);
        BlockPos orbitalCenter = new BlockPos(spawn.getX() + 120, 220, spawn.getZ() + 120);
        BlockPos orbitalControl = orbitalCenter.offset(1, 1, 1);
        if (!event.getPos().equals(originalControl) && !event.getPos().equals(orbitalControl)) return;
        event.setCanceled(true);
        if (player.getPersistentData().getInt(STAGE) < 3) {
            message(player, "ОРБИТАЛЬНЫЙ ЛАЗЕР ЗАБЛОКИРОВАН. СНАЧАЛА ЗАПУСТИ РАКЕТУ.");
            return;
        }
        if (player.getPersistentData().getInt(SCENE_TIMER) > 0) return;
        if (!consume(player, ModItems.LASER_CORE.get(), 1)) {
            message(player, "НУЖНО ЯДРО ОРБИТАЛЬНОГО ЛАЗЕРА.");
            return;
        }
        player.getPersistentData().putInt(STAGE, 4);
        player.getPersistentData().putInt(SCENE_TIMER, 1);
        message(player, "ПРОТОКОЛ ОРБИТАЛЬНОГО ЛАЗЕРА ЗАПУЩЕН. СМОТРИ В ОКНО.");
        level.playSound(null, event.getPos(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0F, 0.55F);
    }

    @SubscribeEvent
    public static void onRocketCountdown(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        int timer = player.getPersistentData().getInt("nexor_rocket_countdown");
        if (timer > 0) {
            timer--;
            player.getPersistentData().putInt("nexor_rocket_countdown", timer);
            ServerLevel level = player.serverLevel();
            if (timer <= 80 && timer % 4 == 0) {
                BlockPos launch = new BlockPos(player.serverLevel().getSharedSpawnPos().getX() + 52,
                    player.getPersistentData().getInt("nexor_rocket_base_y") + 1,
                    player.serverLevel().getSharedSpawnPos().getZ());
                level.sendParticles(ParticleTypes.FLAME, launch.getX() + 0.5D, launch.getY() - 0.2D,
                    launch.getZ() + 0.5D, 8, 0.45D, 0.15D, 0.45D, 0.025D);
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, launch.getX() + 0.5D, launch.getY() - 0.2D,
                    launch.getZ() + 0.5D, 5, 0.55D, 0.2D, 0.55D, 0.01D);
            }
            if (timer == 80 || timer == 60 || timer == 40 || timer == 20 || timer == 0) {
                message(player, timer == 0 ? "ЗАПУСК! ДВИГАТЕЛИ НА ПОЛНУЮ МОЩНОСТЬ..." : "ОБРАТНЫЙ ОТСЧЁТ: " + (timer / 20) + "...");
            }
            if (timer == 0) {
                if (player.getVehicle() != null) {
                    player.getPersistentData().putInt("nexor_rocket_countdown", 0);
                    message(player, "ПОСАДКА ОТМЕНЕНА: СНАЧАЛА ОСВОБОДИ ТЕКУЩЕЕ МЕСТО.");
                    return;
                }
                int rocketX = level.getSharedSpawnPos().getX() + 52;
                int rocketZ = level.getSharedSpawnPos().getZ();
                int rocketY = player.getPersistentData().getInt("nexor_rocket_base_y");
                var vehicleBounds = new net.minecraft.world.phys.AABB(
                    rocketX - 8.0D, rocketY - 2.0D, rocketZ - 8.0D,
                    rocketX + 8.0D, rocketY + 18.0D, rocketZ + 8.0D);
                SpaceShuttleEntity launchVehicle = level.getEntitiesOfClass(
                    SpaceShuttleEntity.class, vehicleBounds).stream().findFirst().orElse(null);
                boolean createdForLaunch = false;
                if (launchVehicle == null) {
                    launchVehicle = ModEntities.SPACE_SHUTTLE.get().create(level);
                    if (launchVehicle == null) {
                        player.getPersistentData().putInt("nexor_rocket_countdown", 0);
                        message(player, "ОШИБКА СИСТЕМЫ: НЕ УДАЛОСЬ СОЗДАТЬ КОРАБЛЬ.");
                        return;
                    }
                    launchVehicle.moveTo(rocketX + 0.5D, rocketY + 1.0D, rocketZ + 0.5D,
                        player.getYRot(), 0.0F);
                    level.addFreshEntity(launchVehicle);
                    createdForLaunch = true;
                }
                launchVehicle.setInvisible(false);
                if (!player.startRiding(launchVehicle, true)) {
                    if (createdForLaunch) launchVehicle.discard();
                    player.getPersistentData().putInt("nexor_rocket_countdown", 0);
                    message(player, "НЕ УДАЛОСЬ ЗАЙТИ В КАБИНУ. РАКЕТА ОСТАЛАСЬ НА ПЛОЩАДКЕ.");
                    return;
                }
                player.getPersistentData().putInt("nexor_rocket_vehicle_id", launchVehicle.getId());
                clearBlockRocket(level, rocketX, rocketY, rocketZ);
                launchVehicle.beginLaunchSequence();
                player.getPersistentData().putInt("nexor_rocket_flight", 200);
                BlockPos engine = BlockPos.containing(launchVehicle.getX(),
                    launchVehicle.getY() - 1.65D, launchVehicle.getZ());
                level.playSound(null, engine, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 2.4F, 0.55F);
            }
        }
        int flight = player.getPersistentData().getInt("nexor_rocket_flight");
        if (flight > 0) {
            flight--;
            player.getPersistentData().putInt("nexor_rocket_flight", flight);
            ServerLevel flightLevel = player.serverLevel();
            Entity launchEntity = flightLevel.getEntity(player.getPersistentData().getInt("nexor_rocket_vehicle_id"));
            if (!(launchEntity instanceof SpaceShuttleEntity launchVehicle)) {
                message(player, "ОШИБКА ПОЛЁТА: СВЯЗЬ С КОРАБЛЁМ ПОТЕРЯНА.");
                player.getPersistentData().putInt("nexor_rocket_flight", 0);
                return;
            }
            if (player.getVehicle() != launchVehicle) player.startRiding(launchVehicle, true);
            BlockPos engine = BlockPos.containing(launchVehicle.getX(),
                launchVehicle.getY() - 1.65D, launchVehicle.getZ());
            // Exhaust remains attached to the moving engine instead of the player watching from the pad.
            if (flight % 2 == 0) {
                flightLevel.sendParticles(ParticleTypes.FLAME, engine.getX() + 0.5D, engine.getY() - 0.25D,
                    engine.getZ() + 0.5D, 10, 0.42D, 0.12D, 0.42D, 0.045D);
                flightLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, engine.getX() + 0.5D, engine.getY() - 0.45D,
                    engine.getZ() + 0.5D, 6, 0.55D, 0.18D, 0.55D, 0.018D);
                flightLevel.sendParticles(ParticleTypes.CLOUD, engine.getX() + 0.5D, engine.getY() - 0.8D,
                    engine.getZ() + 0.5D, 3, 0.7D, 0.15D, 0.7D, 0.025D);
            }
            if (flight % 40 == 0) {
                float pitch = 0.58F + (200 - flight) / 500.0F;
                flightLevel.playSound(null, engine, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.BLOCKS, 1.7F, pitch);
            }
            if (flight == 0) {
                Entity finishEntity = flightLevel.getEntity(player.getPersistentData().getInt("nexor_rocket_vehicle_id"));
                if (finishEntity instanceof SpaceShuttleEntity finishVehicle) {
                    player.stopRiding();
                    finishVehicle.discard();
                }
                player.getPersistentData().putInt("nexor_rocket_vehicle_id", 0);
                player.getPersistentData().putInt(STAGE, 3);
                player.getInventory().add(new ItemStack(ModItems.LASER_CORE.get()));
                if (!player.getInventory().contains(new ItemStack(ModItems.WHITE_EYE.get())))
                    player.getInventory().add(new ItemStack(ModItems.WHITE_EYE.get()));
                BlockPos worldSpawn = player.serverLevel().getSharedSpawnPos();
                BlockPos orbitalCenter = new BlockPos(worldSpawn.getX() + 120, 220, worldSpawn.getZ() + 120);
                buildOrbitalArrivalModule(player.serverLevel(), orbitalCenter);
                player.teleportTo(player.serverLevel(), orbitalCenter.getX() + 0.5D,
                    orbitalCenter.getY() + 1.1D, orbitalCenter.getZ() + 0.5D,
                    player.getYRot(), player.getXRot());
                message(player, "ОРБИТА ДОСТИГНУТА. ТЫ В ГЕРМЕТИЧНОМ МОДУЛЕ NEXOR-01. СНАРУЖИ — ОТКРЫТЫЙ КОСМОС.");
            }
        }
        tickEndingDialogue(player);
        int scene = player.getPersistentData().getInt(SCENE_TIMER);
        if (scene <= 0) return;
        scene++;
        player.getPersistentData().putInt(SCENE_TIMER, scene);
        ServerLevel level = player.serverLevel();
        BlockPos spawn = level.getSharedSpawnPos();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX() + 52, spawn.getZ());
        int launchBaseY = findLaunchPadY(level, spawn.getX() + 52, spawn.getZ());
        if (launchBaseY < 0) launchBaseY = y - 10;
        double sx = spawn.getX() + 120.5D, sy = 226.0D, sz = spawn.getZ() + 120.5D;
        double tx = spawn.getX() - 12.0D, ty = launchBaseY + 25.0D, tz = spawn.getZ() + 6.0D;
        if (scene == 20 || scene == 40 || scene == 60)
            message(player, scene == 20 ? "СИСТЕМА: НАВЕДЕНИЕ..." : scene == 40 ? "ЦЕЛЬ ЗАХВАЧЕНА." : "ОРБИТАЛЬНЫЙ ЛАЗЕР: ОГОНЬ.");
        if (scene >= 60 && scene <= 145 && scene % 2 == 0) {
            // Dense red beam with a hot inner core and a softer crimson halo.
            DustParticleOptions laserCore = new DustParticleOptions(new Vector3f(1.0F, 0.025F, 0.015F), 2.4F);
            DustParticleOptions laserGlow = new DustParticleOptions(new Vector3f(0.72F, 0.0F, 0.01F), 1.55F);
            for (int i = 0; i <= 72; i++) {
                double f = i / 72.0D;
                double px = sx + (tx - sx) * f;
                double py = sy + (ty - sy) * f;
                double pz = sz + (tz - sz) * f;
                level.sendParticles(player, laserGlow, true, px, py, pz, 2, 0.035D, 0.035D, 0.035D, 0.0D);
                level.sendParticles(player, laserCore, true, px, py, pz, 1, 0.012D, 0.012D, 0.012D, 0.0D);
                if (i % 3 == 0) level.sendParticles(player, ParticleTypes.END_ROD, true, px, py, pz, 1, 0.025D, 0.025D, 0.025D, 0.0D);
            }
            level.sendParticles(player, ParticleTypes.ELECTRIC_SPARK, true, tx, ty, tz, 28, 1.8D, 1.8D, 1.8D, 0.12D);
            level.sendParticles(player, ParticleTypes.FLAME, true, tx, ty, tz, 18, 1.1D, 1.1D, 1.1D, 0.06D);
        }
        // The impact blooms into a visible expanding cloud before the display planet is removed.
        if (scene >= 146 && scene <= 166 && scene % 2 == 0) {
            int cx = spawn.getX() - 12, cy = launchBaseY + 25, cz = spawn.getZ() + 6;
            double radius = 1.0D + (scene - 146) * 0.34D;
            level.sendParticles(player, ParticleTypes.CLOUD, true, cx, cy, cz, 24,
                radius, radius * 0.7D, radius, 0.035D);
            level.sendParticles(player, ParticleTypes.SMOKE, true, cx, cy, cz, 12,
                radius * 0.65D, radius * 0.55D, radius * 0.65D, 0.018D);
            level.sendParticles(player, ParticleTypes.FLAME, true, cx, cy, cz, 8,
                radius * 0.45D, radius * 0.4D, radius * 0.45D, 0.025D);
        }
        // Remove the display Earth in small horizontal slices instead of thousands of
        // block updates in one server tick. This keeps the cinematic from freezing the world.
        if (scene >= 150 && scene <= 166) {
            int cx = spawn.getX() - 12, cy = launchBaseY + 25, cz = spawn.getZ() + 6;
            int dy = scene - 158;
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    if (dx * dx + dy * dy + dz * dz <= 64) {
                        level.setBlock(new BlockPos(cx + dx, cy + dy, cz + dz),
                            Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            if (scene == 150) {
                level.sendParticles(player, ParticleTypes.EXPLOSION_EMITTER, true, cx, cy, cz, 1, 0, 0, 0, 0);
                level.sendParticles(player, ParticleTypes.FLASH, true, cx, cy, cz, 30, 7, 7, 7, 0.2D);
                level.sendParticles(player, ParticleTypes.CLOUD, true, cx, cy, cz, 180, 9, 9, 9, 0.15D);
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.AMBIENT, 3.0F, 0.45F);
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 70, 0, false, false, false));
                player.displayClientMessage(Component.literal("§4§lЗЕМЛЯ УНИЧТОЖЕНА"), false);
                player.displayClientMessage(Component.literal("§5THE OTHER SIDE IS WATCHING YOU."), false);
            }
        }
        if (scene > 190) {
            player.getPersistentData().putInt(SCENE_TIMER, 0);
            player.getPersistentData().putBoolean("nexor_earth_destroyed_story", true);
            player.getPersistentData().putInt("nexor_ending_dialogue_tick", 1);
            var advancement = player.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(NexorWatcher.MODID, "destroy_parallel_earth"));
            if (advancement != null) player.getAdvancements().award(advancement, "earth_destroyed");
            player.displayClientMessage(Component.literal("§8§lРЕАЛЬНОСТЬ НЕРЕАЛЬНА"), false);
        }
    }

    private static int findLaunchPadY(ServerLevel level, int x, int z) {
        // The rocket tip raises the heightmap by ten blocks; locate the actual pad floor
        // instead of mistaking the top of the rocket for its launch-base Y coordinate.
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int offset = 0; offset <= 24; offset++) {
            int candidateY = top - offset;
            if (level.getBlockState(new BlockPos(x, candidateY, z)).is(Blocks.POLISHED_BLACKSTONE))
                return candidateY;
        }
        return -1;
    }

    private static boolean isAssembledRocket(ServerLevel level, int x, int y, int z) {
        // After the player boards, the full-size entity replaces the block-built shell.
        var vehicleBounds = new net.minecraft.world.phys.AABB(
            x - 8.0D, y - 2.0D, z - 8.0D, x + 8.0D, y + 18.0D, z + 8.0D);
        if (!level.getEntitiesOfClass(SpaceShuttleEntity.class, vehicleBounds).isEmpty()) return true;
        int hullPieces = 0;
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(new BlockPos(x + dx, y + dy, z + dz)).is(ModBlocks.ROCKET_HULL.get()))
                    hullPieces++;
            }
        }
        if (level.getBlockState(new BlockPos(x, y + 9, z)).is(ModBlocks.ROCKET_HULL.get())) hullPieces++;
        if (hullPieces < 63) return false; // one of the 64 hull positions is occupied by the installed engine.
        if (!level.getBlockState(new BlockPos(x, y + 1, z)).is(ModBlocks.ROCKET_ENGINE_BLOCK.get())) return false;
        return level.getBlockState(new BlockPos(x - 2, y + 1, z)).is(ModBlocks.ROCKET_FIN_BLOCK.get())
            && level.getBlockState(new BlockPos(x + 2, y + 1, z)).is(ModBlocks.ROCKET_FIN_BLOCK.get())
            && level.getBlockState(new BlockPos(x, y + 1, z - 2)).is(ModBlocks.ROCKET_FIN_BLOCK.get())
            && level.getBlockState(new BlockPos(x, y + 1, z + 2)).is(ModBlocks.ROCKET_FIN_BLOCK.get());
    }

    private static void buildOrbitalArrivalModule(ServerLevel level, BlockPos center) {
        // A sealed first-arrival habitat: solid deck, pressure walls, roof and collision-safe rails.
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            level.setBlock(center.offset(dx, 0, dz),
                (Math.abs(dx) == 8 || Math.abs(dz) == 8)
                    ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), 3);
            if (Math.abs(dx) == 8 || Math.abs(dz) == 8)
                level.setBlock(center.offset(dx, 1, dz), Blocks.IRON_BARS.defaultBlockState(), 3);
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 2;
            if (!wall) continue;
            for (int dy = 1; dy <= 4; dy++) {
                // Keep a two-block airlock opening on the south wall; the roof still seals the habitat.
                if (dz == 2 && dx == 0 && dy <= 2) continue;
                level.setBlock(center.offset(dx, dy, dz),
                    dy == 4 ? Blocks.IRON_BLOCK.defaultBlockState() : Blocks.TINTED_GLASS.defaultBlockState(), 3);
            }
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++)
            level.setBlock(center.offset(dx, 5, dz), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        level.setBlock(center.offset(0, 1, -1), Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
        level.setBlock(center.offset(1, 1, -1), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(center.offset(-1, 1, -1), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(2, 1, 1), Blocks.LECTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(1, 1, 1), Blocks.STONE_BUTTON.defaultBlockState()
            .setValue(ButtonBlock.FACE, AttachFace.FLOOR)
            .setValue(ButtonBlock.FACING, net.minecraft.core.Direction.SOUTH), 3);
        // Four blue solar wings are visible from the arrival windows.
        for (int side : new int[]{-1, 1}) for (int dz = -2; dz <= 2; dz++)
            for (int dx = 9; dx <= 13; dx++) {
                boolean frame = dx == 9 || dx == 13 || dz == -2 || dz == 2;
                level.setBlock(center.offset(side * dx, 0, dz),
                    frame ? Blocks.IRON_BLOCK.defaultBlockState() : ModBlocks.SOLAR_PANEL_SURFACE.get().defaultBlockState(), 3);
            }
        level.setBlock(center.offset(0, 6, 0), Blocks.END_ROD.defaultBlockState(), 3);
        level.setBlock(center.offset(-3, 2, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        level.setBlock(center.offset(3, 2, 0), Blocks.SEA_LANTERN.defaultBlockState(), 3);

        // Three compact meteorite outcrops make the first orbital survey a real activity.
        // They sit on the habitat deck, within the scanner's initial sample radius.
        buildAsteroidOutcrop(level, center, -6, -6, 0);
        buildAsteroidOutcrop(level, center, 6, -6, 1);
        buildAsteroidOutcrop(level, center, 0, 6, 2);
        buildAsteroidOutcrop(level, center, -6, 6, 3);
    }

    private static void buildAsteroidOutcrop(ServerLevel level, BlockPos center, int x, int z, int type) {
        level.setBlock(center.offset(x, 1, z), Blocks.BASALT.defaultBlockState(), 3);
        level.setBlock(center.offset(x + 1, 1, z), Blocks.TUFF.defaultBlockState(), 3);
        level.setBlock(center.offset(x - 1, 1, z), Blocks.TUFF.defaultBlockState(), 3);
        level.setBlock(center.offset(x, 1, z + 1), Blocks.CALCITE.defaultBlockState(), 3);
        level.setBlock(center.offset(x, 1, z - 1), Blocks.END_STONE.defaultBlockState(), 3);
        if (type == 0) {
            level.setBlock(center.offset(x, 2, z), Blocks.COPPER_ORE.defaultBlockState(), 3);
            level.setBlock(center.offset(x + 1, 2, z), Blocks.RAW_COPPER_BLOCK.defaultBlockState(), 3);
            level.setBlock(center.offset(x - 1, 2, z), Blocks.COPPER_ORE.defaultBlockState(), 3);
        } else if (type == 1) {
            level.setBlock(center.offset(x, 2, z), Blocks.IRON_ORE.defaultBlockState(), 3);
            level.setBlock(center.offset(x + 1, 2, z), Blocks.RAW_IRON_BLOCK.defaultBlockState(), 3);
            level.setBlock(center.offset(x - 1, 2, z), Blocks.IRON_ORE.defaultBlockState(), 3);
        } else if (type == 2) {
            level.setBlock(center.offset(x, 2, z), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
            level.setBlock(center.offset(x + 1, 2, z), Blocks.CALCITE.defaultBlockState(), 3);
            level.setBlock(center.offset(x - 1, 2, z), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
        } else {
            level.setBlock(center.offset(x, 2, z), Blocks.BLUE_ICE.defaultBlockState(), 3);
            level.setBlock(center.offset(x + 1, 2, z), Blocks.PACKED_ICE.defaultBlockState(), 3);
            level.setBlock(center.offset(x - 1, 2, z), Blocks.ICE.defaultBlockState(), 3);
        }
    }

    private static void tickEndingDialogue(ServerPlayer player) {
        int tick = player.getPersistentData().getInt("nexor_ending_dialogue_tick");
        if (tick <= 0) return;
        if (tick == 20) player.displayClientMessage(Component.literal("§7Доктор, подтверждены ли остальные реальности?"), false);
        else if (tick == 80) player.displayClientMessage(Component.literal("§fДа. Их несколько. Но только одна из них — исходная."), false);
        else if (tick == 150) player.displayClientMessage(Component.literal("§7Тогда почему пропал человек из исходной реальности?"), false);
        else if (tick == 220) player.displayClientMessage(Component.literal("§fПотому что он не исчез. Он перешёл на другую сторону."), false);
        else if (tick > 280) {
            player.getPersistentData().remove("nexor_ending_dialogue_tick");
            return;
        }
        player.getPersistentData().putInt("nexor_ending_dialogue_tick", tick + 1);
    }

    private static void clearBlockRocket(ServerLevel level, int x, int y, int z) {
        for (int dy = 1; dy <= 8; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
                    var state = level.getBlockState(pos);
                    if (state.is(ModBlocks.ROCKET_HULL.get()) || state.is(Blocks.RED_CONCRETE))
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        BlockPos tip = new BlockPos(x, y + 9, z);
        if (level.getBlockState(tip).is(ModBlocks.ROCKET_HULL.get())
                || level.getBlockState(tip).is(Blocks.POINTED_DRIPSTONE))
            level.setBlock(tip, Blocks.AIR.defaultBlockState(), 3);
        BlockPos engine = new BlockPos(x, y + 1, z);
        if (level.getBlockState(engine).is(ModBlocks.ROCKET_ENGINE_BLOCK.get()))
            level.setBlock(engine, Blocks.AIR.defaultBlockState(), 3);
        for (BlockPos fin : new BlockPos[] {
                new BlockPos(x - 2, y + 1, z), new BlockPos(x + 2, y + 1, z),
                new BlockPos(x, y + 1, z - 2), new BlockPos(x, y + 1, z + 2) }) {
            if (level.getBlockState(fin).is(ModBlocks.ROCKET_FIN_BLOCK.get()))
                level.setBlock(fin, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void liftRocket(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos spawn = level.getSharedSpawnPos();
        int x = spawn.getX() + 52;
        int z = spawn.getZ();
        int y = player.getPersistentData().getInt("nexor_rocket_base_y");
        for (int dy = 10; dy >= 1; dy--) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            BlockPos from = new BlockPos(x + dx, y + dy, z + dz);
            var state = level.getBlockState(from);
            if (!state.isAir()) {
                level.setBlock(from.above(), state, 3);
                level.setBlock(from, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        for (int[] offset : new int[][]{{-2,0},{2,0},{0,-2},{0,2}}) {
            BlockPos from = new BlockPos(x + offset[0], y + 1, z + offset[1]);
            var state = level.getBlockState(from);
            if (!state.isAir()) {
                level.setBlock(from.above(), state, 3);
                level.setBlock(from, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static int countItem(ServerPlayer player, Item item) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items)
            if (stack.is(item)) found += stack.getCount();
        return found;
    }

    private static boolean consume(ServerPlayer player, Item item, int amount) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        if (found < amount) return false;
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        return true;
    }
    private static void message(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal("§b[NEXOR SPACE PROGRAM] §f" + text), true);
    }
}