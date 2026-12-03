package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only camera sweep for the opening incident sequence. */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IntroCameraClientEvents {
    private static int elapsedTicks;
    private static int durationTicks;
    private static boolean active;

    private IntroCameraClientEvents() {}

    public static void begin(int duration) {
        durationTicks = Math.max(1, duration);
        elapsedTicks = 0;
        active = true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !active) return;
        elapsedTicks++;
        if (elapsedTicks >= durationTicks) active = false;
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!active || durationTicks <= 0) return;
        float progress = Math.min(1.0F, (float) elapsedTicks / (float) durationTicks);

        // Slow, uneasy camera sweep, with a stronger turn during the containment failure.
        float sweep = (float) (Math.sin(progress * Math.PI * 2.0) * 9.0
            + Math.sin(progress * Math.PI * 5.0) * 2.2);
        float panicTurn = progress > 0.48F && progress < 0.78F
            ? (float) (Math.sin((progress - 0.48F) / 0.30F * Math.PI) * 13.0F) : 0.0F;
        float tilt = (float) (Math.sin(progress * Math.PI * 4.0) * 1.8);

        event.setYaw(event.getYaw() + sweep + panicTurn);
        event.setPitch(event.getPitch() + tilt);
        event.setRoll(event.getRoll() + (float) (Math.sin(progress * Math.PI * 3.0) * 0.8));
    }
}
