package com.nexor.watcher.events;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

/** Persists which Other Side chunks have already received their one-time ecology pass. */
public final class OtherSideGenerationData extends SavedData {
    private static final String STORAGE_ID = "nexor_other_side_generation";
    private static final String CHUNKS_KEY = "processed_chunks";
    private final Set<Long> processedChunks = new HashSet<>();

    public static OtherSideGenerationData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new SavedData.Factory<>(OtherSideGenerationData::new,
                OtherSideGenerationData::load, DataFixTypes.LEVEL),
            STORAGE_ID
        );
    }

    public boolean markProcessed(long chunkKey) {
        if (!processedChunks.add(chunkKey)) return false;
        setDirty();
        return true;
    }

    public static OtherSideGenerationData load(CompoundTag tag) {
        OtherSideGenerationData data = new OtherSideGenerationData();
        for (long chunkKey : tag.getLongArray(CHUNKS_KEY)) {
            data.processedChunks.add(chunkKey);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        long[] chunks = new long[processedChunks.size()];
        int index = 0;
        for (long chunkKey : processedChunks) chunks[index++] = chunkKey;
        tag.putLongArray(CHUNKS_KEY, chunks);
        return tag;
    }
}
