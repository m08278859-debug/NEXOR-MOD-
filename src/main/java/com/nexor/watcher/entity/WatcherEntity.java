package com.nexor.watcher.entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
public class WatcherEntity extends Monster {
 private static final EntityDataAccessor<Boolean> SUPER_FORM = SynchedEntityData.defineId(WatcherEntity.class, EntityDataSerializers.BOOLEAN);
 public WatcherEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 80; }
 @Override protected PathNavigation createNavigation(Level level) {
  // Amphibious pathing lets the Watcher pursue players through water.
  return new AmphibiousPathNavigation(this, level);
 }
 @Override protected void defineSynchedData() { super.defineSynchedData(); this.entityData.define(SUPER_FORM, false); }
 public void setSuperForm(boolean value) {
  if (this.entityData.get(SUPER_FORM) == value) return;
  this.entityData.set(SUPER_FORM, value); this.refreshDimensions();
  if (!this.level().isClientSide) {
   var speed = this.getAttribute(Attributes.MOVEMENT_SPEED); var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
   if (speed != null) speed.setBaseValue(value ? 0.38D : 0.18D);
   if (damage != null) damage.setBaseValue(value ? 16.0D : 2.0D);
  }
 }
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) { super.onSyncedDataUpdated(key); if (SUPER_FORM.equals(key)) this.refreshDimensions(); }
 public boolean isSuperForm() { return this.entityData.get(SUPER_FORM); }
 @Override public EntityDimensions getDimensions(Pose pose) { return this.isSuperForm() ? EntityDimensions.scalable(1.70F, 4.0F) : EntityDimensions.scalable(0.72F, 2.0F); }
 private boolean isHuntTime() { long time = Math.floorMod(this.level().getDayTime(), 24000L); return time >= 13000L && time < 23000L; }
 @Override public void tick() {
  if (!this.level().isClientSide) { boolean hunt = this.isHuntTime(); if (hunt != this.isSuperForm()) this.setSuperForm(hunt); if (!hunt && this.getTarget() != null) this.setTarget(null); }
  super.tick();
 }
 public static AttributeSupplier.Builder createAttributes() {
  return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 220.0D).add(Attributes.MOVEMENT_SPEED, 0.18D).add(Attributes.ATTACK_DAMAGE, 2.0D).add(Attributes.FOLLOW_RANGE, 96.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
 }
 @Override protected void registerGoals() {
  goalSelector.addGoal(0, new FloatGoal(this));
  goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.12D, true));
  goalSelector.addGoal(5, new RandomStrollGoal(this, 0.72D));
  goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 40.0F));
  goalSelector.addGoal(7, new RandomLookAroundGoal(this));
  targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
   @Override public boolean canUse() { return WatcherEntity.this.isSuperForm() && super.canUse(); }
   @Override public boolean canContinueToUse() { return WatcherEntity.this.isSuperForm() && super.canContinueToUse(); }
  });
 }
 @Override public boolean fireImmune() { return true; }
 @Override public boolean removeWhenFarAway(double distance) { return false; }
}