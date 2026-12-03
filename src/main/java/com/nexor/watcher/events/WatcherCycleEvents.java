package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Controls the Watcher's short visual appearances and the longer pursuit event.
 * All timers use server game ticks (20 ticks = approximately one real second).
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class WatcherCycleEvents {
    private static final String NEXT_SIGHTING = "nexor_next_sighting";
    private static final String NEXT_HUNT = "nexor_next_hunt";
    private static final String HUNT_UNTIL = "nexor_hunt_until";
    private static final String ENTITY_REMOVE_AT = "nexor_remove_at";

    private static final long ONE_MINUTE = 20L * 60L;
    private static final long HUNT_MIN = 20L * 60L * 6L;
    private static final long HUNT_MAX = 20L * 60L * 7L;
    private static final long HUNT_DURATION = 20L * 60L * 10L;
    private static final long SIGHTING_DURATION = 20L * 12L;

    private WatcherCycleEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return;

        long now = level.getGameTime();
        var data = player.getPersistentData();

        if (!data.contains(NEXT_SIGHTING)) data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
        if (!data.contains(NEXT_HUNT)) {
            data.putLong(NEXT_HUNT, now + HUNT_MIN + level.random.nextInt((int) (HUNT_MAX - HUNT_MIN + 1)));
        }

        long huntUntil = data.getLong(HUNT_UNTIL);
        if (huntUntil > 0L && now >= huntUntil) {
            data.remove(HUNT_UNTIL);
            // The sudden darkness ends as abruptly as it began.
            level.setDayTime(0L);
            removeTaggedWatchers(level);
            data.putLong(NEXT_HUNT, now + HUNT_MIN + level.random.nextInt((int) (HUNT_MAX - HUNT_MIN + 1)));
        }

        if (data.getLong(HUNT_UNTIL) == 0L && now >= data.getLong(NEXT_HUNT)) {
            startHunt(level, player, now);
            data.putLong(HUNT_UNTIL, now + HUNT_DURATION);
            data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
            return;
        }

        // Brief, non-attacking sightings: always placed ahead and slightly to one side
        // of the player's current view, then removed after a short glimpse.
        if (data.getLong(HUNT_UNTIL) == 0L && now >= data.getLong(NEXT_SIGHTING)) {
            spawnSighting(level, player, now);
            data.putLong(NEXT_SIGHTING, now + ONE_MINUTE);
        }
    }

    public static void spawnIntroSighting(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        spawnSighting(level, player, level.getGameTime());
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
        watcher.getPersistentData().putBoolean("nexor_sighting", true);
        watcher.getPersistentData().putLong(ENTITY_REMOVE_AT, now + SIGHTING_DURATION);
        level.addFreshEntity(watcher);
    }

    private static void startHunt(ServerLevel level, ServerPlayer player, long now) {
        level.setDayTime(13000L); // sudden night
        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;

        double yaw = Math.toRadians(player.getYRot());
        double x = player.getX() + Math.sin(yaw) * 12.0D;
        double z = player.getZ() - Math.cos(yaw) * 12.0D;
        watcher.moveTo(x, player.getY(), z, player.getYRot(), 0.0F);
        watcher.setNoAi(false);
        watcher.setTarget(player);
        watcher.getPersistentData().putLong(ENTITY_REMOVE_AT, now + HUNT_DURATION);
        level.addFreshEntity(watcher);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
            "§4ВНИМАНИЕ: НАЧАЛАСЬ НОЧНАЯ ПОГОНЯ. ПРОДЕРЖИТЕСЬ 10 МИНУТ."), true);
    }

    @SubscribeEvent
    public static void onWatcherTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof WatcherEntity watcher) || watcher.level().isClientSide) return;
        long removeAt = watcher.getPersistentData().getLong(ENTITY_REMOVE_AT);
        if (watcher.getPersistentData().getBoolean("nexor_sighting")) {
            for (ServerPlayer player : ((ServerLevel) watcher.level()).players()) {
                if (watcher.distanceToSqr(player) <= 9.0D) { watcher.discard(); return; }
            }
        }
        if (removeAt > 0L && watcher.level().getGameTime() >= removeAt) watcher.discard();
    }

    private static void removeTaggedWatchers(ServerLevel level) {
        for (WatcherEntity watcher : level.getEntitiesOfClass(WatcherEntity.class,
                new net.minecraft.world.phys.AABB(-3.0E7D, level.getMinBuildHeight(),
                    -3.0E7D, 3.0E7D, level.getMaxBuildHeight(), 3.0E7D))) {
            if (watcher.getPersistentData().contains(ENTITY_REMOVE_AT)) watcher.discard();
        }
    }
}
