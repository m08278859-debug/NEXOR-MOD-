package com.nexor.watcher.block;

import com.nexor.watcher.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LocationComputerBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
        box(1, 0, 1, 15, 3, 15),
        box(2, 3, 3, 5, 7, 13),
        box(6, 3, 7, 10, 7, 13),
        box(11, 3, 3, 14, 7, 13),
        box(2, 6, 7, 14, 8, 15),
        box(3, 8, 3, 13, 16, 6),
        box(4, 9, 2, 12, 15, 3),
        box(4, 8, 7, 12, 9, 9),
        box(3, 4, 2, 5, 6, 3),
        box(11, 4, 2, 13, 6, 3)
    );

    public LocationComputerBlock(Properties properties) {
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

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
        ModNetwork.openLabComputer(serverPlayer, pos);
        return InteractionResult.CONSUME;
    }
}
