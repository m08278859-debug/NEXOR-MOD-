package com.nexor.watcher.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;

/**
 * Client-side CCTV monitor. The camera view is moved to the selected fixed
 * security-camera position; closing the monitor always restores the prior view.
 */
public final class CameraFeedScreen extends Screen {
    private final BlockPos cameraPos;
    private Entity previousCamera;
    private ArmorStand cameraAnchor;
    private boolean cameraInstalled;

    public CameraFeedScreen(BlockPos cameraPos) {
        super(Component.literal("NEXOR CCTV"));
        this.cameraPos = cameraPos.immutable();
    }

    @Override protected void init() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && !cameraInstalled) {
            previousCamera = mc.getCameraEntity();
            cameraAnchor = EntityType.ARMOR_STAND.create(mc.level);
            if (cameraAnchor != null) {
                cameraAnchor.setInvisible(true);
                cameraAnchor.setNoGravity(true);
                cameraAnchor.setInvulnerable(true);
                cameraAnchor.setPos(cameraPos.getX() + 0.5D, cameraPos.getY() + 0.65D, cameraPos.getZ() + 0.5D);
                cameraAnchor.setYRot(180.0F);
                cameraAnchor.setXRot(0.0F);
                mc.level.addEntity(cameraAnchor.getId(), cameraAnchor);
                mc.setCameraEntity(cameraAnchor);
                cameraInstalled = true;
            }
        }
        addRenderableWidget(Button.builder(Component.literal("ВЕРНУТЬСЯ"), b -> onClose())
            .bounds(this.width - 112, 12, 100, 20).build());
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Do not dim the world: the live 3D world behind this HUD is the camera feed.
        graphics.fill(8, 8, 210, 57, 0xB0101820);
        graphics.drawString(this.font, "NEXOR CCTV // LIVE", 16, 16, 0xFF80E8F5, false);
        graphics.drawString(this.font, "CAM " + cameraPos.toShortString(), 16, 29, 0xFFFFFFFF, false);
        graphics.drawString(this.font, "SIGNAL: CONNECTED", 16, 42, 0xFF67E69A, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public void onClose() {
        Minecraft mc = Minecraft.getInstance();
        if (cameraInstalled) {
            if (cameraAnchor != null) cameraAnchor.discard();
            if (mc.player != null) mc.setCameraEntity(previousCamera == null ? mc.player : previousCamera);
            cameraInstalled = false;
        }
        super.onClose();
    }

    @Override public boolean isPauseScreen() { return false; }
}
