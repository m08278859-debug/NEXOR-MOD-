package com.nexor.watcher.item;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.SpaceShuttleEntity;
import com.nexor.watcher.events.SpaceDimensionEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SpaceNavigatorItem extends Item {
    public static final ResourceKey<Level> SPACE_DIMENSION = ResourceKey.create(
        Registries.DIMENSION, new ResourceLocation(NexorWatcher.MODID, "deep_space"));
    private static final String FLIGHT = "nexor_shuttle_flight";
    private static final String DESTINATION = "nexor_space_destination";

    public SpaceNavigatorItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);

        ServerLevel space = serverPlayer.getServer().getLevel(SPACE_DIMENSION);
        if (space == null) {
            serverPlayer.displayClientMessage(Component.literal("§cКОСМИЧЕСКОЕ ИЗМЕРЕНИЕ НЕ ЗАГРУЖЕНО. ПЕРЕЗАПУСТИ МИР ПОСЛЕ УСТАНОВКИ МОДА."), true);
            return InteractionResultHolder.fail(stack);
        }

        if (!serverPlayer.serverLevel().dimension().equals(SPACE_DIMENSION)) {
            if (serverPlayer.isShiftKeyDown()
                    && serverPlayer.getPersistentData().getBoolean("nexor_shuttle_base_built")) {
                var data = serverPlayer.getPersistentData();
                serverPlayer.teleportTo(space,
                    data.getInt("nexor_shuttle_base_x") + 0.5D,
                    data.getInt("nexor_shuttle_base_y") + 1.1D,
                    data.getInt("nexor_shuttle_base_z") + 0.5D,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR NAV] §fАВТОПИЛОТ: ВОЗВРАТ НА СОБСТВЕННУЮ ОРБИТАЛЬНУЮ БАЗУ."), false);
                return InteractionResultHolder.success(stack);
            }
            SpaceDimensionEvents.requestSpaceWorldLanding(serverPlayer, space);
            return InteractionResultHolder.success(stack);
            // Landing setup is queued and processed in bounded server-tick slices.
            serverPlayer.getPersistentData().putInt(DESTINATION, 0);
            serverPlayer.getPersistentData().putBoolean(FLIGHT, false);
            if (!serverPlayer.getPersistentData().contains(OxygenCanisterItem.OXYGEN_KEY)) {
                serverPlayer.getPersistentData().putInt(OxygenCanisterItem.OXYGEN_KEY, OxygenCanisterItem.OXYGEN_CAPACITY);
                serverPlayer.displayClientMessage(Component.literal("§bСИСТЕМА ЖИЗНЕОБЕСПЕЧЕНИЯ: НАЧАЛЬНЫЙ ЗАПАС КИСЛОРОДА — 5 МИНУТ."), false);
            }
            // Land beside the central beacon; the block at (0, 102, 0) is solid.
            serverPlayer.teleportTo(space, 1.5D, 102.2D, 1.5D, serverPlayer.getYRot(), serverPlayer.getXRot());
            serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SPACE] §fЧЕЛНОК ПРИБЫЛ НА ПЛАНЕТУ АСТРА. ПРАВЫЙ КЛИК — СЕСТЬ В КОСМИЧЕСКИЙ ЧЕЛНОК."), false);
            return InteractionResultHolder.success(stack);
        }

        if (serverPlayer.isShiftKeyDown()) {
            stopShuttle(serverPlayer);
            int next = (serverPlayer.getPersistentData().getInt(DESTINATION) + 1) % 4;
            serverPlayer.getPersistentData().putInt(DESTINATION, next);
            if (next == 3) {
                // Earth is the fourth planet in the deep-space dimension, not a
                // high-altitude waypoint in the Overworld above the laboratory.
                // Keep the arrival point clear of the central beacon and computer blocks.
                serverPlayer.teleportTo(space, -498.5D, 102.2D, 1.5D,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fАВТОПИЛОТ: ЗЕМЛЯ. ПОСАДКА НА ПЛАНЕТАРНУЮ ПЛОЩАДКУ."), false);
            } else {
                // Offset each landing point from the solid central beacon.
                double[] xs = {1.5D, 501.5D, 1001.5D};
                String[] names = {"АСТРА", "КРИОН", "ФЕРРУМ"};
                serverPlayer.teleportTo(space, xs[next], 102.2D, 0.5D, serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fАВТОПИЛОТ: " + names[next] + ". ПЕРЕМЕЩЕНИЕ ЗАВЕРШЕНО."), false);
            }
        } else if (serverPlayer.getVehicle() instanceof SpaceShuttleEntity) {
            stopShuttle(serverPlayer);
            serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fПОСАДКА ЗАВЕРШЕНА. ЧЕЛНОК ОСТАЛСЯ РЯДОМ."), true);
        } else {
            SpaceShuttleEntity shuttle = space.getEntitiesOfClass(
                SpaceShuttleEntity.class, serverPlayer.getBoundingBox().inflate(8.0D),
                candidate -> candidate.getPassengers().isEmpty())
                .stream()
                .min(java.util.Comparator.comparingDouble(serverPlayer::distanceToSqr))
                .orElse(null);
            boolean spawnedForThisAttempt = shuttle == null;
            if (shuttle == null) {
                shuttle = ModEntities.SPACE_SHUTTLE.get().create(space);
                if (shuttle == null) return InteractionResultHolder.fail(stack);
                shuttle.moveTo(serverPlayer.getX(), serverPlayer.getY() - 0.45D, serverPlayer.getZ(),
                    serverPlayer.getYRot(), serverPlayer.getXRot());
                space.addFreshEntity(shuttle);
            }
            if (serverPlayer.startRiding(shuttle, true)) {
                serverPlayer.getPersistentData().putBoolean(FLIGHT, true);
                serverPlayer.getPersistentData().putBoolean("nexor_shuttle_engine", true);
                serverPlayer.getPersistentData().putInt("nexor_shuttle_throttle", 2);
                serverPlayer.getPersistentData().putBoolean("nexor_shuttle_ascend", false);
                serverPlayer.getPersistentData().putBoolean("nexor_shuttle_descend", false);
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fТЫ В КАБИНЕ. ПОВОРАЧИВАЙ КАМЕРУ ДЛЯ УПРАВЛЕНИЯ ПОЛЁТОМ. ПОВТОРНЫЙ КЛИК — ПОСАДКА."), false);
            } else {
                if (spawnedForThisAttempt) shuttle.discard();
                serverPlayer.displayClientMessage(Component.literal("§cНЕ УДАЛОСЬ ЗАПУСТИТЬ ЧЕЛНОК."), true);
            }
        }
        return InteractionResultHolder.success(stack);
    }

    private static void stopShuttle(ServerPlayer player) {
        if (player.getVehicle() instanceof SpaceShuttleEntity) {
            // Leave the shuttle parked at its current position so it can be boarded again.
            player.stopRiding();
        }
        player.getPersistentData().putBoolean(FLIGHT, false);
    }
}
