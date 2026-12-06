package com.nexor.watcher.client;
public final class ClientPacketHandler {
    private static int survivalThirst = 20;
    private static int bodyTemperature = 50;
    private ClientPacketHandler() {}
    public static int getSurvivalThirst() { return survivalThirst; }
    public static int getBodyTemperature() { return bodyTemperature; }
    public static void setSurvivalNeeds(int thirst, int temperature) {
        survivalThirst = Math.max(0, Math.min(20, thirst));
        bodyTemperature = Math.max(0, Math.min(100, temperature));
    }

}
