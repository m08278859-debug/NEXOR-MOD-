package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RocketFinBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
        box(6, 0, 6, 10, 16, 10),
        box(1, 2, 6, 7, 14, 10),
        box(9, 2, 6, 15, 14, 10),
        box(6, 4, 1, 10, 12, 7),
        box(6, 4, 9, 10, 12, 15)
    );

    public RocketFinBlock(Properties properties) { super(properties); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
