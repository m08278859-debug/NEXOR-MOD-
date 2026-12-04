package com.nexor.watcher.entity;

import com.nexor.watcher.item.SpaceNavigatorItem;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class SpaceShuttleEntity extends Entity {
    public SpaceShuttleEntity(EntityType<? extends SpaceShuttleEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {}

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level().isClientSide) return;
        if (this.getPassengers().isEmpty()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.discard();
            return;
        }
        Entity passenger = this.getFirstPassenger();
        if (passenger instanceof Player player) {
            Vec3 direction = player.getLookAngle();
            this.setYRot(player.getYRot());
            this.setXRot(player.getXRot());
            // Smooth, controllable shuttle movement; the mounted player steers with the camera.
            Vec3 desired = direction.scale(0.38D);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.35D).add(desired.scale(0.65D)));
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setYRot(player.getYRot());
            this.setXRot(player.getXRot());
            player.fallDistance = 0.0F;
            player.resetFallDistance();
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.52D;
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
