package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Randomized horror cycle: a sudden ten-minute night hunt, followed by a
 * randomized six-to-seven-minute calm period. Daylight is controlled here
 * so vanilla time cannot shorten the chase.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class UnstableDayNightCycle {
    private static final String DATA_ID = "nexorwatcher_hunt_cycle_v2";
    private static final long NIGHT_LENGTH = 10L * 60L * 20L;
    private static final long MIN_GAP = 6L * 60L * 20L;
    private static final long GAP_VARIANCE = 60L * 20L;

    private UnstableDayNightCycle() {}

    private static final class CycleData extends SavedData {
        private boolean initialized;
        private long nextNightAt;
        private long nightEndsAt;

        private CycleData() {}
        private CycleData(CompoundTag tag) {
            initialized = tag.getBoolean("initialized");
            nextNightAt = tag.getLong("nextNightAt");
            nightEndsAt = tag.getLong("nightEndsAt");
        }
        static CycleData load(CompoundTag tag) { return new CycleData(tag); }

        @Override public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("initialized", initialized);
            tag.putLong("nextNightAt", nextNightAt);
            tag.putLong("nightEndsAt", nightEndsAt);
            return tag;
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) return;

        if (level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        }

        CycleData data = level.getDataStorage()
                .computeIfAbsent(CycleData::load, CycleData::new, DATA_ID);
        long now = level.getGameTime();

        if (!data.initialized) {
            data.initialized = true;
            data.nextNightAt = now + MIN_GAP + level.random.nextInt((int) GAP_VARIANCE + 1);
            level.setDayTime(1000L);
            data.setDirty();
            return;
        }

        if (data.nightEndsAt > 0L) {
            if (now >= data.nightEndsAt) {
                level.setDayTime(1000L);
                data.nightEndsAt = 0L;
                data.nextNightAt = now + MIN_GAP + level.random.nextInt((int) GAP_VARIANCE + 1);
                data.setDirty();
            }
            return;
        }

        if (now >= data.nextNightAt) {
            level.setDayTime(13000L);
            data.nightEndsAt = now + NIGHT_LENGTH;
            data.setDirty();

            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "§4§lТРЕВОГА: НАЧАЛАСЬ НОЧНАЯ ФАЗА. НЕ ОСТАНАВЛИВАЙСЯ."), true);
                level.playSound(null, player.blockPosition(), ModSounds.FACILITY_ALARM.get(),
                        SoundSource.AMBIENT, 0.9F, 0.78F);
                ensureNightChaser(level, player);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.serverLevel().dimension() != Level.OVERWORLD) return;

        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        long last = player.getPersistentData().getLong("nexor_last_sighting");
        if (last == 0L) {
            player.getPersistentData().putLong("nexor_last_sighting", now);
            return;
        }

        boolean night = level.getDayTime() % 24000L >= 13000L;
        if (!night && now - last >= 1200L) {
            player.getPersistentData().putLong("nexor_last_sighting", now);
            spawnBriefSighting(level, player);
        }
    }

    @SubscribeEvent
    public static void onWatcherTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof WatcherEntity watcher) || watcher.level().isClientSide) return;
        if (!watcher.getPersistentData().getBoolean("nexor_brief_sighting")) return;
        long expires = watcher.getPersistentData().getLong("nexor_sighting_expires");
        if (watcher.level().getGameTime() >= expires) watcher.discard();
    }

    private static void spawnBriefSighting(ServerLevel level, ServerPlayer player) {
        var existing = level.getEntitiesOfClass(WatcherEntity.class, player.getBoundingBox().inflate(40.0D),
                w -> w.belongsTo(player) && w.getPersistentData().getBoolean("nexor_brief_sighting"));
        if (!existing.isEmpty()) return;

        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double side = player.getRandom().nextBoolean() ? 2.5D : -2.5D;
        double distance = 8.0D + player.getRandom().nextDouble() * 3.0D;
        double x = player.getX() + forwardX * distance + Math.cos(yaw) * side;
        double z = player.getZ() + forwardZ * distance + Math.sin(yaw) * side;
        int bx = net.minecraft.util.Mth.floor(x);
        int bz = net.minecraft.util.Mth.floor(z);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);

        BlockPos feet = new BlockPos(bx, y, bz);
        if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) return;

        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;
        watcher.setOwner(player);
        watcher.moveTo(bx + 0.5D, y, bz + 0.5D, player.getYRot() + 180.0F, 0.0F);
        watcher.getPersistentData().putBoolean("nexor_brief_sighting", true);
        watcher.getPersistentData().putLong("nexor_sighting_expires", level.getGameTime() + 80L);
        level.addFreshEntity(watcher);
        level.playSound(null, player.blockPosition(), ModSounds.WATCHER_AMBIENCE.get(),
                SoundSource.AMBIENT, 0.75F, 0.72F);
    }

    private static void ensureNightChaser(ServerLevel level, ServerPlayer player) {
        var existing = level.getEntitiesOfClass(WatcherEntity.class, player.getBoundingBox().inflate(96.0D),
                w -> w.belongsTo(player) && !w.getPersistentData().getBoolean("nexor_brief_sighting"));
        if (!existing.isEmpty()) return;

        double yaw = Math.toRadians(player.getYRot());
        double x = player.getX() - (-Math.sin(yaw)) * 14.0D;
        double z = player.getZ() - Math.cos(yaw) * 14.0D;
        int bx = net.minecraft.util.Mth.floor(x);
        int bz = net.minecraft.util.Mth.floor(z);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        WatcherEntity watcher = ModEntities.WATCHER.get().create(level);
        if (watcher == null) return;
        watcher.setOwner(player);
        watcher.moveTo(bx + 0.5D, y, bz + 0.5D, player.getYRot(), 0.0F);
        level.addFreshEntity(watcher);
    }
}
