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
  output.accept(ModItems.GOD_SWORD.get());output.accept(ModItems.RESEARCH_GOGGLES.get());output.accept(ModItems.NEUROVISION_GLASSES.get());output.accept(ModItems.ACCESS_CARD_BLUE.get());output.accept(ModItems.ACCESS_CARD_RED.get());output.accept(ModItems.ACCESS_CARD_BLACK.get());output.accept(ModItems.FUEL_CELL.get());output.accept(ModItems.LAUNCH_KEY.get());output.accept(ModItems.LASER_CORE.get());output.accept(ModItems.CASSETTE_01.get());output.accept(ModItems.CASSETTE_02.get());output.accept(ModItems.SCREWDRIVER.get());output.accept(ModItems.VENT_PANEL.get());output.accept(ModItems.WHITE_EYE.get());output.accept(ModItems.CAMERA_BATTERY.get());output.accept(ModItems.ROCKET_ENGINE.get());output.accept(ModItems.ROCKET_FINS.get());output.accept(ModItems.CONTAINMENT_SAMPLE.get());output.accept(ModItems.ANOMALY_SHARD.get());output.accept(ModItems.STATION_CORE.get());output.accept(ModItems.SOLAR_PANEL.get());output.accept(ModItems.OXYGEN_CANISTER.get());output.accept(ModItems.STATION_HULL.get());output.accept(ModItems.STATION_KIT.get());output.accept(ModItems.ORBITAL_SURVEY_SCANNER.get());output.accept(ModItems.ORBITAL_DATA_LOG.get());output.accept(ModItems.SPACE_NAVIGATOR.get());output.accept(ModBlocks.CONTAINMENT_WALL_ITEM.get());output.accept(ModBlocks.LAB_PANEL_ITEM.get());output.accept(ModBlocks.LAB_FLOOR_ITEM.get());output.accept(ModBlocks.LAB_CEILING_ITEM.get());output.accept(ModBlocks.ROCKET_HULL_ITEM.get());output.accept(ModBlocks.ROCKET_ENGINE_BLOCK_ITEM.get());output.accept(ModBlocks.ROCKET_FIN_BLOCK_ITEM.get());output.accept(ModBlocks.SOLAR_PANEL_SURFACE_ITEM.get());output.accept(ModBlocks.LOCATION_COMPUTER_ITEM.get());output.accept(ModBlocks.SPACE_STATION_COMPUTER_ITEM.get());output.accept(ModBlocks.SECURITY_CAMERA_ITEM.get());output.accept(ModBlocks.LAB_GENERATOR_ITEM.get());output.accept(ModBlocks.LAB_ACCESS_DOOR_1_ITEM.get());output.accept(ModBlocks.LAB_ACCESS_DOOR_2_ITEM.get());output.accept(ModBlocks.LAB_ACCESS_DOOR_3_ITEM.get());output.accept(ModBlocks.SIGNAL_CABLE_ITEM.get());output.accept(ModBlocks.SIGNAL_RELAY_ITEM.get());
 }).build());
 private ModCreativeTabs(){}
}