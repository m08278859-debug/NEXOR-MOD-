package com.nexor.watcher.block;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class ModBlocks {
 public static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(ForgeRegistries.BLOCKS,NexorWatcher.MODID);
 public static final DeferredRegister<Item> BLOCK_ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,NexorWatcher.MODID);
 public static final RegistryObject<Block> CONTAINMENT_WALL=BLOCKS.register("containment_wall",()->new Block(BlockBehaviour.Properties.of().strength(8.0F,18.0F).requiresCorrectToolForDrops()));
 public static final RegistryObject<Block> LAB_PANEL=BLOCKS.register("lab_panel",()->new Block(BlockBehaviour.Properties.of().strength(3.0F,6.0F)));
 public static final RegistryObject<Block> ROCKET_HULL=BLOCKS.register("rocket_hull",()->new Block(BlockBehaviour.Properties.of().strength(5.0F,10.0F).requiresCorrectToolForDrops()));
 public static final RegistryObject<Block> LOCATION_COMPUTER=BLOCKS.register("location_computer",()->new LocationComputerBlock(BlockBehaviour.Properties.of().strength(4.0F,8.0F).lightLevel(s->5)));
 // New laboratory machinery is registered alongside the existing blocks; no old entries are replaced.
 public static final RegistryObject<Block> POWER_PANEL=BLOCKS.register("power_panel",()->new ToggleMechanismBlock(BlockBehaviour.Properties.of().strength(3.5F,6.0F),false));
 public static final RegistryObject<Block> ALARM_SIREN=BLOCKS.register("alarm_siren",()->new ToggleMechanismBlock(BlockBehaviour.Properties.of().strength(2.5F,4.0F),true));
 public static final RegistryObject<Block> SECURITY_CAMERA=BLOCKS.register("security_camera",()->new ToggleMechanismBlock(BlockBehaviour.Properties.of().strength(2.0F,3.0F),false));
 public static final RegistryObject<Block> INDUSTRIAL_LAMP=BLOCKS.register("industrial_lamp",()->new ToggleMechanismBlock(BlockBehaviour.Properties.of().strength(2.0F,3.0F).lightLevel(s->s.getValue(ToggleMechanismBlock.POWERED)?12:0),false));
 public static final RegistryObject<Item> CONTAINMENT_WALL_ITEM=BLOCK_ITEMS.register("containment_wall",()->new BlockItem(CONTAINMENT_WALL.get(),new Item.Properties()));
 public static final RegistryObject<Item> LAB_PANEL_ITEM=BLOCK_ITEMS.register("lab_panel",()->new BlockItem(LAB_PANEL.get(),new Item.Properties()));
 public static final RegistryObject<Item> ROCKET_HULL_ITEM=BLOCK_ITEMS.register("rocket_hull",()->new BlockItem(ROCKET_HULL.get(),new Item.Properties()));
 public static final RegistryObject<Item> LOCATION_COMPUTER_ITEM=BLOCK_ITEMS.register("location_computer",()->new BlockItem(LOCATION_COMPUTER.get(),new Item.Properties()));
 public static final RegistryObject<Item> POWER_PANEL_ITEM=BLOCK_ITEMS.register("power_panel",()->new BlockItem(POWER_PANEL.get(),new Item.Properties()));
 public static final RegistryObject<Item> ALARM_SIREN_ITEM=BLOCK_ITEMS.register("alarm_siren",()->new BlockItem(ALARM_SIREN.get(),new Item.Properties()));
 public static final RegistryObject<Item> SECURITY_CAMERA_ITEM=BLOCK_ITEMS.register("security_camera",()->new BlockItem(SECURITY_CAMERA.get(),new Item.Properties()));
 public static final RegistryObject<Item> INDUSTRIAL_LAMP_ITEM=BLOCK_ITEMS.register("industrial_lamp",()->new BlockItem(INDUSTRIAL_LAMP.get(),new Item.Properties()));
 private ModBlocks(){}
}