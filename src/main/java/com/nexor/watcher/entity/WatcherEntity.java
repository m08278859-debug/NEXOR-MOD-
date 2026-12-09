package com.nexor.watcher.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class WatcherEntity extends Monster {
    private static final EntityDataAccessor<Boolean> SUPER_FORM =
        SynchedEntityData.defineId(WatcherEntity.class, EntityDataSerializers.BOOLEAN);

    private int stalkTeleportCooldown;
    private int laserCooldown;
    private int ambienceCooldown;

    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        this.stalkTeleportCooldown = 100;
        this.laserCooldown = 100;
        this.ambienceCooldown = 40;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SUPER_FORM, false);
    }

    public void setSuperForm(boolean value) {
        if (this.entityData.get(SUPER_FORM) == value) return;
        this.entityData.set(SUPER_FORM, value);
        this.refreshDimensions();
        if (!this.level().isClientSide) {
            var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
            var damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (speed != null) speed.setBaseValue(value ? 0.38D : 0.18D);
            if (damage != null) damage.setBaseValue(value ? 16.0D : 2.0D);
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SUPER_FORM.equals(key)) this.refreshDimensions();
    }

    public boolean isSuperForm() {
        return this.entityData.get(SUPER_FORM);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isSuperForm()
            ? EntityDimensions.scalable(1.70F, 4.0F)
            : EntityDimensions.scalable(0.72F, 2.0F);
    }

    private boolean isHuntTime() {
        long time = Math.floorMod(this.level().getDayTime(), 24000L);
        return time >= 13000L && time < 23000L;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) return;

        boolean hunt = this.isHuntTime();
        if (hunt != this.isSuperForm()) this.setSuperForm(hunt);
        if (!hunt && this.getTarget() != null) this.setTarget(null);

        if (this.stalkTeleportCooldown > 0) this.stalkTeleportCooldown--;
        if (this.laserCooldown > 0) this.laserCooldown--;
        if (this.ambienceCooldown > 0) this.ambienceCooldown--;

        Player nearbyPlayer = this.level().getNearestPlayer(this, 64.0D);
        if (nearbyPlayer == null || nearbyPlayer.isCreative() || nearbyPlayer.isSpectator()) return;

        double distance = this.distanceTo(nearbyPlayer);

        // The Watcher stalks rather than simply chasing: when left far behind,
        // it reappears a few blocks behind the player, outside the immediate view.
        if (distance > 28.0D && distance < 64.0D && this.stalkTeleportCooldown <= 0) {
            teleportBehindPlayer(serverLevel, nearbyPlayer);
            this.stalkTeleportCooldown = 20 * 14;
        }

        // Quiet proximity cue. It is deliberately intermittent, not a constant loud loop.
        if (distance < 22.0D && this.ambienceCooldown <= 0) {
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.WARDEN_HEARTBEAT,
                SoundSource.HOSTILE, 0.38F, 0.62F + serverLevel.random.nextFloat() * 0.18F);
            this.ambienceCooldown = 20 * 9 + serverLevel.random.nextInt(100);
        }

        // A short, visible energy beam is used only during the night-hunt form.
        if (this.isSuperForm() && distance >= 5.0D && distance <= 20.0D
                && this.laserCooldown <= 0 && this.hasLineOfSight(nearbyPlayer)) {
            fireLaser(serverLevel, nearbyPlayer);
            this.laserCooldown = 20 * 7;
        }
    }

    private void teleportBehindPlayer(ServerLevel level, Player player) {
        double yaw = Math.toRadians(player.getYRot());
        double x = player.getX() + Math.sin(yaw) * 2.8D;
        double z = player.getZ() - Math.cos(yaw) * 2.8D;
        int centerX = net.minecraft.util.Mth.floor(x);
        int centerZ = net.minecraft.util.Mth.floor(z);
        BlockPos safeFeet = null;

        // Search outward from the intended point and use the real surface height.
        // The complete entity hitbox must fit, not just its feet and head blocks.
        for (int radius = 0; radius <= 4 && safeFeet == null; radius++) {
            for (int dx = -radius; dx <= radius && safeFeet == null; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    int bx = centerX + dx;
                    int bz = centerZ + dz;
                    int by = level.getHeight(
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                    BlockPos feet = new BlockPos(bx, by, bz);
                    BlockPos floor = feet.below();
                    if (!level.getBlockState(floor).isFaceSturdy(
                            level, floor, net.minecraft.core.Direction.UP)) continue;
                    net.minecraft.world.phys.AABB destination = this.getBoundingBox().move(
                        bx + 0.5D - this.getX(), by - this.getY(), bz + 0.5D - this.getZ());
                    if (!level.noCollision(this, destination)) continue;
                    safeFeet = feet;
                    break;
                }
            }
        }
        if (safeFeet == null) return;

        x = safeFeet.getX() + 0.5D;
        z = safeFeet.getZ() + 0.5D;
        double y = safeFeet.getY();
        Vec3 oldPos = this.position();
        spawnTeleportParticles(level, oldPos);
        level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
            SoundSource.HOSTILE, 0.85F, 0.72F);

        this.getNavigation().stop();
        this.teleportTo(x, y, z);
        this.getLookControl().setLookAt(player, 30.0F, 30.0F);

        spawnTeleportParticles(level, this.position());
        level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.ENDERMAN_TELEPORT,
            SoundSource.HOSTILE, 1.0F, 0.92F);
    }

    private void spawnTeleportParticles(ServerLevel level, Vec3 pos) {
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
            pos.x, pos.y + 0.25D, pos.z, 18, 0.32D, 0.48D, 0.32D, 0.025D);
        level.sendParticles(ParticleTypes.PORTAL,
            pos.x, pos.y + 0.9D, pos.z, 28, 0.48D, 0.75D, 0.48D, 0.18D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
            pos.x, pos.y + 0.8D, pos.z, 12, 0.42D, 0.65D, 0.42D, 0.035D);
    }

    private void fireLaser(ServerLevel level, Player target) {
        Vec3 start = this.getEyePosition().add(this.getLookAngle().scale(0.15D));
        Vec3 end = target.getEyePosition();
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 0.1D) return;

        Vec3 direction = delta.normalize();
        level.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE,
            SoundSource.HOSTILE, 0.8F, 1.65F);

        int points = Math.max(8, (int) (length * 3.0D));
        for (int i = 1; i <= points; i++) {
            Vec3 point = start.add(direction.scale(length * i / points));
            level.sendParticles(ParticleTypes.END_ROD,
                point.x, point.y, point.z, 1, 0.015D, 0.015D, 0.015D, 0.0D);
            if (i % 3 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    point.x, point.y, point.z, 2, 0.035D, 0.035D, 0.035D, 0.01D);
            }
        }

        BlockHitResult obstruction = level.clip(new ClipContext(start, end,
            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (obstruction.getType() == HitResult.Type.MISS || obstruction.getLocation().distanceTo(end) < 1.25D) {
            level.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                end.x, end.y, end.z, 14, 0.18D, 0.22D, 0.18D, 0.04D);
            target.hurt(this.damageSources().mobAttack(this), 5.0F);
            level.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.HOSTILE, 0.45F, 1.8F);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 220.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.18D)
            .add(Attributes.ATTACK_DAMAGE, 2.0D)
            .add(Attributes.FOLLOW_RANGE, 96.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.12D, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.62D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 40.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<Player>(this, Player.class, true) {
            @Override
            public boolean canUse() {
                return WatcherEntity.this.isSuperForm() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return WatcherEntity.this.isSuperForm() && super.canContinueToUse();
            }
        });
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
