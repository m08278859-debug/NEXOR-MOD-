package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;

public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void setLives(int lives) {
        if (Minecraft.getInstance().player != null)
            Minecraft.getInstance().player.getPersistentData().putInt("nexor_watcher_lives", lives);
    }

    public static void startIntroCamera(int durationTicks) {
        IntroCameraClientEvents.begin(durationTicks);
    }
}
