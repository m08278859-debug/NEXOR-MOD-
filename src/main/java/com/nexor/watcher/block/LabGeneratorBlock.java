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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class LabGeneratorBlock extends Block {
    public static final BooleanProperty ACTIVE = BlockStateProperties.POWERED;
    private static final int RUN_TICKS = 20 * 60 * 5;

    public LabGeneratorBlock(Properties properties) {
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
        boolean active = state.getValue(ACTIVE);
        if (!active) {
            ItemStack fuel = findFuel(player);
            if (fuel.isEmpty()) {
                player.displayClientMessage(Component.literal("§cГЕНЕРАТОР: НЕТ ТОПЛИВНОГО МОДУЛЯ"), true);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) fuel.shrink(1);
            level.setBlock(pos, state.setValue(ACTIVE, true), 3);
            level.scheduleTick(pos, this, RUN_TICKS);
        } else {
            level.setBlock(pos, state.setValue(ACTIVE, false), 3);
        }
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, active ? SoundEvents.LEVER_CLICK : SoundEvents.RESPAWN_ANCHOR_CHARGE,
            SoundSource.BLOCKS, 0.8F, active ? 0.8F : 1.15F);
        player.displayClientMessage(Component.literal(active
            ? "§cNEXOR POWER: GENERATOR OFFLINE"
            : "§aNEXOR POWER: GENERATOR ONLINE — АВТОМАТИЧЕСКОЕ ОТКЛЮЧЕНИЕ ЧЕРЕЗ 5 МИНУТ"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) return;
        level.setBlock(pos, state.setValue(ACTIVE, false), 3);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.75F);
        for (Player nearby : level.players()) {
            if (nearby.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 24.0D * 24.0D) {
                nearby.displayClientMessage(Component.literal("§cNEXOR POWER: ТОПЛИВО ГЕНЕРАТОРА ИСЧЕРПАНО"), true);
            }
        }
    }

    private static ItemStack findFuel(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.FUEL_CELL.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVE) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
