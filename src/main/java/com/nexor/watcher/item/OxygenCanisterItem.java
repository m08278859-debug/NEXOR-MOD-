package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OxygenCanisterItem extends Item {
    public static final String OXYGEN_KEY = "nexor_space_oxygen_ticks";
    public static final int OXYGEN_CAPACITY = 6000;

    public OxygenCanisterItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);

        serverPlayer.getPersistentData().putInt(OXYGEN_KEY, OXYGEN_CAPACITY);
        serverPlayer.getPersistentData().putBoolean("nexor_space_oxygen_warning", false);
        serverPlayer.getPersistentData().putInt("nexor_space_oxygen_damage_tick", 0);
        serverPlayer.displayClientMessage(Component.literal("§bКИСЛОРОДНЫЙ БАЛЛОН ПОДКЛЮЧЁН — ЗАПАС: 5 МИНУТ"), true);
        if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
