package com.nexor.watcher.network;

import com.nexor.watcher.client.ClientModEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class JumpscarePacket {
    private final int durationTicks;
    private final boolean phantom;
    public JumpscarePacket(int durationTicks) { this(durationTicks, false); }
    public JumpscarePacket(int durationTicks, boolean phantom) {
        this.durationTicks = Math.max(1, Math.min(80, durationTicks));
        this.phantom = phantom;
    }
    public static void encode(JumpscarePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.durationTicks);
        buffer.writeBoolean(packet.phantom);
    }
    public static JumpscarePacket decode(FriendlyByteBuf buffer) {
        return new JumpscarePacket(buffer.readVarInt(), buffer.readBoolean());
    }
    public static void handle(JumpscarePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> ClientModEvents.triggerJumpscare(packet.durationTicks, packet.phantom)));
        context.setPacketHandled(true);
    }
}
