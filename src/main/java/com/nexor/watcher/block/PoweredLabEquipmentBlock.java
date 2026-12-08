package com.nexor.watcher.block;

import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Interactive laboratory equipment that requires a live redstone power feed. */
public class PoweredLabEquipmentBlock extends Block {
    public enum Kind { SERVER_RACK, MONITOR, RESEARCH_UNIT, MEDICAL_POD }

    private static final String MEDICAL_POD_COOLDOWN = "nexor_medical_pod_next_use";
    private final Kind kind;

    public PoweredLabEquipmentBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (!level.hasNeighborSignal(pos)) {
            player.displayClientMessage(Component.literal("§cОБОРУДОВАНИЕ OFFLINE — НЕТ ПИТАНИЯ. Восстановите подачу энергии."), true);
            level.playSound(null, pos, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundSource.BLOCKS, 0.6F, 0.8F);
            return InteractionResult.CONSUME;
        }

        switch (kind) {
            case SERVER_RACK -> {
                player.displayClientMessage(Component.literal("§aСЕРВЕРНЫЙ ШКАФ ONLINE — ЛОКАЛЬНАЯ СЕТЬ И СИСТЕМЫ ЛАБОРАТОРИИ ДОСТУПНЫ."), true);
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT, SoundSource.BLOCKS, 0.55F, 1.4F);
            }
            case MONITOR -> {
                player.displayClientMessage(Component.literal("§aМОНИТОР ONLINE — ДИСПЛЕЙ И ДИАГНОСТИКА АКТИВНЫ. Видеоканал требует подключённой камеры."), true);
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT, SoundSource.BLOCKS, 0.45F, 1.7F);
            }
            case RESEARCH_UNIT -> {
                player.displayClientMessage(Component.literal("§aИССЛЕДОВАТЕЛЬСКИЙ МОДУЛЬ ONLINE — СИСТЕМА АНАЛИЗА ГОТОВА К РАБОТЕ."), true);
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BIT, SoundSource.BLOCKS, 0.55F, 1.2F);
            }
            case MEDICAL_POD -> {
                long now = level.getGameTime();
                long nextUse = player.getPersistentData().getLong(MEDICAL_POD_COOLDOWN);
                if (now < nextUse) {
                    long seconds = Math.max(1L, (nextUse - now + 19L) / 20L);
                    player.displayClientMessage(Component.literal("§eМЕДКАПСУЛА ПЕРЕЗАРЯЖАЕТСЯ. Подождите " + seconds + " сек."), true);
                    return InteractionResult.CONSUME;
                }
                if (player.getHealth() >= player.getMaxHealth()
                        && !player.hasEffect(MobEffects.POISON)
                        && !player.hasEffect(MobEffects.CONFUSION)) {
                    player.displayClientMessage(Component.literal("§aДИАГНОСТИКА: ЛЕЧЕНИЕ НЕ ТРЕБУЕТСЯ."), true);
                    return InteractionResult.CONSUME;
                }
                player.heal(8.0F);
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.CONFUSION);
                player.getPersistentData().putLong(MEDICAL_POD_COOLDOWN, now + 20L * 60L * 5L);
                player.displayClientMessage(Component.literal("§aМЕДКАПСУЛА ЗАВЕРШИЛА СТАБИЛИЗАЦИЮ. Повторное использование через 5 минут."), true);
                level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.65F, 1.25F);
            }
        }
        return InteractionResult.CONSUME;
    }
}
