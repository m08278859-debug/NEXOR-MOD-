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
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, NexorWatcher.MODID);
    public static final DeferredRegister<Item> BLOCK_ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, NexorWatcher.MODID);

    public static final RegistryObject<Block> CONTAINMENT_WALL = BLOCKS.register("containment_wall",
        () -> new Block(BlockBehaviour.Properties.of().strength(8.0F, 18.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> LAB_PANEL = BLOCKS.register("lab_panel",
        () -> new Block(BlockBehaviour.Properties.of().strength(3.0F, 6.0F)));
    public static final RegistryObject<Block> LAB_FLOOR = BLOCKS.register("lab_floor",
        () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 9.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> LAB_CEILING = BLOCKS.register("lab_ceiling",
        () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 9.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ROCKET_HULL = BLOCKS.register("rocket_hull",
        () -> new Block(BlockBehaviour.Properties.of().strength(5.0F, 10.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> LOCATION_COMPUTER = BLOCKS.register("location_computer",
        () -> new LocationComputerBlock(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).lightLevel(s -> 5)));

    public static final RegistryObject<Item> CONTAINMENT_WALL_ITEM = BLOCK_ITEMS.register("containment_wall",
        () -> new BlockItem(CONTAINMENT_WALL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_PANEL_ITEM = BLOCK_ITEMS.register("lab_panel",
        () -> new BlockItem(LAB_PANEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_FLOOR_ITEM = BLOCK_ITEMS.register("lab_floor",
        () -> new BlockItem(LAB_FLOOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_CEILING_ITEM = BLOCK_ITEMS.register("lab_ceiling",
        () -> new BlockItem(LAB_CEILING.get(), new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_HULL_ITEM = BLOCK_ITEMS.register("rocket_hull",
        () -> new BlockItem(ROCKET_HULL.get(), new Item.Properties()));
    public static final RegistryObject<Item> LOCATION_COMPUTER_ITEM = BLOCK_ITEMS.register("location_computer",
        () -> new BlockItem(LOCATION_COMPUTER.get(), new Item.Properties()));

    private ModBlocks() {}
}
