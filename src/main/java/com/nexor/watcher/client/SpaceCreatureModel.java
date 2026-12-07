package com.nexor.watcher.client;

import com.nexor.watcher.entity.SpaceCreatureEntity;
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

public class SpaceCreatureModel extends HierarchicalModel<SpaceCreatureEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("nexorwatcher", "space_creature"), "main");
    private final ModelPart root;
    private final ModelPart core;
    private final ModelPart head;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart tail;
    private final ModelPart crystal;
    private final ModelPart leftPlate;
    private final ModelPart rightPlate;
    private final ModelPart tailFin;
    private final ModelPart dorsalSpines;

    public SpaceCreatureModel(ModelPart root) {
        this.root = root;
        this.core = root.getChild("core");
        this.head = root.getChild("head");
        this.leftFin = root.getChild("left_fin");
        this.rightFin = root.getChild("right_fin");
        this.tail = root.getChild("tail");
        this.crystal = root.getChild("crystal");
        this.leftPlate = root.getChild("left_plate");
        this.rightPlate = root.getChild("right_plate");
        this.tailFin = root.getChild("tail_fin");
        this.dorsalSpines = root.getChild("dorsal_spines");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("core", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 8.0F, 10.0F)
            .texOffs(0, 160).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 2.0F, 6.0F),
            PartPose.offset(0.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(256, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 5.0F)
            .texOffs(256, 96).addBox(-2.0F, -1.0F, -6.0F, 4.0F, 2.0F, 1.0F),
            PartPose.offset(0.0F, 11.0F, -4.0F));
        root.addOrReplaceChild("left_fin", CubeListBuilder.create()
            .texOffs(0, 240).addBox(0.0F, -1.0F, -2.0F, 9.0F, 2.0F, 5.0F),
            PartPose.offset(4.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_fin", CubeListBuilder.create()
            .texOffs(0, 240).mirror().addBox(-9.0F, -1.0F, -2.0F, 9.0F, 2.0F, 5.0F),
            PartPose.offset(-4.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(224, 192).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 12.0F, 3.0F),
            PartPose.offset(0.0F, 14.0F, 4.0F));
        root.addOrReplaceChild("crystal", CubeListBuilder.create()
            .texOffs(352, 160).addBox(-2.0F, -7.0F, -2.0F, 4.0F, 7.0F, 4.0F),
            PartPose.offset(0.0F, 7.0F, 0.0F));
        root.addOrReplaceChild("left_plate", CubeListBuilder.create()
            .texOffs(0, 336).addBox(-3.0F, -2.0F, -3.0F, 4.0F, 5.0F, 7.0F),
            PartPose.offset(5.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("right_plate", CubeListBuilder.create()
            .texOffs(0, 336).mirror().addBox(-1.0F, -2.0F, -3.0F, 4.0F, 5.0F, 7.0F),
            PartPose.offset(-5.0F, 12.0F, 0.0F));
        root.addOrReplaceChild("tail_fin", CubeListBuilder.create()
            .texOffs(176, 336).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 5.0F, 2.0F),
            PartPose.offset(0.0F, 24.0F, 14.0F));
        root.addOrReplaceChild("dorsal_spines", CubeListBuilder.create()
            .texOffs(352, 272).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F)
            .addBox(-6.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F)
            .addBox(4.0F, -2.0F, -1.0F, 2.0F, 3.0F, 2.0F),
            PartPose.offset(0.0F, 8.0F, 0.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(SpaceCreatureEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float pulse = Mth.sin(ageInTicks * 0.12F);
        core.y = 12.0F + pulse * 1.2F;
        head.yRot = netHeadYaw * ((float)Math.PI / 180.0F);
        head.xRot = headPitch * ((float)Math.PI / 180.0F) + pulse * 0.05F;
        leftFin.zRot = Mth.sin(ageInTicks * 0.18F) * 0.28F;
        rightFin.zRot = -leftFin.zRot;
        tail.xRot = 0.18F + Mth.sin(ageInTicks * 0.14F) * 0.22F;
        crystal.visible = entity.isCrystalVariant();
        dorsalSpines.visible = entity.isCrystalVariant();
        leftPlate.zRot = Mth.sin(ageInTicks * 0.15F + 0.4F) * 0.10F;
        rightPlate.zRot = -leftPlate.zRot;
        tailFin.yRot = Mth.sin(ageInTicks * 0.11F) * 0.24F;
        tailFin.xRot = 0.12F + Mth.sin(ageInTicks * 0.16F) * 0.12F;
        leftFin.yRot = entity.isCrystalVariant() ? 0.12F : -0.08F;
        rightFin.yRot = entity.isCrystalVariant() ? -0.12F : 0.08F;
    }
}
