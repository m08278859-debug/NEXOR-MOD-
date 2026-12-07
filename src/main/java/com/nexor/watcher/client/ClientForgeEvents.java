package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.network.ModNetwork;
import com.nexor.watcher.network.ShuttleControlPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null) return;

        while (ClientModEvents.ASSISTANT_KEY.consumeClick()) {
            if (mc.player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.RESEARCH_GOGGLES.get())) {
                mc.setScreen(new LabComputerScreen(null, true));
            } else {
                mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "§7Для вызова NEXOR AI наденьте исследовательские очки."), true);
            }
        }

        boolean ridingShuttle = mc.player.getVehicle() instanceof SpaceShuttleEntity;
        sendShuttleAction(ClientModEvents.SHUTTLE_ENGINE_KEY, ridingShuttle, "engine");
        sendShuttleAction(ClientModEvents.SHUTTLE_THROTTLE_UP_KEY, ridingShuttle, "throttle_up");
        sendShuttleAction(ClientModEvents.SHUTTLE_THROTTLE_DOWN_KEY, ridingShuttle, "throttle_down");
        sendShuttleAction(ClientModEvents.SHUTTLE_ASCEND_KEY, ridingShuttle, "ascend");
        sendShuttleAction(ClientModEvents.SHUTTLE_DESCEND_KEY, ridingShuttle, "descend");
        sendShuttleAction(ClientModEvents.SHUTTLE_DEPLOY_BASE_KEY, ridingShuttle, "deploy_base");
    }

    private static void sendShuttleAction(net.minecraft.client.KeyMapping key, boolean ridingShuttle, String action) {
        while (key.consumeClick()) {
            if (ridingShuttle) {
                ModNetwork.CHANNEL.sendToServer(new ShuttleControlPacket(action));
            } else if (action.equals("deploy_base")) {
                Minecraft.getInstance().player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("§7Сначала сядьте в космический шаттл."), true);
            }
        }
    }
}