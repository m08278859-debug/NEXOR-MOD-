package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SecurityCameraBlock extends Block {
    public SecurityCameraBlock(Properties properties) {
        super(properties);
    }

    public static boolean hasSignal(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                BlockPos fromPos, boolean moving) {
        super.neighborChanged(state, level, pos, block, fromPos, moving);
        level.updateNeighborsAt(pos, this);
    }
}
