package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;

public final class ClientLabComputerOpener {
    private ClientLabComputerOpener() {}
    public static void open() {
        Minecraft.getInstance().setScreen(new LabComputerScreen());
    }
}
