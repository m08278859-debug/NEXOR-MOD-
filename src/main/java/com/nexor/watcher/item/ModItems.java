package com.nexor.watcher.item;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, NexorWatcher.MODID);

    public static final RegistryObject<Item> GOD_SWORD = ITEMS.register("god_sword", () ->
        new SwordItem(Tiers.NETHERITE, 23, -2.4F,
            new Item.Properties().stacksTo(1).fireResistant()));

    public static final RegistryObject<Item> INCIDENT_TAPE = ITEMS.register("incident_tape", () ->
        new IncidentTapeItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}