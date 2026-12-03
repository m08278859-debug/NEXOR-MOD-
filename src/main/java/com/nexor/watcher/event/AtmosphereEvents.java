package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-side horror ambience, distant presence cues and guaranteed phantom scares. */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class AtmosphereEvents {
    private static final String PRESENCE_TICKS = "nexor_presence_ticks";
    private static final String FALSE_SCARE_TICKS = "nexor_false_scare_ticks";
    private static final String AMBIENCE_TICKS = "nexor_ambience_ticks";
    private static final String AMBIENCE_NEXT = "nexor_ambience_next";

    private AtmosphereEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.serverLevel().dimension() != Level.OVERWORLD) return;

        var data = player.getPersistentData();
        int presenceTicks = data.getInt(PRESENCE_TICKS) + 1;
        int scareTicks = data.getInt(FALSE_SCARE_TICKS) + 1;
        int ambienceTicks = data.getInt(AMBIENCE_TICKS) + 1;

        // A distant presence cue every three minutes.
        if (presenceTicks >= 3 * 60 * 20) {
            data.putInt(PRESENCE_TICKS, 0);
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE,
                SoundSource.AMBIENT, 0.85F, 0.65F + player.getRandom().nextFloat() * 0.25F);
            player.displayClientMessage(Component.literal("§8Something moved in the darkness..."), true);
        } else {
            data.putInt(PRESENCE_TICKS, presenceTicks);
        }

        // Guaranteed phantom scare every four minutes: brief effect, no damage or lasting debuff.
        if (scareTicks >= 4 * 60 * 20) {
            data.putInt(FALSE_SCARE_TICKS, 0);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35, 0, false, false, true));
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSE,
                SoundSource.HOSTILE, 0.9F, 0.7F + player.getRandom().nextFloat() * 0.25F);
            player.displayClientMessage(Component.literal("§4§lDON'T TURN AROUND"), true);
        } else {
            data.putInt(FALSE_SCARE_TICKS, scareTicks);
        }

        // Unpredictable environmental sounds keep the world from feeling silent or repetitive.
        int nextAmbience = data.getInt(AMBIENCE_NEXT);
        if (nextAmbience <= 0) {
            nextAmbience = 50 * 20 + player.getRandom().nextInt(41 * 20);
            data.putInt(AMBIENCE_NEXT, nextAmbience);
        }
        if (ambienceTicks >= nextAmbience) {
            data.putInt(AMBIENCE_TICKS, 0);
            data.putInt(AMBIENCE_NEXT, 50 * 20 + player.getRandom().nextInt(41 * 20));
            int cue = player.getRandom().nextInt(4);
            SoundEvent sound = switch (cue) {
                case 0 -> SoundEvents.IRON_DOOR_CLOSE;
                case 1 -> SoundEvents.LIGHTNING_BOLT_THUNDER;
                case 2 -> SoundEvents.WARDEN_NEARBY_CLOSE;
                default -> SoundEvents.AMBIENT_CAVE;
            };
            float pitch = 0.55F + player.getRandom().nextFloat() * 0.35F;
            player.serverLevel().playSound(null, player.blockPosition(), sound,
                SoundSource.AMBIENT, 0.65F, pitch);
        } else {
            data.putInt(AMBIENCE_TICKS, ambienceTicks);
        }
    }
}
