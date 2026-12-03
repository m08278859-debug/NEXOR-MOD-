package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The world alternates between a short day and night every two real-time minutes.
 * Nightfall also starts a quiet, eerie Minecraft music-disc track for nearby players.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class UnstableDayNightCycle {
    private static final long PHASE_LENGTH_TICKS = 2L * 60L * 20L;

    private UnstableDayNightCycle() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        if (level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        }

        long gameTime = level.getGameTime();
        if (gameTime > 0L && gameTime % PHASE_LENGTH_TICKS == 0L) {
            boolean night = ((gameTime / PHASE_LENGTH_TICKS) % 2L) == 1L;
            level.setDayTime(night ? 13000L : 1000L);

            if (night) {
                SoundEvent score = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("minecraft:music_disc.5"));
                if (score != null) {
                    for (ServerPlayer player : level.players()) {
                        level.playSound(null, player.blockPosition(), score, SoundSource.RECORDS, 0.62F, 0.82F);
                    }
                }
            }
        }
    }
}
