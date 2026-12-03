package com.nexor.watcher.item;
import com.nexor.watcher.NexorWatcher;
import com.nexor.watcher.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
public final class ModCreativeTabs {
 public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,NexorWatcher.MODID);
 public static final RegistryObject<CreativeModeTab> MAIN=TABS.register("main",()->CreativeModeTab.builder().title(Component.translatable("itemGroup.nexorwatcher")).icon(()->new ItemStack(ModItems.WHITE_EYE.get())).displayItems((parameters,output)->{
  output.accept(ModItems.GOD_SWORD.get());output.accept(ModItems.FUEL_CELL.get());output.accept(ModItems.LAUNCH_KEY.get());output.accept(ModItems.LASER_CORE.get());output.accept(ModItems.CASSETTE_01.get());output.accept(ModItems.CASSETTE_02.get());output.accept(ModItems.SCREWDRIVER.get());output.accept(ModItems.VENT_PANEL.get());output.accept(ModItems.WHITE_EYE.get());output.accept(ModItems.CAMERA_BATTERY.get());output.accept(ModItems.ROCKET_ENGINE.get());output.accept(ModItems.ROCKET_FINS.get());output.accept(ModItems.CONTAINMENT_SAMPLE.get());output.accept(ModItems.ANOMALY_SHARD.get());output.accept(ModItems.STATION_CORE.get());output.accept(ModItems.SOLAR_PANEL.get());output.accept(ModItems.OXYGEN_CANISTER.get());output.accept(ModItems.STATION_HULL.get());output.accept(ModItems.STATION_KIT.get());output.accept(ModBlocks.CONTAINMENT_WALL_ITEM.get());output.accept(ModBlocks.LAB_PANEL_ITEM.get());output.accept(ModBlocks.ROCKET_HULL_ITEM.get());output.accept(ModBlocks.LOCATION_COMPUTER_ITEM.get());
  output.accept(ModItems.ACCESS_CARD.get());output.accept(ModItems.FUSE.get());output.accept(ModItems.CABLE_SPOOL.get());output.accept(ModItems.REPAIR_KIT.get());output.accept(ModItems.POWER_CELL.get());
  output.accept(ModBlocks.POWER_PANEL_ITEM.get());output.accept(ModBlocks.ALARM_SIREN_ITEM.get());output.accept(ModBlocks.SECURITY_CAMERA_ITEM.get());output.accept(ModBlocks.INDUSTRIAL_LAMP_ITEM.get());
 }).build());
 private ModCreativeTabs(){}
}