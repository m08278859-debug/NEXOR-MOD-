package com.nexor.watcher.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class SpaceShuttleRenderer extends EntityRenderer<SpaceShuttleEntity> {
    private static final ResourceLocation TEXTURE =
        new ResourceLocation("minecraft", "textures/block/iron_block.png");
    private final SpaceShuttleModel model;

    public SpaceShuttleRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new SpaceShuttleModel(context.bakeLayer(SpaceShuttleModel.LAYER));
        this.shadowRadius = 1.45F;
    }

    @Override
    public void render(SpaceShuttleEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 1.18D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
        poseStack.scale(1.0F, -1.0F, -1.0F);
        model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick,
            entity.getYRot(), entity.getXRot());
        model.renderToBuffer(poseStack,
            buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
            packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SpaceShuttleEntity entity) {
        return TEXTURE;
    }
}
