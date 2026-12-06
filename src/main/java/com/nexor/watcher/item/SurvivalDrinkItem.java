package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A drink that restores hydration and can gently cool or warm the player. */
public class SurvivalDrinkItem extends Item {
    public static final String BODY_TEMPERATURE_KEY = "nexor_body_temperature";
    private final int hydration;
    private final int temperatureChange;

    public SurvivalDrinkItem(int hydration, int temperatureChange) {
        super(new Item.Properties().stacksTo(16));
        this.hydration = hydration;
        this.temperatureChange = temperatureChange;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);

        var data = serverPlayer.getPersistentData();
        int thirst = data.contains(WaterFlaskItem.THIRST_KEY)
            ? data.getInt(WaterFlaskItem.THIRST_KEY) : WaterFlaskItem.MAX_THIRST;
        int temperature = data.contains(BODY_TEMPERATURE_KEY)
            ? data.getInt(BODY_TEMPERATURE_KEY) : 50;
        int restored = Math.min(WaterFlaskItem.MAX_THIRST, thirst + hydration);
        int adjustedTemperature = Math.max(0, Math.min(100, temperature + temperatureChange));

        if (restored == thirst && adjustedTemperature == temperature) {
            serverPlayer.displayClientMessage(Component.literal("§7Сейчас напиток тебе не нужен."), true);
            return InteractionResultHolder.fail(stack);
        }

        data.putInt(WaterFlaskItem.THIRST_KEY, restored);
        data.putInt(BODY_TEMPERATURE_KEY, adjustedTemperature);
        serverPlayer.playSound(SoundEvents.GENERIC_DRINK, 0.8F, 0.95F + serverPlayer.getRandom().nextFloat() * 0.1F);
        serverPlayer.displayClientMessage(Component.literal("§bВОДА " + restored + "/20  §f|  §eТЕМПЕРАТУРА " + adjustedTemperature + "/100"), true);
        if (!serverPlayer.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
