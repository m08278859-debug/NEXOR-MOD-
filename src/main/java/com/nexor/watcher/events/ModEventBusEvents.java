package com.nexor.watcher.events;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.entity.SpaceCreatureEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=NexorWatcher.MODID, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ModEventBusEvents {
    private ModEventBusEvents() {}
    @SubscribeEvent public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.WATCHER.get(), WatcherEntity.createAttributes().build());
        event.put(ModEntities.VOID_DRIFTER.get(), SpaceCreatureEntity.createAttributes().build());
        event.put(ModEntities.CRYSTAL_MITE.get(), SpaceCreatureEntity.createAttributes().build());
    }
}
