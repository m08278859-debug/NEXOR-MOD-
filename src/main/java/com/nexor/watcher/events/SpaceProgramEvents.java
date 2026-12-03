package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;\nimport net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class SpaceProgramEvents {
    private static final String STAGE = "nexor_space_program_stage";
    private SpaceProgramEvents() {}

    @SubscribeEvent
    public static void onRocketConsoleUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;

        BlockPos spawn = level.getSharedSpawnPos();
        int x = spawn.getX() + 52;
        int z = spawn.getZ() + 5;
        BlockPos console = null;
        int approxY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX() + 52, spawn.getZ());
        for (int dy = -20; dy <= 20; dy++) {
            BlockPos candidate = new BlockPos(x, approxY + dy, z);
            if (level.getBlockState(candidate).is(Blocks.LECTERN)) { console = candidate; break; }
        }
        if (console == null || !event.getPos().equals(console)) return;
        int floorY = console.getY() - 1;

        event.setCanceled(true);
        int stage = player.getPersistentData().getInt(STAGE);
        if (stage == 0) {
            if (!consume(player, ModItems.FUEL_CELL.get(), 3)) {
                message(player, "НУЖНО 3 ТОПЛИВНЫХ МОДУЛЯ. ИЩИ ИХ В БОЧКАХ И НА ЗАПРАВКАХ.");
                return;
            }
            player.getPersistentData().putInt(STAGE, 1);
            message(player, "ТОПЛИВО ПОДКЛЮЧЕНО. ТЕПЕРЬ НУЖЕН КЛЮЧ ЗАПУСКА.");
        } else if (stage == 1) {
            if (!consume(player, ModItems.LAUNCH_KEY.get(), 1)) {
                message(player, "ДОСТУП ЗАКРЫТ. НАЙДИ КЛЮЧ ЗАПУСКА В КОМПЛЕКСЕ.");
                return;
            }
            player.getPersistentData().putInt(STAGE, 2);
            message(player, "АВТОРИЗАЦИЯ ПРИНЯТА. КОНСОЛЬ ГОТОВА К ПРЕДПУСКОВОЙ ПРОВЕРКЕ.");
        } else if (stage == 2) {
            player.getPersistentData().putInt(STAGE, 3);
            player.getInventory().add(new ItemStack(ModItems.LASER_CORE.get()));
            level.playSound(null, console, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.BLOCKS, 1.0F, 0.8F);
            level.sendParticles(ParticleTypes.END_ROD, x + 0.5D, floorY + 12.0D, z + 0.5D, 70, 1.5D, 4.0D, 1.5D, 0.04D);
            message(player, "ЗАПУСК! РАКЕТА ВЫШЛА НА ОРБИТУ. ОРБИТАЛЬНЫЙ ЛАЗЕР РАЗБЛОКИРОВАН.");
        } else if (stage == 3) {
            if (!consume(player, ModItems.LASER_CORE.get(), 1)) {
                message(player, "НЕТ ЯДРА ОРБИТАЛЬНОГО ЛАЗЕРА.");
                return;
            }
            player.getPersistentData().putInt(STAGE, 4);
            player.getPersistentData().putBoolean("nexor_earth_destroyed_story", true);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.AMBIENT, 2.0F, 0.55F);
            level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 2.0D, player.getZ(), 120, 5.0D, 3.0D, 5.0D, 0.08D);
            level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 2.0D, player.getZ(), 12, 4.0D, 2.0D, 4.0D, 0.0D);
            message(player, "ОРБИТАЛЬНЫЙ ЛАЗЕР АКТИВИРОВАН. ЗЕМЛЯ ПОРАЖЕНА. СИГНАЛ ПОТЕРЯН...");
        } else {
            message(player, "ПРОТОКОЛ ЗЕМЛЯ ЗАВЕРШЁН. СЛЕДУЮЩАЯ ЦЕЛЬ — В СЛЕДУЮЩЕЙ ЧАСТИ.");
        }
    }

    private static boolean consume(ServerPlayer player, Item item, int amount) {
        int found = 0;
        for (ItemStack stack : player.getInventory().items) if (stack.is(item)) found += stack.getCount();
        if (found < amount) return false;
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) break;
            if (!stack.is(item)) continue;
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
        return true;
    }

    private static void message(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal("§b[NEXOR SPACE PROGRAM] §f" + text), true);
    }
}
