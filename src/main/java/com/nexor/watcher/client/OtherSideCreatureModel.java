package com.nexor.watcher.client;

import com.nexor.watcher.entity.OtherSideCreatureEntity;
import com.nexor.watcher.entity.ModEntities;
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

/** Dedicated ground-fauna model for the Other Side dimension. */
public class OtherSideCreatureModel extends HierarchicalModel<OtherSideCreatureEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("nexorwatcher", "other_side_creature"), "main");
    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tail;
    private final ModelPart crest;

    public OtherSideCreatureModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tail = root.getChild("tail");
        this.crest = root.getChild("crest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
            .texOffs(0, 0).addBox(-4.5F, -3.0F, -6.0F, 9.0F, 7.0F, 12.0F)
            .texOffs(0, 160).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 2.0F, 8.0F),
            PartPose.offset(0.0F, 15.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
            .texOffs(256, 160).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 6.0F)
            .texOffs(256, 256).addBox(-2.0F, -1.0F, -7.0F, 4.0F, 2.0F, 2.0F),
            PartPose.offset(0.0F, 13.0F, -5.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
            .texOffs(0, 304).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offset(2.5F, 18.0F, 2.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
            .texOffs(0, 304).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
            PartPose.offset(-2.5F, 18.0F, 2.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
            .texOffs(112, 304).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 3.0F, 8.0F),
            PartPose.offset(0.0F, 15.0F, 5.0F));
        root.addOrReplaceChild("crest", CubeListBuilder.create()
            .texOffs(288, 320).addBox(-2.0F, -4.0F, -1.0F, 4.0F, 4.0F, 3.0F)
            .addBox(-5.0F, -2.0F, 0.0F, 3.0F, 3.0F, 2.0F)
            .addBox(2.0F, -2.0F, 0.0F, 3.0F, 3.0F, 2.0F),
            PartPose.offset(0.0F, 10.0F, -2.0F));
        return LayerDefinition.create(mesh, 512, 512);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(OtherSideCreatureEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180.0F);
        head.xRot = headPitch * ((float)Math.PI / 180.0F);
        float walk = Mth.cos(limbSwing * 0.8F) * limbSwingAmount * 0.8F;
        leftLeg.xRot = walk;
        rightLeg.xRot = -walk;
        tail.yRot = Mth.sin(ageInTicks * 0.12F) * 0.22F;
        body.y = 15.0F + Mth.sin(ageInTicks * 0.18F) * 0.35F;
        crest.visible = entity.getType() == ModEntities.RIFT_STALKER.get()
            || entity.getType() == ModEntities.THORN_CRAWLER.get();
    }
}
