package com.nexor.watcher.block;

import com.nexor.watcher.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Main laboratory terminal. It only boots when a live redstone/signal-cable
 * network reaches the block; the client screen is never opened while offline.
 */
public class LocationComputerBlock extends Block {
    public LocationComputerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        // SignalCableBlock relays power from an adjacent active generator/relay.
        // Checking on the logical server prevents clients from bypassing the
        // power requirement by opening the GUI locally.
        if (!level.hasNeighborSignal(pos)) {
            serverPlayer.displayClientMessage(
                Component.literal("§cNEXOR TERMINAL: НЕТ ПИТАНИЯ. Запустите генератор и подключите сигнальный кабель."),
                true
            );
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.55F, 0.55F);
            return InteractionResult.CONSUME;
        }

        level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.65F, 1.15F);
        ModNetwork.openLabComputer(serverPlayer, pos);
        return InteractionResult.CONSUME;
    }
}
