package com.nexor.watcher.network;

import com.nexor.watcher.client.LabComputerScreen;
import com.nexor.watcher.client.ClientLabComputerOpener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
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
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientLabComputerOpener::open);
        });
        context.setPacketHandled(true);
    }
}
