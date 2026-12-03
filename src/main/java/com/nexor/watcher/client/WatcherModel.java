package com.nexor.watcher.client;

import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class WatcherModel extends HierarchicalModel<WatcherEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("nexorwatcher", "watcher"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public WatcherModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Tall, narrow silhouette. Each body part has its own non-overlapping
        // 64x64 UV region so no limb samples transparent pixels from another part.
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
            .texOffs(48, 0).addBox(-2.5F, -4.0F, -4.55F, 1.5F, 1.0F, 0.8F)
            .texOffs(48, 0).mirror().addBox(1.0F, -4.0F, -4.55F, 1.5F, 1.0F, 0.8F),
            PartPose.offset(0.0F, -1.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 13.0F, 4.0F),
            PartPose.ZERO);

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(32, 48).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 14.0F, 3.0F),
            PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(40, 16).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 14.0F, 3.0F),
            PartPose.offset(-5.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            PartPose.offset(2.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            PartPose.offset(-2.0F, 12.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F);
        body.yRot = Mth.sin(ageInTicks * 0.025F) * 0.035F;
        body.xRot = Mth.sin(ageInTicks * 0.018F) * 0.025F;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.35F * limbSwingAmount;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.35F * limbSwingAmount;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.1F * limbSwingAmount;
        if (limbSwingAmount < 0.05F) {
            leftArm.xRot = -0.08F + Mth.sin(ageInTicks * 0.045F) * 0.035F;
            rightArm.xRot = 0.18F - leftArm.xRot;
        }
    }
}
