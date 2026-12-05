package com.nexor.watcher.item;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class ModItems {
 public static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,NexorWatcher.MODID);
 public static final RegistryObject<Item> GOD_SWORD=ITEMS.register("god_sword",()->new SwordItem(Tiers.NETHERITE,23,-2.4F,new Item.Properties().stacksTo(1).fireResistant()));
 public static final RegistryObject<Item> FUEL_CELL=ITEMS.register("fuel_cell",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> LAUNCH_KEY=ITEMS.register("launch_key",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> LASER_CORE=ITEMS.register("laser_core",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> CASSETTE_01=ITEMS.register("cassette_01",()->new ArchiveCassetteItem("Доктор Гарретт: Объект 872 снова активен.","Не приближайтесь к стеклу. Камеры фиксируют движение в вентиляции.","Если услышите три сигнала тревоги — покиньте сектор."));
 public static final RegistryObject<Item> CASSETTE_02=ITEMS.register("cassette_02",()->new ArchiveCassetteItem("Доктор Бирин: Мы нашли следы наблюдения за пределами комплекса.","Смотритель не просто охотится. Кажется, он проверяет, кто за ним наблюдает.","Запись оборвана."));
 public static final RegistryObject<Item> SCREWDRIVER=ITEMS.register("screwdriver",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> VENT_PANEL=ITEMS.register("vent_panel",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> WHITE_EYE=ITEMS.register("white_eye",()->new OtherSideKeyItem());
 public static final RegistryObject<Item> CAMERA_BATTERY=ITEMS.register("camera_battery",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> ROCKET_ENGINE=ITEMS.register("rocket_engine",()->new Item(new Item.Properties().stacksTo(4)));
 public static final RegistryObject<Item> ROCKET_FINS=ITEMS.register("rocket_fins",()->new Item(new Item.Properties().stacksTo(8)));
 public static final RegistryObject<Item> CONTAINMENT_SAMPLE=ITEMS.register("containment_sample",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> ANOMALY_SHARD=ITEMS.register("anomaly_shard",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> STATION_CORE=ITEMS.register("station_core",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> SOLAR_PANEL=ITEMS.register("solar_panel",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> OXYGEN_CANISTER=ITEMS.register("oxygen_canister",()->new Item(new Item.Properties().stacksTo(16)));
 public static final RegistryObject<Item> STATION_HULL=ITEMS.register("station_hull",()->new Item(new Item.Properties().stacksTo(64)));
 public static final RegistryObject<Item> STATION_KIT=ITEMS.register("station_kit",()->new StationKitItem());
 public static final RegistryObject<Item> STAFF_CARD=ITEMS.register("staff_card",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> ENGINEERING_CARD=ITEMS.register("engineering_card",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> MEDICAL_CARD=ITEMS.register("medical_card",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> STORAGE_CARD=ITEMS.register("storage_card",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> SECURITY_CARD=ITEMS.register("security_card",()->new Item(new Item.Properties().stacksTo(1)));
 public static final RegistryObject<Item> BLACK_ACCESS_CARD=ITEMS.register("black_access_card",()->new Item(new Item.Properties().stacksTo(1)));
 private ModItems(){}
}
