package com.nexor.watcher.item;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NexorWatcher.MODID);
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () ->
        CreativeModeTab.builder().title(Component.translatable("itemGroup.nexorwatcher"))
            .icon(() -> new ItemStack(ModItems.GOD_SWORD.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.GOD_SWORD.get());
                output.accept(ModItems.FUEL_CELL.get());
                output.accept(ModItems.LAUNCH_KEY.get());
                output.accept(ModItems.LASER_CORE.get());
            }).build());
    private ModCreativeTabs() {}
}
