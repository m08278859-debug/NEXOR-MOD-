package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Scripted opening incident: title cards, client camera sweep, ominous music and a short story told
 * through security captions. The camera pans and tilts locally; it does not travel on a separate path.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class IncidentIntroSequence {
    private static final String TIMER = "nexor_intro_timer";
    private static final String SEEN = "nexor_intro_seen";
    private static final int END_TICK = 620;

    private IncidentIntroSequence() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.serverLevel().dimension() != Level.OVERWORLD) return;

        var data = player.getPersistentData();
        if (!data.getBoolean(SEEN)) return;
        int timer = data.getInt(TIMER);
        if (timer <= 0) return;

        switch (timer) {
            case 1 -> {
                ModNetwork.startIntroCamera(player, END_TICK);
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, END_TICK, 255, false, false, false));
                title(player, "NEXOR STUDIOS", "PRESENTS");
                playMusic(player, "minecraft:music_disc.11", 0.85F);
                sound(player, SoundEvents.AMBIENT_CAVE.value(), 0.85F, 0.55F);
            }
            case 100 -> {
                title(player, "FACILITY 872", "02:17  |  NIGHT SHIFT BEGINS");
                sound(player, SoundEvents.IRON_DOOR_CLOSE, 1.0F, 0.65F);
            }
            case 180 -> {
                title(player, "RESEARCH LOG", "\"The subject is awake. Keep the chamber sealed.\"");
                sound(player, SoundEvents.AMBIENT_CAVE.value(), 1.0F, 0.45F);
            }
            case 260 -> {
                title(player, "SECURITY ROOM", "\"Movement detected in Sector 3.\"");
                sound(player, SoundEvents.WARDEN_NEARBY_CLOSE, 0.8F, 0.8F);
            }
            case 340 -> {
                title(player, "CONTAINMENT FAILURE", "\"Seal the east wing! Now!\"");
                sound(player, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.8F, 0.6F);
                sound(player, SoundEvents.IRON_DOOR_CLOSE, 1.0F, 0.5F);
            }
            case 420 -> {
                title(player, "CAMERA NETWORK OFFLINE", "\"It's inside the facility.\"");
                sound(player, SoundEvents.WARDEN_NEARBY_CLOSE, 1.0F, 0.65F);
            }
            case 500 -> {
                title(player, "SUBJECT 872 HAS ESCAPED", "EVACUATE  |  DO NOT APPROACH THE WINDOWS");
                sound(player, SoundEvents.WARDEN_NEARBY_CLOSE, 1.0F, 0.5F);
            }
            case 580 -> {
                title(player, "RUN", "DO NOT LOOK BACK");
                sound(player, SoundEvents.AMBIENT_CAVE.value(), 1.0F, 0.4F);
            }
        }

        if (timer >= END_TICK) {
            data.putInt(TIMER, 0);
            data.putBoolean(SEEN, false);
            title(player, "INCIDENT 872", "SURVIVE");
        } else {
            data.putInt(TIMER, timer + 1);
        }
    }

    private static void title(ServerPlayer player, String main, String subtitle) {
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(12, 65, 18));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(
            Component.literal("§4§l" + main)));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(
            Component.literal("§7" + subtitle)));
    }

    private static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.blockPosition(), sound, SoundSource.AMBIENT, volume, pitch);
    }

    private static void playMusic(ServerPlayer player, String id, float volume) {
        SoundEvent music = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(id));
        if (music != null) {
            player.serverLevel().playSound(null, player.blockPosition(), music, SoundSource.RECORDS, volume, 1.0F);
        }
    }
}
