package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.ai.NexorGeneralChat;
import com.nexor.watcher.ai.NexorLabAiModule;
import java.util.ArrayList;
import java.util.Comparator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.List;

public final class LabComputerScreen extends Screen {
    private static final String[] FILES = {
        "INCIDENT_872.log", "SECURITY_DOORS.sys", "POWER_GRID.map",
        "ORBITAL_PROJECT.dat", "PARALLEL_REALITY.txt"
    };
    private static final String[][] CONTENT = {
        {"INCIDENT 872 // CLASSIFIED", "Containment breach detected.", "Movement recorded in ventilation.", "Personnel must not enter Sector C alone."},
        {"SECURITY DOORS // ACCESS TABLE", "BLUE: staff areas", "RED: high-security laboratories", "BLACK: orbital control and launch systems.", "Some doors require a physical keycard."},
        {"POWER GRID // MAINTENANCE", "Main supply: ONLINE", "Backup generator: STANDBY", "Manual cable bypass: REQUIRED at damaged panels."},
        {"ORBITAL PROJECT // ROCKET", "Launch vehicle assembly is incomplete.", "Required: hull sections, engine, stabilizers, fuel cells.", "Launch authorization requires the launch key."},
        {"PARALLEL REALITY // RESEARCH", "Signal detected beyond the known dimension.", "Observation window: unstable.", "Do not respond to voices from the other side."}
    };

    private final BlockPos terminalPos;
    private final boolean glassesMode;
    private int selected;
    private int signalQuality = 100;
    private int bootTicks;
    private boolean unlocked;
    private boolean scientificModule = true;
    private String answer = "NEXOR TERMINAL READY. ВВЕДИТЕ HELP.";
    private EditBox promptBox;
    private EditBox accessCodeBox;
    private Button submitButton;
    private Button accessButton;
    private Button scienceButton;
    private Button generalButton;
    private Button calibrateButton;
    private Button closeButton;
    private Button cameraPreviousButton;
    private Button cameraNextButton;
    private final List<BlockPos> cameraPositions = new ArrayList<>();
    private int selectedCamera;
    private boolean cameraPanelVisible;

    public LabComputerScreen() { this(null, false); }
    public LabComputerScreen(BlockPos terminalPos, boolean glassesMode) {
        super(Component.literal(glassesMode ? "NEXOR // SMART GOGGLES" : "NEXOR // LAB TERMINAL"));
        this.terminalPos = terminalPos;
        this.glassesMode = glassesMode;
        this.unlocked = glassesMode;
    }

