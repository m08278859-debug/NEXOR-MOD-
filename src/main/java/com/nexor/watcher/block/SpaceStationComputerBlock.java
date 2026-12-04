package com.nexor.watcher.block;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SpaceStationComputerBlock extends Block {
    private static final String STAGE = "nexor_space_research_stage";

    public SpaceStationComputerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        int stage = serverPlayer.getPersistentData().getInt(STAGE);
        if (stage == 0) {
            serverPlayer.getPersistentData().putInt(STAGE, 1);
            serverPlayer.displayClientMessage(Component.literal("§b§lNEXOR / КОСМИЧЕСКИЙ ЦЕНТР ИССЛЕДОВАНИЙ"), false);
            serverPlayer.displayClientMessage(Component.literal("§fЗАДАНИЕ 1: восстанови три спутниковых ретранслятора. Для каждого нужны 3 медных слитка и 2 редстоуна."), false);
            serverPlayer.displayClientMessage(Component.literal("§7Вернись к этому компьютеру после ремонта всех трёх ретрансляторов."), false);
            return InteractionResult.CONSUME;
        }

        if (stage == 1) {
            boolean network = serverPlayer.getPersistentData().getBoolean("nexor_satellite_relay_0")
                && serverPlayer.getPersistentData().getBoolean("nexor_satellite_relay_1")
                && serverPlayer.getPersistentData().getBoolean("nexor_satellite_relay_2");
            if (!network) {
                int repaired = 0;
                for (int i = 0; i < 3; i++)
                    if (serverPlayer.getPersistentData().getBoolean("nexor_satellite_relay_" + i)) repaired++;
                serverPlayer.displayClientMessage(Component.literal("§eЗАДАНИЕ 1: ретрансляторы восстановлены — " + repaired + "/3."), true);
                return InteractionResult.CONSUME;
            }
            give(serverPlayer, new ItemStack(ModItems.ANOMALY_SHARD.get()));
            serverPlayer.getPersistentData().putInt(STAGE, 2);
            serverPlayer.displayClientMessage(Component.literal("§aЗАДАНИЕ 1 ВЫПОЛНЕНО. Награда: осколок аномалии."), false);
            serverPlayer.displayClientMessage(Component.literal("§bЗАДАНИЕ 2: изучи четыре типа космических объектов с помощью орбитального сканера."), false);
            return InteractionResult.CONSUME;
        }

        if (stage == 2) {
            int mask = serverPlayer.getPersistentData().getInt("nexor_orbital_discovery_mask");
            int found = Integer.bitCount(mask & 15);
            if ((mask & 15) != 15) {
                serverPlayer.displayClientMessage(Component.literal("§eЗАДАНИЕ 2: исследовано " + found + "/4 типов объектов. Используй орбитальный сканер."), true);
                return InteractionResult.CONSUME;
            }
            give(serverPlayer, new ItemStack(ModItems.ANOMALY_SHARD.get(), 2));
            give(serverPlayer, new ItemStack(ModItems.ORBITAL_DATA_LOG.get()));
            serverPlayer.getPersistentData().putInt(STAGE, 3);
            serverPlayer.displayClientMessage(Component.literal("§a§lКОСМИЧЕСКАЯ ИССЛЕДОВАТЕЛЬСКАЯ ПРОГРАММА ЗАВЕРШЕНА!"), false);
            serverPlayer.displayClientMessage(Component.literal("§fНаграда: 2 осколка аномалии и архивный журнал данных."), false);
            var advancement = serverPlayer.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(NexorWatcher.MODID, "space_research_complete"));
            if (advancement != null) serverPlayer.getAdvancements().award(advancement, "research_complete");
            return InteractionResult.CONSUME;
        }

        serverPlayer.displayClientMessage(Component.literal("§bNEXOR: все доступные космические исследовательские задания выполнены. Новые миссии появятся позже."), true);
        return InteractionResult.CONSUME;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
