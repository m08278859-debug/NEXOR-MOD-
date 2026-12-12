package com.nexor.watcher.item;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import java.util.function.Function;

public class OtherSideKeyItem extends Item {
    public static final ResourceKey<Level> OTHER_SIDE = ResourceKey.create(
        Registries.DIMENSION, new ResourceLocation(NexorWatcher.MODID, "other_side"));
    public OtherSideKeyItem() { super(new Item.Properties().stacksTo(1)); }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getPersistentData().getBoolean("nexor_other_side_transfer_pending")) {
                serverPlayer.displayClientMessage(Component.literal("§eПЕРЕХОД УЖЕ ПОДГОТАВЛИВАЕТСЯ..."), true);
                return InteractionResultHolder.success(stack);
            }
            boolean returning = serverPlayer.serverLevel().dimension().equals(OTHER_SIDE);
            ServerLevel destination = returning
                ? serverPlayer.server.getLevel(Level.OVERWORLD)
                : serverPlayer.server.getLevel(OTHER_SIDE);
            if (destination == null) {
                serverPlayer.displayClientMessage(Component.literal("§cИЗМЕРЕНИЕ ДРУГОЙ СТОРОНЫ НЕ ЗАГРУЖЕНО. ПРОВЕРЬТЕ ВЕРСИЮ МОДА."), true);
                return InteractionResultHolder.fail(stack);
            }
            BlockPos target = returning ? destination.getSharedSpawnPos() : new BlockPos(0, 100, 0);
            int chunkX = target.getX() >> 4;
            int chunkZ = target.getZ() >> 4;
            serverPlayer.getPersistentData().putBoolean("nexor_other_side_transfer_pending", true);
            serverPlayer.displayClientMessage(Component.literal("§5ПОДГОТОВКА ПЕРЕХОДА... ЗАГРУЖАЕТСЯ МЕСТО ПРИБЫТИЯ."), true);

            // Ask the chunk system to prepare the destination asynchronously.
            // The player is transferred only after the FULL chunk is ready, so
            // first-time dimension generation does not block item-use handling.
            destination.getChunkSource().getChunkFuture(chunkX, chunkZ, ChunkStatus.FULL, true)
                .whenComplete((chunkResult, error) -> serverPlayer.server.execute(() -> {
                    serverPlayer.getPersistentData().putBoolean("nexor_other_side_transfer_pending", false);
                    if (serverPlayer.isRemoved()) return;
                    if (error != null || chunkResult == null || chunkResult.left().isEmpty()) {
                        serverPlayer.displayClientMessage(Component.literal("§cНЕ УДАЛОСЬ ПОДГОТОВИТЬ ЧАНК ИЗМЕРЕНИЯ. ПОПРОБУЙТЕ ЕЩЁ РАЗ."), true);
                        return;
                    }
                    serverPlayer.changeDimension(destination, new ITeleporter() {
                        @Override
                        public PortalInfo getPortalInfo(Entity entity, ServerLevel world,
                                                        Function<ServerLevel, PortalInfo> defaultInfo) {
                            return new PortalInfo(new Vec3(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D),
                                Vec3.ZERO, entity.getYRot(), entity.getXRot());
                        }
                    });
                    serverPlayer.displayClientMessage(Component.literal(returning
                        ? "§bВОЗВРАЩЕНИЕ В ОСНОВНОЙ МИР."
                        : "§5ТЫ ПЕРЕШЁЛ В ОТДЕЛЬНОЕ ИЗМЕРЕНИЕ: ДРУГАЯ СТОРОНА."), false);
                }));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}