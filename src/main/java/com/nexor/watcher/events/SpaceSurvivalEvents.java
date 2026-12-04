package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.OxygenCanisterItem;
import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SpaceSurvivalEvents {
    private static final String WARNING_KEY = "nexor_space_oxygen_warning";
    private static final String DAMAGE_TICK_KEY = "nexor_space_oxygen_damage_tick";

    private SpaceSurvivalEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        // High-altitude, open-sky areas are treated as the exposed near-space zone.
        // The station interior is deliberately exempt while it is below the threshold.
        boolean exposed = (player.getY() >= 180.0D && player.level().canSeeSky(player.blockPosition()))
            || (player.serverLevel().dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)
                && player.level().canSeeSky(player.blockPosition()));
        if (!exposed) {
            // Sealed habitats and underground areas are safe: stop suffocation cadence
            // and allow the warning to be shown again if the player exits without oxygen.
            player.getPersistentData().putInt(DAMAGE_TICK_KEY, 0);
            player.getPersistentData().putBoolean(WARNING_KEY, false);
            return;
        }

        // Reduced gravity outside the habitat: jumps carry a little farther and falls
        // reach a lower terminal speed, giving the orbital deck a distinct movement feel.
        if (!player.onGround() && !player.isInWaterOrBubble()) {
            Vec3 motion = player.getDeltaMovement();
            double vertical = motion.y;
            if (vertical < 0.0D) vertical = Math.max(vertical * 0.92D, -0.42D);
            else if (vertical > 0.0D) vertical *= 0.985D;
            player.setDeltaMovement(motion.x, vertical, motion.z);
        }

        int oxygen = player.getPersistentData().getInt(OxygenCanisterItem.OXYGEN_KEY);
        if (oxygen > 0) {
            oxygen--;
            player.getPersistentData().putInt(OxygenCanisterItem.OXYGEN_KEY, oxygen);
            if (oxygen % 20 == 0) {
                int seconds = oxygen / 20;
                int filled = Math.max(0, Math.min(10, (oxygen * 10) / OxygenCanisterItem.OXYGEN_CAPACITY));
                String bar = "▰".repeat(filled) + "▱".repeat(10 - filled);
                player.displayClientMessage(Component.literal("§bO₂  " + bar + "  " + (seconds / 60) + ":" + String.format("%02d", seconds % 60)), true);
            }
            if (oxygen == 0) {
                player.getPersistentData().putBoolean(WARNING_KEY, true);
                player.displayClientMessage(Component.literal("§cКИСЛОРОД ЗАКОНЧИЛСЯ! СРОЧНО ВЕРНИСЬ В ГЕРМЕТИЧНЫЙ МОДУЛЬ."), false);
            }
            return;
        }

        int damageTick = player.getPersistentData().getInt(DAMAGE_TICK_KEY) + 1;
        player.getPersistentData().putInt(DAMAGE_TICK_KEY, damageTick);
        if (damageTick >= 40) {
            player.getPersistentData().putInt(DAMAGE_TICK_KEY, 0);
            player.hurt(player.damageSources().drown(), 1.0F);
        }
        if (damageTick == 1 && !player.getPersistentData().getBoolean(WARNING_KEY)) {
            player.getPersistentData().putBoolean(WARNING_KEY, true);
            player.displayClientMessage(Component.literal("§cНЕТ КИСЛОРОДА — ИСПОЛЬЗУЙ КИСЛОРОДНЫЙ БАЛЛОН."), false);
        }
    }
}
