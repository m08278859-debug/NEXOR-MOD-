package com.nexor.watcher.client;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

/** Java/Forge port of the supplied rocket_heavy_realistic model: 50 cubes, 7 bones. */
public final class HeavyRocketModel extends EntityModel<SpaceShuttleEntity> {
 public static final ModelLayerLocation LAYER=new ModelLayerLocation(new ResourceLocation("nexorwatcher","heavy_rocket"),"main");
 private final ModelPart root;
 public HeavyRocketModel(ModelPart root){this.root=root;}
 private static void add(PartDefinition p,String id,String data){
  String[] a=data.split(","); float[] v=new float[a.length]; for(int i=0;i<a.length;i++)v[i]=Float.parseFloat(a[i]);
  p.addOrReplaceChild(id,CubeListBuilder.create().texOffs((int)v[0],(int)v[1]).addBox(v[2],v[3],v[4],v[5],v[6],v[7]),
   PartPose.offsetAndRotation(v[8],v[9],v[10],v[11],v[12],v[13]));
 }
 public static LayerDefinition createBodyLayer(){ MeshDefinition m=new MeshDefinition(); PartDefinition r=m.getRoot();
  PartDefinition stage_lower=r.addOrReplaceChild("stage_lower",CubeListBuilder.create(),PartPose.offset(0,13,0));
  add(stage_lower,"c0","222,0,-8,-37,-8,16,37,16,0,0,0,0,0,0");
  add(stage_lower,"c1","414,0,-8,-18.5,-8,16,37,16,0,-18.5,0,0,-0.524,0");
  add(stage_lower,"c2","96,74,-8,-18.5,-8,16,37,16,0,-18.5,0,0,-1.047,0");
  add(stage_lower,"c3","288,74,7.7,-35,-0.7,1.4,34,1.4,0,0,0,0,0,0");
  add(stage_lower,"c4","294,74,-9.1,-35,-0.7,1.4,34,1.4,0,0,0,0,0,0");
  add(stage_lower,"c5","300,74,-0.7,-35,7.7,1.4,34,1.4,0,0,0,0,0,0");
  add(stage_lower,"c6","306,74,-0.7,-35,-9.1,1.4,34,1.4,0,0,0,0,0,0");
  add(stage_lower,"c7","290,148,-7.4,-42,-7.4,14.8,5,14.8,0,0,0,0,0,0");
  add(stage_lower,"c8","380,148,-7.4,-2.5,-7.4,14.8,5,14.8,0,-39.5,0,0,-0.524,0");
  add(stage_lower,"c9","470,148,-7.4,-2.5,-7.4,14.8,5,14.8,0,-39.5,0,0,-1.047,0");
  PartDefinition engines=r.addOrReplaceChild("engines",CubeListBuilder.create(),PartPose.offset(0,19,0));
  add(engines,"c0","0,0,-3.6,-5.5,-3.6,7.2,10,7.2,0,0,0,0,0,0");
  add(engines,"c1","42,0,-3.6,-5,-3.6,7.2,10,7.2,0,-0.5,0,0,-0.524,0");
  add(engines,"c2","84,0,-3.6,-5,-3.6,7.2,10,7.2,0,-0.5,0,0,-1.047,0");
  add(engines,"c3","126,0,3.4,-6,3.4,3.6,9.5,3.6,0,0,0,0,0,0");
  add(engines,"c4","150,0,-7,-6,3.4,3.6,9.5,3.6,0,0,0,0,0,0");
  add(engines,"c5","174,0,3.4,-6,-7,3.6,9.5,3.6,0,0,0,0,0,0");
  add(engines,"c6","198,0,-7,-6,-7,3.6,9.5,3.6,0,0,0,0,0,0");
  PartDefinition boosters=r.addOrReplaceChild("boosters",CubeListBuilder.create(),PartPose.offset(0,1,0));
  add(boosters,"c0","312,74,9,-17,-3.2,6.4,34,6.4,0,0,0,0,0,0");
  add(boosters,"c1","348,74,-3.2,-17,-3.2,6.4,34,6.4,12.2,0,0,0,-0.785,0");
  add(boosters,"c2","384,74,9.9,-20.5,-2.3,4.6,3.5,4.6,0,0,0,0,0,0");
  add(boosters,"c3","414,74,11,-23.5,-1.2,2.4,3,2.4,0,0,0,0,0,0");
  add(boosters,"c4","426,74,10,17,-2.2,4.4,5,4.4,0,0,0,0,0,0");
  add(boosters,"c5","450,74,7.5,6,-1.2,2,2,2.4,0,0,0,0,0,0");
  add(boosters,"c6","462,74,7.5,-14,-1.2,2,2,2.4,0,0,0,0,0,0");
  add(boosters,"c7","474,74,-15.4,-17,-3.2,6.4,34,6.4,0,0,0,0,0,0");
  add(boosters,"c8","0,148,-3.2,-17,-3.2,6.4,34,6.4,-12.2,0,0,0,-0.785,0");
  add(boosters,"c9","36,148,-14.5,-20.5,-2.3,4.6,3.5,4.6,0,0,0,0,0,0");
  add(boosters,"c10","66,148,-13.4,-23.5,-1.2,2.4,3,2.4,0,0,0,0,0,0");
  add(boosters,"c11","78,148,-14.4,17,-2.2,4.4,5,4.4,0,0,0,0,0,0");
  add(boosters,"c12","102,148,-9.5,6,-1.2,2,2,2.4,0,0,0,0,0,0");
  add(boosters,"c13","114,148,-9.5,-14,-1.2,2,2,2.4,0,0,0,0,0,0");
  PartDefinition fins=r.addOrReplaceChild("fins",CubeListBuilder.create(),PartPose.offset(0,9,0));
  add(fins,"c0","126,148,-1,-10,-0.5,2,20,7.5,0,0,8,-0.279,0,0");
  add(fins,"c1","150,148,-1,-10,-7,2,20,7.5,0,0,-8,0.279,0,0");
  add(fins,"c2","174,148,-0.5,-10,-1,7.5,20,2,8,0,0,0,0,0.279");
  add(fins,"c3","210,148,-7,-10,-1,7.5,20,2,-8,0,0,0,0,-0.279");
  add(fins,"c4","246,148,-2.2,-29.5,-10.5,4.4,1.5,3,0,0,0,0,0,0");
  add(fins,"c5","268,148,-2.2,-29.5,7.5,4.4,1.5,3,0,0,0,0,0,0");
  PartDefinition stage_upper=r.addOrReplaceChild("stage_upper",CubeListBuilder.create(),PartPose.offset(0,-29,0));
  add(stage_upper,"c0","60,182,-6.6,-21,-6.6,13.2,21,13.2,0,0,0,0,0,0");
  add(stage_upper,"c1","216,182,-6.6,-10.5,-6.6,13.2,21,13.2,0,-10.5,0,0,-0.524,0");
  add(stage_upper,"c2","372,182,-6.6,-10.5,-6.6,13.2,21,13.2,0,-10.5,0,0,-1.047,0");
  PartDefinition nose_cone=r.addOrReplaceChild("nose_cone",CubeListBuilder.create(),PartPose.offset(0,-50,0));
  add(nose_cone,"c0","26,224,-5.4,-7,-5.4,10.8,7,10.8,0,0,0,0,0,0");
  add(nose_cone,"c1","92,224,-5.4,-3.5,-5.4,10.8,7,10.8,0,-3.5,0,0,-0.524,0");
  add(nose_cone,"c2","158,224,-5.4,-3.5,-5.4,10.8,7,10.8,0,-3.5,0,0,-1.047,0");
  add(nose_cone,"c3","224,224,-3.8,-12.5,-3.8,7.6,5.5,7.6,0,0,0,0,0,0");
  add(nose_cone,"c4","272,224,-3.8,-2.75,-3.8,7.6,5.5,7.6,0,-9.75,0,0,-0.524,0");
  add(nose_cone,"c5","320,224,-3.8,-2.75,-3.8,7.6,5.5,7.6,0,-9.75,0,0,-1.047,0");
  add(nose_cone,"c6","368,224,-2,-16.5,-2,4,4,4,0,0,0,0,0,0");
  add(nose_cone,"c7","392,224,-2,-2,-2,4,4,4,0,-14.5,0,0,-0.524,0");
  add(nose_cone,"c8","416,224,-2,-2,-2,4,4,4,0,-14.5,0,0,-1.047,0");
  add(nose_cone,"c9","440,224,-0.6,-22,-0.6,1.2,5.5,1.2,0,0,0,0,0,0");
  return LayerDefinition.create(m,512,512); }
 @Override public void setupAnim(SpaceShuttleEntity e,float a,float b,float c,float d,float f){}
 @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack p,com.mojang.blaze3d.vertex.VertexConsumer v,int l,int o,float r,float g,float b,float a){root.render(p,v,l,o,r,g,b,a);}
}