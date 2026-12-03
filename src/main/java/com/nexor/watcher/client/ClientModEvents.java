package com.nexor.watcher.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientModEvents {
 private ClientModEvents(){}
 @SubscribeEvent public static void registerOverlays(RegisterGuiOverlaysEvent event){
  event.registerAboveAll("nexor_lives",(gui,graphics,partialTick,width,height)->{
   var player=Minecraft.getInstance().player;if(player==null)return;
   int lives=player.getPersistentData().contains("nexor_watcher_lives")?player.getPersistentData().getInt("nexor_watcher_lives"):3;
   String hearts="♥ ".repeat(Math.max(0,Math.min(3,lives))).trim();
   graphics.drawString(Minecraft.getInstance().font,Component.literal("NEXOR  "+hearts),10,10,0xFFFF4040,true);
   if(lives<=0)graphics.drawString(Minecraft.getInstance().font,Component.literal("SPECTATOR MODE"),10,22,0xFFE0E0E0,true);
   var threats=player.level().getEntitiesOfClass(WatcherEntity.class,player.getBoundingBox().inflate(20.0D),w->!w.getPersistentData().getBoolean("nexor_sighting"));
   if(!threats.isEmpty()){
    double distance=player.distanceTo(threats.get(0));
    int alpha=distance<7?76:distance<13?48:28;
    if((player.level().getGameTime()/3)%2==0)alpha=Math.min(105,alpha+18);
    int tint=(alpha<<24)|0x006000;
    graphics.fill(0,0,width,7,tint);graphics.fill(0,height-7,width,height,tint);
    graphics.fill(0,0,7,height,tint);graphics.fill(width-7,0,width,height,tint);
    if(distance<7)graphics.drawString(Minecraft.getInstance().font,Component.literal("§4SIGNAL LOST"),width/2-38, height/2+24,0xFFFF5555,true);
   }
  });
 }
 @SubscribeEvent public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event){event.registerLayerDefinition(WatcherModel.LAYER,WatcherModel::createBodyLayer);}
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){
  event.registerEntityRenderer(ModEntities.WATCHER.get(),context->new MobRenderer<WatcherEntity,WatcherModel>(context,new WatcherModel(context.bakeLayer(WatcherModel.LAYER)),0.72F){
   @Override public ResourceLocation getTextureLocation(WatcherEntity entity){return new ResourceLocation(NexorWatcher.MODID,entity.isSuperForm()?"textures/entity/watcher_super.png":"textures/entity/watcher.png");}
   @Override protected void scale(WatcherEntity entity,PoseStack poseStack,float partialTick){super.scale(entity,poseStack,partialTick);if(entity.isSuperForm())poseStack.scale(1.32F,1.32F,1.32F);}
  });
 }
}