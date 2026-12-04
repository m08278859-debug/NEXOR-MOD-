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
    public static final RegistryObject<EntityType<SpaceCreatureEntity>> VOID_DRIFTER = ENTITY_TYPES.register("void_drifter", () ->
        EntityType.Builder.of(SpaceCreatureEntity::new, MobCategory.CREATURE).sized(1.15F, 0.95F).clientTrackingRange(10).build("void_drifter"));
    public static final RegistryObject<EntityType<SpaceCreatureEntity>> CRYSTAL_MITE = ENTITY_TYPES.register("crystal_mite", () ->
        EntityType.Builder.of(SpaceCreatureEntity::new, MobCategory.CREATURE).sized(0.85F, 1.1F).clientTrackingRange(10).build("crystal_mite"));
    public static final RegistryObject<EntityType<SpaceShuttleEntity>> SPACE_SHUTTLE = ENTITY_TYPES.register("space_shuttle", () ->
        EntityType.Builder.of(SpaceShuttleEntity::new, MobCategory.MISC).sized(2.8F, 1.35F).clientTrackingRange(12).updateInterval(1).build("space_shuttle"));
    private ModEntities() {}
}
