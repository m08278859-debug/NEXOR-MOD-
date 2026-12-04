package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class ToggleMechanismBlock extends Block {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    private final boolean alarm;

    public ToggleMechanismBlock(Properties properties, boolean alarm) {
        super(properties);
        this.alarm = alarm;
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        boolean next = !state.getValue(POWERED);
        level.setBlock(pos, state.setValue(POWERED, next), 3);
        if (alarm) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.get(),
                    SoundSource.BLOCKS, 0.8F, next ? 1.15F : 0.8F);
        } else {
            level.playSound(null, pos, SoundEvents.LEVER_CLICK.get(),
                    SoundSource.BLOCKS, 0.8F, next ? 1.15F : 0.8F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
