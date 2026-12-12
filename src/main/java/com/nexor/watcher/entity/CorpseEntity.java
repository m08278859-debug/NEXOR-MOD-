package com.nexor.watcher.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class CorpseEntity extends Entity {
    private static final EntityDataAccessor<Boolean> SOLDIER =
        SynchedEntityData.defineId(CorpseEntity.class, EntityDataSerializers.BOOLEAN);

    public CorpseEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SOLDIER, false);
    }

    public void setSoldier(boolean soldier) { this.entityData.set(SOLDIER, soldier); }
    public boolean isSoldier() { return this.entityData.get(SOLDIER); }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        this.entityData.set(SOLDIER, tag.getBoolean("Soldier"));
    }

    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("Soldier", isSoldier());
    }

    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override public boolean isPickable() { return false; }
}