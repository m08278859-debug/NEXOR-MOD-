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

    public static final RegistryObject<Block> ANCIENT_RESONATOR = BLOCKS.register("ancient_resonator",
        () -> new AncientResonatorBlock(BlockBehaviour.Properties.of().strength(6.0F, 12.0F).lightLevel(s -> s.getValue(AncientResonatorBlock.ACTIVE) ? 10 : 3)));
    public static final RegistryObject<Block> ANCIENT_GATE = BLOCKS.register("ancient_gate",
        () -> new AncientGateBlock(BlockBehaviour.Properties.of().strength(8.0F, 16.0F).noOcclusion()));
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
    public static final RegistryObject<Block> ROCKET_ENGINE_BLOCK = BLOCKS.register("rocket_engine_block",
        () -> new RocketEngineBlock(BlockBehaviour.Properties.of().strength(6.0F, 12.0F).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ROCKET_FIN_BLOCK = BLOCKS.register("rocket_fin_block",
        () -> new RocketFinBlock(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> SOLAR_PANEL_SURFACE = BLOCKS.register("solar_panel_surface",
        () -> new Block(BlockBehaviour.Properties.of().strength(2.5F, 4.0F).noOcclusion().lightLevel(s -> 2)));
    public static final RegistryObject<Block> LOCATION_COMPUTER = BLOCKS.register("location_computer",
        () -> new LocationComputerBlock(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).lightLevel(s -> 5)));
    public static final RegistryObject<Block> SPACE_STATION_COMPUTER = BLOCKS.register("space_station_computer",
        () -> new SpaceStationComputerBlock(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).lightLevel(s -> 9)));
    public static final RegistryObject<Block> LAB_GENERATOR = BLOCKS.register("lab_generator",
        () -> new LabGeneratorBlock(BlockBehaviour.Properties.of().strength(5.0F, 8.0F).lightLevel(s -> s.getValue(LabGeneratorBlock.ACTIVE) ? 12 : 0)));
    public static final RegistryObject<Block> LAB_ACCESS_DOOR_1 = BLOCKS.register("lab_access_door_1",
        () -> new LabAccessDoorBlock(BlockBehaviour.Properties.of().strength(5.0F, 8.0F).noOcclusion(), 1));
    public static final RegistryObject<Block> LAB_ACCESS_DOOR_2 = BLOCKS.register("lab_access_door_2",
        () -> new LabAccessDoorBlock(BlockBehaviour.Properties.of().strength(5.0F, 8.0F).noOcclusion(), 2));
    public static final RegistryObject<Block> LAB_ACCESS_DOOR_3 = BLOCKS.register("lab_access_door_3",
        () -> new LabAccessDoorBlock(BlockBehaviour.Properties.of().strength(5.0F, 8.0F).noOcclusion(), 3));
    public static final RegistryObject<Block> SIGNAL_CABLE = BLOCKS.register("signal_cable",
        () -> new SignalCableBlock(BlockBehaviour.Properties.of().strength(0.5F).noCollission().noOcclusion()));
    public static final RegistryObject<Block> SIGNAL_RELAY = BLOCKS.register("signal_relay",
        () -> new SignalRelayBlock(BlockBehaviour.Properties.of().strength(2.5F, 4.0F).lightLevel(s -> s.getValue(SignalRelayBlock.ACTIVE) ? 7 : 0)));
    public static final RegistryObject<Block> SECURITY_CAMERA = BLOCKS.register("security_camera",
        () -> new SecurityCameraBlock(BlockBehaviour.Properties.of().strength(2.0F, 4.0F).noOcclusion()));
    public static final RegistryObject<Block> GAS_PIPE = BLOCKS.register("gas_pipe",
        () -> new GasPipeBlock(BlockBehaviour.Properties.of().strength(2.0F, 3.0F)));
    public static final RegistryObject<Block> REINFORCED_WINDOW = BLOCKS.register("reinforced_window",
        () -> new ReinforcedWindowBlock(BlockBehaviour.Properties.of().strength(4.0F, 6.0F).noOcclusion().requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> EARTH_OCEAN = BLOCKS.register("earth_ocean", () -> new Block(BlockBehaviour.Properties.of().strength(2.0F, 4.0F)));
    public static final RegistryObject<Block> EARTH_LAND = BLOCKS.register("earth_land", () -> new Block(BlockBehaviour.Properties.of().strength(2.5F, 4.0F)));
    public static final RegistryObject<Block> ASTRA_SURFACE = BLOCKS.register("astra_surface", () -> new Block(BlockBehaviour.Properties.of().strength(3.0F, 5.0F)));
    public static final RegistryObject<Block> CRYON_SURFACE = BLOCKS.register("cryon_surface", () -> new Block(BlockBehaviour.Properties.of().strength(2.0F, 3.0F)));
    public static final RegistryObject<Block> FERRUM_SURFACE = BLOCKS.register("ferrum_surface", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 7.0F)));

    public static final RegistryObject<Item> ANCIENT_RESONATOR_ITEM = BLOCK_ITEMS.register("ancient_resonator",
        () -> new BlockItem(ANCIENT_RESONATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_GATE_ITEM = BLOCK_ITEMS.register("ancient_gate",
        () -> new BlockItem(ANCIENT_GATE.get(), new Item.Properties()));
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
    public static final RegistryObject<Item> ROCKET_ENGINE_BLOCK_ITEM = BLOCK_ITEMS.register("rocket_engine_block",
        () -> new BlockItem(ROCKET_ENGINE_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> ROCKET_FIN_BLOCK_ITEM = BLOCK_ITEMS.register("rocket_fin_block",
        () -> new BlockItem(ROCKET_FIN_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> SOLAR_PANEL_SURFACE_ITEM = BLOCK_ITEMS.register("solar_panel_surface",
        () -> new BlockItem(SOLAR_PANEL_SURFACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> LOCATION_COMPUTER_ITEM = BLOCK_ITEMS.register("location_computer",
        () -> new BlockItem(LOCATION_COMPUTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> SPACE_STATION_COMPUTER_ITEM = BLOCK_ITEMS.register("space_station_computer",
        () -> new BlockItem(SPACE_STATION_COMPUTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_GENERATOR_ITEM = BLOCK_ITEMS.register("lab_generator",
        () -> new BlockItem(LAB_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_ACCESS_DOOR_1_ITEM = BLOCK_ITEMS.register("lab_access_door_1",
        () -> new BlockItem(LAB_ACCESS_DOOR_1.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_ACCESS_DOOR_2_ITEM = BLOCK_ITEMS.register("lab_access_door_2",
        () -> new BlockItem(LAB_ACCESS_DOOR_2.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_ACCESS_DOOR_3_ITEM = BLOCK_ITEMS.register("lab_access_door_3",
        () -> new BlockItem(LAB_ACCESS_DOOR_3.get(), new Item.Properties()));
    public static final RegistryObject<Item> SIGNAL_CABLE_ITEM = BLOCK_ITEMS.register("signal_cable",
        () -> new BlockItem(SIGNAL_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SIGNAL_RELAY_ITEM = BLOCK_ITEMS.register("signal_relay",
        () -> new BlockItem(SIGNAL_RELAY.get(), new Item.Properties()));
    public static final RegistryObject<Item> SECURITY_CAMERA_ITEM = BLOCK_ITEMS.register("security_camera",
        () -> new BlockItem(SECURITY_CAMERA.get(), new Item.Properties()));
    public static final RegistryObject<Item> GAS_PIPE_ITEM = BLOCK_ITEMS.register("gas_pipe",
        () -> new BlockItem(GAS_PIPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> REINFORCED_WINDOW_ITEM = BLOCK_ITEMS.register("reinforced_window",
        () -> new BlockItem(REINFORCED_WINDOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> EARTH_OCEAN_ITEM = BLOCK_ITEMS.register("earth_ocean", () -> new BlockItem(EARTH_OCEAN.get(), new Item.Properties()));
    public static final RegistryObject<Item> EARTH_LAND_ITEM = BLOCK_ITEMS.register("earth_land", () -> new BlockItem(EARTH_LAND.get(), new Item.Properties()));
    public static final RegistryObject<Item> ASTRA_SURFACE_ITEM = BLOCK_ITEMS.register("astra_surface", () -> new BlockItem(ASTRA_SURFACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYON_SURFACE_ITEM = BLOCK_ITEMS.register("cryon_surface", () -> new BlockItem(CRYON_SURFACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> FERRUM_SURFACE_ITEM = BLOCK_ITEMS.register("ferrum_surface", () -> new BlockItem(FERRUM_SURFACE.get(), new Item.Properties()));

    public static final RegistryObject<Block> CONTAINMENT_CHAMBER = BLOCKS.register("containment_chamber", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> SAMPLE_CONTAINER = BLOCKS.register("sample_container", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> RESEARCH_UNIT = BLOCKS.register("research_unit", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> MEDICAL_POD = BLOCKS.register("medical_pod", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> MONITOR = BLOCKS.register("monitor", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> SERVER_RACK = BLOCKS.register("server_rack", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Item> CONTAINMENT_CHAMBER_ITEM = BLOCK_ITEMS.register("containment_chamber", () -> new BlockItem(CONTAINMENT_CHAMBER.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAMPLE_CONTAINER_ITEM = BLOCK_ITEMS.register("sample_container", () -> new BlockItem(SAMPLE_CONTAINER.get(), new Item.Properties()));
    public static final RegistryObject<Item> RESEARCH_UNIT_ITEM = BLOCK_ITEMS.register("research_unit", () -> new BlockItem(RESEARCH_UNIT.get(), new Item.Properties()));
    public static final RegistryObject<Item> MEDICAL_POD_ITEM = BLOCK_ITEMS.register("medical_pod", () -> new BlockItem(MEDICAL_POD.get(), new Item.Properties()));
    public static final RegistryObject<Item> MONITOR_ITEM = BLOCK_ITEMS.register("monitor", () -> new BlockItem(MONITOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> SERVER_RACK_ITEM = BLOCK_ITEMS.register("server_rack", () -> new BlockItem(SERVER_RACK.get(), new Item.Properties()));

    public static final RegistryObject<Block> COMPUTER_TERMINAL = BLOCKS.register("computer_terminal", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> MICROSCOPE = BLOCKS.register("microscope", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> TEST_TUBES = BLOCKS.register("test_tubes", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> FLASK = BLOCKS.register("flask", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> CHEMICAL_STATION = BLOCKS.register("chemical_station", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Block> LAB_TABLE = BLOCKS.register("lab_table", () -> new Block(BlockBehaviour.Properties.of().strength(3.5F, 7.0F).noOcclusion()));
    public static final RegistryObject<Item> COMPUTER_TERMINAL_ITEM = BLOCK_ITEMS.register("computer_terminal", () -> new BlockItem(COMPUTER_TERMINAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> MICROSCOPE_ITEM = BLOCK_ITEMS.register("microscope", () -> new BlockItem(MICROSCOPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TEST_TUBES_ITEM = BLOCK_ITEMS.register("test_tubes", () -> new BlockItem(TEST_TUBES.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLASK_ITEM = BLOCK_ITEMS.register("flask", () -> new BlockItem(FLASK.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHEMICAL_STATION_ITEM = BLOCK_ITEMS.register("chemical_station", () -> new BlockItem(CHEMICAL_STATION.get(), new Item.Properties()));
    public static final RegistryObject<Item> LAB_TABLE_ITEM = BLOCK_ITEMS.register("lab_table", () -> new BlockItem(LAB_TABLE.get(), new Item.Properties()));

    public static final RegistryObject<Block> DIMENSION_STABILIZER = BLOCKS.register("dimension_stabilizer", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion()));
    public static final RegistryObject<Block> DIMENSION_CONTROLLER = BLOCKS.register("dimension_controller", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion()));
    public static final RegistryObject<Block> ANCIENT_COMPUTER = BLOCKS.register("ancient_computer", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion()));
    public static final RegistryObject<Block> DEFENSE_MECHANISM = BLOCKS.register("defense_mechanism", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion()));
    public static final RegistryObject<Block> MECHANICAL_DOOR = BLOCKS.register("mechanical_door", () -> new Block(BlockBehaviour.Properties.of().strength(4.0F, 8.0F).noOcclusion()));

    public static final RegistryObject<Item> DIMENSION_STABILIZER_ITEM = BLOCK_ITEMS.register("dimension_stabilizer", () -> new BlockItem(DIMENSION_STABILIZER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DIMENSION_CONTROLLER_ITEM = BLOCK_ITEMS.register("dimension_controller", () -> new BlockItem(DIMENSION_CONTROLLER.get(), new Item.Properties()));
    public static final RegistryObject<Item> ANCIENT_COMPUTER_ITEM = BLOCK_ITEMS.register("ancient_computer", () -> new BlockItem(ANCIENT_COMPUTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> DEFENSE_MECHANISM_ITEM = BLOCK_ITEMS.register("defense_mechanism", () -> new BlockItem(DEFENSE_MECHANISM.get(), new Item.Properties()));
    public static final RegistryObject<Item> MECHANICAL_DOOR_ITEM = BLOCK_ITEMS.register("mechanical_door", () -> new BlockItem(MECHANICAL_DOOR.get(), new Item.Properties()));


    // Native wood set for the Other Side's alien forests.
    public static final RegistryObject<Block> OTHER_SIDE_HEARTWOOD = BLOCKS.register("other_side_heartwood",
        () -> new Block(BlockBehaviour.Properties.of().strength(2.4F).sound(net.minecraft.world.level.block.SoundType.WOOD)));
    public static final RegistryObject<Block> OTHER_SIDE_VIOLET_LEAVES = BLOCKS.register("other_side_violet_leaves",
        () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of().strength(0.2F).randomTicks().noOcclusion().sound(net.minecraft.world.level.block.SoundType.GRASS)));
    public static final RegistryObject<Block> OTHER_SIDE_THORN_LEAVES = BLOCKS.register("other_side_thorn_leaves",
        () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of().strength(0.2F).randomTicks().noOcclusion().sound(net.minecraft.world.level.block.SoundType.GRASS)));

    public static final RegistryObject<Item> OTHER_SIDE_HEARTWOOD_ITEM = BLOCK_ITEMS.register("other_side_heartwood",
        () -> new BlockItem(OTHER_SIDE_HEARTWOOD.get(), new Item.Properties()));
    public static final RegistryObject<Item> OTHER_SIDE_VIOLET_LEAVES_ITEM = BLOCK_ITEMS.register("other_side_violet_leaves",
        () -> new BlockItem(OTHER_SIDE_VIOLET_LEAVES.get(), new Item.Properties()));
    public static final RegistryObject<Item> OTHER_SIDE_THORN_LEAVES_ITEM = BLOCK_ITEMS.register("other_side_thorn_leaves",
        () -> new BlockItem(OTHER_SIDE_THORN_LEAVES.get(), new Item.Properties()));

    private ModBlocks() {}
}