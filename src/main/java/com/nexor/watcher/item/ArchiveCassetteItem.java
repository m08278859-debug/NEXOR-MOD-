package com.nexor.watcher.item;

import net.minecraft.network.chat.Component;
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
        if (!level.isClientSide && transcript.length > 0) {
            var data = player.getPersistentData();
            data.putString("nexor_cassette_transcript", String.join("\n", transcript));
            data.putInt("nexor_cassette_index", 1);
            data.putLong("nexor_cassette_next", level.getGameTime() + 60L);
            player.displayClientMessage(Component.literal("§7" + transcript[0]), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}