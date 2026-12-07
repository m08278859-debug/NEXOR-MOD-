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

/** Converted NEXOR day/night GEO rigs, scaled to the Watcher collision dimensions. */
public class WatcherPackModel extends HierarchicalModel<WatcherEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("nexorwatcher", "watcher_pack"), "main");
    private final ModelPart root, day, night;
    public WatcherPackModel(ModelPart root) { this.root = root; this.day = root.getChild("day"); this.night = root.getChild("night"); }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition day = root.addOrReplaceChild("day", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
        PartDefinition day_root = day.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition day_pelvis = day_root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_pelvis.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -1.5F, -1.25F, 4.0F, 2.5F, 2.5F), PartPose.ZERO);
        PartDefinition day_torso = day_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -5.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_torso.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 80).addBox(-2.5F, -8.0F, -1.5F, 5.0F, 8.0F, 3.0F), PartPose.ZERO);
        day_torso.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(256, 80).addBox(-1.75F, -7.5F, -1.75F, 3.5F, 4.0F, 3.5F), PartPose.ZERO);
        PartDefinition day_neck = day_torso.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -13.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_neck.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(208, 0).addBox(-0.75F, -2.5F, -0.75F, 1.5F, 2.5F, 1.5F), PartPose.ZERO);
        PartDefinition day_head = day_neck.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_head.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 256).addBox(-1.75F, -4.0F, -2.25F, 3.5F, 4.0F, 4.5F), PartPose.ZERO);
        day_head.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(320, 0).addBox(-1.25F, -2.0F, -2.35F, 0.75F, 0.5F, 0.25F), PartPose.ZERO);
        day_head.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(320, 16).addBox(0.5F, -2.0F, -2.35F, 0.75F, 0.5F, 0.25F), PartPose.ZERO);
        PartDefinition day_left_arm = day_torso.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(2.75F, -12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_left_arm.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(256, 256).addBox(-0.25F, -0.5F, -0.75F, 1.25F, 8.5F, 1.5F), PartPose.ZERO);
        day_left_arm.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(352, 256).addBox(-0.15F, 8.0F, -0.6F, 1.0F, 8.5F, 1.25F), PartPose.ZERO);
        day_left_arm.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(432, 256).addBox(0.0F, 16.5F, -0.75F, 0.75F, 2.5F, 1.5F), PartPose.ZERO);
        PartDefinition day_right_arm = day_torso.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.75F, -12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_right_arm.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(256, 256).mirror().addBox(-1.0F, -0.5F, -0.75F, 1.25F, 8.5F, 1.5F), PartPose.ZERO);
        day_right_arm.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(352, 256).mirror().addBox(-0.85F, 8.0F, -0.6F, 1.0F, 8.5F, 1.25F), PartPose.ZERO);
        day_right_arm.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(432, 256).mirror().addBox(-0.75F, 16.5F, -0.75F, 0.75F, 2.5F, 1.5F), PartPose.ZERO);
        PartDefinition day_left_leg = day_pelvis.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(1.25F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_left_leg.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 400).addBox(-0.75F, 0.0F, -0.75F, 1.5F, 7.5F, 1.5F), PartPose.ZERO);
        day_left_leg.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(96, 400).addBox(-0.65F, 7.5F, -0.6F, 1.25F, 7.5F, 1.25F), PartPose.ZERO);
        PartDefinition day_right_leg = day_pelvis.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.25F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        day_right_leg.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 400).mirror().addBox(-0.75F, 0.0F, -0.75F, 1.5F, 7.5F, 1.5F), PartPose.ZERO);
        day_right_leg.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(96, 400).mirror().addBox(-0.6F, 7.5F, -0.6F, 1.25F, 7.5F, 1.25F), PartPose.ZERO);
        PartDefinition night = root.addOrReplaceChild("night", CubeListBuilder.create(), PartPose.offset(0.0F, 2.6667F, 0.0F));
        PartDefinition night_root = night.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition night_pelvis = night_root.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -10.6667F, 1.7778F, 0.0F, 0.0F, 0.0F));
        night_pelvis.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.5556F, -2.6667F, 8.0F, 5.3333F, 5.3333F), PartPose.ZERO);
        PartDefinition night_torso = night_pelvis.addOrReplaceChild("torso", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -14.2222F, 1.7778F, 0.3142F, 0.0F, 0.0F));
        night_torso.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 24).addBox(-5.3333F, -16.0F, -3.5556F, 10.6667F, 16.0F, 7.1111F), PartPose.ZERO);
        night_torso.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(80, 24).addBox(-5.7778F, -6.2222F, -4.4444F, 11.5556F, 1.7778F, 8.0F), PartPose.ZERO);
        night_torso.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(80, 48).addBox(-5.7778F, -9.7778F, -4.4444F, 11.5556F, 1.7778F, 8.0F), PartPose.ZERO);
        night_torso.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(168, 24).addBox(-1.7778F, -16.0F, 3.5556F, 3.5556F, 14.2222F, 2.6667F), PartPose.ZERO);
        PartDefinition night_neck = night_torso.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -30.2222F, 0.8889F, 0.4363F, 0.0F, 0.0F));
        night_neck.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.7778F, -6.2222F, -1.7778F, 3.5556F, 6.2222F, 3.5556F), PartPose.ZERO);
        PartDefinition night_head = night_neck.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -36.4444F, 0.0F, -0.6109F, 0.0F, 0.0F));
        night_head.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 80).addBox(-4.0F, -8.8889F, -6.2222F, 8.0F, 8.8889F, 9.7778F), PartPose.ZERO);
        night_head.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(80, 80).addBox(-3.1111F, -0.8889F, -5.7778F, 6.2222F, 2.6667F, 7.1111F), PartPose.ZERO);
        night_head.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(136, 0).addBox(-2.8444F, -4.8889F, -6.4889F, 1.9556F, 1.3333F, 0.5333F), PartPose.ZERO);
        night_head.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(136, 8).addBox(0.8889F, -4.8889F, -6.4889F, 1.9556F, 1.3333F, 0.5333F), PartPose.ZERO);
        PartDefinition night_left_arm = night_torso.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(6.2222F, -27.5556F, 0.0F, -0.4363F, 0.0F, -0.1745F));
        night_left_arm.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 120).addBox(-0.8889F, -0.8889F, -1.7778F, 2.6667F, 18.6667F, 3.5556F), PartPose.ZERO);
        night_left_arm.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(32, 120).addBox(-0.4444F, 17.7778F, -2.2222F, 2.2222F, 18.6667F, 3.1111F), PartPose.ZERO);
        night_left_arm.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(56, 120).addBox(0.0F, 36.4444F, -2.6667F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        night_left_arm.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(64, 120).addBox(0.8889F, 36.4444F, -1.3333F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        night_left_arm.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(72, 120).addBox(0.0F, 36.4444F, 0.0F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        PartDefinition night_right_arm = night_torso.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-6.2222F, -27.5556F, 0.0F, -0.4363F, 0.0F, 0.1745F));
        night_right_arm.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(0, 120).mirror().addBox(-1.7778F, -0.8889F, -1.7778F, 2.6667F, 18.6667F, 3.5556F), PartPose.ZERO);
        night_right_arm.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(32, 120).mirror().addBox(-1.7778F, 17.7778F, -2.2222F, 2.2222F, 18.6667F, 3.1111F), PartPose.ZERO);
        night_right_arm.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(56, 120).addBox(-0.8889F, 36.4444F, -2.6667F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        night_right_arm.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(64, 120).addBox(-1.7778F, 36.4444F, -1.3333F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        night_right_arm.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(72, 120).addBox(-0.8889F, 36.4444F, 0.0F, 0.8889F, 7.1111F, 0.8889F), PartPose.ZERO);
        PartDefinition night_left_leg = night_pelvis.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(2.6667F, -8.8889F, 1.7778F, -0.2094F, 0.0F, 0.0F));
        night_left_leg.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(88, 120).addBox(-1.3333F, -0.8889F, -1.7778F, 3.1111F, 16.0F, 3.5556F), PartPose.ZERO);
        night_left_leg.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(120, 120).addBox(-0.8889F, 14.2222F, -2.6667F, 2.6667F, 16.0F, 3.1111F), PartPose.ZERO);
        PartDefinition night_right_leg = night_pelvis.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.6667F, -8.8889F, 1.7778F, -0.2094F, 0.0F, 0.0F));
        night_right_leg.addOrReplaceChild("cube_0", CubeListBuilder.create().texOffs(88, 120).mirror().addBox(-1.7778F, -0.8889F, -1.7778F, 3.1111F, 16.0F, 3.5556F), PartPose.ZERO);
        night_right_leg.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(120, 120).mirror().addBox(-1.7778F, 14.2222F, -2.6667F, 2.6667F, 16.0F, 3.1111F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 512, 512);
    }
    @Override public ModelPart root() { return root; }
    @Override public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        boolean hunt = entity.isSuperForm(); day.visible = !hunt; night.visible = hunt;
        float yaw = netHeadYaw * (Mth.PI / 180.0F), pitch = headPitch * (Mth.PI / 180.0F);
        ModelPart dayHead = day.getChild("root").getChild("pelvis").getChild("torso").getChild("neck").getChild("head");
        ModelPart nightHead = night.getChild("root").getChild("pelvis").getChild("torso").getChild("neck").getChild("head");
        dayHead.yRot = yaw; dayHead.xRot += pitch; nightHead.yRot = yaw; nightHead.xRot += pitch;
        ModelPart dayTorso = day.getChild("root").getChild("pelvis").getChild("torso");
        ModelPart nightTorso = night.getChild("root").getChild("pelvis").getChild("torso");
        dayTorso.xRot += Mth.sin(ageInTicks * 0.06F) * 0.018F; nightTorso.xRot += Mth.sin(ageInTicks * 0.08F) * 0.025F;
        animateLimb(day, limbSwing, limbSwingAmount, 1.0F); animateLimb(night, limbSwing, limbSwingAmount, 1.18F);
    }
    private static void animateLimb(ModelPart group, float limbSwing, float amount, float strength) {
        ModelPart pelvis = group.getChild("root").getChild("pelvis"), torso = pelvis.getChild("torso");
        ModelPart leftArm = torso.getChild("left_arm"), rightArm = torso.getChild("right_arm");
        ModelPart leftLeg = pelvis.getChild("left_leg"), rightLeg = pelvis.getChild("right_leg");
        leftArm.xRot += Mth.cos(limbSwing * 0.6662F) * 1.15F * amount * strength;
        rightArm.xRot += Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.15F * amount * strength;
        leftLeg.xRot += Mth.cos(limbSwing * 0.6662F + Mth.PI) * amount * strength;
        rightLeg.xRot += Mth.cos(limbSwing * 0.6662F) * amount * strength;
    }
}
