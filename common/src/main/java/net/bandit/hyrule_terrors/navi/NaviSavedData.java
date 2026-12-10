package net.bandit.hyrule_terrors.navi;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-world persistent companion state tracking whether each player currently has Navi summoned and whether they have
 * already received the optional starter Fairy Charm.
 */
public class NaviSavedData extends SavedData {

    private static final String DATA_NAME = "hyrule_terrors_navi_companions";

    public static final class PlayerState {

        public boolean active;

        public boolean starterGranted;

        public PlayerState(boolean active, boolean starterGranted) {
            this.active = active;
            this.starterGranted = starterGranted;
        }
    }

    private final Map<UUID, PlayerState> byPlayer = new HashMap<>();

    public static NaviSavedData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage()
            .computeIfAbsent(new Factory<>(NaviSavedData::new, NaviSavedData::load, null), DATA_NAME);
    }

    public boolean isActive(UUID playerId) {
        PlayerState state = byPlayer.get(playerId);
        return state != null && state.active;
    }

    public void setActive(UUID playerId, boolean active) {
        PlayerState state = byPlayer.computeIfAbsent(playerId, id -> new PlayerState(false, false));
        if (state.active != active) {
            state.active = active;
            setDirty();
        }
    }

    public boolean hasStarterGranted(UUID playerId) {
        PlayerState state = byPlayer.get(playerId);
        return state != null && state.starterGranted;
    }

    public void markStarterGranted(UUID playerId) {
        PlayerState state = byPlayer.computeIfAbsent(playerId, id -> new PlayerState(false, false));
        if (!state.starterGranted) {
            state.starterGranted = true;
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, PlayerState> entry : byPlayer.entrySet()) {
            CompoundTag ct = new CompoundTag();
            ct.putUUID("Player", entry.getKey());
            ct.putBoolean("Active", entry.getValue().active);
            ct.putBoolean("Starter", entry.getValue().starterGranted);
            list.add(ct);
        }
        tag.put("Players", list);
        return tag;
    }

    private static NaviSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        NaviSavedData data = new NaviSavedData();
        ListTag list = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag ct = list.getCompound(i);
            if (ct.hasUUID("Player")) {
                data.byPlayer.put(
                    ct.getUUID("Player"),
                    new PlayerState(ct.getBoolean("Active"), ct.getBoolean("Starter"))
                );
            }
        }
        return data;
    }
}
