package com.nexor.watcher.client;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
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
    }
}