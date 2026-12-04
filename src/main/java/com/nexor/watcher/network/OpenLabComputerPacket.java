package com.nexor.watcher.network;

import com.nexor.watcher.client.LabComputerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class OpenLabComputerPacket {
    public OpenLabComputerPacket() {}
    public static void encode(OpenLabComputerPacket msg, FriendlyByteBuf buf) {}
    public static OpenLabComputerPacket decode(FriendlyByteBuf buf) { return new OpenLabComputerPacket(); }
    public static void handle(OpenLabComputerPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getDirection().getReceptionSide().isClient())
                Minecraft.getInstance().setScreen(new LabComputerScreen());
        });
        context.setPacketHandled(true);
    }
}
