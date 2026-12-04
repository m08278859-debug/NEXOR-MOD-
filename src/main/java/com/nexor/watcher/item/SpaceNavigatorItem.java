package com.nexor.watcher.item;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.events.SpaceDimensionEvents;
import com.nexor.watcher.item.OxygenCanisterItem;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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

        if (serverPlayer.serverLevel().dimension() != SPACE_DIMENSION) {
            SpaceDimensionEvents.ensureSpaceWorld(space);
            serverPlayer.getPersistentData().putInt(DESTINATION, 0);
            serverPlayer.getPersistentData().putBoolean(FLIGHT, false);
            if (!serverPlayer.getPersistentData().contains(OxygenCanisterItem.OXYGEN_KEY)) {
                serverPlayer.getPersistentData().putInt(OxygenCanisterItem.OXYGEN_KEY, OxygenCanisterItem.OXYGEN_CAPACITY);
                serverPlayer.displayClientMessage(Component.literal("§bСИСТЕМА ЖИЗНЕОБЕСПЕЧЕНИЯ: НАЧАЛЬНЫЙ ЗАПАС КИСЛОРОДА — 5 МИНУТ."), false);
            }
            serverPlayer.teleportTo(space, 0.5D, 102.2D, 0.5D, serverPlayer.getYRot(), serverPlayer.getXRot());
            serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SPACE] §fЧЕЛНОК ПРИБЫЛ НА ПЛАНЕТУ АСТРА. ПРАВЫЙ КЛИК — РУЧНОЕ УПРАВЛЕНИЕ ПОЛЁТОМ."), false);
            return InteractionResultHolder.success(stack);
        }

        if (serverPlayer.isShiftKeyDown()) {
            int next = (serverPlayer.getPersistentData().getInt(DESTINATION) + 1) % 4;
            serverPlayer.getPersistentData().putInt(DESTINATION, next);
            serverPlayer.getPersistentData().putBoolean(FLIGHT, false);
            if (next == 3) {
                ServerLevel overworld = serverPlayer.getServer().overworld();
                var spawn = overworld.getSharedSpawnPos();
                serverPlayer.teleportTo(overworld, spawn.getX() + 120.5D, 221.2D,
                    spawn.getZ() + 120.5D, serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fАВТОПИЛОТ: ВОЗВРАТ НА ОРБИТАЛЬНУЮ СТАНЦИЮ."), false);
            } else {
                double[] xs = {0.5D, 500.5D, 1000.5D};
                String[] names = {"АСТРА", "КРИОН", "ФЕРРУМ"};
                serverPlayer.teleportTo(space, xs[next], 102.2D, 0.5D, serverPlayer.getYRot(), serverPlayer.getXRot());
                serverPlayer.displayClientMessage(Component.literal("§b[NEXOR SHUTTLE] §fАВТОПИЛОТ: " + names[next] + ". ПЕРЕМЕЩЕНИЕ ЗАВЕРШЕНО."), false);
            }
        } else {
            boolean active = !serverPlayer.getPersistentData().getBoolean(FLIGHT);
            serverPlayer.getPersistentData().putBoolean(FLIGHT, active);
            serverPlayer.displayClientMessage(Component.literal(active
                ? "§b[NEXOR SHUTTLE] §fРУЧНОЙ ПОЛЁТ ВКЛЮЧЁН. НАПРАВЛЯЙ ЧЕЛНОК ПОВОРОТОМ КАМЕРЫ; ПОВТОРНЫЙ КЛИК — ПОСАДКА."
                : "§b[NEXOR SHUTTLE] §fРЕЖИМ ПОЛЁТА ВЫКЛЮЧЕН."), true);
        }
        return InteractionResultHolder.success(stack);
    }

    @Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
    public static final class FlightEvents {
        private FlightEvents() {}
        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
            if (!player.getPersistentData().getBoolean(FLIGHT)) return;
            if (player.serverLevel().dimension() != SPACE_DIMENSION) {
                player.getPersistentData().putBoolean(FLIGHT, false);
                return;
            }
            if (player.isPassenger() || player.isSleeping()) return;
            var look = player.getLookAngle();
            player.setDeltaMovement(look.x * 0.85D, look.y * 0.85D, look.z * 0.85D);
            player.hurtMarked = true;
            player.fallDistance = 0.0F;
            player.resetFallDistance();
        }
    }
}
