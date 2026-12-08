package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Redstone-powered security camera status block. */
public class SecurityCameraBlock extends Block {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public SecurityCameraBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    private void refreshPower(Level level, BlockPos pos, BlockState state) {
        boolean powered = level.hasNeighborSignal(pos);
        if (state.getValue(ACTIVE) != powered) {
            level.setBlock(pos, state.setValue(ACTIVE, powered), 3);
            level.playSound(null, pos, powered ? SoundEvents.NOTE_BLOCK_BIT.get() : SoundEvents.NOTE_BLOCK_BASS.get(),
                SoundSource.BLOCKS, 0.45F, powered ? 1.5F : 0.75F);
        }
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide) refreshPower(level, pos, state);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (!level.isClientSide) refreshPower(level, pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        boolean active = state.getValue(ACTIVE);
        player.displayClientMessage(Component.literal(active
            ? "§aКАМЕРА ONLINE — ПИТАНИЕ И СИГНАЛ ПРИСУТСТВУЮТ"
            : "§cКАМЕРА OFFLINE — НЕТ СИГНАЛА ПИТАНИЯ"), true);
        level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_ON, SoundSource.BLOCKS,
            0.45F, active ? 1.35F : 0.8F);
        return InteractionResult.CONSUME;
    }

    public static boolean hasSignal(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }
}
