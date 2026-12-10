package net.bandit.hyrule_terrors.ocarina;

import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * The 4 authentic playable Ocarina melodies, each matching its exact canonical 6-note Ocarina of Time / Majora's Mask
 * note sequence.
 */
public enum OcarinaSong {

    ZELDAS_LULLABY(
        0, "zeldas_lullaby", 0x52B7FF, new OcarinaNote[] {
            OcarinaNote.B4,
            OcarinaNote.D5,
            OcarinaNote.A4,
            OcarinaNote.B4,
            OcarinaNote.D5,
            OcarinaNote.A4
        }, () -> SoundRegistry.OCARINA_ZELDAS_LULLABY.get()
    ),
    SUNS_SONG(
        1, "suns_song", 0xFFD24A, new OcarinaNote[] {
            OcarinaNote.A4,
            OcarinaNote.F4,
            OcarinaNote.D5,
            OcarinaNote.A4,
            OcarinaNote.F4,
            OcarinaNote.D5
        }, () -> SoundRegistry.OCARINA_SUNS_SONG.get()
    ),
    SONG_OF_STORMS(
        2, "song_of_storms", 0x798DFF, new OcarinaNote[] {
            OcarinaNote.D4,
            OcarinaNote.F4,
            OcarinaNote.D5,
            OcarinaNote.D4,
            OcarinaNote.F4,
            OcarinaNote.D5
        }, () -> SoundRegistry.OCARINA_SONG_OF_STORMS.get()
    ),
    SONG_OF_SOARING(
        3, "song_of_soaring", 0x54F2D2, new OcarinaNote[] {
            OcarinaNote.F4,
            OcarinaNote.B4,
            OcarinaNote.D5,
            OcarinaNote.F4,
            OcarinaNote.B4,
            OcarinaNote.D5
        }, () -> SoundRegistry.OCARINA_SONG_OF_SOARING.get()
    );

    public final int id;

    public final String slug;

    public final int accentRgb;

    public final OcarinaNote[] notes;

    private final Supplier<SoundEvent> repriseSupplier;

    OcarinaSong(int id, String slug, int accentRgb, OcarinaNote[] notes, Supplier<SoundEvent> repriseSupplier) {
        this.id = id;
        this.slug = slug;
        this.accentRgb = accentRgb;
        this.notes = notes;
        this.repriseSupplier = repriseSupplier;
    }

    public String nameKey() {
        return "ocarina.hyrule_terrors.song." + slug;
    }

    public String descKey() {
        return "ocarina.hyrule_terrors.song." + slug + ".desc";
    }

    public SoundEvent repriseSound() {
        return repriseSupplier.get();
    }

    public boolean isWorldSong() {
        return this == SUNS_SONG || this == SONG_OF_STORMS;
    }

    /** Returns the song whose 6-note pattern matches the suffix of {@code played}, or {@code null}. */
    @Nullable
    public static OcarinaSong matchSuffix(List<OcarinaNote> played) {
        int size = played.size();
        for (OcarinaSong song : values()) {
            int len = song.notes.length;
            if (size < len) {
                continue;
            }
            boolean match = true;
            for (int i = 0; i < len; i++) {
                if (played.get(size - len + i) != song.notes[i]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return song;
            }
        }
        return null;
    }

    /**
     * Returns the longest suffix of {@code played} that matches a prefix of this song (for live Songbook highlight!).
     */
    public int matchingPrefixLength(List<OcarinaNote> played) {
        int maxCheck = Math.min(played.size(), this.notes.length);
        for (int len = maxCheck; len >= 1; len--) {
            boolean ok = true;
            for (int i = 0; i < len; i++) {
                if (played.get(played.size() - len + i) != this.notes[i]) {
                    ok = false;
                    break;
                }
            }
            if (ok) {
                return len;
            }
        }
        return 0;
    }

    public static OcarinaSong byId(int id) {
        OcarinaSong[] vals = values();
        if (id < 0 || id >= vals.length) {
            return ZELDAS_LULLABY;
        }
        return vals[id];
    }
}
