package com.nexor.watcher.client;

import com.nexor.watcher.entity.SpaceShuttleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class SpaceShuttleModel extends EntityModel<SpaceShuttleEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("nexorwatcher", "space_shuttle"), "main");
    private final ModelPart root;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart engineGlow;

    public SpaceShuttleModel(ModelPart root) {
        this.root = root;
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.engineGlow = root.getChild("engine_glow");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Long central fuselage, layered nose and reinforced rear engine housing.
        root.addOrReplaceChild("fuselage", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.0F, -2.0F, -7.0F, 8.0F, 4.0F, 17.0F)
            .texOffs(0, 176).addBox(-3.0F, -1.5F, -11.0F, 6.0F, 3.0F, 5.0F)
            .texOffs(0, 256).addBox(-2.0F, -1.0F, -14.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(256, 0).addBox(-4.5F, -2.5F, 5.0F, 9.0F, 5.0F, 5.0F),
            PartPose.ZERO);

        // Broad swept wings with raised tips and small stabilizer fins.
        root.addOrReplaceChild("left_wing", CubeListBuilder.create()
            .texOffs(0, 336).addBox(2.5F, 0.0F, -1.0F, 13.0F, 1.0F, 7.0F)
            .texOffs(0, 416).addBox(12.0F, -0.5F, 0.0F, 5.0F, 2.0F, 4.0F),
            PartPose.offset(0.0F, 0.0F, 1.0F));
        root.addOrReplaceChild("right_wing", CubeListBuilder.create()
            .texOffs(0, 336).mirror().addBox(-15.5F, 0.0F, -1.0F, 13.0F, 1.0F, 7.0F)
            .texOffs(0, 416).mirror().addBox(-17.0F, -0.5F, 0.0F, 5.0F, 2.0F, 4.0F),
            PartPose.offset(0.0F, 0.0F, 1.0F));

        // Blue cockpit canopy and rear twin thruster housings.
        root.addOrReplaceChild("cockpit", CubeListBuilder.create()
            .texOffs(256, 96).addBox(-2.5F, -3.5F, -8.0F, 5.0F, 2.0F, 6.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("left_thruster", CubeListBuilder.create()
            .texOffs(256, 192).addBox(-3.5F, -1.5F, 9.0F, 2.0F, 3.0F, 4.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("right_thruster", CubeListBuilder.create()
            .texOffs(256, 192).addBox(1.5F, -1.5F, 9.0F, 2.0F, 3.0F, 4.0F),
            PartPose.ZERO);
        root.addOrReplaceChild("engine_glow", CubeListBuilder.create()
            .texOffs(352, 256).addBox(-2.5F, -1.0F, 12.5F, 5.0F, 2.0F, 2.0F),
            PartPose.ZERO);

        // Tail fins give the craft a recognizable shuttle silhouette.
        root.addOrReplaceChild("tail_fin_left", CubeListBuilder.create()
            .texOffs(384, 0).addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 5.0F),
            PartPose.offset(3.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail_fin_right", CubeListBuilder.create()
            .texOffs(384, 0).mirror().addBox(-0.5F, -4.0F, 5.0F, 1.0F, 4.0F, 5.0F),
            PartPose.offset(-3.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override
    public void setupAnim(SpaceShuttleEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float enginePulse = (float)Math.sin(ageInTicks * 0.28F);
        float flightVibration = (float)Math.sin(ageInTicks * 0.11F);
        // Subtle engine-mount vibration and a pulsing exhaust core while the shuttle is active.
        engineGlow.y = enginePulse * 0.10F;
        engineGlow.xRot = enginePulse * 0.035F;
        leftWing.zRot = 0.015F + flightVibration * 0.018F;
        rightWing.zRot = -0.015F - flightVibration * 0.018F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}