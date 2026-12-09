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
            boolean returning = serverPlayer.serverLevel().dimension().equals(OTHER_SIDE);
            ServerLevel destination = returning
                ? serverPlayer.server.getLevel(Level.OVERWORLD)
                : serverPlayer.server.getLevel(OTHER_SIDE);
            if (destination == null) {
                serverPlayer.displayClientMessage(Component.literal("§cИЗМЕРЕНИЕ ДРУГОЙ СТОРОНЫ НЕ ЗАГРУЖЕНО. ПРОВЕРЬТЕ ВЕРСИЮ МОДА."), true);
                return InteractionResultHolder.fail(stack);
            }
            BlockPos target;
            if (returning) {
                target = destination.getSharedSpawnPos();
            } else {
                // Do not synchronously force-load a chunk and calculate its heightmap
                // inside the item-use event. Dimension travel already requests the
                // destination chunk; doing both here can stall the server thread.
                // A fixed high arrival point lets normal chunk loading complete first.
                target = new BlockPos(0, 128, 0);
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
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}