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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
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
            player.getPersistentData().putInt("nexor_rocket_countdown", 100);
            message(player, "ПРЕДПУСКОВАЯ ПРОВЕРКА ЗАВЕРШЕНА. ЗАПУСК ЧЕРЕЗ 5 СЕКУНД!");
            level.playSound(null, console, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.BLOCKS, 1.0F, 0.8F);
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
            revealWatchingEyes(level, player);
            message(player, "ОРБИТАЛЬНЫЙ ЛАЗЕР АКТИВИРОВАН. ЗЕМЛЯ ПОРАЖЕНА. СИГНАЛ ПОТЕРЯН...");
            player.displayClientMessage(Component.literal("§5§lTHE OTHER SIDE IS WATCHING YOU."), false);
        } else {
            message(player, "ПРОТОКОЛ ЗЕМЛЯ ЗАВЕРШЁН. СЛЕДУЮЩАЯ ЦЕЛЬ — В СЛЕДУЮЩЕЙ ЧАСТИ.");
        }
    }

    @SubscribeEvent
    public static void onRocketCountdown(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        int timer = player.getPersistentData().getInt("nexor_rocket_countdown");
        if (timer <= 0) return;
        timer--;
        player.getPersistentData().putInt("nexor_rocket_countdown", timer);
        if (timer == 80 || timer == 60 || timer == 40 || timer == 20)
            message(player, "ОБРАТНЫЙ ОТСЧЁТ: " + (timer / 20) + "...");
        if (timer == 0) {
            player.getPersistentData().putInt(STAGE, 3);
            player.getInventory().add(new ItemStack(ModItems.LASER_CORE.get()));
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 3.0D, player.getZ(), 90, 2.0D, 6.0D, 2.0D, 0.05D);
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 50, 2.0D, 0.2D, 2.0D, 0.15D);
            message(player, "РАКЕТА ВЫШЛА НА ОРБИТУ. ОРБИТАЛЬНЫЙ ЛАЗЕР РАЗБЛОКИРОВАН.");
        }
    }

    private static void revealWatchingEyes(ServerLevel level, ServerPlayer player) {
        double cx = player.getX();
        double cy = player.getY() + 34.0D;
        double cz = player.getZ();
        // Paired lights form a field of watching eyes above the player.
        for (int i = 0; i < 160; i++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double radius = 18.0D + level.random.nextDouble() * 78.0D;
            double x = cx + Math.cos(angle) * radius;
            double y = cy + level.random.nextDouble() * 34.0D;
            double z = cz + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.END_ROD, x - 0.22D, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.22D, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        level.sendParticles(ParticleTypes.PORTAL, cx, cy + 12.0D, cz, 1000, 58.0D, 18.0D, 58.0D, 0.025D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_STARE, SoundSource.AMBIENT, 1.6F, 0.55F);
        player.getPersistentData().putBoolean("nexor_other_side_revealed", true);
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
