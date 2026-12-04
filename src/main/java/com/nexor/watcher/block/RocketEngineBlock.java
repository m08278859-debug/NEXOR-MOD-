package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RocketEngineBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
        box(4, 9, 4, 12, 16, 12),
        box(3, 6, 3, 13, 10, 13),
        box(5, 2, 5, 11, 7, 11),
        box(6, 0, 6, 10, 3, 10)
    );

    public RocketEngineBlock(Properties properties) { super(properties); }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
