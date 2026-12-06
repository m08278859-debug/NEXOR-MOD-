package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A compact field medical kit that restores health and clears common ailments. */
public final class MedkitItem extends Item {
    public MedkitItem() {
        super(new Item.Properties().stacksTo(8));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(stack, true);

        boolean healed = player.getHealth() < player.getMaxHealth();
        boolean curedPoison = player.removeEffect(MobEffects.POISON);
        boolean curedWeakness = player.removeEffect(MobEffects.WEAKNESS);
        if (!healed && !curedPoison && !curedWeakness) {
            player.displayClientMessage(Component.literal("§7Аптечка сейчас не требуется."), true);
            return InteractionResultHolder.fail(stack);
        }

        if (healed) player.heal(8.0F);
        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP,
            SoundSource.PLAYERS, 0.8F, 0.8F);
        player.displayClientMessage(Component.literal("§aАПТЕЧКА: состояние стабилизировано. +" +
            (healed ? " до 4 сердец" : " устранены негативные эффекты")), true);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }
}
