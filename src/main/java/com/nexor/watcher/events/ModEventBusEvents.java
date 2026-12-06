package com.nexor.watcher.events;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.entity.WatcherEntity;
import com.nexor.watcher.entity.SpaceCreatureEntity;
import com.nexor.watcher.entity.OtherSideCreatureEntity;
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
        event.put(ModEntities.MOON_GRAZER.get(), OtherSideCreatureEntity.createAttributes(18.0D, 0.22D, 1.0D, 18.0D, 0.05D).build());
        event.put(ModEntities.SPORE_HARE.get(), OtherSideCreatureEntity.createAttributes(10.0D, 0.34D, 1.0D, 16.0D, 0.0D).build());
        event.put(ModEntities.RIFT_STALKER.get(), OtherSideCreatureEntity.createAttributes(28.0D, 0.32D, 6.0D, 30.0D, 0.15D).build());
        event.put(ModEntities.THORN_CRAWLER.get(), OtherSideCreatureEntity.createAttributes(40.0D, 0.17D, 8.0D, 20.0D, 0.35D).build());
    }
}
