package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SecurityCameraBlock extends Block {
    // Match the visible camera housing and its short mounting stem instead of
    // inheriting an invisible full-cube collision box.
    private static final VoxelShape CAMERA_SHAPE = Shapes.or(
        box(2, 8, 3, 14, 15, 13),
        box(4, 5, 5, 12, 8, 11),
        box(7, 3, 6, 9, 8, 10),
        box(6, 2, 7, 10, 4, 9)
    );

    public SecurityCameraBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CAMERA_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CAMERA_SHAPE;
    }

    public static boolean hasSignal(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }
}
