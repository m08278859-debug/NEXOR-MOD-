package com.nexor.watcher.item;

import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class RocketItem extends Item {
    public RocketItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos base = context.getClickedPos().relative(context.getClickedFace());
        SpaceShuttleEntity rocket = ModEntities.SPACE_SHUTTLE.get().create(level);
        if (rocket == null) return InteractionResult.FAIL;

        // The model is a tall vertical launch vehicle; keep its nose and fins clear
        // of the placement surface and let the full-sized entity own its collision.
        rocket.moveTo(base.getX() + 0.5D, base.getY() + 3.0D, base.getZ() + 0.5D,
            context.getPlayer() == null ? 0.0F : context.getPlayer().getYRot(), 0.0F);
        if (!level.noCollision(rocket)) return InteractionResult.FAIL;
        if (!level.addFreshEntity(rocket)) return InteractionResult.FAIL;

        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }
}
