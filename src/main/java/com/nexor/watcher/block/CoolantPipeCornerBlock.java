package com.nexor.watcher.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CoolantPipeCornerBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape HUB = Block.box(6, 6, 6, 10, 10, 10);
    private static final VoxelShape NORTH = Shapes.or(
        HUB, Block.box(8, 6, 6, 16, 10, 10), Block.box(6, 6, 8, 10, 10, 16));
    private static final VoxelShape SOUTH = Shapes.or(
        HUB, Block.box(0, 6, 6, 8, 10, 10), Block.box(6, 6, 0, 10, 10, 8));
    private static final VoxelShape EAST = Shapes.or(
        HUB, Block.box(6, 6, 0, 10, 10, 8), Block.box(0, 6, 6, 8, 10, 10));
    private static final VoxelShape WEST = Shapes.or(
        HUB, Block.box(6, 6, 8, 10, 10, 16), Block.box(8, 6, 6, 16, 10, 10));

    public CoolantPipeCornerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }
}
