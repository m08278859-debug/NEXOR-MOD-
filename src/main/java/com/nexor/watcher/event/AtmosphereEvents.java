package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Lightweight, server-side horror atmosphere events. */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class AtmosphereEvents {
    private static final String PRESENCE_TICKS = "nexor_presence_ticks";
    private static final String FALSE_SCARE_TICKS = "nexor_false_scare_ticks";

    private AtmosphereEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.serverLevel().dimension() != net.minecraft.world.level.Level.OVERWORLD) return;

        var data = player.getPersistentData();
        int presenceTicks = data.getInt(PRESENCE_TICKS) + 1;
        int scareTicks = data.getInt(FALSE_SCARE_TICKS) + 1;

        // A distant presence cue every three minutes.
        if (presenceTicks >= 3 * 60 * 20) {
            data.putInt(PRESENCE_TICKS, 0);
            if (player.getRandom().nextFloat() < 0.75F) {
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                    SoundSource.AMBIENT, 0.85F, 0.65F + player.getRandom().nextFloat() * 0.25F);
                player.displayClientMessage(Component.literal("§8Something moved in the darkness..."), true);
            }
        } else {
            data.putInt(PRESENCE_TICKS, presenceTicks);
        }

        // Phantom scare: exactly one check every four minutes; no damage or lasting debuff.
        if (scareTicks >= 4 * 60 * 20) {
            data.putInt(FALSE_SCARE_TICKS, 0);
            if (player.getRandom().nextFloat() < 0.8F) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35, 0, false, false, true));
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSE,
                    SoundSource.HOSTILE, 0.8F, 0.75F + player.getRandom().nextFloat() * 0.2F);
                player.displayClientMessage(Component.literal("§4§lDON'T TURN AROUND"), true);
            }
        } else {
            data.putInt(FALSE_SCARE_TICKS, scareTicks);
        }
    }
}
