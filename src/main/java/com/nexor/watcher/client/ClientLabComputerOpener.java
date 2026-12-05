package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public final class ClientLabComputerOpener {
    private ClientLabComputerOpener() {}
    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new LabComputerScreen(pos, false));
    }
}