package com.nexor.watcher.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import java.util.function.Supplier;

public record SurvivalNeedsSyncPacket(int thirst, int temperature) {
    public static void encode(SurvivalNeedsSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.thirst);
        buf.writeVarInt(msg.temperature);
    }

    public static SurvivalNeedsSyncPacket decode(FriendlyByteBuf buf) {
        return new SurvivalNeedsSyncPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SurvivalNeedsSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.nexor.watcher.client.ClientPacketHandler.setSurvivalNeeds(msg.thirst, msg.temperature)));
        ctx.get().setPacketHandled(true);
    }
}
