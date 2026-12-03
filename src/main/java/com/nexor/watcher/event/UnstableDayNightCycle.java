package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The world alternates between a short day and night every two real-time minutes.
 * The normal daylight cycle is disabled so the horror schedule stays predictable.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class UnstableDayNightCycle {
    private static final long PHASE_LENGTH_TICKS = 2L * 60L * 20L;

    private UnstableDayNightCycle() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        long gameTime = level.getGameTime();
        if (gameTime == 1L) {
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        }
        if (gameTime > 0L && gameTime % PHASE_LENGTH_TICKS == 0L) {
            level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
            boolean night = ((gameTime / PHASE_LENGTH_TICKS) % 2L) == 1L;
            level.setDayTime(night ? 13000L : 1000L);
        }
    }
}
