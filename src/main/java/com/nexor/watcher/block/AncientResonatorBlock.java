package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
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
import net.minecraft.server.level.ServerLevel;

/** Ancient Other Side device. An anomaly shard powers a short redstone pulse. */
public class AncientResonatorBlock extends Block {
    public static final BooleanProperty ACTIVE = BlockStateProperties.POWERED;
    private static final int PULSE_TICKS = 20 * 12;

    public AncientResonatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                  InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(ACTIVE)) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("§bДРЕВНИЙ РЕЗОНАТОР: ЗАРЯД ЕЩЁ ДЕЙСТВУЕТ"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack shard = findShard(player);
        if (shard.isEmpty()) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("§7НУЖЕН ОСКОЛОК АНОМАЛИИ"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) shard.shrink(1);
            level.setBlock(pos, state.setValue(ACTIVE, true), 3);
            level.scheduleTick(pos, this, PULSE_TICKS);
            level.updateNeighborsAt(pos, this);
            openNearbyAncientGate(level, pos);
            level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 0.65F);
            player.displayClientMessage(Component.literal("§bДРЕВНИЙ РЕЗОНАТОР АКТИВИРОВАН — 12 СЕКУНД"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) return;
        level.setBlock(pos, state.setValue(ACTIVE, false), 3);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.7F, 0.55F);
    }

    /**
     * A charged resonator synchronizes with the nearest ancient gate in its local ruin.
     * The gate uses its own scheduled close tick, so the opening remains server-authoritative.
     */
    private static void openNearbyAncientGate(Level level, BlockPos origin) {
        BlockPos nearest = null;
        double nearestDistance = 13.0D * 13.0D;
        for (BlockPos target : BlockPos.betweenClosed(
                origin.offset(-12, -4, -12), origin.offset(12, 4, 12))) {
            // Do not force neighbouring chunks to load while searching for a gate.
            // This prevents a redstone interaction from cascading into chunk-load work.
            if (!level.hasChunkAt(target)) continue;
            if (!level.getBlockState(target).is(com.nexor.watcher.block.ModBlocks.ANCIENT_GATE.get())) continue;
            double distance = target.distSqr(origin);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = target.immutable();
            }
        }
        if (nearest != null) {
            BlockState gate = level.getBlockState(nearest);
            if (!gate.getValue(com.nexor.watcher.block.AncientGateBlock.OPEN)) {
                level.setBlock(nearest, gate.setValue(com.nexor.watcher.block.AncientGateBlock.OPEN, true), 3);
                level.scheduleTick(nearest, com.nexor.watcher.block.ModBlocks.ANCIENT_GATE.get(), 20 * 12);
                level.updateNeighborsAt(nearest, com.nexor.watcher.block.ModBlocks.ANCIENT_GATE.get());
                level.playSound(null, nearest, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, 0.65F);
            }
        }
    }

    private static ItemStack findShard(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.ANOMALY_SHARD.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override public boolean isSignalSource(BlockState state) { return true; }
    @Override public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVE) ? 15 : 0;
    }
    @Override public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
