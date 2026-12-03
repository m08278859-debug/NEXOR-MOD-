package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ArchiveCassetteItem extends Item {
    private final String[] transcript;
    public ArchiveCassetteItem(String... transcript) {
        super(new Item.Properties().stacksTo(1));
        this.transcript = transcript;
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.literal("§8[КАССЕТА // АРХИВ NEXOR]"), false);
            for (String line : transcript) player.displayClientMessage(Component.literal("§7" + line), false);
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(),
                SoundSource.PLAYERS, 0.65F, 0.55F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}