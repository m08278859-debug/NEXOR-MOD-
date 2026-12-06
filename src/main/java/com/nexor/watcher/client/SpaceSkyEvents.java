package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Lightweight procedural starfield for the deep-space dimension.
 * Points are deterministic, so the same star patterns are recreated on every client.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT)
public final class SpaceSkyEvents {
    private static final int[] STAR_SEEDS = {
        3, 11, 19, 27, 35, 43, 51, 59, 67, 75, 83, 91,
        99, 107, 115, 123, 131, 139, 147, 155, 163, 171
    };

    // Three recognizable angular constellations: each row is a sequence of connected stars.
    private static final double[][][] CONSTELLATIONS = {
        {{-26, 32, -54}, {-15, 39, -58}, {-4, 34, -55}, {7, 43, -59}},
        {{20, 28, -48}, {29, 37, -52}, {39, 31, -49}, {47, 40, -55}},
        {{-48, 23, -38}, {-39, 31, -42}, {-31, 24, -39}, {-22, 34, -45}}
    };

    private SpaceSkyEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null
                || !mc.level.dimension().equals(SpaceNavigatorItem.SPACE_DIMENSION)) return;

        // Refresh a modest batch every half-second; particles fade naturally between batches.
        if (mc.level.getGameTime() % 20L != 0L) return;
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();

        for (int i = 0; i < STAR_SEEDS.length; i++) {
            int seed = STAR_SEEDS[i];
            double angle = seed * 2.399963229728653D;
            double radius = 42.0D + (seed % 7) * 5.5D;
            double height = 19.0D + (seed % 9) * 3.1D;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            double y = height + Math.sin(angle * 0.63D) * 5.0D;
            mc.level.addParticle(ParticleTypes.END_ROD,
                camera.x + x, camera.y + y, camera.z + z, 0.0D, 0.0D, 0.0D);
        }

        // Bright anchor stars and fine connecting points make the constellations readable.
        for (double[][] constellation : CONSTELLATIONS) {
            for (int i = 0; i < constellation.length; i++) {
                double[] point = constellation[i];
                mc.level.addParticle(ParticleTypes.END_ROD,
                    camera.x + point[0], camera.y + point[1], camera.z + point[2],
                    0.0D, 0.0D, 0.0D);
                if (i + 1 >= constellation.length) continue;
                double[] next = constellation[i + 1];
                for (int step = 1; step <= 2; step++) {
                    double t = step / 3.0D;
                    mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                        camera.x + point[0] + (next[0] - point[0]) * t,
                        camera.y + point[1] + (next[1] - point[1]) * t,
                        camera.z + point[2] + (next[2] - point[2]) * t,
                        0.0D, 0.0D, 0.0D);
                }
            }
        }
    }
}
