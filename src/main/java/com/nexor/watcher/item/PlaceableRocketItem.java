package com.nexor.watcher.item;

import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Places the complete, rideable NEXOR rocket on a launch pad. */
public final class PlaceableRocketItem extends Item {
    public PlaceableRocketItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (context.getClickedFace() != Direction.UP) return InteractionResult.FAIL;

        BlockPos pad = context.getClickedPos();
        if (!level.getBlockState(pad).is(Blocks.POLISHED_BLACKSTONE)) {
            if (!level.isClientSide && context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                    Component.literal("§7Для установки ракеты нужна верхняя сторона стартовой площадки из полированного чернита."),
                    true);
            }
            return InteractionResult.FAIL;
        }

        SpaceShuttleEntity rocket = ModEntities.SPACE_SHUTTLE.get().create(level);
        if (rocket == null) return InteractionResult.FAIL;

        float yaw = context.getPlayer() == null ? 0.0F : context.getPlayer().getYRot();
        rocket.moveTo(pad.getX() + 0.5D, pad.getY() + 1.0D, pad.getZ() + 0.5D, yaw, 0.0F);
        if (!level.noCollision(rocket, rocket.getBoundingBox())) {
            if (!level.isClientSide && context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                    Component.literal("§cНад стартовой площадкой недостаточно свободного места для ракеты."),
                    true);
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            level.addFreshEntity(rocket);
            if (context.getPlayer() != null) {
                if (!context.getPlayer().getAbilities().instabuild) context.getItemInHand().shrink(1);
                context.getPlayer().displayClientMessage(
                    Component.literal("§b[NEXOR SPACE] §fРакета установлена. ПКМ по кабине — занять место пилота."),
                    true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
