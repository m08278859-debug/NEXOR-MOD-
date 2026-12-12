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
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(20.0F);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (!shouldApplyFog()) return;
        Minecraft minecraft = Minecraft.getInstance();
        long dayTime = minecraft.level.getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        if (night) {
            event.setRed(0.035F);
            event.setGreen(0.045F);
            event.setBlue(0.055F);
        } else {
            event.setRed(0.105F);
            event.setGreen(0.125F);
            event.setBlue(0.12F);
        }
    }
}
