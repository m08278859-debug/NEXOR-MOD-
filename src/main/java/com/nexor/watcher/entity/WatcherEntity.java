package com.nexor.watcher.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;

public class WatcherEntity extends Monster {
    private static final String OWNER = "nexor_watcher_owner";

    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        this.setNoGravity(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 420.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.34D)
            .add(Attributes.ATTACK_DAMAGE, 15.0D)
            .add(Attributes.FOLLOW_RANGE, 56.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.18D, true));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 40.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !(level() instanceof ServerLevel server)) return;
        long dayTime = server.getDayTime() % 24000L;
        boolean night = dayTime >= 13000L && dayTime < 23000L;
        Player nearest = server.getNearestPlayer(this, 64.0D);

        if (!night) {
            setTarget(null);
            getNavigation().stop();
            if (nearest != null) getLookControl().setLookAt(nearest, 20.0F, 20.0F);
        } else if (nearest != null && nearest.isAlive()) {
            setTarget(nearest);
            getNavigation().moveTo(nearest, 1.18D);
            if (tickCount % 20 == 0) tryBreakFragileBarrier(server, nearest);
        } else setTarget(null);
    }

    private void tryBreakFragileBarrier(ServerLevel server, Player target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.01D) return;
        double nx = dx / length;
        double nz = dz / length;
        BlockPos base = blockPosition().offset((int)Math.round(nx), 0, (int)Math.round(nz));
        for (int y = 0; y <= 2; y++) {
            BlockPos pos = base.above(y);
            var state = server.getBlockState(pos);
            // Only doors and glass are breakable; solid stone/wood walls are never mined.
            String blockName = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(state.getBlock()).getPath();
            boolean glass = blockName.equals("glass") || blockName.equals("glass_pane")
                || blockName.equals("tinted_glass") || blockName.endsWith("_stained_glass")
                || blockName.endsWith("_stained_glass_pane");
            if (state.getBlock() instanceof DoorBlock || glass) {
                server.destroyBlock(pos, false, this);
            }
        }
    }

    public void setOwner(Player player) { getPersistentData().putUUID(OWNER, player.getUUID()); }
    public boolean belongsTo(Player player) {
        return getPersistentData().hasUUID(OWNER) && getPersistentData().getUUID(OWNER).equals(player.getUUID());
    }

    @Override public boolean fireImmune() { return true; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
}