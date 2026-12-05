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

    public WatcherModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.torso = root.getChild("torso");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.spine = root.getChild("spine");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -7.5F, -4.0F, 9.0F, 8.0F, 8.0F)
            .texOffs(34, 0).addBox(-3.5F, -2.0F, -5.0F, 7.0F, 3.0F, 2.0F)
            .texOffs(0, 18).addBox(-2.5F, -0.5F, -5.25F, 5.0F, 2.0F, 1.5F),
            PartPose.offset(0.0F, -1.0F, -1.0F));
        // Recessed brow and two raised pale eyes.
        head.addOrReplaceChild("brow", CubeListBuilder.create()
            .texOffs(34, 6).addBox(-4.0F, -6.0F, -4.65F, 8.0F, 1.5F, 1.5F),
            PartPose.ZERO);
        head.addOrReplaceChild("left_eye", CubeListBuilder.create()
            .texOffs(18, 18).addBox(-3.0F, -4.8F, -4.9F, 2.2F, 2.5F, 1.0F),
            PartPose.ZERO);
        head.addOrReplaceChild("right_eye", CubeListBuilder.create()
            .texOffs(25, 18).addBox(0.8F, -4.8F, -4.9F, 2.2F, 2.5F, 1.0F),
            PartPose.ZERO);
        // Uneven temple growths and a lower jaw create a more distinctive profile.
        head.addOrReplaceChild("left_temple", CubeListBuilder.create()
            .texOffs(36, 12).addBox(-5.0F, -3.0F, -1.5F, 1.5F, 4.0F, 3.0F),
            PartPose.ZERO);
        head.addOrReplaceChild("right_temple", CubeListBuilder.create()
            .texOffs(45, 12).addBox(3.5F, -2.0F, -1.5F, 1.5F, 3.0F, 3.0F),
            PartPose.ZERO);

        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create()
            .texOffs(0, 24).addBox(-5.0F, -1.0F, -3.5F, 10.0F, 13.0F, 7.0F)
            .texOffs(34, 24).addBox(-6.0F, 0.0F, -3.0F, 12.0F, 4.0F, 6.0F)
            .texOffs(0, 46).addBox(-3.5F, 8.0F, -4.0F, 7.0F, 4.0F, 1.5F),
            PartPose.offset(0.0F, 1.0F, 0.0F));
        // Raised rib plates are actual geometry, not painted stripes.
        for (int i = 0; i < 3; i++) {
            float y = 3.0F + i * 2.4F;
            torso.addOrReplaceChild("rib_" + i, CubeListBuilder.create()
                .texOffs(36, 36 + i * 4).addBox(-4.2F, y, -4.0F, 8.4F, 1.0F, 1.0F),
                PartPose.ZERO);
        }
        torso.addOrReplaceChild("left_shoulder_plate", CubeListBuilder.create()
            .texOffs(0, 52).addBox(3.5F, -2.0F, -3.5F, 4.0F, 4.0F, 6.0F),
            PartPose.ZERO);
        torso.addOrReplaceChild("right_shoulder_plate", CubeListBuilder.create()
            .texOffs(20, 52).addBox(-7.5F, -2.0F, -3.5F, 4.0F, 4.0F, 6.0F),
            PartPose.ZERO);

        PartDefinition spine = root.addOrReplaceChild("spine", CubeListBuilder.create()
            .texOffs(40, 48).addBox(-1.5F, 0.0F, 2.5F, 3.0F, 12.0F, 2.0F),
            PartPose.offset(0.0F, 0.0F, 0.0F));
        for (int i = 0; i < 4; i++) {
            spine.addOrReplaceChild("vertebra_" + i, CubeListBuilder.create()
                .texOffs(52, 48).addBox(-2.0F, i * 2.6F, 3.5F, 4.0F, 1.5F, 1.5F),
                PartPose.ZERO);
        }

        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
            .texOffs(0, 38).addBox(-1.5F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F)
            .texOffs(16, 38).addBox(-2.0F, 10.0F, -2.5F, 5.0F, 8.0F, 5.0F)
            .texOffs(32, 38).addBox(-2.0F, 16.0F, -3.0F, 5.0F, 4.0F, 6.0F),
            PartPose.offset(6.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
            .texOffs(0, 38).mirror().addBox(-2.5F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F)
            .texOffs(16, 38).mirror().addBox(-3.0F, 10.0F, -2.5F, 5.0F, 8.0F, 5.0F)
            .texOffs(32, 38).mirror().addBox(-3.0F, 16.0F, -3.0F, 5.0F, 4.0F, 6.0F),
            PartPose.offset(-6.0F, 2.0F, 0.0F));

        // Long, separated claws make the hands readable in first- and third-person view.
        root.addOrReplaceChild("left_claws", CubeListBuilder.create()
            .texOffs(48, 0).addBox(-1.8F, 0.0F, -3.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(48, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 6.0F, 1.0F)
            .texOffs(48, 0).addBox(1.7F, 0.0F, -2.8F, 1.0F, 4.0F, 1.0F),
            PartPose.offset(6.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("right_claws", CubeListBuilder.create()
            .texOffs(48, 0).mirror().addBox(-2.8F, 0.0F, -3.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(48, 0).mirror().addBox(-1.0F, 0.0F, -3.0F, 1.0F, 6.0F, 1.0F)
            .texOffs(48, 0).mirror().addBox(0.7F, 0.0F, -2.8F, 1.0F, 4.0F, 1.0F),
            PartPose.offset(-6.0F, 20.0F, 0.0F));

        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F)
            .texOffs(18, 0).addBox(-2.5F, 8.0F, -3.0F, 5.0F, 5.0F, 6.0F),
            PartPose.offset(2.5F, 14.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 0).mirror().addBox(-2.0F, 0.0F, -2.5F, 4.0F, 10.0F, 5.0F)
            .texOffs(18, 0).mirror().addBox(-2.5F, 8.0F, -3.0F, 5.0F, 5.0F, 6.0F),
            PartPose.offset(-2.5F, 14.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(WatcherEntity entity, float limbSwing, float limbSwingAmount,
                                    float ageInTicks, float netHeadYaw, float headPitch) {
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
