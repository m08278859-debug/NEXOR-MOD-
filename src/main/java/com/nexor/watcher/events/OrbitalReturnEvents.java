package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gives the first orbital habitat a reliable, reusable return route to the launch complex.
 * The existing lectern beside the laser controls doubles as the return terminal.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class OrbitalReturnEvents {
    private static final String SPACE_STAGE = "nexor_space_program_stage";

    private OrbitalReturnEvents() {}

    @SubscribeEvent
    public static void onReturnTerminalUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)
                || !level.getBlockState(event.getPos()).is(Blocks.LECTERN)) {
            return;
        }

        // The shuttle-deployed base lives in deep space. Its own lectern sends the
        // player back to the fixed Earth-orbit arrival habitat; no satellite orbiting
        // or moving platform logic is involved.
        if (level.dimension().equals(com.nexor.watcher.item.SpaceNavigatorItem.SPACE_DIMENSION)) {
            var data = player.getPersistentData();
            if (!data.getBoolean("nexor_shuttle_base_built")) return;
            BlockPos shuttleBase = new BlockPos(
                    data.getInt("nexor_shuttle_base_x"),
                    data.getInt("nexor_shuttle_base_y"),
                    data.getInt("nexor_shuttle_base_z"));
            if (!event.getPos().equals(shuttleBase.offset(0, 1, -2))) return;
            event.setCanceled(true);
            if (data.getInt(SPACE_STAGE) < 4) {
                player.displayClientMessage(Component.literal("§cТЕРМИНАЛ ВОЗВРАТА: сначала заверши регистрацию базы на компьютере."), true);
                return;
            }
            ServerLevel overworld = player.getServer().getLevel(Level.OVERWORLD);
            if (overworld == null) return;
            BlockPos earthOrbit = new BlockPos(
                    overworld.getSharedSpawnPos().getX() + 120, 220,
                    overworld.getSharedSpawnPos().getZ() + 120);
            overworld.getChunkAt(earthOrbit);
            player.teleportTo(overworld, earthOrbit.getX() + 0.5D, earthOrbit.getY() + 1.1D,
                    earthOrbit.getZ() + 0.5D, player.getYRot(), player.getXRot());
            data.putBoolean("nexor_base_return_used", true);
            overworld.playSound(null, earthOrbit, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.15F);
            player.displayClientMessage(Component.literal("§b[NEXOR SPACE PROGRAM] §fВОЗВРАТ С КОСМИЧЕСКОЙ БАЗЫ НА ОРБИТУ ЗЕМЛИ ЗАВЕРШЁН."), false);
            return;
        }

        if (level.dimension() != Level.OVERWORLD) return;

        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos orbitalCenter = new BlockPos(spawn.getX() + 120, 220, spawn.getZ() + 120);
        BlockPos returnTerminal = orbitalCenter.offset(2, 1, 1);
        boolean firstHabitatTerminal = event.getPos().equals(returnTerminal);

        BlockPos kitCenter = new BlockPos(
                player.getPersistentData().getInt("nexor_kit_station_x"),
                player.getPersistentData().getInt("nexor_kit_station_y"),
                player.getPersistentData().getInt("nexor_kit_station_z"));
        boolean outpostTerminal = player.getPersistentData().getBoolean("nexor_kit_station_built")
                && event.getPos().equals(kitCenter.offset(2, 1, 1));
        if (!firstHabitatTerminal && !outpostTerminal) return;

        event.setCanceled(true);
        if (player.getPersistentData().getInt(SPACE_STAGE) < 3) {
            player.displayClientMessage(Component.literal("§cТЕРМИНАЛ ВОЗВРАТА ЗАБЛОКИРОВАН: ОРБИТАЛЬНЫЙ ДОПУСК НЕ ПОЛУЧЕН."), true);
            return;
        }

        int launchX = spawn.getX() + 52;
        int launchZ = spawn.getZ();
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, launchX, launchZ);
        int padY = -1;
        for (int offset = 0; offset <= 32; offset++) {
            int candidateY = top - offset;
            if (level.getBlockState(new BlockPos(launchX, candidateY, launchZ)).is(Blocks.POLISHED_BLACKSTONE)) {
                padY = candidateY;
                break;
            }
        }
        if (padY < 0) {
            player.displayClientMessage(Component.literal("§cМАРШРУТ ВОЗВРАТА НЕДОСТУПЕН: СТАРТОВАЯ ПЛОЩАДКА НЕ НАЙДЕНА."), true);
            return;
        }

        // Land beside the launch pad, not inside the rocket's vertical flight column.
        player.teleportTo(level, launchX + 3.5D, padY + 1.1D, launchZ + 3.5D,
                player.getYRot(), player.getXRot());
        player.getPersistentData().putBoolean("nexor_base_return_used", true);
        level.playSound(null, new BlockPos(launchX + 3, padY + 1, launchZ + 3),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.15F);
        player.displayClientMessage(Component.literal("§b[NEXOR SPACE PROGRAM] §fВОЗВРАТ ЗАВЕРШЁН. ТЫ СНОВА НА ЗЕМНОМ КОСМОДРОМЕ."), false);
    }
}
