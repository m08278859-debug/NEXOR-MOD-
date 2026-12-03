package com.nexor.watcher.events;

import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class MaintenanceToolEvents {
    private MaintenanceToolEvents() {}

    @SubscribeEvent
    public static void useScrewdriver(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!player.getItemInHand(event.getHand()).is(ModItems.SCREWDRIVER.get())) return;
        var state = level.getBlockState(event.getPos());
        if (!state.is(Blocks.IRON_TRAPDOOR)) return;
        level.setBlock(event.getPos(), state.cycle(TrapDoorBlock.OPEN), 3);
        level.playSound(null, event.getPos(), SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundSource.BLOCKS, 0.8F, 0.9F);
        player.swing(event.getHand(), true);
        event.setCanceled(true);
    }
}