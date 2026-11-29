package com.nexor.watcher.client;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID, bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}
    @SubscribeEvent public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("nexor_lives", (gui, graphics, partialTick, width, height) -> {
            var player = Minecraft.getInstance().player;
            if (player == null) return;
            int lives = player.getPersistentData().contains("nexor_watcher_lives")
                ? player.getPersistentData().getInt("nexor_watcher_lives") : 3;
            String hearts = "♥ ".repeat(Math.max(0, Math.min(3, lives))).trim();
            graphics.drawString(Minecraft.getInstance().font, Component.literal("NEXOR  " + hearts),
                10, 10, 0xFFFF4040, true);
            if (lives <= 0) graphics.drawString(Minecraft.getInstance().font,
                Component.literal("SPECTATOR MODE"), 10, 22, 0xFFE0E0E0, true);
        });
    }
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WATCHER.get(), context ->
            new MobRenderer<>(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.65F) {
                @Override public ResourceLocation getTextureLocation(com.nexor.watcher.entity.WatcherEntity entity) {
                    return new ResourceLocation("minecraft", "textures/entity/zombie/zombie.png");
                }
            });
    }
}
