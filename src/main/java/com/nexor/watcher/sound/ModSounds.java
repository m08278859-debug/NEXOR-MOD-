package com.nexor.watcher.sound;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NexorWatcher.MODID);

    public static final RegistryObject<SoundEvent> SPACE_AMBIENCE = register("space_ambience");
    public static final RegistryObject<SoundEvent> ORBITAL_SCAN = register("orbital_scan");
    public static final RegistryObject<SoundEvent> SPACE_CREATURE_IDLE = register("space_creature_idle");

    private static RegistryObject<SoundEvent> register(String name) {
        ResourceLocation id = new ResourceLocation(NexorWatcher.MODID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {}
}
