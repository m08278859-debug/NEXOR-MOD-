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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Anchors a dimensional rift for a limited period. The stabilizer consumes
 * one energy cell and one anomaly shard and exposes a redstone signal while active.
 */
public class DimensionStabilizerBlock extends Block {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final int STABILIZATION_TICKS = 20 * 90;

    public DimensionStabilizerBlock(Properties properties) {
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
            player.displayClientMessage(Component.literal("§eСТАБИЛИЗАТОР: РАЗЛОМ УЖЕ ЗАКРЕПЛЁН"), true);
            return InteractionResult.CONSUME;
        }

        ItemStack energy = findItem(player, ModItems.ENERGY_CELL.get());
        ItemStack shard = findItem(player, ModItems.ANOMALY_SHARD.get());
        if (!player.getAbilities().instabuild && (energy.isEmpty() || shard.isEmpty())) {
            player.displayClientMessage(Component.literal(
                "§cСТАБИЛИЗАТОРУ НУЖНЫ ЭНЕРГОЯЧЕЙКА И ОСКОЛОК АНОМАЛИИ"), true);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.7F, 0.65F);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            energy.shrink(1);
            shard.shrink(1);
        }

        level.setBlock(pos, state.setValue(ACTIVE, true), 3);
        level.scheduleTick(pos, this, STABILIZATION_TICKS);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.9F, 0.8F);
        player.displayClientMessage(Component.literal(
            "§aСТАБИЛИЗАТОР АКТИВЕН: 90 СЕКУНД. РЕДСТОУН-СИГНАЛ ПОДАН"), true);
        return InteractionResult.CONSUME;
    }

    private static ItemStack findItem(Player player, Item item) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) return;
        level.setBlock(pos, state.setValue(ACTIVE, false), 3);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.7F);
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
