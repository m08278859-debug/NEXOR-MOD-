package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class ReinforcedWindowBlock extends Block {
    public static final IntegerProperty DAMAGE = IntegerProperty.create("damage", 0, 3);

    public ReinforcedWindowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DAMAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DAMAGE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        int damage = state.getValue(DAMAGE);
        ItemStack tool = player.getItemInHand(hand);
        if (damage == 0) {
            player.displayClientMessage(Component.literal("§aУКРЕПЛЁННОЕ СТЕКЛО: ПОВРЕЖДЕНИЙ НЕТ"), true);
            return InteractionResult.CONSUME;
        }
        if (!tool.is(ModItems.SCREWDRIVER.get())) {
            player.displayClientMessage(Component.literal("§eДля ремонта стекла нужна отвёртка и запасные детали."), true);
            return InteractionResult.CONSUME;
        }
        ItemStack parts = findSpareParts(player);
        if (parts.isEmpty() && !player.getAbilities().instabuild) {
            player.displayClientMessage(Component.literal("§cНЕТ ЗАПАСНЫХ ДЕТАЛЕЙ — РЕМОНТ НЕВОЗМОЖЕН"), true);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) parts.shrink(1);
        level.setBlock(pos, state.setValue(DAMAGE, damage - 1), 3);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.65F, 1.25F);
        player.displayClientMessage(Component.literal("§aСТЕКЛО ОТРЕМОНТИРОВАНО: " + (damage - 1) + "/3 повреждений"), true);
        return InteractionResult.CONSUME;
    }

    private static ItemStack findSpareParts(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.SPARE_PARTS.get())) return stack;
        }
        return ItemStack.EMPTY;
    }
}
