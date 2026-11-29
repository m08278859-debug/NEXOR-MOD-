package com.nexor.watcher.network;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import java.util.function.Supplier;
public record LivesSyncPacket(int lives) {
    public static void encode(LivesSyncPacket msg, FriendlyByteBuf buf) { buf.writeVarInt(msg.lives); }
    public static LivesSyncPacket decode(FriendlyByteBuf buf) { return new LivesSyncPacket(buf.readVarInt()); }
    public static void handle(LivesSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
            () -> () -> com.nexor.watcher.client.ClientPacketHandler.setLives(msg.lives)));
        ctx.get().setPacketHandled(true);
    }
}
