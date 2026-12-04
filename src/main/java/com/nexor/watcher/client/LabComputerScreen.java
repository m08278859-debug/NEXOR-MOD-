package com.nexor.watcher.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.Button;

public final class LabComputerScreen extends Screen {
    private int selected = 0;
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

    public LabComputerScreen() {
        super(Component.literal("NEXOR // LAB TERMINAL"));
    }

    @Override protected void init() {
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 92;
        for (int i = 0; i < FILES.length; i++) {
            final int index = i;
            addRenderableWidget(Button.builder(Component.literal(FILES[i]), b -> selected = index)
                .bounds(left - 142, top + i * 27, 136, 22).build());
        }
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), b -> onClose())
            .bounds(this.width / 2 + 92, this.height / 2 + 105, 58, 20).build());
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int left = this.width / 2 - 150;
        int top = this.height / 2 - 92;
        g.fill(left - 154, top - 25, left + 158, top + 145, 0xF0101820);
        g.fill(left - 154, top - 25, left + 158, top - 7, 0xFF102C3A);
        g.drawString(font, "NEXOR FACILITY TERMINAL // 872", left - 146, top - 20, 0xFF8DEBFF, false);
        g.drawString(font, "FILE VIEWER", left + 2, top - 1, 0xFF7ED6E8, false);
        String[] lines = CONTENT[selected];
        for (int i = 0; i < lines.length; i++)
            g.drawString(font, lines[i], left + 2, top + 19 + i * 17, i == 0 ? 0xFFFFD27A : 0xFFD0D8DC, false);
        g.drawString(font, "LOCAL NETWORK: CONNECTED", left - 146, top + 126, 0xFF64C98B, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
