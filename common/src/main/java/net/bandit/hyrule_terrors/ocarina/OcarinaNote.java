package net.bandit.hyrule_terrors.ocarina;

import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

/**
 * The 5 authentic Ocarina of Time / Majora's Mask playable pitches (D4, F4, A4, B4, D5) with N64-inspired colors, staff
 * positions, and keyboard mappings.
 */
public enum OcarinaNote {

    D4(0, "D4", "A", "Space / 1", 0x3B8BFF, 0x9BD0FF, 4, 0.08D, () -> SoundRegistry.OCARINA_D4.get()),
    F4(1, "F4", "▼", "Down / S / 2", 0xF5D033, 0xFFF3A8, 3, 0.25D, () -> SoundRegistry.OCARINA_F4.get()),
    A4(2, "A4", "▶", "Right / D / 3", 0xF5D033, 0xFFF3A8, 2, 0.45D, () -> SoundRegistry.OCARINA_A4.get()),
    B4(3, "B4", "◀", "Left / A / 4", 0xF5D033, 0xFFF3A8, 1, 0.62D, () -> SoundRegistry.OCARINA_B4.get()),
    D5(4, "D5", "▲", "Up / W / 5", 0xF5D033, 0xFFF3A8, 0, 0.80D, () -> SoundRegistry.OCARINA_D5.get());

    public final int id;

    public final String pitchName;

    public final String symbol;

    public final String keyHint;

    public final int buttonRgb;

    public final int highlightRgb;

    /** Vertical row index on the 5-line musical staff (0 = highest D5, 4 = lowest D4). */
    public final int staffRow;

    /** Vanilla NOTE particle hue value (0.0..1.0). */
    public final double particleColor;

    private final Supplier<SoundEvent> soundSupplier;

    OcarinaNote(
        int id,
        String pitchName,
        String symbol,
        String keyHint,
        int buttonRgb,
        int highlightRgb,
        int staffRow,
        double particleColor,
        Supplier<SoundEvent> soundSupplier
    ) {
        this.id = id;
        this.pitchName = pitchName;
        this.symbol = symbol;
        this.keyHint = keyHint;
        this.buttonRgb = buttonRgb;
        this.highlightRgb = highlightRgb;
        this.staffRow = staffRow;
        this.particleColor = particleColor;
        this.soundSupplier = soundSupplier;
    }

    public SoundEvent sound() {
        return soundSupplier.get();
    }

    public static OcarinaNote byId(int id) {
        OcarinaNote[] vals = values();
        if (id < 0 || id >= vals.length) {
            return D4;
        }
        return vals[id];
    }
}
