package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Subtle cinematic horror atmosphere for the Overworld.
 * Strongest at night in wooded biomes and in poorly lit underground areas.
 * Water/lava fog and other dimensions are deliberately left untouched.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT)
public final class HorrorAtmosphereEvents {
    private HorrorAtmosphereEvents() {}

    private static float fogStrength(Entity cameraEntity) {
        if (cameraEntity == null || !(cameraEntity.level() instanceof Level level)
                || level.dimension() != Level.OVERWORLD) {
            return 0.0F;
        }

        BlockPos pos = cameraEntity.blockPosition();
        long time = level.getDayTime() % 24000L;
        boolean night = time >= 13000L && time <= 23000L;

        String biome = level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        boolean woods = biome.contains("forest") || biome.contains("taiga")
                || biome.contains("swamp") || biome.contains("grove");

        int localLight = level.getMaxLocalRawBrightness(pos);
        boolean underground = level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) <= 2
                && localLight <= 7;

        float strength = 0.0F;
        if (night) strength += woods ? 0.62F : 0.36F;
        if (underground) strength = Math.max(strength, 0.58F);
        if (night && underground) strength = 0.78F;

        return Mth.clamp(strength, 0.0F, 0.82F);
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN
                || event.getType() != FogType.NONE) {
            return;
        }

        Entity cameraEntity = event.getCamera().getEntity();
        float strength = fogStrength(cameraEntity);
        if (strength <= 0.01F) return;

        float far = Mth.lerp(strength, event.getFarPlaneDistance(), 42.0F);
        float near = Mth.lerp(strength, event.getNearPlaneDistance(), 7.0F);
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(Math.max(near + 8.0F, far));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Entity cameraEntity = event.getCamera().getEntity();
        float strength = fogStrength(cameraEntity);
        if (strength <= 0.01F) return;

        // Cold, desaturated blue-grey with a restrained sickly green undertone.
        float blend = strength * 0.72F;
        event.setRed(Mth.lerp(blend, event.getRed(), 0.105F));
        event.setGreen(Mth.lerp(blend, event.getGreen(), 0.135F));
        event.setBlue(Mth.lerp(blend, event.getBlue(), 0.17F));
    }
}
