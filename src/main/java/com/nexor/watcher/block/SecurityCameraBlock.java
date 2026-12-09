package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Wall-mounted NEXOR security camera. The mount sits against the supporting wall
 * and the lens points away from it.
 */
public class SecurityCameraBlock extends HorizontalDirectionalBlock {
    private static final int[][] PARTS = {
        {5, 5, 13, 11, 11, 16}, // wall mount
        {7, 7, 10, 9, 9, 14},   // neck
        {3, 5, 4, 13, 11, 11},  // camera body
        {4, 10, 5, 12, 12, 10}, // upper housing
        {5, 6, 2, 11, 10, 4},   // lens housing
        {6, 7, 1, 10, 9, 2},    // lens glass
        {11, 9, 3, 12, 10, 4}  // status light
    };

    public SecurityCameraBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        Direction facing = clickedFace.getAxis().isHorizontal()
            ? clickedFace
            : context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        Direction supportDirection = facing.getOpposite();
        BlockPos supportPos = pos.relative(supportDirection);
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(FACING));
    }

    private static VoxelShape shapeFor(Direction facing) {
        VoxelShape shape = Shapes.empty();
        for (int[] part : PARTS) {
            int x1 = part[0], y1 = part[1], z1 = part[2];
            int x2 = part[3], y2 = part[4], z2 = part[5];
            switch (facing) {
                case EAST -> shape = Shapes.or(shape, box(16 - z2, y1, x1, 16 - z1, y2, x2));
                case SOUTH -> shape = Shapes.or(shape, box(16 - x2, y1, 16 - z2, 16 - x1, y2, 16 - z1));
                case WEST -> shape = Shapes.or(shape, box(z1, y1, 16 - x2, z2, y2, 16 - x1));
                default -> shape = Shapes.or(shape, box(x1, y1, z1, x2, y2, z2));
            }
        }
        return shape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING);
    }
}
