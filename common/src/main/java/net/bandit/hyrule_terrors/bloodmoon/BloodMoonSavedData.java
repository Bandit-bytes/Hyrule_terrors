package net.bandit.hyrule_terrors.bloodmoon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/**
 * Per-Overworld persistent state for Blood Moon nights and cleared Hinox Clearing glades awaiting Blood Moon
 * resurrection.
 */
public class BloodMoonSavedData extends SavedData {

    private static final String DATA_NAME = "hyrule_terrors_blood_moon";

    private static final int MAX_TRACKED_GLADES = 64;

    private boolean active = false;

    private long lastBloodMoonDay = -1L;

    private long lastCheckedDay = -1L;

    private final List<GladeEntry> hinoxGlades = new ArrayList<>();

    private final List<GladeEntry> guardianRuins = new ArrayList<>();

    private final List<GladeEntry> yigaArenas = new ArrayList<>();

    public static final class GladeEntry {

        public final BlockPos pos;

        public boolean pendingRespawn;

        public GladeEntry(BlockPos pos, boolean pendingRespawn) {
            this.pos = pos.immutable();
            this.pendingRespawn = pendingRespawn;
        }
    }

    public static BloodMoonSavedData get(ServerLevel level) {
        return level.getDataStorage()
            .computeIfAbsent(new Factory<>(BloodMoonSavedData::new, BloodMoonSavedData::load, null), DATA_NAME);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            setDirty();
        }
    }

    public long getLastBloodMoonDay() {
        return lastBloodMoonDay;
    }

    public void setLastBloodMoonDay(long day) {
        this.lastBloodMoonDay = day;
        setDirty();
    }

    public long getLastCheckedDay() {
        return lastCheckedDay;
    }

    public void setLastCheckedDay(long day) {
        this.lastCheckedDay = day;
        setDirty();
    }

    public List<GladeEntry> getHinoxGlades() {
        return hinoxGlades;
    }

    public List<GladeEntry> getGuardianRuins() {
        return guardianRuins;
    }

    public List<GladeEntry> getYigaArenas() {
        return yigaArenas;
    }

    public void recordClearedHinoxGlade(BlockPos homePos) {
        recordSite(hinoxGlades, homePos);
    }

    public void recordClearedGuardianRuin(BlockPos homePos) {
        recordSite(guardianRuins, homePos);
    }

    public void recordClearedYigaArena(BlockPos homePos) {
        recordSite(yigaArenas, homePos);
    }

    private void recordSite(List<GladeEntry> list, BlockPos homePos) {
        for (GladeEntry entry : list) {
            if (entry.pos.closerThan(homePos, 24.0D)) {
                return;
            }
        }
        if (list.size() >= MAX_TRACKED_GLADES) {
            list.removeFirst();
        }
        list.add(new GladeEntry(homePos, false));
        setDirty();
    }

    public void queueAllGladesForRespawn() {
        if (hinoxGlades.isEmpty()) {
            return;
        }
        for (GladeEntry entry : hinoxGlades) {
            entry.pendingRespawn = true;
        }
        setDirty();
    }

    public void queueAllGuardianRuinsForRespawn() {
        if (guardianRuins.isEmpty()) {
            return;
        }
        for (GladeEntry entry : guardianRuins) {
            entry.pendingRespawn = true;
        }
        setDirty();
    }

    public void queueAllYigaArenasForRespawn() {
        if (yigaArenas.isEmpty()) {
            return;
        }
        for (GladeEntry entry : yigaArenas) {
            entry.pendingRespawn = true;
        }
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("Active", active);
        tag.putLong("LastBloodMoonDay", lastBloodMoonDay);
        tag.putLong("LastCheckedDay", lastCheckedDay);

        ListTag gladesTag = new ListTag();
        for (GladeEntry entry : hinoxGlades) {
            CompoundTag g = new CompoundTag();
            g.putInt("X", entry.pos.getX());
            g.putInt("Y", entry.pos.getY());
            g.putInt("Z", entry.pos.getZ());
            g.putBoolean("Pending", entry.pendingRespawn);
            gladesTag.add(g);
        }
        tag.put("HinoxGlades", gladesTag);

        ListTag ruinsTag = new ListTag();
        for (GladeEntry entry : guardianRuins) {
            CompoundTag g = new CompoundTag();
            g.putInt("X", entry.pos.getX());
            g.putInt("Y", entry.pos.getY());
            g.putInt("Z", entry.pos.getZ());
            g.putBoolean("Pending", entry.pendingRespawn);
            ruinsTag.add(g);
        }
        tag.put("GuardianRuins", ruinsTag);

        ListTag yigaTag = new ListTag();
        for (GladeEntry entry : yigaArenas) {
            CompoundTag g = new CompoundTag();
            g.putInt("X", entry.pos.getX());
            g.putInt("Y", entry.pos.getY());
            g.putInt("Z", entry.pos.getZ());
            g.putBoolean("Pending", entry.pendingRespawn);
            yigaTag.add(g);
        }
        tag.put("YigaArenas", yigaTag);
        return tag;
    }

    private static BloodMoonSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        BloodMoonSavedData data = new BloodMoonSavedData();
        data.active = tag.getBoolean("Active");
        data.lastBloodMoonDay = tag.contains("LastBloodMoonDay") ? tag.getLong("LastBloodMoonDay") : -1L;
        data.lastCheckedDay = tag.contains("LastCheckedDay") ? tag.getLong("LastCheckedDay") : -1L;

        ListTag gladesTag = tag.getList("HinoxGlades", Tag.TAG_COMPOUND);
        for (int i = 0; i < gladesTag.size(); i++) {
            CompoundTag g = gladesTag.getCompound(i);
            BlockPos pos = new BlockPos(g.getInt("X"), g.getInt("Y"), g.getInt("Z"));
            data.hinoxGlades.add(new GladeEntry(pos, g.getBoolean("Pending")));
        }

        ListTag ruinsTag = tag.getList("GuardianRuins", Tag.TAG_COMPOUND);
        for (int i = 0; i < ruinsTag.size(); i++) {
            CompoundTag g = ruinsTag.getCompound(i);
            BlockPos pos = new BlockPos(g.getInt("X"), g.getInt("Y"), g.getInt("Z"));
            data.guardianRuins.add(new GladeEntry(pos, g.getBoolean("Pending")));
        }

        ListTag yigaTag = tag.getList("YigaArenas", Tag.TAG_COMPOUND);
        for (int i = 0; i < yigaTag.size(); i++) {
            CompoundTag g = yigaTag.getCompound(i);
            BlockPos pos = new BlockPos(g.getInt("X"), g.getInt("Y"), g.getInt("Z"));
            data.yigaArenas.add(new GladeEntry(pos, g.getBoolean("Pending")));
        }
        return data;
    }
}
