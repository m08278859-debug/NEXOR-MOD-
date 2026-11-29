package com.nexor.watcher;
import com.nexor.watcher.entity.ModEntities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(NexorWatcher.MODID)
public class NexorWatcher {
    public static final String MODID = "nexorwatcher";
    public NexorWatcher() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
    }
}
