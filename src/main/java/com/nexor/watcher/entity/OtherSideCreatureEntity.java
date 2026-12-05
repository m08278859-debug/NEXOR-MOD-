package com.nexor.watcher.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Ground-dwelling fauna native to the Other Side dimension. */
public class OtherSideCreatureEntity extends PathfinderMob {
    public OtherSideCreatureEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 4;
    }

    public boolean isHostileVariant() {
        return this.getType() == ModEntities.RIFT_STALKER.get()
            || this.getType() == ModEntities.THORN_CRAWLER.get();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.ATTACK_DAMAGE, 5.0D)
            .add(Attributes.FOLLOW_RANGE, 24.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.12D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (isHostileVariant()) {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.12D, true));
            this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.72D));
            this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        } else {
            this.goalSelector.addGoal(1, new PanicGoal(this, 1.35D));
            this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.82D));
        }
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 80.0D;
    }
}
