package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SignalCableBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 7.0D, 7.0D, 16.0D, 9.0D, 9.0D);

    public SignalCableBlock(Properties properties) { super(properties); }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public boolean isSignalSource(BlockState state) { return true; }

    @Override public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        int power = 0;
        for (Direction side : Direction.values()) {
            BlockPos neighborPos = pos.relative(side);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.getBlock() instanceof SignalRelayBlock) {
                power = Math.max(power, neighbor.getSignal(level, neighborPos, side.getOpposite()));
            } else if (!(neighbor.getBlock() instanceof SignalCableBlock) && neighbor.isSignalSource()) {
                power = Math.max(power, neighbor.getSignal(level, neighborPos, side.getOpposite()));
            }
        }
        return power;
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos,
            Block block, BlockPos fromPos, boolean moving) {
        level.updateNeighborsAt(pos, this);
    }
}