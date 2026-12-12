package com.nexor.watcher.events;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.block.LabAccessDoorBlock;
import com.nexor.watcher.block.LabGeneratorBlock;
import com.nexor.watcher.block.SignalRelayBlock;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.ArrayList;
import java.util.List;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID)
public final class GameplayEvents {
    private static final String LIVES_KEY = "nexor_watcher_lives";
    private static final Map<ServerLevel, Long> NEXT_TIME_GLITCH = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_LAB_LOCK_EVENT = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_ELECTRICAL_FAULT = new WeakHashMap<>();
    private GameplayEvents() {}
    private static int getLives(Player p) {
        if (!p.getPersistentData().contains(LIVES_KEY)) p.getPersistentData().putInt(LIVES_KEY, 3);
        return p.getPersistentData().getInt(LIVES_KEY);
    }
        /**
     * NEXOR night freeze: ordinary mobs become completely still during the
     * overworld night. The Watcher is intentionally excluded so its hunt AI
     * remains active. Original no-AI state is preserved and restored at dawn.
     */
    @SubscribeEvent
    public static void freezeMobsAtNight(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        if (!(mob.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        if (mob instanceof WatcherEntity) return;

        var data = mob.getPersistentData();
        long time = Math.floorMod(level.getDayTime(), 24000L);
        boolean night = time >= 13000L && time < 23000L;

        if (night) {
            if (!data.getBoolean("nexor_night_freeze_active")) {
                data.putBoolean("nexor_night_freeze_original_no_ai", mob.isNoAi());
                data.putBoolean("nexor_night_freeze_active", true);
            }
            mob.setNoAi(true);
            mob.setTarget(null);
            mob.getNavigation().stop();
            mob.setDeltaMovement(Vec3.ZERO);
        } else if (data.getBoolean("nexor_night_freeze_active")) {
            mob.setNoAi(data.getBoolean("nexor_night_freeze_original_no_ai"));
            data.remove("nexor_night_freeze_original_no_ai");
            data.remove("nexor_night_freeze_active");
        }
    }

@SubscribeEvent public static void onWatcherHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof WatcherEntity) || !(e.getSource().getEntity() instanceof Player attacker)) return;
        if (attacker.getMainHandItem().is(ModItems.GOD_SWORD.get())) e.setAmount(e.getAmount() * 2.5F);
        else e.setAmount(0.0F);
    }
    @SubscribeEvent public static void addRareGodSwordLoot(LootTableLoadEvent e) {
        String path = e.getName().getPath();
        if (path.equals("chests/stronghold_corridor") || path.equals("chests/abandoned_mineshaft") || path.equals("chests/simple_dungeon")) {
            e.getTable().addPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(ModItems.GOD_SWORD.get())
                    .when(LootItemRandomChanceCondition.randomChance(0.008F))).build());
        }
    }
    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        int lives = getLives(e.getEntity());
        if (e.getEntity() instanceof ServerPlayer p) {
            ModNetwork.syncLives(p, lives);
            if (!p.getPersistentData().getBoolean("nexor_intro_sighting_done"))
                p.getPersistentData().putInt("nexor_first_sighting_timer", 1);
        }
    }
    @SubscribeEvent public static void onClone(PlayerEvent.Clone e) {
        e.getOriginal().reviveCaps();
        e.getEntity().getPersistentData().putInt(LIVES_KEY, getLives(e.getOriginal()));
        e.getOriginal().invalidateCaps();
    }

    private static void triggerDeathScreamer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        com.nexor.watcher.network.ModNetwork.showJumpscare(player, 32);
        double yaw = Math.toRadians(player.getYRot());
        WatcherEntity apparition = ModEntities.WATCHER.get().create(level);
        if (apparition != null) {
            apparition.moveTo(player.getX() - Math.sin(yaw) * 1.15D,
                player.getY() + 0.15D, player.getZ() + Math.cos(yaw) * 1.15D,
                player.getYRot() + 180.0F, player.getXRot());
            apparition.setNoAi(true);
            apparition.setInvulnerable(true);
            apparition.getPersistentData().putBoolean("nexor_sighting", true);
            apparition.getPersistentData().putLong("nexor_remove_at", level.getGameTime() + 28L);
            level.addFreshEntity(apparition);
        }
        level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_ROAR,
            net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.72F);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 28, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 28, 1, false, false, false));
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§4§lTHE WATCHER FOUND YOU"), true);
    }

    @SubscribeEvent public static void onPlayerDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        e.setCanceled(true);
        triggerDeathScreamer(p);
        int lives = Math.max(0, getLives(p) - 1);
        p.getPersistentData().putInt(LIVES_KEY, lives);
        ModNetwork.syncLives(p, lives);
        if (lives > 0) {
            p.setHealth(p.getMaxHealth());
            p.removeAllEffects();
            var spawn = p.serverLevel().getSharedSpawnPos();
            p.teleportTo(p.serverLevel(), spawn.getX()+0.5D, spawn.getY()+1.0D, spawn.getZ()+0.5D, p.getYRot(), p.getXRot());
        } else {
            p.setHealth(1.0F);
            p.setGameMode(GameType.SPECTATOR);
        }
    }
    @SubscribeEvent
    public static void onLaboratoryProblemCycle(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD || level.players().isEmpty()) return;
        long now = level.getGameTime();

        Long nextLock = NEXT_LAB_LOCK_EVENT.get(level);
        if (nextLock == null) {
            NEXT_LAB_LOCK_EVENT.put(level, now + 20L * 60L * 5L);
        } else if (now >= nextLock) {
            triggerLaboratoryLockFault(level);
            NEXT_LAB_LOCK_EVENT.put(level, now + 20L * 60L * 5L);
        }

        Long nextElectrical = NEXT_ELECTRICAL_FAULT.get(level);
        if (nextElectrical == null) {
            NEXT_ELECTRICAL_FAULT.put(level, now + 20L * 60L * 6L);
        } else if (now >= nextElectrical) {
            triggerElectricalFault(level);
            NEXT_ELECTRICAL_FAULT.put(level, now + 20L * 60L * 6L);
        }
    }

    private static boolean isLabDoor(BlockState state) {
        return state.is(ModBlocks.LAB_ACCESS_DOOR_1.get())
            || state.is(ModBlocks.LAB_ACCESS_DOOR_2.get())
            || state.is(ModBlocks.LAB_ACCESS_DOOR_3.get())
            || state.is(ModBlocks.LAB_CODE_DOOR.get());
    }

    private static void triggerLaboratoryLockFault(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            BlockPos center = player.blockPosition();
            for (int dx = -24; dx <= 24; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -24; dz <= 24; dz++) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        BlockState state = level.getBlockState(pos);
                        if (!isLabDoor(state) || state.getValue(LabAccessDoorBlock.OPEN) == false) continue;
                        BlockPos lower = isLabDoor(level.getBlockState(pos.below())) ? pos.below() : pos;
                        BlockState lowerState = level.getBlockState(lower);
                        level.setBlock(lower, lowerState.setValue(LabAccessDoorBlock.OPEN, false), 3);
                        BlockPos upper = lower.above();
                        BlockState upperState = level.getBlockState(upper);
                        if (isLabDoor(upperState))
                            level.setBlock(upper, upperState.setValue(LabAccessDoorBlock.OPEN, false), 3);
                        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE,
                            net.minecraft.sounds.SoundSource.BLOCKS, 0.9F, 0.75F);
                        player.displayClientMessage(Component.literal(state.is(ModBlocks.LAB_CODE_DOOR.get())
                            ? "§cАВАРИЙНАЯ БЛОКИРОВКА: КОДОВЫЙ ЗАМОК СБРОШЕН. НУЖНА ЗАПИСКА С КОДОМ 872."
                            : "§cАВАРИЙНАЯ БЛОКИРОВКА: КАРТОЧНЫЙ ЗАМОК ЗАКРЫТ. ПРОВЕРЬ УРОВЕНЬ ДОСТУПА."), true);
                        return;
                    }
                }
            }
        }
    }

    private static void triggerElectricalFault(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            BlockPos center = player.blockPosition();
            // First fault the active relay; if it is already down, the generator can fail next.
            for (int dx = -24; dx <= 24; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -24; dz <= 24; dz++) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        BlockState state = level.getBlockState(pos);
                        if (state.is(ModBlocks.SIGNAL_RELAY.get())
                                && state.getValue(SignalRelayBlock.ACTIVE)) {
                            level.setBlock(pos, state.setValue(SignalRelayBlock.ACTIVE, false), 3);
                            level.updateNeighborsAt(pos, ModBlocks.SIGNAL_RELAY.get());
                            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.55F);
                            player.displayClientMessage(Component.literal(
                                "§cАВАРИЯ ЭЛЕКТРОЩИТКА: РЕЛЕ ОТКЛЮЧЕНО. НАЙДИ ЕГО И ВОССТАНОВИ КОНТАКТЫ ОТВЁРТКОЙ."), true);
                            return;
                        }
                    }
                }
            }
            for (int dx = -24; dx <= 24; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -24; dz <= 24; dz++) {
                        BlockPos pos = center.offset(dx, dy, dz);
                        BlockState state = level.getBlockState(pos);
                        if (state.is(ModBlocks.LAB_GENERATOR.get())
                                && state.getValue(LabGeneratorBlock.ACTIVE)) {
                            level.setBlock(pos, state.setValue(LabGeneratorBlock.ACTIVE, false), 3);
                            level.updateNeighborsAt(pos, ModBlocks.LAB_GENERATOR.get());
                            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.55F);
                            player.displayClientMessage(Component.literal(
                                "§cАВАРИЯ ПИТАНИЯ: ГЕНЕРАТОР ОСТАНОВЛЕН. ПРОВЕРЬ ТОПЛИВНЫЙ МОДУЛЬ И ПЕРЕЗАПУСТИ ЕГО."), true);
                            return;
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent public static void onOverworldTimeGlitch(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;
        long now = level.getGameTime();
        Long next = NEXT_TIME_GLITCH.get(level);
        if (next == null) {
            NEXT_TIME_GLITCH.put(level, now + 20L * (8L * 60L + level.random.nextInt(7 * 60)));
            return;
        }
        if (now < next) return;

        // Rare time distortions: most of the time the normal day/night cycle remains untouched.
        if (level.random.nextFloat() < 0.28F) {
            long current = level.getDayTime() % 24000L;
            boolean night = current >= 13000L && current < 23000L;
            long dayStart = level.getDayTime() - current;
            level.setDayTime(dayStart + (night ? 1000L : 14000L));
            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    night ? "§eВРЕМЯ РЕЗКО СДВИНУЛОСЬ... НАСТУПИЛО УТРО." :
                            "§4ВРЕМЯ ИСКАЖЕНО... НАСТУПИЛА НОЧЬ."), true);
            }
        }
        NEXT_TIME_GLITCH.put(level, now + 20L * (10L * 60L + level.random.nextInt(9 * 60)));
    }

    @SubscribeEvent public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.level().isClientSide) return;
        Player p = e.player;
        String cassetteText = p.getPersistentData().getString("nexor_cassette_transcript");
        if (!cassetteText.isEmpty() && p.level().getGameTime() >= p.getPersistentData().getLong("nexor_cassette_next")) {
            String[] lines = cassetteText.split("\\n");
            int index = p.getPersistentData().getInt("nexor_cassette_index");
            if (index < lines.length) {
                p.displayClientMessage(net.minecraft.network.chat.Component.literal("§7" + lines[index]), true);
                p.getPersistentData().putInt("nexor_cassette_index", index + 1);
                p.getPersistentData().putLong("nexor_cassette_next", p.level().getGameTime() + 60L);
            } else {
                p.getPersistentData().remove("nexor_cassette_transcript");
                p.getPersistentData().remove("nexor_cassette_index");
                p.getPersistentData().remove("nexor_cassette_next");
            }
        }
        int firstSightingTimer = p.getPersistentData().getInt("nexor_first_sighting_timer");
        if (firstSightingTimer > 0 && p instanceof ServerPlayer serverPlayer) {
            firstSightingTimer++;
            p.getPersistentData().putInt("nexor_first_sighting_timer", firstSightingTimer);
            if (firstSightingTimer >= 60) {
                WatcherCycleEvents.spawnIntroSighting(serverPlayer);
                p.getPersistentData().putBoolean("nexor_intro_sighting_done", true);
                p.getPersistentData().remove("nexor_first_sighting_timer");
            }
        }

    }
    @SubscribeEvent public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Mob mob) || mob instanceof WatcherEntity || mob.level().isClientSide) return;
        long t = mob.level().getDayTime() % 24000L;
        mob.setNoAi(t >= 13000L && t < 23000L);
    }
}