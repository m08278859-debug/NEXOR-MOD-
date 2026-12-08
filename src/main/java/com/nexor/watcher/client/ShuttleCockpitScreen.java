package com.nexor.watcher.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import com.nexor.watcher.network.ModNetwork;
import com.nexor.watcher.network.ShuttleControlPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.gui.components.Button;

@Mod.EventBusSubscriber(value=Dist.CLIENT,modid="nexorwatcher")
public class ShuttleCockpitScreen extends Screen {
    public static final KeyMapping CAMERA_KEY = new KeyMapping("key.nexorwatcher.shuttle_camera", InputConstants.Type.KEYSYM, InputConstants.KEY_V, "key.categories.nexorwatcher");
    public static final KeyMapping PANEL_KEY = new KeyMapping("key.nexorwatcher.shuttle_panel", InputConstants.Type.KEYSYM, InputConstants.KEY_C, "key.categories.nexorwatcher");
    private static boolean wasRiding;
    private static boolean opening;
    public ShuttleCockpitScreen(){super(Component.literal("NEXOR // COCKPIT"));}
    @SubscribeEvent public static void clientTick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        boolean riding=mc.player!=null && mc.player.getVehicle() instanceof SpaceShuttleEntity;
        if(riding && CAMERA_KEY.consumeClick()) toggleCameraForPlayer(mc);
        if(riding && PANEL_KEY.consumeClick() && mc.screen==null) mc.setScreen(new ShuttleCockpitScreen());
        if(riding && !wasRiding && mc.screen==null) mc.setScreen(new ShuttleCockpitScreen());
        if(!riding && mc.screen instanceof ShuttleCockpitScreen) mc.setScreen(null);
        wasRiding=riding;
    }
    private void send(String action){ModNetwork.CHANNEL.sendToServer(new ShuttleControlPacket(action));}
    private void toggleCamera(){toggleCameraForPlayer(Minecraft.getInstance());}
    private static void toggleCameraForPlayer(Minecraft mc){
        mc.options.setCameraType(mc.options.getCameraType().isFirstPerson()?CameraType.THIRD_PERSON_BACK:CameraType.FIRST_PERSON);
    }
    @Override protected void init(){
        int cx=width/2, top=height/2-72;
        addRenderableWidget(Button.builder(Component.literal("ДВИГАТЕЛИ ВКЛ / ВЫКЛ"),b->send("engine")).bounds(cx-105,top,210,20).build());
        addRenderableWidget(Button.builder(Component.literal("ТЯГА −"),b->send("throttle_down")).bounds(cx-105,top+25,100,20).build());
        addRenderableWidget(Button.builder(Component.literal("ТЯГА +"),b->send("throttle_up")).bounds(cx+5,top+25,100,20).build());
        addRenderableWidget(Button.builder(Component.literal("НАБОР ВЫСОТЫ"),b->send("ascend")).bounds(cx-105,top+50,100,20).build());
        addRenderableWidget(Button.builder(Component.literal("СНИЖЕНИЕ"),b->send("descend")).bounds(cx+5,top+50,100,20).build());
        addRenderableWidget(Button.builder(Component.literal("РАЗВЕРНУТЬ КОСМИЧЕСКУЮ БАЗУ"),b->send("deploy_base")).bounds(cx-105,top+78,210,22).build());
        addRenderableWidget(Button.builder(Component.literal("КАМЕРА: ПЕРЕКЛЮЧИТЬ ВИД"),b->toggleCamera()).bounds(cx-105,top+108,210,20).build());
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ ПАНЕЛЬ"),b->onClose()).bounds(cx-70,top+133,140,20).build());
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        int cx=width/2;
        // Keep the world visible behind the cockpit controls instead of covering the flight view.
        g.fill(cx-122,height/2-104,cx+122,height/2+166,0x90101B2A);
        g.fill(cx-119,height/2-101,cx+119,height/2+163,0x90263D50);
        g.drawCenteredString(font,"NEXOR // ПАНЕЛЬ УПРАВЛЕНИЯ",cx,height/2-95,0xFF75E6FF);
        g.drawCenteredString(font,"Зажми ПКМ и веди мышь — управление курсом",cx,height/2-82,0xFFE5F5FF);
        String cameraName=Minecraft.getInstance().options.getCameraType().isFirstPerson()?"ОТ ПЕРВОГО ЛИЦА":"ОТ ТРЕТЬЕГО ЛИЦА";
        g.drawCenteredString(font,"КАМЕРА: "+cameraName,cx,height/2+77,0xFFB9E8FF);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean mouseDragged(double mouseX,double mouseY,int button,double dragX,double dragY){
        if(button==1 && Minecraft.getInstance().player!=null){Minecraft.getInstance().player.turn(dragX*3.2D,dragY*3.2D);return true;}
        return super.mouseDragged(mouseX,mouseY,button,dragX,dragY);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){Minecraft.getInstance().setScreen(null);}
}