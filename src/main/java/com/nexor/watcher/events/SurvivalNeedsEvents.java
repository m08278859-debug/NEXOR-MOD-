package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.SurvivalDrinkItem;
import com.nexor.watcher.item.WaterFlaskItem;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-authoritative hydration and body-temperature survival simulation. */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SurvivalNeedsEvents {
    private static final String THIRST_SECONDS = "nexor_thirst_elapsed_seconds";

    private SurvivalNeedsEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;
        if (player.level().getGameTime() % 20L != 0L) return;

        var data = player.getPersistentData();
        if (!data.contains(WaterFlaskItem.THIRST_KEY))
            data.putInt(WaterFlaskItem.THIRST_KEY, WaterFlaskItem.MAX_THIRST);
        if (!data.contains(SurvivalDrinkItem.BODY_TEMPERATURE_KEY))
            data.putInt(SurvivalDrinkItem.BODY_TEMPERATURE_KEY, 50);

        int temperature = data.getInt(SurvivalDrinkItem.BODY_TEMPERATURE_KEY);
        int ambient = getAmbientTemperature(player);
        int difference = ambient - temperature;
        if (difference != 0) {
            int change = Math.abs(difference) > 35 ? 2 : 1;
            temperature += Integer.signum(difference) * change;
            temperature = Math.max(0, Math.min(100, temperature));
            data.putInt(SurvivalDrinkItem.BODY_TEMPERATURE_KEY, temperature);
        }

        int elapsed = data.getInt(THIRST_SECONDS) + 1;
        int interval = 60;
        if (temperature > 60) interval -= Math.min(22, (temperature - 60) / 2);
        if (player.isSprinting()) interval -= 8;
        if (player.isInWater()) interval += 5;
        interval = Math.max(25, interval);

        if (elapsed >= interval) {
            elapsed = 0;
            int thirst = Math.max(0, data.getInt(WaterFlaskItem.THIRST_KEY) - 1);
            data.putInt(WaterFlaskItem.THIRST_KEY, thirst);
            if (thirst == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, false, true));
            }
        }
        data.putInt(THIRST_SECONDS, elapsed);

        if (player.tickCount % 100 == 0) {
            if (temperature <= 12) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 0, false, false, true));
            } else if (temperature >= 88) {
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, false, false, true));
            }
        }

        ModNetwork.syncNeeds(player, data.getInt(WaterFlaskItem.THIRST_KEY), temperature);
    }

    private static int getAmbientTemperature(ServerPlayer player) {
        Level level = player.level();
        String dimension = level.dimension().location().getPath();
        if ("deep_space".equals(dimension) || (player.getY() >= 180.0D && level.canSeeSky(player.blockPosition()))) {
            return 5;
        }

        float biomeTemperature = level.getBiome(player.blockPosition()).value().getBaseTemperature();
        int ambient = Math.max(8, Math.min(94, Math.round(50.0F + (biomeTemperature - 0.8F) * 35.0F)));
        if (level.isDay()) ambient += 3;
        else ambient -= 2;
        if (level.isRainingAt(player.blockPosition())) ambient -= 6;
        if (player.isInWaterOrBubble()) ambient -= 12;
        if (player.isOnFire()) ambient = 100;
        return Math.max(0, Math.min(100, ambient));
    }
}
