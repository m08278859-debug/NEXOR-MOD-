package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A short-lived dimension control unit. It consumes one energy cell and one
 * fuse, then supplies a redstone signal for 60 seconds.
 */
public class DimensionControllerBlock extends Block {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final int ACTIVE_TICKS = 20 * 60;

    public DimensionControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (state.getValue(ACTIVE)) {
            player.displayClientMessage(Component.literal("§eКОНТРОЛЛЕР: СТАБИЛИЗАЦИЯ УЖЕ АКТИВНА"), true);
            return InteractionResult.CONSUME;
        }

        ItemStack energyCell = findItem(player, ModItems.ENERGY_CELL.get());
        ItemStack fuse = findItem(player, ModItems.FUSE.get());
        if (!player.getAbilities().instabuild && (energyCell.isEmpty() || fuse.isEmpty())) {
            player.displayClientMessage(Component.literal(
                "§cНЕДОСТАТОЧНО КОМПОНЕНТОВ: НУЖНЫ ЭНЕРГОЯЧЕЙКА И ПРЕДОХРАНИТЕЛЬ"), true);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 0.65F);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            energyCell.shrink(1);
            fuse.shrink(1);
        }

        level.setBlock(pos, state.setValue(ACTIVE, true), 3);
        level.scheduleTick(pos, this, ACTIVE_TICKS);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.15F);
        player.displayClientMessage(Component.literal(
            "§aКОНТРОЛЛЕР: СТАБИЛИЗАЦИЯ ЗАПУЩЕНА — 60 СЕКУНД"), true);
        return InteractionResult.CONSUME;
    }

    private static ItemStack findItem(Player player, net.minecraft.world.item.Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVE)) {
            level.setBlock(pos, state.setValue(ACTIVE, false), 3);
            level.updateNeighborsAt(pos, this);
            level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.7F, 0.9F);
        }
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVE) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