    @Override protected void init() {
        int panelX = this.width / 2 - 205;
        int panelY = this.height / 2 - 125;

        if (!glassesMode) {
            for (int i = 0; i < FILES.length; i++) {
                final int index = i;
                addRenderableWidget(Button.builder(Component.literal(FILES[i]), b -> selected = index)
                    .bounds(panelX + 10, panelY + 64 + i * 22, 132, 20).build());
            }
        }

        scienceButton = addRenderableWidget(Button.builder(Component.literal("АРХИВНЫЙ РЕЖИМ"), b -> {
            scientificModule = true;
            answer = "АРХИВНЫЙ РЕЖИМ АКТИВЕН. ВВЕДИТЕ HELP ДЛЯ СПИСКА КОМАНД.";
        }).bounds(panelX + 154, panelY + 34, 118, 20).build());
        generalButton = addRenderableWidget(Button.builder(Component.literal("КОМАНДНЫЙ РЕЖИМ"), b -> {
            scientificModule = false;
            answer = "КОМАНДНЫЙ РЕЖИМ АКТИВЕН. ВВЕДИТЕ КОМАНДУ.";
        }).bounds(panelX + 276, panelY + 34, 122, 20).build());

        promptBox = new EditBox(font, panelX + 154, panelY + 194, 240, 20, Component.literal("Введите команду"));
        promptBox.setMaxLength(180);
        addRenderableWidget(promptBox);
        submitButton = addRenderableWidget(Button.builder(Component.literal("ОТПРАВИТЬ"), b -> askAssistant())
            .bounds(panelX + 154, panelY + 220, 100, 20).build());

        calibrateButton = addRenderableWidget(Button.builder(Component.literal("НАСТРОИТЬ СВЯЗЬ"), b -> {
            if (hasPhysicalSignal()) {
                signalQuality = 100;
                answer = "КАНАЛ ПЕРЕНАСТРОЕН. СИГНАЛ СТАБИЛЕН — 100%.";
            } else {
                signalQuality = 20;
                answer = "НЕТ СИГНАЛА. ПРОВЕРЬТЕ КАБЕЛЬ И АКТИВНЫЙ РЕТРАНСЛЯТОР.";
            }
        }).bounds(panelX + 10, panelY + 220, 136, 20).build());
        closeButton = addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), b -> onClose())
            .bounds(panelX + 322, panelY + 220, 76, 20).build());

        cameraPreviousButton = addRenderableWidget(Button.builder(Component.literal("◀ ПРЕД."), b -> cycleCamera(-1))
            .bounds(panelX + 154, panelY + 126, 112, 20).build());
        cameraNextButton = addRenderableWidget(Button.builder(Component.literal("СЛЕД. ▶"), b -> cycleCamera(1))
            .bounds(panelX + 276, panelY + 126, 122, 20).build());
        refreshCameras();

        accessCodeBox = new EditBox(font, panelX + 128, panelY + 150, 150, 20, Component.literal("Код доступа"));
        accessCodeBox.setMaxLength(8);
        addRenderableWidget(accessCodeBox);
        accessButton = addRenderableWidget(Button.builder(Component.literal("РАЗБЛОКИРОВАТЬ"), b -> unlockTerminal())
            .bounds(panelX + 284, panelY + 150, 114, 20).build());

        refreshSignal();
        updateControlVisibility();
        if (unlocked) setInitialFocus(promptBox);
        else setInitialFocus(accessCodeBox);
    }

    private void updateControlVisibility() {
        boolean animationDone = bootTicks >= 100;
        boolean showAccess = animationDone && !unlocked && !glassesMode;
        boolean showMain = animationDone && unlocked;
        if (accessCodeBox != null) accessCodeBox.visible = showAccess;
        if (accessButton != null) accessButton.visible = showAccess;
        if (promptBox != null) promptBox.visible = showMain;
        if (submitButton != null) submitButton.visible = showMain;
        if (scienceButton != null) scienceButton.visible = showMain;
        if (generalButton != null) generalButton.visible = showMain;
        if (calibrateButton != null) calibrateButton.visible = showMain && !glassesMode;
        if (closeButton != null) closeButton.visible = showMain;
        if (cameraPreviousButton != null) cameraPreviousButton.visible = showMain && !glassesMode && cameraPanelVisible;
        if (cameraNextButton != null) cameraNextButton.visible = showMain && !glassesMode && cameraPanelVisible;
    }

    @Override public void tick() {
        super.tick();
        if (bootTicks < 100) bootTicks++;
        updateControlVisibility();
    }

    private void unlockTerminal() {
        if ("872".equals(accessCodeBox.getValue().trim())) {
            unlocked = true;
            answer = "ДОСТУП ПОДТВЕРЖДЁН. НАУЧНЫЙ МОДУЛЬ NEXOR ЗАГРУЖЕН.";
            updateControlVisibility();
            setInitialFocus(promptBox);
        } else {
            answer = "ОШИБКА ДОСТУПА. ПОДСКАЗКА: ИЩИТЕ СЛУЖЕБНУЮ ЗАПИСКУ В АРХИВНОМ ЯЩИКЕ.";
            accessCodeBox.setValue("");
        }
    }

    private boolean hasPhysicalSignal() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos checkPos = terminalPos != null ? terminalPos
            : mc.player != null ? mc.player.blockPosition() : null;
        return checkPos != null && mc.level.hasNeighborSignal(checkPos);
    }

    private void refreshCameras() {
        cameraPositions.clear();
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        BlockPos origin = terminalPos != null ? terminalPos
            : mc.player != null ? mc.player.blockPosition() : null;
        if (origin == null) return;

        for (int x = -24; x <= 24; x++) {
            for (int y = -8; y <= 8; y++) {
                for (int z = -24; z <= 24; z++) {
                    BlockPos cameraPos = origin.offset(x, y, z);
                    if (!mc.level.hasChunkAt(cameraPos)) continue;
                    if (mc.level.getBlockState(cameraPos).is(ModBlocks.SECURITY_CAMERA.get())) {
                        cameraPositions.add(cameraPos.immutable());
                    }
                }
            }
        }
        cameraPositions.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));
        if (cameraPositions.isEmpty()) selectedCamera = 0;
        else selectedCamera = Math.floorMod(selectedCamera, cameraPositions.size());
    }

    private void cycleCamera(int direction) {
        refreshCameras();
        if (cameraPositions.isEmpty()) {
            answer = "CCTV: КАМЕРЫ НЕ НАЙДЕНЫ. УСТАНОВИТЕ УЗЛЫ КАМЕР И ПОДКЛЮЧИТЕ КАБЕЛЬ.";
            return;
        }
        selectedCamera = Math.floorMod(selectedCamera + direction, cameraPositions.size());
        answer = cameraStatus();
    }

    private String cameraStatus() {
        if (cameraPositions.isEmpty()) return "CCTV: НЕТ ЗАРЕГИСТРИРОВАННЫХ КАМЕР.";
        Minecraft mc = Minecraft.getInstance();
        BlockPos pos = cameraPositions.get(selectedCamera);
        boolean online = mc.level != null && mc.level.hasNeighborSignal(pos);
        return "КАМЕРА " + (selectedCamera + 1) + "/" + cameraPositions.size()
            + " | СЕКТОР: " + pos.toShortString()
            + " | " + (online ? "ONLINE" : "NO SIGNAL");
    }

    private void refreshSignal() {
        signalQuality = hasPhysicalSignal() ? 100 : 35;
        if (signalQuality < 100) {
            answer = "СИГНАЛ НЕ ПОДКЛЮЧЁН. ПОМОЩНИК РАБОТАЕТ В АВАРИЙНОМ ЛОКАЛЬНОМ РЕЖИМЕ.";
        }
    }

    private void askAssistant() {
        String command = promptBox.getValue().trim().toLowerCase(java.util.Locale.ROOT);
        if (command.isBlank()) return;
        if (scientificModule) {
            String moduleAnswer = NexorLabAiModule.answer(command, terminalPos);
            if (moduleAnswer != null) {
                answer = moduleAnswer;
                promptBox.setValue("");
                return;
            }
        } else {
            answer = "NEXOR GENERAL AI // ОБРАБАТЫВАЮ ЗАПРОС...";
            promptBox.setValue("");
            NexorGeneralChat.ask(command, result -> {
                if (Minecraft.getInstance().screen == this) answer = result;
            });
            return;
        }
        if (signalQuality <= 0) {
            answer = "СВЯЗЬ ПОТЕРЯНА. ПРОВЕРЬТЕ ПИТАНИЕ И КАБЕЛЬ РЕТРАНСЛЯТОРА.";
            return;
        }
        switch (command) {
            case "help":
            case "помощь":
                answer = "КОМАНДЫ:\nHELP — список команд\nSTATUS — состояние терминала\nPOWER — сведения о питании\nCAMERAS — сведения о видеонаблюдении\nACCESS — уровни допуска\nINCIDENT — сводка инцидента 872";
                break;
            case "status":
            case "статус":
                answer = "ТЕРМИНАЛ: ONLINE\nКАНАЛ СВЯЗИ: " + signalQuality + "%\nУЗЕЛ: " + (terminalPos == null ? "LOCAL" : terminalPos.toShortString());
                break;
            case "power":
            case "питание": {
                boolean powered = hasPhysicalSignal();
                signalQuality = powered ? 100 : 20;
                answer = powered
                    ? "POWER GRID // ONLINE\\nФизический сигнал обнаружен на терминале.\\nКабельная сеть получает питание.\\nГенератор работает ограниченное время — следите за запасом топливных модулей."
                    : "POWER GRID // OFFLINE\\nСигнал питания отсутствует.\\nПроверьте генератор, ретранслятор и соединение кабелей.";
                break;
            }
            case "cameras":
            case "камеры": {
                cameraPanelVisible = true;
                refreshCameras();
                boolean powered = hasPhysicalSignal();
                signalQuality = powered ? 100 : 20;
                answer = cameraPositions.isEmpty()
                    ? "CCTV: КАМЕРЫ НЕ НАЙДЕНЫ. УСТАНОВИТЕ КАМЕРЫ В СЕКТОРАХ И ПОДКЛЮЧИТЕ ИХ К СЕТИ."
                    : cameraStatus();
                updateControlVisibility();
                break;
            }
            case "camera next":
            case "камера следующая":
            case "камера далее":
                cameraPanelVisible = true;
                cycleCamera(1);
                updateControlVisibility();
                break;
            case "camera prev":
            case "camera previous":
            case "камера предыдущая":
                cameraPanelVisible = true;
                cycleCamera(-1);
                updateControlVisibility();
                break;
            case "access":
            case "доступ":
                answer = "ACCESS LEVELS\nBLUE / 1 — служебные помещения\nRED / 2 — исследовательские сектора\nBLACK / 3 — особо закрытые зоны";
                break;
            case "incident":
            case "инцидент":
                answer = "INCIDENT 872\nОбнаружено движение в вентиляции.\nСотрудникам запрещено входить в сектор C в одиночку.";
                break;
            default:
                answer = "НЕИЗВЕСТНАЯ КОМАНДА. ВВЕДИТЕ HELP / ПОМОЩЬ.";
                break;
        }
        signalQuality = Math.max(0, signalQuality - 4);
        promptBox.setValue("");
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelX = this.width / 2 - 205;
        int panelY = this.height / 2 - 125;
        g.fill(panelX, panelY, panelX + 410, panelY + 250, 0xF0101820);
        g.fill(panelX, panelY, panelX + 410, panelY + 22, 0xFF102C3A);

        if (bootTicks < 45) {
            g.drawString(font, "NEXOR FACILITY BIOS v4.8", panelX + 24, panelY + 52, 0xFF8DEBFF, false);
            g.drawString(font, "ПРОВЕРКА ПАМЯТИ И СИСТЕМНЫХ УЗЛОВ...", panelX + 24, panelY + 78, 0xFFD0D8DC, false);
            g.drawString(font, "ЗАГРУЗКА: " + Math.min(100, bootTicks * 2) + "%", panelX + 24, panelY + 104, 0xFF64C98B, false);
            g.fill(panelX + 24, panelY + 124, panelX + 382, panelY + 132, 0xFF263B46);
            g.fill(panelX + 24, panelY + 124, panelX + 24 + (358 * Math.min(45, bootTicks) / 45), panelY + 132, 0xFF54C9E8);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        if (bootTicks < 100) {
            int reveal = Math.min(34, (bootTicks - 45) * 2);
            g.drawString(font, "NEXOR // FACILITY TERMINAL", panelX + 24, panelY + 48, 0xFF8DEBFF, false);
            int pulse = bootTicks % 10;
            int orbX = panelX + 48;
            int orbY = panelY + 91;
            int radius = 15 + pulse / 2;
            g.fill(orbX - radius, orbY - radius, orbX + radius, orbY + radius, 0xFF123C50);
            g.fill(orbX - 11, orbY - 11, orbX + 11, orbY + 11, 0xFF267D9A);
            g.fill(orbX - 5, orbY - 5, orbX + 5, orbY + 5, 0xFFB7F5FF);
            String greeting = "ЧЕМ Я МОГУ БЫТЬ ПОЛЕЗЕН ДЛЯ ЭТОГО ТИПА?";
            g.drawString(font, greeting.substring(0, Math.min(greeting.length(), reveal)), panelX + 88, panelY + 83, 0xFFFFFFFF, false);
            g.drawString(font, "ЗАГРУЗКА ТЕКСТОВОЙ КОНСОЛИ...", panelX + 88, panelY + 104, 0xFF64C98B, false);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        g.drawString(font, glassesMode ? "NEXOR SMART GOGGLES // VOICE-LINK" : "NEXOR FACILITY TERMINAL // 872", panelX + 10, panelY + 7, 0xFF8DEBFF, false);
        if (!unlocked && !glassesMode) {
            g.drawString(font, "ТЕРМИНАЛ ЗАБЛОКИРОВАН", panelX + 112, panelY + 76, 0xFFFF7777, false);
            g.drawString(font, "Введите код из найденных исследовательских записок.", panelX + 58, panelY + 104, 0xFFD0D8DC, false);
            g.drawString(font, answer, panelX + 58, panelY + 128, 0xFFFFD27A, false);
        } else {
            if (!glassesMode) {
                g.drawString(font, "АРХИВ", panelX + 12, panelY + 27, 0xFF7ED6E8, false);
                String[] lines = CONTENT[selected];
                for (int i = 0; i < lines.length; i++)
                    g.drawString(font, lines[i], panelX + 12, panelY + 174 + i * 10, i == 0 ? 0xFFFFD27A : 0xFFD0D8DC, false);
            }
            int aiX = glassesMode ? panelX + 12 : panelX + 154;
            int aiY = panelY + 62;
            g.drawString(font, scientificModule ? "NEXOR // АРХИВ / КОМАНДЫ" : "NEXOR // TEXT CONSOLE",
                aiX, aiY, 0xFF7ED6E8, false);
            g.drawString(font, "SIGNAL: " + signalQuality + "%", aiX, aiY + 14,
                signalQuality > 24 ? 0xFF64C98B : 0xFFFF7777, false);
            if (cameraPanelVisible && !glassesMode) {
                g.drawString(font, cameraStatus(), aiX, aiY + 36, 0xFF8DEBFF, false);
                g.drawString(font, "ПРЕД./СЛЕД. — ПЕРЕКЛЮЧИТЬ КАНАЛ CCTV", aiX, aiY + 51, 0xFFB4C7D0, false);
                List<FormattedCharSequence> wrapped = font.split(Component.literal(answer), 240);
                for (int i = 0; i < Math.min(3, wrapped.size()); i++)
                    g.drawString(font, wrapped.get(i), aiX, aiY + 72 + i * 12, 0xFFD0D8DC, false);
            } else {
                List<FormattedCharSequence> wrapped = font.split(Component.literal(answer), glassesMode ? 380 : 240);
                for (int i = 0; i < Math.min(7, wrapped.size()); i++)
                    g.drawString(font, wrapped.get(i), aiX, aiY + 36 + i * 12, 0xFFD0D8DC, false);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}