package com.nexor.watcher.entity;
import com.nexor.watcher.NexorWatcher;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NexorWatcher.MODID);
    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER = ENTITY_TYPES.register("watcher", () ->
        EntityType.Builder.of(WatcherEntity::new, MobCategory.MONSTER).sized(0.75F, 2.45F).clientTrackingRange(12).build("watcher"));
    private ModEntities() {}
}
