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

/** Opens a field supply crate and distributes a small randomized repair bundle. */
public final class SupplyCrateItem extends Item {
    public SupplyCrateItem() {
        super(new Item.Properties().stacksTo(8));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack crate = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(crate, true);

        var random = player.getRandom();
        give(player, new ItemStack(ModItems.SPARE_PARTS.get(), 2 + random.nextInt(3)));
        give(player, new ItemStack(ModItems.CABLES.get(), 1 + random.nextInt(2)));
        give(player, new ItemStack(random.nextBoolean() ? ModItems.BATTERY.get() : ModItems.FUSE.get(),
            1 + random.nextInt(2)));

        int bonus = random.nextInt(4);
        if (bonus == 0) give(player, new ItemStack(ModItems.ELECTRICAL_COMPONENTS.get(), 1));
        else if (bonus == 1) give(player, new ItemStack(ModItems.MECHANICAL_PARTS.get(), 1));
        else if (bonus == 2) give(player, new ItemStack(ModItems.ENERGY_CELL.get(), 1));

        level.playSound(null, player.blockPosition(), SoundEvents.BARREL_OPEN,
            SoundSource.PLAYERS, 0.8F, 1.0F);
        player.displayClientMessage(Component.literal("§aЯЩИК СНАБЖЕНИЯ ОТКРЫТ: получены детали и расходники."), true);
        if (!player.getAbilities().instabuild) crate.shrink(1);
        return InteractionResultHolder.consume(crate);
    }

    private static void give(Player player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
