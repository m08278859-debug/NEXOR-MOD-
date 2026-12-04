package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class WatcherCycleEvents {
    private static final String NEXT_SIGHTING = "nexor_next_sighting";
    private static final String ENTITY_REMOVE_AT = "nexor_remove_at";
    private static final String NIGHT_FORM = "nexor_super_night_form";
    private static final String NEXT_PHANTOM = "nexor_next_phantom_scare";
    private static final long ONE_MINUTE = 20L * 60L;
    private static final long SIX_MINUTES = 20L * 60L * 6L;
    private static final long SIGHTING_DURATION = 20L * 12L;
    private static final Map<ServerLevel, Boolean> NIGHT_STATES = new WeakHashMap<>();
    private WatcherCycleEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return;
        long timeOfDay = level.getDayTime() % 24000L;
        boolean nightNow = timeOfDay >= 13000L && timeOfDay < 23000L;
        Boolean wasNight = NIGHT_STATES.put(level, nightNow);
        if (wasNight == null) {
            if (nightNow) beginNightForAllPlayers(level);
        } else if (!wasNight && nightNow) {
            beginNightForAllPlayers(level);
        } else if (wasNight && !nightNow) {
            endNightForAllPlayers(level);
        }
        long now = level.getGameTime();
        var data = player.getPersistentData();
        if (!data.contains(NEXT_PHANTOM)) data.putLong(NEXT_PHANTOM, now + SIX_MINUTES);
        if (now >= data.getLong(NEXT_PHANTOM)) {
            triggerPhantomScare(level, player);
            data.putLong(NEXT_PHANTOM, now + SIX_MINUTES);
        }
        if (!nightNow) {
            if (!data.contains(NEXT_SIGHTING)) data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
            if (now >= data.getLong(NEXT_SIGHTING)) {
                spawnSighting(level, player, now);
                data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
            }
        }
    }


    private static void triggerPhantomScare(ServerLevel level, ServerPlayer player) {
        // A harmless fake scare: brief screen effects, eerie sound and particles.
        // It never damages the player and runs on a six-minute per-player cooldown.
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 18, 0, false, false, false));
        player.displayClientMessage(Component.literal("§5§l...ТЕБЕ ПОКАЗАЛОСЬ."), true);
        level.playSound(player, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(),
            SoundSource.AMBIENT, 1.5F, 0.62F);
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0D,
            player.getZ(), 48, 0.8D, 0.9D, 0.8D, 0.12D);
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0D,
            player.getZ(), 18, 0.55D, 0.7D, 0.55D, 0.025D);
    }

    public static void spawnIntroSighting(ServerPlayer player) {
        spawnSighting(player.serverLevel(), player, player.serverLevel().getGameTime());
    }

    private static void beginNightForAllPlayers(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            boolean alreadyHunting = level.getEntitiesOfClass(WatcherEntity.class,
                player.getBoundingBox().inflate(192.0D),
                w -> w.getPersistentData().getBoolean(NIGHT_FORM)).stream().findAny().isPresent();
            if (alreadyHunting) continue;
            WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
            if (watcher == null) continue;
            double yaw = Math.toRadians(player.getYRot());
            double x = player.getX() + Math.sin(yaw) * 18.0D;
            double z = player.getZ() - Math.cos(yaw) * 18.0D;
            watcher.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
            watcher.setNoAi(false);
            watcher.setSuperForm(true);
            watcher.setTarget(player);
            watcher.getPersistentData().putBoolean(NIGHT_FORM, true);
            watcher.setCustomName(Component.literal("THE WATCHER — NIGHT FORM"));
            watcher.setCustomNameVisible(false);
            if (watcher.getAttribute(Attributes.MAX_HEALTH) != null) {
                watcher.getAttribute(Attributes.MAX_HEALTH).setBaseValue(220.0D);
                watcher.setHealth(220.0F);
            }
            if (watcher.getAttribute(Attributes.MOVEMENT_SPEED) != null)
                watcher.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.15D);
            if (watcher.getAttribute(Attributes.ATTACK_DAMAGE) != null)
                watcher.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0D);
            if (watcher.getAttribute(Attributes.FOLLOW_RANGE) != null)
                watcher.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(96.0D);
            if (watcher.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null)
                watcher.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.55D);
            level.addFreshEntity(watcher);
            player.displayClientMessage(Component.literal(
                "§4§lTHE WATCHER §c— ОН НАЧАЛ ОХОТУ. ИЩИ УКРЫТИЕ!"), true);
        }
    }

    private static void endNightForAllPlayers(ServerLevel level) {
        for (ServerPlayer player : level.players()) {
            for (WatcherEntity watcher : level.getEntitiesOfClass(
                    WatcherEntity.class, player.getBoundingBox().inflate(160.0D))) {
                if (watcher.getPersistentData().getBoolean(NIGHT_FORM)) watcher.discard();
            }
            player.displayClientMessage(Component.literal("§eРАССВЕТ... ПОГОНЯ ОКОНЧЕНА."), true);
        }
    }

    private static void spawnSighting(ServerLevel level, Player player, long now) {
        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;
        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double side = level.random.nextBoolean() ? 1.4D : -1.4D;
        double x = player.getX() + forwardX * 5.0D + Math.cos(yaw) * side;
        double z = player.getZ() + forwardZ * 5.0D + Math.sin(yaw) * side;
        watcher.moveTo(x, player.getY(), z, player.getYRot() + 180.0F, 0.0F);
        watcher.setNoAi(true);
        watcher.setInvulnerable(true);
        watcher.getPersistentData().putBoolean("nexor_sighting", true);
        watcher.getPersistentData().putLong(ENTITY_REMOVE_AT, now + SIGHTING_DURATION);
        level.addFreshEntity(watcher);
    }

    @SubscribeEvent
    public static void onWatcherTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof WatcherEntity watcher) || watcher.level().isClientSide) return;
        if (watcher.getPersistentData().getBoolean("nexor_sighting")) {
            long removeAt = watcher.getPersistentData().getLong(ENTITY_REMOVE_AT);
            if (removeAt > 0L && watcher.level().getGameTime() >= removeAt) watcher.discard();
            return;
        }
        if (watcher.getPersistentData().getBoolean(NIGHT_FORM)) {
            ServerLevel level = (ServerLevel) watcher.level();
            if (watcher.tickCount % 20 == 0) {
                LivingEntity current = watcher.getTarget();
                int hiddenTicks = watcher.getPersistentData().getInt("nexor_hidden_ticks");
                if (current != null && current.isAlive()) {
                    if (!watcher.hasLineOfSight(current)) hiddenTicks++; else hiddenTicks = 0;
                    watcher.getPersistentData().putInt("nexor_hidden_ticks", hiddenTicks);
                    // After losing sight for five seconds, the hunter gives the player a chance to hide.
                    if (hiddenTicks >= 100) {
                        watcher.setTarget(null);
                        watcher.getPersistentData().putInt("nexor_hidden_ticks", 0);
                    }
                }
                if (watcher.getTarget() == null) {
                    Player nearest = level.getNearestPlayer(watcher, 96.0D);
                    if (nearest != null && nearest.isAlive() && watcher.hasLineOfSight(nearest))
                        watcher.setTarget(nearest);
                }
            }
            if (watcher.tickCount % 5 == 0) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, watcher.getX(), watcher.getY() + 1.0D,
                    watcher.getZ(), 3, 0.45D, 0.65D, 0.45D, 0.015D);
                level.sendParticles(ParticleTypes.SMOKE, watcher.getX(), watcher.getY() + 0.7D,
                    watcher.getZ(), 2, 0.35D, 0.45D, 0.35D, 0.01D);
            }
        }
    }
}