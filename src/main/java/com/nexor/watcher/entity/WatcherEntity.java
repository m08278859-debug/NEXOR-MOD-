package com.nexor.watcher.entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
public class WatcherEntity extends Monster {
    private static final EntityDataAccessor<Boolean> SUPER_FORM =
        SynchedEntityData.defineId(WatcherEntity.class, EntityDataSerializers.BOOLEAN);
    public WatcherEntity(EntityType<? extends Monster> type, Level level) { super(type, level); this.xpReward = 80; }
    @Override protected void defineSynchedData() { super.defineSynchedData(); this.entityData.define(SUPER_FORM, false); }
    public void setSuperForm(boolean value) { this.entityData.set(SUPER_FORM, value); }
    public boolean isSuperForm() { return this.entityData.get(SUPER_FORM); }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 220.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.31D).add(Attributes.ATTACK_DAMAGE, 6.0D)
            .add(Attributes.FOLLOW_RANGE, 96.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.08D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.72D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
}