package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Subtle cinematic horror atmosphere for the Overworld.
 * Strongest at night in wooded biomes and in poorly lit underground areas.
 * Water/lava fog and other dimensions are deliberately left untouched.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT)
public final class HorrorAtmosphereEvents {
    private static long nextAmbientEvent = 0L;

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

        // A slow, subtle fog-bank swell: it never clears the fog completely.
        long phase = level.getGameTime() % 1200L;
        float pulse = 0.90F + 0.10F * (float) Math.sin(phase * (Math.PI * 2.0D / 1200.0D));
        return Mth.clamp(strength * pulse, 0.0F, 0.82F);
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

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null
                || mc.level.dimension() != Level.OVERWORLD) return;

        long now = mc.level.getGameTime();
        if (now < nextAmbientEvent) return;

        BlockPos pos = mc.player.blockPosition();
        long time = mc.level.getDayTime() % 24000L;
        boolean night = time >= 13000L && time <= 23000L;
        String biome = mc.level.getBiome(pos).unwrapKey()
                .map(key -> key.location().getPath()).orElse("");
        boolean woods = biome.contains("forest") || biome.contains("taiga")
                || biome.contains("swamp") || biome.contains("grove");
        boolean darkUnderground = mc.level.getBrightness(
                net.minecraft.world.level.LightLayer.SKY, pos) <= 2
                && mc.level.getMaxLocalRawBrightness(pos) <= 7;

        if (night && woods || darkUnderground) {
            // A quiet sound from somewhere off-screen, never a loud jump scare.
            double angle = mc.player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 12.0D + mc.player.getRandom().nextDouble() * 10.0D;
            double x = mc.player.getX() + Math.cos(angle) * distance;
            double z = mc.player.getZ() + Math.sin(angle) * distance;
            double y = mc.player.getY() + 1.0D + mc.player.getRandom().nextDouble() * 2.0D;
            float pitch = 0.55F + mc.player.getRandom().nextFloat() * 0.18F;
            mc.level.playLocalSound(x, y, z, SoundEvents.AMBIENT_CAVE.value(),
                    SoundSource.AMBIENT, 0.32F, pitch, false);

            // Very sparse drifting ash-like particles catch the light inside the fog.
            if (night && woods && mc.player.getRandom().nextFloat() < 0.45F) {
                for (int i = 0; i < 5; i++) {
                    double px = mc.player.getX() + (mc.player.getRandom().nextDouble() - 0.5D) * 18.0D;
                    double pz = mc.player.getZ() + (mc.player.getRandom().nextDouble() - 0.5D) * 18.0D;
                    double py = mc.player.getY() + 1.0D + mc.player.getRandom().nextDouble() * 4.0D;
                    mc.level.addParticle(ParticleTypes.WHITE_ASH, px, py, pz,
                            0.0D, 0.008D, 0.0D);
                }
            }
        }

        // 45–90 seconds between cues: enough silence for tension to build.
        nextAmbientEvent = now + 20L * (45L + mc.player.getRandom().nextInt(46));
    }
}
