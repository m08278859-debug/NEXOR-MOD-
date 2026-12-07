package com.nexor.watcher.client;

import com.nexor.watcher.network.CompleteWirePuzzlePacket;
import com.nexor.watcher.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class WirePuzzleScreen extends Screen {
    private static final int[] SOLUTION = {1, 3, 0, 2}; // blue, yellow, red, green
    private static final String[] COLORS = {"КРАСНЫЙ", "СИНИЙ", "ЗЕЛЁНЫЙ", "ЖЁЛТЫЙ"};
    private static final int[] COLOR_HEX = {0xFFE34B4B, 0xFF4B91E3, 0xFF55C978, 0xFFE3C34B};
    private final BlockPos panelPos;
    private int progress;
    private String status = "СОЕДИНИТЕ ПРОВОДА В НУЖНОМ ПОРЯДКЕ";
    private boolean completed;

    public WirePuzzleScreen(BlockPos pos) {
        super(Component.literal("NEXOR // ВОССТАНОВЛЕНИЕ ПРОВОДКИ"));
        this.panelPos = pos;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        int y = height / 2 - 55;
        for (int i = 0; i < COLORS.length; i++) {
            final int color = i;
            addRenderableWidget(Button.builder(Component.literal(COLORS[i]), b -> connect(color))
                .bounds(x + (i % 2) * 154, y + (i / 2) * 34, 146, 26).build());
        }
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), b -> onClose())
            .bounds(width / 2 - 70, y + 82, 140, 20).build());
    }

    private void connect(int color) {
        if (completed) return;
        if (color == SOLUTION[progress]) {
            progress++;
            status = "КОНТАКТ ПОДТВЕРЖДЁН: " + progress + "/4";
            if (progress == SOLUTION.length) {
                completed = true;
                status = "ЦЕПЬ СОБРАНА — ПИТАНИЕ ВОССТАНОВЛЕНО";
                ModNetwork.CHANNEL.sendToServer(new CompleteWirePuzzlePacket(panelPos));
            }
        } else {
            progress = 0;
            status = "ОШИБКА СОЕДИНЕНИЯ — ПРОВЕРЬТЕ ПОРЯДОК И НАЧНИТЕ СНОВА";
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = width / 2 - 165, y = height / 2 - 92;
        g.fill(x, y, x + 330, y + 190, 0xF014202A);
        g.fill(x, y, x + 330, y + 22, 0xFF173D50);
        g.drawCenteredString(font, "NEXOR // ПАНЕЛЬ СОЕДИНЕНИЯ ПРОВОДОВ", width / 2, y + 7, 0xFF9CEBFF);
        g.drawCenteredString(font, "Подберите последовательность цветных контактов", width / 2, y + 34, 0xFFD5E0E8);
        for (int i = 0; i < progress; i++) {
            int color = COLOR_HEX[SOLUTION[i]];
            g.fill(x + 42 + i * 64, y + 145, x + 82 + i * 64, y + 153, color);
        }
        g.drawCenteredString(font, status, width / 2, y + 165, completed ? 0xFF70E89A : 0xFFFFD27A);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
