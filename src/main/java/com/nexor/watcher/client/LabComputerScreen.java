package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class LabComputerScreen extends Screen {
    private static final String[] FILES = {
        "INCIDENT_872.log", "SECURITY_DOORS.sys", "POWER_GRID.map",
        "ORBITAL_PROJECT.dat", "PARALLEL_REALITY.txt"
    };
    private static final String[][] CONTENT = {
        {"INCIDENT 872 // CLASSIFIED", "Containment breach detected.", "Movement recorded in ventilation.", "Personnel must not enter Sector C alone."},
        {"SECURITY DOORS // ACCESS TABLE", "BLUE: staff areas", "RED: high-security laboratories", "BLACK: orbital control and launch systems", "Some doors require a physical keycard."},
        {"POWER GRID // MAINTENANCE", "Main supply: ONLINE", "Backup generator: STANDBY", "Manual cable bypass: REQUIRED at damaged panels."},
        {"ORBITAL PROJECT // ROCKET", "Launch vehicle assembly is incomplete.", "Required: hull sections, engine, stabilizers, fuel cells.", "Launch authorization requires the launch key."},
        {"PARALLEL REALITY // RESEARCH", "Signal detected beyond the known dimension.", "Observation window: unstable.", "Do not respond to voices from the other side."}
    };

    private final BlockPos terminalPos;
    private final boolean glassesMode;
    private int selected;
    private int signalQuality = 100;
    private String answer = "NEXOR AI READY. ВВЕДИТЕ ВОПРОС.";
    private EditBox promptBox;

    public LabComputerScreen() { this(null, false); }
    public LabComputerScreen(BlockPos terminalPos, boolean glassesMode) {
        super(Component.literal(glassesMode ? "NEXOR // SMART GOGGLES" : "NEXOR // LAB TERMINAL"));
        this.terminalPos = terminalPos;
        this.glassesMode = glassesMode;
    }

    @Override protected void init() {
        int panelX = this.width / 2 - 205;
        int panelY = this.height / 2 - 125;
        if (!glassesMode) {
            for (int i = 0; i < FILES.length; i++) {
                final int index = i;
                addRenderableWidget(Button.builder(Component.literal(FILES[i]), b -> selected = index)
                    .bounds(panelX + 10, panelY + 34 + i * 25, 132, 21).build());
            }
        }
        promptBox = new EditBox(font, panelX + 12, panelY + 194, 285, 20, Component.literal("Введите запрос"));
        promptBox.setMaxLength(180);
        addRenderableWidget(promptBox);
        addRenderableWidget(Button.builder(Component.literal("ОТПРАВИТЬ"), b -> askAssistant())
            .bounds(panelX + 302, panelY + 194, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("НАСТРОИТЬ СВЯЗЬ"), b -> {
            if (hasPhysicalSignal()) {
                signalQuality = 100;
                answer = "КАНАЛ ПЕРЕНАСТРОЕН. СИГНАЛ СТАБИЛЕН — 100%.";
            } else {
                signalQuality = 20;
                answer = "НЕ НАЙДЕН СИГНАЛЬНЫЙ КАБЕЛЬ ИЛИ АКТИВНЫЙ РЕТРАНСЛЯТОР. ПОДКЛЮЧИТЕ КАБЕЛЬ К ВКЛЮЧЁННОМУ РЕТРАНСЛЯТОРУ И ПОДВЕДИТЕ ЕГО К ТЕРМИНАЛУ.";
            }
        }).bounds(panelX + 12, panelY + 220, 145, 20).build());
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), b -> onClose())
            .bounds(panelX + 322, panelY + 220, 76, 20).build());
        refreshSignal();
        setInitialFocus(promptBox);
    }

    private boolean hasPhysicalSignal() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos checkPos = terminalPos != null ? terminalPos
            : mc.player != null ? mc.player.blockPosition() : null;
        return checkPos != null && mc.level.hasNeighborSignal(checkPos);
    }

    private void refreshSignal() {
        signalQuality = hasPhysicalSignal() ? 100 : 35;
        if (signalQuality < 100) {
            answer = "СИГНАЛ НЕ ПОДКЛЮЧЁН. ПОМОЩНИК РАБОТАЕТ В АВАРИЙНОМ ЛОКАЛЬНОМ РЕЖИМЕ. ДЛЯ ПОЛНОЙ СВЯЗИ ПОДКЛЮЧИТЕ КАБЕЛЬ К АКТИВНОМУ РЕТРАНСЛЯТОРУ.";
        }
    }

    private void askAssistant() {
        String prompt = promptBox.getValue();
        if (prompt.isBlank()) return;
        if (signalQuality <= 0 || (!hasPhysicalSignal() && signalQuality <= 35)) {
            answer = "СВЯЗЬ ПОТЕРЯНА. ВОССТАНОВИТЕ ПИТАНИЕ РЕТРАНСЛЯТОРА И ПОДКЛЮЧЕНИЕ КАБЕЛЯ.";
            return;
        }
        answer = NexorAssistantBrain.answer(prompt, Minecraft.getInstance().level, terminalPos);
        signalQuality = Math.max(0, signalQuality - 12);
        if (signalQuality <= 24) answer += "\n\n§cПРЕДУПРЕЖДЕНИЕ: СИГНАЛ СЛАБЕЕТ. ТРЕБУЕТСЯ КАЛИБРОВКА.";
        promptBox.setValue("");
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelX = this.width / 2 - 205;
        int panelY = this.height / 2 - 125;
        g.fill(panelX, panelY, panelX + 410, panelY + 250, 0xF0101820);
        g.fill(panelX, panelY, panelX + 410, panelY + 22, 0xFF102C3A);
        g.drawString(font, glassesMode ? "NEXOR SMART GOGGLES // VOICE-LINK ASSISTANT" : "NEXOR FACILITY TERMINAL // 872", panelX + 10, panelY + 7, 0xFF8DEBFF, false);
        if (!glassesMode) {
            g.drawString(font, "DATABASE", panelX + 12, panelY + 27, 0xFF7ED6E8, false);
            String[] lines = CONTENT[selected];
            for (int i = 0; i < lines.length; i++)
                g.drawString(font, lines[i], panelX + 12, panelY + 165 + i * 11, i == 0 ? 0xFFFFD27A : 0xFFD0D8DC, false);
        }
        int aiX = glassesMode ? panelX + 12 : panelX + 155;
        int aiY = panelY + 34;
        g.drawString(font, "NEXOR AI // LOCAL KNOWLEDGE CORE", aiX, aiY, 0xFF7ED6E8, false);
        g.drawString(font, "SIGNAL: " + signalQuality + "%", aiX, aiY + 14, signalQuality > 24 ? 0xFF64C98B : 0xFFFF7777, false);
        List<net.minecraft.util.FormattedCharSequence> wrapped = font.split(Component.literal(answer), glassesMode ? 380 : 240);
        int maxLines = glassesMode ? 8 : 7;
        for (int i = 0; i < Math.min(maxLines, wrapped.size()); i++)
            g.drawString(font, wrapped.get(i), aiX, aiY + 36 + i * 12, 0xFFD0D8DC, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}