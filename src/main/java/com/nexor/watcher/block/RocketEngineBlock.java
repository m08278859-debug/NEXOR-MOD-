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
        box(4, 10, 4, 12, 16, 12),
        box(3, 8, 3, 13, 11, 13),
        box(3, 3, 3, 13, 9, 13),
        box(5, 0, 5, 11, 4, 11)
    );

    public RocketEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
