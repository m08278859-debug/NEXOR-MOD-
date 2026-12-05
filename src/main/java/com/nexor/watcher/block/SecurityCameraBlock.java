package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class SecurityCameraBlock extends net.minecraft.world.level.block.Block {
    public SecurityCameraBlock(Properties properties) {
        super(properties);
    }

    public static boolean hasSignal(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }
}
