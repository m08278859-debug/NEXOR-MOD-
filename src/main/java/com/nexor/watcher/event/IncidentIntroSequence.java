package com.nexor.watcher.event;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One-time opening incident sequence, triggered by FirstLabGeneration.
 * Uses title cards and in-game sound cues; a true camera animation needs a client-side renderer.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class IncidentIntroSequence {
    private static final String TIMER = "nexor_intro_timer";
    private static final String SEEN = "nexor_intro_seen";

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
                title(player, "NEXOR STUDIOS", "RESEARCH DIVISION");
                sound(player, SoundEvents.AMBIENT_CAVE, 0.9F, 0.55F);
            }
            case 60 -> {
                title(player, "FACILITY 872", "NIGHT SHIFT  |  02:17");
                sound(player, SoundEvents.IRON_DOOR_CLOSE, 0.9F, 0.7F);
            }
            case 130 -> {
                title(player, "CONTAINMENT FAILURE", "ALL PERSONNEL: EVACUATE");
                sound(player, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.65F, 0.65F);
            }
            case 210 -> {
                title(player, "SUBJECT 872", "SIGNAL LOST");
                sound(player, SoundEvents.WARDEN_NEARBY_CLOSE, 0.9F, 0.65F);
            }
            case 300 -> {
                title(player, "RUN", "DO NOT ENTER THE FOREST");
                sound(player, SoundEvents.AMBIENT_CAVE, 1.0F, 0.45F);
            }
        }

        if (timer >= 340) {
            data.putInt(TIMER, 0);
            data.putBoolean(SEEN, false);
        } else {
            data.putInt(TIMER, timer + 1);
        }
    }

    private static void title(ServerPlayer player, String main, String subtitle) {
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(8, 45, 12));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("§4§l" + main)));
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("§7" + subtitle)));
    }

    private static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        player.serverLevel().playSound(null, player.blockPosition(), sound, SoundSource.AMBIENT, volume, pitch);
    }
}
