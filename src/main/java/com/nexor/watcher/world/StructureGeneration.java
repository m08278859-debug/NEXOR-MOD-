package com.nexor.watcher.world;

import com.nexor.watcher.NexorWatcher;
import net.minecraftforge.fml.common.Mod;

/**
 * Random structures are intentionally not generated from ChunkEvent.Load.
 *
 * The previous implementation edited blocks in neighboring chunks while a chunk was
 * being loaded. Those edits could synchronously load more chunks and re-enter this
 * listener, causing recursive chunk loading and a world that appeared to load forever.
 *
 * The guaranteed starting laboratory is generated separately by FirstLabGeneration
 * after the player joins. Random tower/lab/dungeon placement is disabled until it can
 * be moved to a proper world-generation feature that runs during chunk generation.
 */
@Mod.EventBusSubscriber(modid = NexorWatcher.MODID)
public final class StructureGeneration {
    private StructureGeneration() {}
}
