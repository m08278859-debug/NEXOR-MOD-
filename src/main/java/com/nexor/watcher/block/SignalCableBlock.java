package com.nexor.watcher.block;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SignalCableBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0D, 7.0D, 7.0D, 16.0D, 9.0D, 9.0D);
    private static final int MAX_NETWORK_BLOCKS = 256;

    public SignalCableBlock(Properties properties) { super(properties); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void neighborChanged(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                                Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        // Re-notify devices at the far end of a cable network when its source
        // changes, so cameras and powered doors do not remain stuck in an old state.
        if (!level.isClientSide) level.updateNeighborsAt(pos, this);
    }

    @Override
    public boolean isSignalSource(BlockState state) { return true; }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        // Walk the cable network without calling getSignal() on another cable.
        // The previous recursive implementation could overflow the stack when
        // two or more cable blocks touched each other.
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        pending.add(pos);
        visited.add(pos);

        int power = 0;
        while (!pending.isEmpty() && visited.size() <= MAX_NETWORK_BLOCKS) {
            BlockPos cablePos = pending.removeFirst();
            for (Direction side : Direction.values()) {
                BlockPos neighborPos = cablePos.relative(side);
                BlockState neighbor = level.getBlockState(neighborPos);
                Block neighborBlock = neighbor.getBlock();

                if (neighborBlock instanceof SignalCableBlock) {
                    if (visited.add(neighborPos)) pending.addLast(neighborPos);
                    continue;
                }

                if (neighborBlock instanceof SignalRelayBlock || neighbor.isSignalSource()) {
                    power = Math.max(power,
                        neighbor.getSignal(level, neighborPos, side.getOpposite()));
                    if (power >= 15) return 15;
                }
            }
        }
        return power;
    }
}
