package com.nexor.watcher.block;

import com.nexor.watcher.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class WirePuzzlePanelBlock extends Block {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public WirePuzzlePanelBlock(Properties properties) {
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
            player.displayClientMessage(Component.literal("§aЭЛЕКТРИЧЕСКАЯ ЦЕПЬ УЖЕ ВОССТАНОВЛЕНА"), true);
            return InteractionResult.CONSUME;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            ModNetwork.openWirePuzzle(serverPlayer, pos);
        }
        return InteractionResult.CONSUME;
    }

    public static void complete(Level level, BlockPos pos, Player player) {
        if (!level.hasChunkAt(pos) || !(level.getBlockState(pos).getBlock() instanceof WirePuzzlePanelBlock)) return;
        BlockState state = level.getBlockState(pos);
        if (state.getValue(ACTIVE)) return;
        level.setBlock(pos, state.setValue(ACTIVE, true), 3);
        level.updateNeighborsAt(pos, state.getBlock());
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), state.getBlock());
        }
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
            net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 1.2F);
        player.displayClientMessage(Component.literal("§aПРОВОДКА ВОССТАНОВЛЕНА — ПИТАНИЕ ПОДАНО"), true);
    }

    @Override
    public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVE) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
