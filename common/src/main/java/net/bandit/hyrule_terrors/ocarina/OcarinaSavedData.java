package net.bandit.hyrule_terrors.ocarina;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Persists server-wide global cooldown timestamps for Ocarina world songs (Sun's Song &amp; Song of Storms) so
 * multiplayer anti-grief cooldowns persist cleanly across restarts.
 */
public final class OcarinaSavedData extends SavedData {

    private static final String DATA_NAME = "hyrule_terrors_ocarina";

    private long lastWorldSongEpochSec = 0L;

    public static OcarinaSavedData get(MinecraftServer server) {
        return server.overworld()
            .getDataStorage()
            .computeIfAbsent(new Factory<>(OcarinaSavedData::new, OcarinaSavedData::load, null), DATA_NAME);
    }

    public long getLastWorldSongEpochSec() {
        return lastWorldSongEpochSec;
    }

    public void setLastWorldSongEpochSec(long epochSec) {
        this.lastWorldSongEpochSec = epochSec;
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("LastWorldSongEpochSec", lastWorldSongEpochSec);
        return tag;
    }

    public static OcarinaSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        OcarinaSavedData data = new OcarinaSavedData();
        data.lastWorldSongEpochSec = tag.getLong("LastWorldSongEpochSec");
        return data;
    }
}
