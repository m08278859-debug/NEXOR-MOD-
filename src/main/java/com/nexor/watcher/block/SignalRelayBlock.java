package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

public class SignalRelayBlock extends Block {
    public static final BooleanProperty ACTIVE = BlockStateProperties.POWERED;

    public SignalRelayBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        boolean active = !state.getValue(ACTIVE);
        if (active) {
            ItemStack battery = findCameraBattery(player);
            if (battery.isEmpty()) {
                player.displayClientMessage(
                    Component.literal("§cКАМЕРЫ: НЕТ ЗАРЯЖЕННОЙ БАТАРЕИ — ВСТАВЬТЕ CAMERA BATTERY"),
                    true);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK,
                    SoundSource.BLOCKS, 0.55F, 0.65F);
                return InteractionResult.CONSUME;
            }
            if (!player.getAbilities().instabuild) battery.shrink(1);
        }

        level.setBlock(pos, state.setValue(ACTIVE, active), 3);
        level.updateNeighborsAt(pos, this);
        level.playSound(null, pos, SoundEvents.LEVER_CLICK,
            SoundSource.BLOCKS, 0.8F, active ? 1.15F : 0.85F);
        player.displayClientMessage(Component.literal(active
            ? "§aКАМЕРЫ: ПИТАНИЕ ВОССТАНОВЛЕНО — СИГНАЛ ONLINE"
            : "§cКАМЕРЫ: ПИТАНИЕ ОТКЛЮЧЕНО — СИГНАЛ LOST"), true);
        return InteractionResult.CONSUME;
    }

    private static ItemStack findCameraBattery(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.CAMERA_BATTERY.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(ACTIVE) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }
}
