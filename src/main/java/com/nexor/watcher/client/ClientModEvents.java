package com.nexor.watcher.client;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.platform.InputConstants;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.entity.SpaceCreatureEntity;
import com.nexor.watcher.entity.OtherSideCreatureEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientModEvents {
 public static final KeyMapping ASSISTANT_KEY = new KeyMapping("key.nexorwatcher.assistant", InputConstants.Type.KEYSYM, InputConstants.KEY_F, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_ENGINE_KEY = new KeyMapping("key.nexorwatcher.shuttle_engine", InputConstants.Type.KEYSYM, InputConstants.KEY_H, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_THROTTLE_UP_KEY = new KeyMapping("key.nexorwatcher.shuttle_throttle_up", InputConstants.Type.KEYSYM, InputConstants.KEY_J, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_THROTTLE_DOWN_KEY = new KeyMapping("key.nexorwatcher.shuttle_throttle_down", InputConstants.Type.KEYSYM, InputConstants.KEY_N, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_ASCEND_KEY = new KeyMapping("key.nexorwatcher.shuttle_ascend", InputConstants.Type.KEYSYM, InputConstants.KEY_SPACE, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_DESCEND_KEY = new KeyMapping("key.nexorwatcher.shuttle_descend", InputConstants.Type.KEYSYM, InputConstants.KEY_LSHIFT, "key.categories.nexorwatcher");
 public static final KeyMapping SHUTTLE_DEPLOY_BASE_KEY = new KeyMapping("key.nexorwatcher.shuttle_deploy_base", InputConstants.Type.KEYSYM, InputConstants.KEY_B, "key.categories.nexorwatcher");
 private static int jumpscareTicks;
 private ClientModEvents(){}
  @SubscribeEvent public static void registerKeys(RegisterKeyMappingsEvent event){ event.register(ASSISTANT_KEY); event.register(SHUTTLE_ENGINE_KEY); event.register(SHUTTLE_THROTTLE_UP_KEY); event.register(SHUTTLE_THROTTLE_DOWN_KEY); event.register(SHUTTLE_ASCEND_KEY); event.register(SHUTTLE_DESCEND_KEY); event.register(SHUTTLE_DEPLOY_BASE_KEY); }
 public static void triggerJumpscare(int durationTicks){
  jumpscareTicks=Math.max(jumpscareTicks,Math.min(80,durationTicks));
  var mc=Minecraft.getInstance();
  if(mc.player!=null) mc.player.playSound(SoundEvents.ELDER_GUARDIAN_CURSE,1.7F,0.72F);
 }
 @SubscribeEvent public static void registerOverlays(RegisterGuiOverlaysEvent event){
  event.registerAboveAll("nexor_face_jumpscare",(gui,graphics,partialTick,width,height)->{
   if(jumpscareTicks<=0)return;
   jumpscareTicks--;
   long tick=Minecraft.getInstance().level==null?0L:Minecraft.getInstance().level.getGameTime();
   int flash=(tick%2L==0L)?0xD0100000:0xB0000000;
   graphics.fill(0,0,width,height,flash);
   int faceSize=Math.min(Math.min(width,height)*3/4,300);
   int x=(width-faceSize)/2;
   int y=(height-faceSize)/2;
   ResourceLocation face=new ResourceLocation(NexorWatcher.MODID,"textures/entity/watcher_super.png");
   graphics.blit(face,x,y,0,0.0F,0.0F,512,512,512,512);
   graphics.fill(0,0,width,Math.max(5,height/36),0xA0A00000);
   graphics.fill(0,height-Math.max(5,height/36),width,height,0xA0A00000);
   if(jumpscareTicks<8)graphics.fill(0,0,width,height,0x60FFFFFF);
  });
  event.registerAboveAll("nexor_survival_needs",(gui,graphics,partialTick,width,height)->{
   var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.player.isCreative()||mc.player.isSpectator())return;
   int thirst=ClientPacketHandler.getSurvivalThirst();
   int temperature=ClientPacketHandler.getBodyTemperature();
   int waterColor=thirst<=4?0xFFFF5555:thirst<=9?0xFFFFCC55:0xFF55DDF5;
   int tempColor=temperature<20?0xFF65BFFF:temperature>80?0xFFFF7048:0xFF78D88A;
   int x=10,y=34,barWidth=112;
   graphics.drawString(mc.font,Component.literal("ВОДА  "+thirst+"/20"),x,y,waterColor,true);
   graphics.fill(x,y+11,x+barWidth,y+16,0xA0000000);
   graphics.fill(x,y+11,x+(barWidth*thirst/20),y+16,waterColor);
   String tempLabel=temperature<35?"ХОЛОД":temperature>65?"ЖАРА":"ТЕМПЕРАТУРА";
   graphics.drawString(mc.font,Component.literal(tempLabel+"  "+temperature+"°"),x,y+23,tempColor,true);
   graphics.fill(x,y+34,x+barWidth,y+39,0xA0000000);
   int marker=x+(barWidth*temperature/100);
   graphics.fill(x,y+34,marker,y+39,tempColor);
   graphics.fill(x+barWidth/2-1,y+32,x+barWidth/2+1,y+41,0xFFFFFFFF);
  });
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
 @SubscribeEvent public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event){
  event.registerLayerDefinition(WatcherModel.LAYER,WatcherModel::createBodyLayer);
  event.registerLayerDefinition(WatcherPackModel.LAYER,WatcherPackModel::createBodyLayer);
  event.registerLayerDefinition(SpaceCreatureModel.LAYER,SpaceCreatureModel::createBodyLayer);
  event.registerLayerDefinition(OtherSideCreatureModel.LAYER,OtherSideCreatureModel::createBodyLayer);
  event.registerLayerDefinition(SpaceShuttleModel.LAYER,SpaceShuttleModel::createBodyLayer);
  event.registerLayerDefinition(HeavyRocketModel.LAYER,HeavyRocketModel::createBodyLayer);
 }
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){
  event.registerEntityRenderer(ModEntities.WATCHER.get(),context->new MobRenderer<WatcherEntity,WatcherPackModel>(context,new WatcherPackModel(context.bakeLayer(WatcherPackModel.LAYER)),0.72F){
   @Override public ResourceLocation getTextureLocation(WatcherEntity entity){return new ResourceLocation(NexorWatcher.MODID,entity.isSuperForm()?"textures/entity/watcher_super.png":"textures/entity/watcher.png");}
   @Override protected void scale(WatcherEntity entity,PoseStack poseStack,float partialTick){super.scale(entity,poseStack,partialTick);}
  });
  event.registerEntityRenderer(ModEntities.VOID_DRIFTER.get(),context->new MobRenderer<SpaceCreatureEntity,SpaceCreatureModel>(context,new SpaceCreatureModel(context.bakeLayer(SpaceCreatureModel.LAYER)),0.38F){
   @Override public ResourceLocation getTextureLocation(SpaceCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/void_drifter.png");}
  });
  event.registerEntityRenderer(ModEntities.CRYSTAL_MITE.get(),context->new MobRenderer<SpaceCreatureEntity,SpaceCreatureModel>(context,new SpaceCreatureModel(context.bakeLayer(SpaceCreatureModel.LAYER)),0.34F){
   @Override public ResourceLocation getTextureLocation(SpaceCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/crystal_mite.png");}
  });
  event.registerEntityRenderer(ModEntities.MOON_GRAZER.get(),context->new MobRenderer<OtherSideCreatureEntity,OtherSideCreatureModel>(context,new OtherSideCreatureModel(context.bakeLayer(OtherSideCreatureModel.LAYER)),0.35F){
   @Override public ResourceLocation getTextureLocation(OtherSideCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/moon_grazer.png");}
  });
  event.registerEntityRenderer(ModEntities.SPORE_HARE.get(),context->new MobRenderer<OtherSideCreatureEntity,OtherSideCreatureModel>(context,new OtherSideCreatureModel(context.bakeLayer(OtherSideCreatureModel.LAYER)),0.30F){
   @Override public ResourceLocation getTextureLocation(OtherSideCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/spore_hare.png");}
  });
  event.registerEntityRenderer(ModEntities.RIFT_STALKER.get(),context->new MobRenderer<OtherSideCreatureEntity,OtherSideCreatureModel>(context,new OtherSideCreatureModel(context.bakeLayer(OtherSideCreatureModel.LAYER)),0.40F){
   @Override public ResourceLocation getTextureLocation(OtherSideCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/rift_stalker.png");}
  });
  event.registerEntityRenderer(ModEntities.THORN_CRAWLER.get(),context->new MobRenderer<OtherSideCreatureEntity,OtherSideCreatureModel>(context,new OtherSideCreatureModel(context.bakeLayer(OtherSideCreatureModel.LAYER)),0.42F){
   @Override public ResourceLocation getTextureLocation(OtherSideCreatureEntity entity){return new ResourceLocation(NexorWatcher.MODID,"textures/entity/thorn_crawler.png");}
  });
  event.registerEntityRenderer(ModEntities.SPACE_SHUTTLE.get(), SpaceShuttleRenderer::new);
 }
}