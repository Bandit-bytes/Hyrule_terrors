package net.bandit.hyrule_terrors.horse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-world persistent registry mapping each player UUID to their attuned Ancient-armored steed (UUID, dimension, and
 * last known block position so the Ancient Saddle can warp the horse even from unloaded chunks).
 */
public class AncientHorseSavedData extends SavedData {

    private static final String DATA_NAME = "hyrule_terrors_ancient_horses";

    public static final class BoundHorse {

        public final UUID horseUuid;

        public ResourceKey<Level> dimension;

        public BlockPos lastPos;

        public BoundHorse(UUID horseUuid, ResourceKey<Level> dimension, BlockPos lastPos) {
            this.horseUuid = horseUuid;
            this.dimension = dimension;
            this.lastPos = lastPos.immutable();
        }
    }

    private final Map<UUID, BoundHorse> boundByPlayer = new HashMap<>();

    public static AncientHorseSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage()
            .computeIfAbsent(new Factory<>(AncientHorseSavedData::new, AncientHorseSavedData::load, null), DATA_NAME);
    }

    @Nullable
    public BoundHorse getBoundHorse(UUID playerUuid) {
        return boundByPlayer.get(playerUuid);
    }

    /**
     * Binds or updates a player's Ancient-armored steed. Returns {@code true} if the player just bound a different
     * horse than before (used to send a one-time attunement toast).
     */
    public boolean bindOrUpdate(UUID playerUuid, UUID horseUuid, ResourceKey<Level> dimension, BlockPos pos) {
        BoundHorse existing = boundByPlayer.get(playerUuid);
        if (existing != null && existing.horseUuid.equals(horseUuid)) {
            if (!existing.dimension.equals(dimension) || !existing.lastPos.equals(pos)) {
                existing.dimension = dimension;
                existing.lastPos = pos.immutable();
                setDirty();
            }
            return false;
        }
        boundByPlayer.put(playerUuid, new BoundHorse(horseUuid, dimension, pos));
        setDirty();
        return true;
    }

    public void updateHorsePosition(UUID horseUuid, ResourceKey<Level> dimension, BlockPos pos) {
        boolean changed = false;
        for (BoundHorse entry : boundByPlayer.values()) {
            if (entry.horseUuid.equals(horseUuid)) {
                if (!entry.dimension.equals(dimension) || entry.lastPos.distManhattan(pos) >= 8) {
                    entry.dimension = dimension;
                    entry.lastPos = pos.immutable();
                    changed = true;
                }
            }
        }
        if (changed) {
            setDirty();
        }
    }

    public void clearPlayer(UUID playerUuid) {
        if (boundByPlayer.remove(playerUuid) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, BoundHorse> e : boundByPlayer.entrySet()) {
            BoundHorse bh = e.getValue();
            CompoundTag item = new CompoundTag();
            item.putUUID("Player", e.getKey());
            item.putUUID("Horse", bh.horseUuid);
            item.putString("Dimension", bh.dimension.location().toString());
            item.putInt("X", bh.lastPos.getX());
            item.putInt("Y", bh.lastPos.getY());
            item.putInt("Z", bh.lastPos.getZ());
            list.add(item);
        }
        tag.put("Entries", list);
        return tag;
    }

    public static AncientHorseSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        AncientHorseSavedData data = new AncientHorseSavedData();
        ListTag list = tag.getList("Entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            if (!item.hasUUID("Player") || !item.hasUUID("Horse")) {
                continue;
            }
            UUID playerUuid = item.getUUID("Player");
            UUID horseUuid = item.getUUID("Horse");
            ResourceLocation dimId = ResourceLocation.tryParse(item.getString("Dimension"));
            ResourceKey<Level> dimKey = dimId != null
                ? ResourceKey.create(Registries.DIMENSION, dimId)
                : Level.OVERWORLD;
            BlockPos pos = new BlockPos(item.getInt("X"), item.getInt("Y"), item.getInt("Z"));
            data.boundByPlayer.put(playerUuid, new BoundHorse(horseUuid, dimKey, pos));
        }
        return data;
    }
}
