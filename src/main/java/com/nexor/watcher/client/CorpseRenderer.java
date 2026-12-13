package com.nexor.watcher.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.CorpseEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Axis;

public class CorpseRenderer extends EntityRenderer<CorpseEntity> {
    private final CorpseModel model;

    public CorpseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new CorpseModel(context.bakeLayer(CorpseModel.LAYER));
        this.shadowRadius = 0.25F;
    }

    @Override public void render(CorpseEntity entity, float entityYaw, float partialTick,
                                 PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.125D, 0.0D);
        // Preserve the corpse's individual placement direction instead of rendering every body along the same axis.
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        model.setupAnim(entity, 0, 0, 0, 0, 0);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(getTextureLocation(entity)));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override public ResourceLocation getTextureLocation(CorpseEntity entity) {
        return new ResourceLocation(NexorWatcher.MODID, entity.isSoldier()
            ? "textures/entity/corpse_soldier.png" : "textures/entity/corpse_scientist.png");
    }
}