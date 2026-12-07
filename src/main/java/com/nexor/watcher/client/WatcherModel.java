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

/**
 * NEXOR Watcher — a custom, hunched containment creature.
 * The silhouette is built from separate articulated meshes so the creature
 * reads as an original model rather than a reskinned vanilla zombie.
 */
public class WatcherModel extends HierarchicalModel<WatcherEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("nexorwatcher", "watcher"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart torso;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart spine;
    private final ModelPart huntForm;
    private final ModelPart huntHead, huntTorso, huntLeftArm, huntRightArm, huntLeftLeg, huntRightLeg;

    public WatcherModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.torso = root.getChild("torso");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.spine = root.getChild("spine");
        this.huntForm = root.getChild("hunt_form");
        this.huntHead = huntForm.getChild("hunt_head");
        this.huntTorso = huntForm.getChild("hunt_torso");
        this.huntLeftArm = huntForm.getChild("hunt_left_arm");
        this.huntRightArm = huntForm.getChild("hunt_right_arm");
        this.huntLeftLeg = huntForm.getChild("hunt_left_leg");
        this.huntRightLeg = huntForm.getChild("hunt_right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -7.5F, -4.0F, 9.0F, 8.0F, 8.0F)
            .texOffs(272, 0).addBox(-3.5F, -2.0F, -5.0F, 7.0F, 3.0F, 2.0F)
            .texOffs(0, 144).addBox(-2.5F, -0.5F, -5.25F, 5.0F, 2.0F, 1.5F),
            PartPose.offset(0.0F, -1.0F, -1.0F));
        // Recessed brow and two raised pale eyes.
        head.addOrReplaceChild("brow", CubeListBuilder.create()
            .texOffs(272, 48).addBox(-4.0F, -6.0F, -4.65F, 8.0F, 1.5F, 1.5F),
            PartPose.ZERO);
        head.addOrReplaceChild("left_eye", CubeListBuilder.create()
            .texOffs(144, 144).addBox(-3.0F, -4.8F, -4.9F, 2.2F, 2.5F, 1.0F),
            PartPose.ZERO);
        head.addOrReplaceChild("right_eye", CubeListBuilder.create()
            .texOffs(200, 144).addBox(0.8F, -4.8F, -4.9F, 2.2F, 2.5F, 1.0F),
            PartPose.ZERO);
        // Uneven temple growths and a lower jaw create a more distinctive profile.
        head.addOrReplaceChild("left_temple", CubeListBuilder.create()
            .texOffs(288, 96).addBox(-5.0F, -3.0F, -1.5F, 1.5F, 4.0F, 3.0F),
            PartPose.ZERO);
        head.addOrReplaceChild("right_temple", CubeListBuilder.create()
            .texOffs(360, 96).addBox(3.5F, -2.0F, -1.5F, 1.5F, 3.0F, 3.0F),
            PartPose.ZERO);

        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0, 192).addBox(-5.0F, -1.0F, -3.5F, 10.0F, 13.0F, 7.0F)
            .texOffs(272, 192).addBox(-6.0F, 0.0F, -3.0F, 12.0F, 4.0F, 6.0F)
            .texOffs(0, 368).addBox(-3.5F, 8.0F, -4.0F, 7.0F, 4.0F, 1.5F),
            PartPose.offset(0.0F, 1.0F, 0.0F));
        // Raised rib plates are actual geometry, not painted stripes.
        for (int i = 0; i < 3; i++) {
            float y = 3.0F + i * 2.4F;
            torso.addOrReplaceChild("rib_" + i, CubeListBuilder.create()
                .texOffs(36, 36 + i * 4).addBox(-4.2F, y, -4.0F, 8.4F, 1.0F, 1.0F),
                PartPose.ZERO);
        }
        torso.addOrReplaceChild("left_shoulder_plate", CubeListBuilder.create()
            .texOffs(0, 416).addBox(3.5F, -2.0F, -3.5F, 4.0F, 4.0F, 6.0F),
            PartPose.ZERO);
        torso.addOrReplaceChild("right_shoulder_plate", CubeListBuilder.create()
            .texOffs(160, 416).addBox(-7.5F, -2.0F, -3.5F, 4.0F, 4.0F, 6.0F),
            PartPose.ZERO);

        PartDefinition spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
            .texOffs(320, 384).addBox(-1.5F, 0.0F, 2.5F, 3.0F, 12.0F, 2.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            spine.addOrReplaceChild("vertebra_" + i, CubeListBuilder.create()
                .texOffs(416, 384).addBox(-2.0F, i * 2.6F, 3.5F, 4.0F, 1.5F, 1.5F),
                PartPose.ZERO);
        }

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(0, 304).addBox(-1.5F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F)
            .texOffs(128, 304).addBox(-2.0F, 10.0F, -2.5F, 5.0F, 8.0F, 5.0F)
            .texOffs(256, 304).addBox(-2.0F, 16.0F, -3.0F, 5.0F, 4.0F, 6.0F),
            PartPose.offset(6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 304).mirror().addBox(-2.5F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F)
            .texOffs(128, 304).mirror().addBox(-3.0F, 10.0F, -2.5F, 5.0F, 8.0F, 5.0F)
            .texOffs(256, 304).mirror().addBox(-3.0F, 16.0F, -3.0F, 5.0F, 4.0F, 6.0F),
            PartPose.offset(-6.0F, 2.0F, 0.0F));

        // Long, separated claws make the hands readable in first- and third-person view.
        root.addOrReplaceChild("left_claws", CubeListBuilder.create()
            .texOffs(384, 0).addBox(-1.8F, 0.0F, -3.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(384, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 6.0F, 1.0F)
            .texOffs(384, 0).addBox(1.7F, 0.0F, -2.8F, 1.0F, 4.0F, 1.0F),
            PartPose.offset(6.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("right_claws", CubeListBuilder.create()
            .texOffs(384, 0).mirror().addBox(-2.8F, 0.0F, -3.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(384, 0).mirror().addBox(-1.0F, 0.0F, -3.0F, 1.0F, 6.0F, 1.0F)
            .texOffs(384, 0).mirror().addBox(0.7F, 0.0F, -2.8F, 1.0F, 4.0F, 1.0F),
            PartPose.offset(-6.0F, 20.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F)
            .texOffs(144, 0).addBox(-2.5F, 8.0F, -3.0F, 5.0F, 5.0F, 6.0F),
            PartPose.offset(2.5F, 14.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 0).mirror().addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F)
            .texOffs(144, 0).mirror().addBox(-2.5F, 8.0F, -3.0F, 5.0F, 5.0F, 6.0F),
            PartPose.offset(-2.5F, 14.0F, 0.0F));

        // Independent four-block night-hunt geometry, not a scaled daytime mesh.
        PartDefinition hunt = root.addOrReplaceChild("hunt_form", CubeListBuilder.create(), PartPose.ZERO);
        hunt.addOrReplaceChild("hunt_head", CubeListBuilder.create().texOffs(0, 0).addBox(-6,-8,-5,12,12,10).texOffs(352, 0).addBox(-4,1,-6,8,4,3).texOffs(0, 192).addBox(-7,-4,-5.5F,14,2,2), PartPose.offset(0,-2,-1));
        hunt.addOrReplaceChild("hunt_torso", CubeListBuilder.create().texOffs(0, 224).addBox(-8,0,-5,16,28,10).texOffs(320, 224).addBox(-9,2,-4,18,7,8).texOffs(0, 384).addBox(-5,22,-5.5F,10,6,1.5F), PartPose.ZERO);
        hunt.addOrReplaceChild("hunt_left_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-3,0,-3.5F,7,18,7).texOffs(224, 0).addBox(-3.5F,16,-4,8,12,8).texOffs(256, 384).addBox(-3,26,-5,7,5,9), PartPose.offset(10,2,0));
        hunt.addOrReplaceChild("hunt_right_arm", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4,0,-3.5F,7,18,7).texOffs(224, 0).mirror().addBox(-4.5F,16,-4,8,12,8).texOffs(256, 384).mirror().addBox(-4,26,-5,7,5,9), PartPose.offset(-10,2,0));
        hunt.addOrReplaceChild("hunt_left_leg", CubeListBuilder.create().texOffs(0, 0).addBox(-4,0,-4,8,15,8).texOffs(256, 256).addBox(-3.5F,14,-3.5F,7,12,7).texOffs(0, 416).addBox(-5,25,-6,10,4,12), PartPose.offset(4,24,0));
        hunt.addOrReplaceChild("hunt_right_leg", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-4,0,-4,8,15,8).texOffs(256, 256).mirror().addBox(-3.5F,14,-3.5F,7,12,7).texOffs(0, 416).mirror().addBox(-5,25,-6,10,4,12), PartPose.offset(-4,24,0));
        hunt.addOrReplaceChild("hunt_back_spines", CubeListBuilder.create().texOffs(384, 96).addBox(-2,2,4,4,15,3).texOffs(384, 240).addBox(-6,7,4,3,10,3).addBox(3,7,4,3,10,3), PartPose.ZERO);
        hunt.addOrReplaceChild("hunt_left_claws", CubeListBuilder.create().texOffs(448, 0).addBox(-2.5F,0,-2,1,8,1).addBox(0,0,-2,1,10,1).addBox(2,0,-2,1,7,1), PartPose.offset(10,30,-1));
        hunt.addOrReplaceChild("hunt_right_claws", CubeListBuilder.create().texOffs(448, 0).mirror().addBox(-3,0,-2,1,8,1).addBox(-1,0,-2,1,10,1).addBox(1.5F,0,-2,1,7,1), PartPose.offset(-10,30,-1));

        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
        boolean hunt = entity.isSuperForm();
        head.visible = torso.visible = leftArm.visible = rightArm.visible = leftLeg.visible = rightLeg.visible = spine.visible = !hunt;
        root.getChild("left_claws").visible = !hunt;
        root.getChild("right_claws").visible = !hunt;
        huntForm.visible = hunt;
        if (hunt) {
            huntHead.yRot = netHeadYaw * (Mth.PI / 180F);
            huntHead.xRot = headPitch * (Mth.PI / 180F) - 0.08F;
            huntTorso.xRot = -0.10F + Mth.sin(ageInTicks * 0.055F) * 0.035F;
            huntLeftArm.xRot = -0.42F + Mth.cos(limbSwing * 0.52F) * 0.95F * limbSwingAmount;
            huntRightArm.xRot = -0.42F + Mth.cos(limbSwing * 0.52F + Mth.PI) * 0.95F * limbSwingAmount;
            huntLeftArm.zRot = 0.10F; huntRightArm.zRot = -0.10F;
            huntLeftLeg.xRot = Mth.cos(limbSwing * 0.52F) * 0.95F * limbSwingAmount;
            huntRightLeg.xRot = Mth.cos(limbSwing * 0.52F + Mth.PI) * 0.95F * limbSwingAmount;
            return;
        }
        head.yRot = netHeadYaw * (Mth.PI / 180F);
        head.xRot = headPitch * (Mth.PI / 180F) + 0.06F;
        torso.xRot = 0.10F + Mth.sin(ageInTicks * 0.07F) * 0.025F;
        spine.xRot = -0.08F;
        rightArm.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.45F * limbSwingAmount - 0.18F;
        leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 1.45F * limbSwingAmount - 0.18F;
        rightArm.zRot = -0.12F;
        leftArm.zRot = 0.12F;
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.15F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + Mth.PI) * 1.15F * limbSwingAmount;
    }
}
