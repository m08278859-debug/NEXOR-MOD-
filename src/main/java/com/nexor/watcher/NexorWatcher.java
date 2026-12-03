package com.nexor.watcher;

import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.item.ModCreativeTabs;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.network.ModNetwork;
import com.nexor.watcher.sound.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(NexorWatcher.MODID)
public class NexorWatcher {
    public static final String MODID = "nexorwatcher";

    public NexorWatcher() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModNetwork.register();
    }
}