package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/** Fires a short-range defensive pulse, powered by one energy cell. */
public class DefenseMechanismBlock extends Block {
    private static final double RANGE = 8.0D;
    private static final float DAMAGE = 6.0F;

    public DefenseMechanismBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        ItemStack energyCell = findEnergyCell(player);
        if (!player.getAbilities().instabuild && energyCell.isEmpty()) {
            player.displayClientMessage(Component.literal(
                "§cЗАЩИТНЫЙ МЕХАНИЗМ: НУЖНА ЭНЕРГЕТИЧЕСКАЯ ЯЧЕЙКА"), true);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 0.7F);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) energyCell.shrink(1);
        AABB area = new AABB(pos).inflate(RANGE);
        var targets = level.getEntitiesOfClass(Monster.class, area, Monster::isAlive);
        int affected = 0;
        for (Monster target : targets) {
            if (target.hurt(level.damageSources().magic(), DAMAGE)) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                affected++;
            }
        }

        level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.9F, 1.35F);
        player.displayClientMessage(Component.literal(affected == 0
            ? "§aЗАЩИТНЫЙ ИМПУЛЬС: УГРОЗ В РАДИУСЕ 8 БЛОКОВ НЕТ"
            : "§aЗАЩИТНЫЙ ИМПУЛЬС: ЦЕЛЕЙ ПОРАЖЕНО — " + affected), true);
        return InteractionResult.CONSUME;
    }

    private static ItemStack findEnergyCell(Player player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.ENERGY_CELL.get())) return stack;
        }
        return ItemStack.EMPTY;
    }
}
