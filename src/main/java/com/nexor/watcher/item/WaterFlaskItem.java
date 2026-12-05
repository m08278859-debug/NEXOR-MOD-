package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class WaterFlaskItem extends Item {
    public static final String THIRST_KEY = "nexor_earth_thirst";
    public static final int MAX_THIRST = 20;

    public WaterFlaskItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);

        int thirst = serverPlayer.getPersistentData().contains(THIRST_KEY)
            ? serverPlayer.getPersistentData().getInt(THIRST_KEY) : MAX_THIRST;
        if (thirst >= MAX_THIRST) {
            serverPlayer.displayClientMessage(Component.literal("§bЖажда уже утолена."), true);
            return InteractionResultHolder.consume(stack);
        }

        int restored = Math.min(MAX_THIRST, thirst + 8);
        serverPlayer.getPersistentData().putInt(THIRST_KEY, restored);
        serverPlayer.displayClientMessage(Component.literal("§bВОДА: " + restored + "/" + MAX_THIRST), true);
        if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
