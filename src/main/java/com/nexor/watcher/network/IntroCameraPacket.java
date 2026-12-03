package com.nexor.watcher.network;

import com.nexor.watcher.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public record IntroCameraPacket(int durationTicks) {
    public static void encode(IntroCameraPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.durationTicks);
    }

    public static IntroCameraPacket decode(FriendlyByteBuf buf) {
        return new IntroCameraPacket(buf.readVarInt());
    }

    public static void handle(IntroCameraPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> ClientPacketHandler.startIntroCamera(msg.durationTicks)));
        ctx.get().setPacketHandled(true);
    }
}
