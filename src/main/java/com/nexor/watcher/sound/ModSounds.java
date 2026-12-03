package com.nexor.watcher.sound;

import com.nexor.watcher.NexorWatcher;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NexorWatcher.MODID);

    public static final RegistryObject<SoundEvent> WATCHER_AMBIENCE = register("watcher_ambience");
    public static final RegistryObject<SoundEvent> PHANTOM_STING = register("phantom_sting");
    public static final RegistryObject<SoundEvent> METAL_SCRAPE = register("metal_scrape");
    public static final RegistryObject<SoundEvent> TAPE_RECORDING = register("tape_recording");
    public static final RegistryObject<SoundEvent> WATCHER_WHISPER = register("watcher_whisper");
    public static final RegistryObject<SoundEvent> PHANTOM_RUSH = register("phantom_rush");
    public static final RegistryObject<SoundEvent> FACILITY_ALARM = register("facility_alarm");

    private static RegistryObject<SoundEvent> register(String name) {
        ResourceLocation id = new ResourceLocation(NexorWatcher.MODID, name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    private ModSounds() {}
}
