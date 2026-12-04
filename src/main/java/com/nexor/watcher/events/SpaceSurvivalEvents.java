package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.OxygenCanisterItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
        boolean exposed = player.getY() >= 180.0D && player.level().canSeeSky(player.blockPosition());
        if (!exposed) return;

        int oxygen = player.getPersistentData().getInt(OxygenCanisterItem.OXYGEN_KEY);
        if (oxygen > 0) {
            oxygen--;
            player.getPersistentData().putInt(OxygenCanisterItem.OXYGEN_KEY, oxygen);
            if (oxygen == 3000 || oxygen == 1200 || oxygen == 600) {
                player.displayClientMessage(Component.literal("§bКИСЛОРОД: " + (oxygen / 20 / 60) + " мин."), true);
            }
            if (oxygen == 0) {
                player.getPersistentData().putInt(WARNING_KEY, 1);
                player.displayClientMessage(Component.literal("§cКИСЛОРОД ЗАКОНЧИЛСЯ! СРОЧНО ВОССТАНОВИ ЗАПАС."), false);
            }
            return;
        }

        int damageTick = player.getPersistentData().getInt(DAMAGE_TICK_KEY) + 1;
        player.getPersistentData().putInt(DAMAGE_TICK_KEY, damageTick);
        if (damageTick >= 40) {
            player.getPersistentData().putInt(DAMAGE_TICK_KEY, 0);
            player.hurt(player.damageSources().drown(), 1.0F);
        }
        if (damageTick == 1 && !player.getPersistentData().getBoolean(WARNING_KEY.equals("") ? "" : WARNING_KEY)) {
            player.getPersistentData().putBoolean(WARNING_KEY, true);
            player.displayClientMessage(Component.literal("§cНЕТ КИСЛОРОДА — ИСПОЛЬЗУЙ КИСЛОРОДНЫЙ БАЛЛОН."), false);
        }
    }
}
