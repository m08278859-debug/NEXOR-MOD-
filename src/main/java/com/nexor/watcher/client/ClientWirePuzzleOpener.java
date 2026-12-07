package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientWirePuzzleOpener {
    private ClientWirePuzzleOpener() {}
    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new WirePuzzleScreen(pos));
    }
}
