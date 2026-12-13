package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Persistent horror fog for the Overworld.
 * The view distance is intentionally clamped to roughly twenty blocks,
 * independent of the user's normal fog-distance setting.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT)
public final class WatcherFogEvents {
    private WatcherFogEvents() {}

    private static boolean shouldApplyFog() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.level.dimension() == Level.OVERWORLD;
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!shouldApplyFog()) return;
        // Keep the horror atmosphere, but leave enough visibility to navigate.
        event.setNearPlaneDistance(8.0F);
        event.setFarPlaneDistance(38.0F);
        // Do not cancel the event: Forge skips vanilla fog application when canceled.
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!shouldApplyFog()) return;
        Minecraft minecraft = Minecraft.getInstance();
        long dayTime = minecraft.level.getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        if (night) {
            event.setRed(0.075F);
            event.setGreen(0.090F);
            event.setBlue(0.125F);
        } else {
            // Daytime fog is a light, cool grey-blue rather than a dark opaque veil.
            event.setRed(0.40F);
            event.setGreen(0.47F);
            event.setBlue(0.55F);
        }
    }
}
