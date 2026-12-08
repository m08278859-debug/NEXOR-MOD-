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
    public void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                        BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide) notifyCableNetwork(level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, net.minecraft.world.level.Level level, BlockPos pos,
                                Block block, BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        if (level.isClientSide) return;
        // Ignore our own cable-to-cable notifications. A removed cable has
        // already become air at fromPos, so that change still propagates.
        boolean sourceIsCable = block instanceof SignalCableBlock;
        boolean sourceStillCable = level.getBlockState(fromPos).getBlock() instanceof SignalCableBlock;
        if (!sourceIsCable || !sourceStillCable) notifyCableNetwork(level, pos);
    }

    private void notifyCableNetwork(net.minecraft.world.level.Level level, BlockPos start) {
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        pending.add(start);
        visited.add(start);
        while (!pending.isEmpty() && visited.size() <= MAX_NETWORK_BLOCKS) {
            BlockPos cablePos = pending.removeFirst();
            level.updateNeighborsAt(cablePos, this);
            for (Direction side : Direction.values()) {
                BlockPos next = cablePos.relative(side);
                if (level.getBlockState(next).getBlock() instanceof SignalCableBlock && visited.add(next)) {
                    pending.addLast(next);
                }
            }
        }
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
