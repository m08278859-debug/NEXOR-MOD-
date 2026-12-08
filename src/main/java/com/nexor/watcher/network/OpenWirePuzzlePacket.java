package com.nexor.watcher.network;

import com.nexor.watcher.client.ClientWirePuzzleOpener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class OpenWirePuzzlePacket {
    private final BlockPos pos;
    public OpenWirePuzzlePacket(BlockPos pos) { this.pos = pos; }
    public static void encode(OpenWirePuzzlePacket msg, FriendlyByteBuf buf) { buf.writeBlockPos(msg.pos); }
    public static OpenWirePuzzlePacket decode(FriendlyByteBuf buf) { return new OpenWirePuzzlePacket(buf.readBlockPos()); }
    public static void handle(OpenWirePuzzlePacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> ClientWirePuzzleOpener.open(msg.pos)));
        context.setPacketHandled(true);
    }
}
