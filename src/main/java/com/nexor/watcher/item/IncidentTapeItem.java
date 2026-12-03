package com.nexor.watcher.item;

import com.nexor.watcher.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class IncidentTapeItem extends Item {
    public static final String START_KEY = "nexor_tape_started_at";

    public IncidentTapeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.blockPosition(), ModSounds.TAPE_RECORDING.get(),
                SoundSource.RECORDS, 1.0F, 1.0F);
            player.getPersistentData().putLong(START_KEY, level.getGameTime());
            player.getPersistentData().putInt("nexor_tape_last_line", -1);
            player.displayClientMessage(Component.literal("§8[КАССЕТА: ДОКТОР ГАРРЕТТ]"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}