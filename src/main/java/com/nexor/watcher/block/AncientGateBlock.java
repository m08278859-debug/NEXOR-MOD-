package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Ancient sealed gate found in the Other Side ruins. */
public class AncientGateBlock extends Block {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final int OPEN_TICKS = 20 * 15;
    private static final VoxelShape CLOSED_SHAPE = Shapes.block();

    public AncientGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? Shapes.empty() : CLOSED_SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(OPEN)) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("§bДРЕВНИЕ ВРАТА УЖЕ ОТКРЫТЫ"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!hasThreeShards(player)) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("§7ТРЕБУЮТСЯ ТРИ ОСКОЛКА АНОМАЛИИ"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            consumeThreeShards(player);
            level.setBlock(pos, state.setValue(OPEN, true), 3);
            level.scheduleTick(pos, this, OPEN_TICKS);
            level.updateNeighborsAt(pos, this);
            level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.55F);
            player.displayClientMessage(Component.literal("§bДРЕВНИЕ ВРАТА ОТКРЫТЫ — 15 СЕКУНД"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(OPEN)) return;
        level.setBlock(pos, state.setValue(OPEN, false), 3);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.9F, 0.5F);
    }

    private static boolean hasThreeShards(Player player) {
        if (player.getAbilities().instabuild) return true;
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.ANOMALY_SHARD.get())) count += stack.getCount();
            if (count >= 3) return true;
        }
        return false;
    }

    private static void consumeThreeShards(Player player) {
        if (player.getAbilities().instabuild) return;
        int remaining = 3;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.is(ModItems.ANOMALY_SHARD.get())) continue;
            int used = Math.min(remaining, stack.getCount());
            stack.shrink(used);
            remaining -= used;
        }
    }

    @Override public boolean isSignalSource(BlockState state) { return true; }
    @Override public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(OPEN) ? 15 : 0;
    }
}
