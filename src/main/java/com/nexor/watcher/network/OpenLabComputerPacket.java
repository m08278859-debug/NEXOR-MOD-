package com.nexor.watcher.network;

import com.nexor.watcher.client.ClientLabComputerOpener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class OpenLabComputerPacket {
    private final BlockPos pos;
    public OpenLabComputerPacket(BlockPos pos) { this.pos = pos; }
    public static void encode(OpenLabComputerPacket msg, FriendlyByteBuf buf) { buf.writeBlockPos(msg.pos); }
    public static OpenLabComputerPacket decode(FriendlyByteBuf buf) { return new OpenLabComputerPacket(buf.readBlockPos()); }
    public static void handle(OpenLabComputerPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> ClientLabComputerOpener.open(msg.pos)));
        context.setPacketHandled(true);
    }
}