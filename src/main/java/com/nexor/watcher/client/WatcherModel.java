package com.nexor.watcher.client;

import com.nexor.watcher.entity.WatcherEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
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
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public WatcherModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -8.0F, -4.0F, 9.0F, 9.0F, 8.0F)
            .texOffs(34, 0).addBox(-3.0F, -5.0F, -5.0F, 6.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        // Separate raised eye meshes sit in front of the face instead of being only painted pixels.
        head.addOrReplaceChild("left_white_eye", CubeListBuilder.create()
            .texOffs(6, 10).addBox(-3.0F, -5.2F, -4.75F, 3.0F, 3.0F, 0.8F),
            PartPose.ZERO);
        head.addOrReplaceChild("right_white_eye", CubeListBuilder.create()
            .texOffs(11, 10).addBox(0.0F, -5.2F, -4.75F, 3.0F, 3.0F, 0.8F),
            PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 18).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 15.0F, 6.0F)
            .texOffs(32, 18).addBox(-6.0F, 2.0F, -3.5F, 12.0F, 3.0F, 7.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(0, 40).addBox(-1.5F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F)
            .texOffs(16, 40).addBox(-2.0F, 14.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offset(6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 40).mirror().addBox(-2.5F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F)
            .texOffs(16, 40).mirror().addBox(-3.0F, 14.0F, -2.5F, 5.0F, 5.0F, 5.0F),
            PartPose.offset(-6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(36, 40).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 13.0F, 5.0F),
            PartPose.offset(2.5F, 15.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(36, 40).mirror().addBox(-2.0F, 0.0F, -2.5F, 4.0F, 13.0F, 5.0F),
            PartPose.offset(-2.5F, 15.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F);
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.8F * limbSwingAmount;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.8F * limbSwingAmount;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.3F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.3F * limbSwingAmount;
        leftArm.zRot = 0.08F;
        rightArm.zRot = -0.08F;
    }
}