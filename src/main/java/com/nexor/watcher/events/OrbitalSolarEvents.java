package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.OxygenCanisterItem;
import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import com.nexor.watcher.block.ModBlocks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Solar-wing service: players can recharge their life-support reserve by
 * interacting with a solar-panel surface in the orbital zone.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class OrbitalSolarEvents {
    private static final String LAST_CHARGE_KEY = "nexor_solar_last_charge";
    private static final String HAS_CHARGED_KEY = "nexor_solar_has_charged";
    private static final long CHARGE_COOLDOWN_TICKS = 1200L;

    private OrbitalSolarEvents() {}

    @SubscribeEvent
    public static void onSolarPanelUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getLevel().isClientSide
                || !event.getLevel().getBlockState(event.getPos()).is(ModBlocks.SOLAR_PANEL_SURFACE.get())) {
            return;
        }
        boolean deepSpace = event.getLevel() instanceof ServerLevel serverLevel
                && serverLevel.dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION);
        if (!deepSpace && (event.getPos().getY() < 180 || player.getY() < 180)) return;

        event.setCanceled(true);
        long now = event.getLevel().getGameTime();
        long last = player.getPersistentData().getLong(LAST_CHARGE_KEY);
        long remaining = CHARGE_COOLDOWN_TICKS - (now - last);
        if (player.getPersistentData().getBoolean(HAS_CHARGED_KEY) && remaining > 0) {
            player.displayClientMessage(Component.literal("§eСОЛНЕЧНАЯ СИСТЕМА ПЕРЕЗАРЯЖАЕТСЯ: "
                    + Math.max(1, (remaining + 19) / 20) + " сек."), true);
            return;
        }

        int oxygen = player.getPersistentData().getInt(OxygenCanisterItem.OXYGEN_KEY);
        if (oxygen >= OxygenCanisterItem.OXYGEN_CAPACITY) {
            player.displayClientMessage(Component.literal("§bКИСЛОРОДНЫЙ РЕЗЕРВ УЖЕ ПОЛОН."), true);
            return;
        }

        player.getPersistentData().putInt(OxygenCanisterItem.OXYGEN_KEY, OxygenCanisterItem.OXYGEN_CAPACITY);
        player.getPersistentData().putBoolean("nexor_space_oxygen_warning", false);
        player.getPersistentData().putInt("nexor_space_oxygen_damage_tick", 0);
        player.getPersistentData().putLong(LAST_CHARGE_KEY, now);
        player.getPersistentData().putBoolean(HAS_CHARGED_KEY, true);
        player.displayClientMessage(Component.literal("§bСОЛНЕЧНАЯ ПАНЕЛЬ ПОДКЛЮЧЕНА — КИСЛОРОД ВОССТАНОВЛЕН. ПОВТОРНАЯ ЗАРЯДКА ЧЕРЕЗ 60 СЕКУНД."), false);
    }
}
