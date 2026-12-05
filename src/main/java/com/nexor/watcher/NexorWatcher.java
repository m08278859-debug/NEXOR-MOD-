package com.nexor.watcher;
import com.nexor.watcher.block.ModBlocks;
import com.nexor.watcher.ai.NexorAiConfig;
import com.nexor.watcher.entity.ModEntities;
import com.nexor.watcher.item.ModCreativeTabs;
import com.nexor.watcher.item.ModItems;
import com.nexor.watcher.network.ModNetwork;
import com.nexor.watcher.sound.ModSounds;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod(NexorWatcher.MODID)
public class NexorWatcher {
    public static final String MODID = "nexorwatcher";
    public NexorWatcher() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(bus);
        ModSounds.SOUND_EVENTS.register(bus);
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.BLOCK_ITEMS.register(bus);
        ModItems.ITEMS.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModNetwork.register();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, NexorAiConfig.SPEC);
    }
}