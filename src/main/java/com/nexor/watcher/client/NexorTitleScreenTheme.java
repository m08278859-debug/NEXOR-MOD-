package com.nexor.watcher.client;
import com.mojang.blaze3d.systems.RenderSystem;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=NexorWatcher.MODID, value=Dist.CLIENT)
public final class NexorTitleScreenTheme {
 private NexorTitleScreenTheme(){}
 @SubscribeEvent
 public static void onTitleRender(ScreenEvent.Render.Post event){
  if(!(event.getScreen() instanceof TitleScreen))return;
  var g=event.getGuiGraphics(); int w=event.getScreen().width, h=event.getScreen().height;
  // A restrained incident-report HUD over the vanilla panorama: keeps every vanilla menu control intact.
  g.fill(0,0,w,34,0xB900080D);
  g.fill(0,h-30,w,h,0xB900080D);
  g.fill(0,34,3,h-30,0xCC8A1824);
  g.fill(w-3,34,w,h-30,0xCC8A1824);
  g.drawString(Minecraft.getInstance().font,Component.literal("NEXOR STUDIOS  //  INCIDENT 872"),12,12,0xFFE8F2F4,true);
  g.drawString(Minecraft.getInstance().font,Component.literal("CONTAINMENT STATUS: UNKNOWN"),12,h-20,0xFFFF6672,true);
  g.drawString(Minecraft.getInstance().font,Component.literal("THE WATCHER IS STILL HERE"),w-Minecraft.getInstance().font.width("THE WATCHER IS STILL HERE")-12,h-20,0xFF9CCAD0,true);
 }
}