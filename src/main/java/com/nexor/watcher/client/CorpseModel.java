package com.nexor.watcher.client;

import com.nexor.watcher.entity.CorpseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.resources.ResourceLocation;

public class CorpseModel extends EntityModel<CorpseEntity> {
    public static final ModelLayerLocation LAYER =
        new ModelLayerLocation(new ResourceLocation("nexorwatcher", "corpse"), "main");
    private final ModelPart root;

    public CorpseModel(ModelPart root) { this.root = root; }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(16, 16)
            .addBox(-4.0F, -2.0F, -7.0F, 8.0F, 4.0F, 12.0F), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4.0F, -3.0F, -13.0F, 8.0F, 6.0F, 6.0F), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16)
            .addBox(4.0F, -1.5F, -6.0F, 3.0F, 3.0F, 10.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 32)
            .addBox(-7.0F, -1.5F, -6.0F, 3.0F, 3.0F, 10.0F), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 32)
            .addBox(1.0F, -1.5F, 4.0F, 3.0F, 3.0F, 9.0F), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 32)
            .addBox(-4.0F, -1.5F, 4.0F, 3.0F, 3.0F, 9.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    @Override public void setupAnim(CorpseEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
    }
}