package com.nexor.watcher.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class SpaceShuttleEntity extends Entity {
 private int launchTicks;
 public void beginLaunchSequence(){this.launchTicks=200;this.setInvisible(false);this.setDeltaMovement(0.0D,0.045D,0.0D);}
 public SpaceShuttleEntity(EntityType<? extends SpaceShuttleEntity> type,Level level){super(type,level);this.noPhysics=false;this.setNoGravity(true);}
 @Override protected void defineSynchedData(){}
 @Override protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){this.launchTicks=tag.getInt("LaunchTicks");}
 @Override protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag){tag.putInt("LaunchTicks",this.launchTicks);}
 @Override public void tick(){
  super.tick();this.setNoGravity(true);
  if(this.level().isClientSide)return;
  if(this.launchTicks>0){
   this.setDeltaMovement(0.0D,0.045D,0.0D);
   this.move(MoverType.SELF,this.getDeltaMovement());
   this.launchTicks--;
   if(this.getFirstPassenger() instanceof Player rider){rider.fallDistance=0.0F;rider.resetFallDistance();}
   if(this.launchTicks<=0)this.setDeltaMovement(Vec3.ZERO);
   return;
  }
  if(this.getPassengers().isEmpty()){this.setDeltaMovement(Vec3.ZERO);return;}
  Entity passenger=this.getFirstPassenger();
  if(passenger instanceof Player player){
   var data=player.getPersistentData();
   int throttle=Math.max(1,Math.min(5,data.getInt("nexor_shuttle_throttle")));
   if(!data.contains("nexor_shuttle_throttle")){throttle=2;data.putInt("nexor_shuttle_throttle",throttle);}
   Vec3 direction=player.getLookAngle();
   this.setYRot(player.getYRot());this.setXRot(player.getXRot());
   double speed=data.getBoolean("nexor_shuttle_engine")?0.10D+throttle*0.12D:0.0D;
   Vec3 desired=direction.scale(speed);
   if(data.getBoolean("nexor_shuttle_ascend"))desired=desired.add(0,0.18D,0);
   if(data.getBoolean("nexor_shuttle_descend"))desired=desired.add(0,-0.14D,0);
   this.setDeltaMovement(this.getDeltaMovement().scale(0.35D).add(desired.scale(0.65D)));
   this.move(MoverType.SELF,this.getDeltaMovement());
   this.setYRot(player.getYRot());this.setXRot(player.getXRot());
   player.fallDistance=0.0F;player.resetFallDistance();
  }
 }
 @Override public InteractionResult interact(Player player,InteractionHand hand){
  if(this.level().isClientSide)return InteractionResult.SUCCESS;
  if(this.getPassengers().isEmpty()&&player.startRiding(this,true))return InteractionResult.CONSUME;
  return InteractionResult.PASS;
 }
 @Override protected boolean canAddPassenger(Entity passenger){return this.getPassengers().isEmpty()&&passenger instanceof Player;}
 @Override public double getPassengersRidingOffset(){return 2.65D;}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}