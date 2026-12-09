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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SpaceStationComputerBlock extends Block {
    private static final String STAGE = "nexor_space_research_stage";
    private static final VoxelShape SHAPE = Shapes.or(
        box(0, 0, 1, 16, 3, 15),
        box(2, 3, 4, 14, 6, 13),
        box(1, 6, 6, 15, 8, 15),
        box(2, 8, 3, 8, 16, 7),
        box(8, 8, 3, 14, 16, 7),
        box(3, 9, 2, 7, 15, 3),
        box(9, 9, 2, 13, 15, 3),
        box(7, 8, 3, 9, 16, 7),
        box(3, 7, 8, 13, 8, 13),
        box(1, 3, 13, 4, 6, 15),
        box(12, 3, 13, 15, 6, 15)
    );

    public SpaceStationComputerBlock(Properties properties) {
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

        int stage = serverPlayer.getPersistentData().getInt(STAGE);
        if (stage == 0) {
            serverPlayer.getPersistentData().putInt(STAGE, 1);
            serverPlayer.displayClientMessage(Component.literal("§b§lNEXOR / КОСМИЧЕСКИЙ ЦЕНТР ИССЛЕДОВАНИЙ"), false);
            serverPlayer.displayClientMessage(Component.literal("§fМИССИЯ 1: восстанови три неподвижных спутниковых ретранслятора. Для каждого нужны 3 медных слитка и 2 редстоуна."), false);
            serverPlayer.displayClientMessage(Component.literal("§7Спутники закреплены на своих позициях. После ремонта вернись к компьютеру."), false);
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
                serverPlayer.displayClientMessage(Component.literal("§eМИССИЯ 1: ретрансляторы восстановлены — " + repaired + "/3."), true);
                return InteractionResult.CONSUME;
            }
            give(serverPlayer, new ItemStack(ModItems.ANOMALY_SHARD.get()));
            serverPlayer.getPersistentData().putInt(STAGE, 2);
            serverPlayer.displayClientMessage(Component.literal("§aМИССИЯ 1 ВЫПОЛНЕНА. Награда: осколок аномалии."), false);
            serverPlayer.displayClientMessage(Component.literal("§bМИССИЯ 2: изучи четыре типа космических объектов с помощью орбитального сканера."), false);
            return InteractionResult.CONSUME;
        }
        if (stage == 2) {
            int mask = serverPlayer.getPersistentData().getInt("nexor_orbital_discovery_mask");
            int found = Integer.bitCount(mask & 15);
            if ((mask & 15) != 15) {
                serverPlayer.displayClientMessage(Component.literal("§eМИССИЯ 2: исследовано " + found + "/4 типов объектов. Используй орбитальный сканер."), true);
                return InteractionResult.CONSUME;
            }
            give(serverPlayer, new ItemStack(ModItems.ANOMALY_SHARD.get(), 2));
            give(serverPlayer, new ItemStack(ModItems.ORBITAL_DATA_LOG.get()));
            serverPlayer.getPersistentData().putInt(STAGE, 3);
            serverPlayer.displayClientMessage(Component.literal("§aМИССИЯ 2 ВЫПОЛНЕНА. Данные четырёх типов астероидов сохранены."), false);
            serverPlayer.displayClientMessage(Component.literal("§bМИССИЯ 3: разверни собственную орбитальную базу с помощью кнопки в кабине шаттла."), false);
            serverPlayer.displayClientMessage(Component.literal("§7Понадобятся: 1 ядро станции, 4 солнечные панели и 24 секции корпуса."), false);
            return InteractionResult.CONSUME;
        }
        if (stage == 3) {
            if (!serverPlayer.getPersistentData().getBoolean("nexor_shuttle_base_built")
                    && !serverPlayer.getPersistentData().getBoolean("nexor_kit_station_built")) {
                serverPlayer.displayClientMessage(Component.literal("§eМИССИЯ 3: база ещё не развёрнута. Используй управление шаттлом."), true);
                return InteractionResult.CONSUME;
            }
            serverPlayer.getPersistentData().putInt(STAGE, 4);
            give(serverPlayer, new ItemStack(ModItems.ANOMALY_SHARD.get(), 2));
            serverPlayer.displayClientMessage(Component.literal("§aМИССИЯ 3 ВЫПОЛНЕНА. Орбитальная база зарегистрирована в сети NEXOR."), false);
            serverPlayer.displayClientMessage(Component.literal("§bМИССИЯ 4: проверь терминал возврата у выхода из жилого модуля и вернись на орбитальный модуль Земли."), false);
            return InteractionResult.CONSUME;
        }
        if (stage == 4) {
            if (!serverPlayer.getPersistentData().getBoolean("nexor_base_return_used")) {
                serverPlayer.displayClientMessage(Component.literal("§eМИССИЯ 4: используй терминал возврата на орбитальной базе."), true);
                return InteractionResult.CONSUME;
            }
            serverPlayer.getPersistentData().putInt(STAGE, 5);
            give(serverPlayer, new ItemStack(ModItems.ORBITAL_DATA_LOG.get()));
            serverPlayer.displayClientMessage(Component.literal("§a§lМИССИЯ 4 ВЫПОЛНЕНА. МАРШРУТ БАЗА — ОРБИТА ЗЕМЛИ ПРОВЕРЕН."), false);
            serverPlayer.displayClientMessage(Component.literal("§fНаграда: архивный журнал NEXOR. Основная исследовательская программа завершена."), false);
            var advancement = serverPlayer.getServer().getAdvancements().getAdvancement(
                new ResourceLocation(NexorWatcher.MODID, "space_research_complete"));
            if (advancement != null) serverPlayer.getAdvancements().award(advancement, "research_complete");
            return InteractionResult.CONSUME;
        }
        serverPlayer.displayClientMessage(Component.literal("§bNEXOR: все текущие космические исследовательские миссии выполнены. Следующие миссии добавятся вместе с новыми планетами и объектами."), true);
        return InteractionResult.CONSUME;
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
