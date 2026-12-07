package com.nexor.watcher.network;

import com.nexor.watcher.block.WirePuzzlePanelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

public final class CompleteWirePuzzlePacket {
    private final BlockPos pos;
    public CompleteWirePuzzlePacket(BlockPos pos) { this.pos = pos; }
    public static void encode(CompleteWirePuzzlePacket msg, FriendlyByteBuf buf) { buf.writeBlockPos(msg.pos); }
    public static CompleteWirePuzzlePacket decode(FriendlyByteBuf buf) { return new CompleteWirePuzzlePacket(buf.readBlockPos()); }
    public static void handle(CompleteWirePuzzlePacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.distanceToSqr(msg.pos.getX() + 0.5D, msg.pos.getY() + 0.5D, msg.pos.getZ() + 0.5D) > 64.0D) return;
            Level level = player.serverLevel();
            if (level.getBlockState(msg.pos).getBlock() instanceof WirePuzzlePanelBlock) {
                WirePuzzlePanelBlock.complete(level, msg.pos, player);
            }
        });
        context.setPacketHandled(true);
    }
}
