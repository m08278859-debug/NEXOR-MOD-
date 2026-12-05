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
        return createAttributes(24.0D, 0.25D, 5.0D, 24.0D, 0.12D);
    }

    public static AttributeSupplier.Builder createAttributes(double health, double speed,
                                                               double attack, double followRange,
                                                               double knockbackResistance) {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, health)
            .add(Attributes.MOVEMENT_SPEED, speed)
            .add(Attributes.ATTACK_DAMAGE, attack)
            .add(Attributes.FOLLOW_RANGE, followRange)
            .add(Attributes.KNOCKBACK_RESISTANCE, knockbackResistance);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (isHostileVariant()) {
            double chaseSpeed = this.getType() == ModEntities.RIFT_STALKER.get() ? 1.28D : 0.82D;
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, chaseSpeed, true));
            this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.72D));
            this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        } else {
            this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.2D, 1.45D));
            this.goalSelector.addGoal(2, new PanicGoal(this, 1.35D));
            this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.82D));
        }
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 80.0D;
    }
}
