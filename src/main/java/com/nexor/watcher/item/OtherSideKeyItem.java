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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

public class OtherSideKeyItem extends Item {
    public static final ResourceKey<Level> OTHER_SIDE = ResourceKey.create(
        Registries.DIMENSION, new ResourceLocation(NexorWatcher.MODID, "other_side"));

    public OtherSideKeyItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }

        boolean returning = serverPlayer.serverLevel().dimension().equals(OTHER_SIDE);
        ServerLevel destination = serverPlayer.server.getLevel(returning ? Level.OVERWORLD : OTHER_SIDE);
        if (destination == null) {
            serverPlayer.displayClientMessage(Component.literal(
                "§cИзмерение «Другая сторона» не зарегистрировано сервером. Перезапустите мир после установки мода и проверьте datapack."), true);
            return InteractionResultHolder.fail(stack);
        }

        BlockPos target;
        if (returning) {
            target = destination.getSharedSpawnPos();
            destination.getChunkAt(target);
            int surface = destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                target.getX(), target.getZ());
            target = new BlockPos(target.getX(), Math.max(target.getY(), surface + 1), target.getZ());
        } else {
            destination.getChunk(0, 0);
            int surfaceY = destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            target = new BlockPos(0, surfaceY + 1, 0);
            destination.getChunkAt(target);
        }

        final BlockPos landing = target;
        Entity moved = serverPlayer.changeDimension(destination, new ITeleporter() {
            @Override
            public PortalInfo getPortalInfo(Entity entity, ServerLevel world,
                                            java.util.function.Function<ServerLevel, PortalInfo> defaultInfo) {
                return new PortalInfo(
                    new Vec3(landing.getX() + 0.5D, landing.getY(), landing.getZ() + 0.5D),
                    Vec3.ZERO, entity.getYRot(), entity.getXRot());
            }
        });

        if (moved == null) {
            serverPlayer.displayClientMessage(Component.literal(
                "§cТелепортация отменена Forge. Проверьте журнал latest.log."), true);
            return InteractionResultHolder.fail(stack);
        }

        if (moved instanceof ServerPlayer movedPlayer) {
            movedPlayer.fallDistance = 0.0F;
            movedPlayer.setDeltaMovement(Vec3.ZERO);
            movedPlayer.displayClientMessage(Component.literal(returning
                ? "§bВы вернулись в основной мир."
                : "§5Вы перешли в измерение «Другая сторона»."), false);
            movedPlayer.serverLevel().playSound(null, movedPlayer.blockPosition(),
                net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT,
                net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 0.75F);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}
