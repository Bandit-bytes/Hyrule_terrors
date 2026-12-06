package net.bandit.hyrule_terrors.helper;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * Musical wooden chimes, maraca rattles, and fluttering leaf bursts for Koroks, Korok puzzles, and Hestu's dance.
 */
public final class KorokAudioHelper {

    private KorokAudioHelper() {}

    /** Playful rising three-note woodland xylophone chime when a Korok pops out ("Yahaha!"). */
    public static void playYahahaChime(Level level, double x, double y, double z) {
        level.playSound(null, x, y, z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.NEUTRAL, 0.9F, 1.35F);
        level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), SoundSource.NEUTRAL, 0.85F, 1.189F);
        level.playSound(null, x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.75F, 1.498F);
        level.playSound(null, x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.7F, 1.5F);
    }

    /** Cheerful wooden maraca shake step used during Korok cheering & sunrise celebrations. */
    public static void playMaracaShake(Level level, double x, double y, double z, float pitch) {
        level.playSound(null, x, y, z, SoundEvents.BAMBOO_WOOD_STEP, SoundSource.NEUTRAL, 0.55F, 1.45F * pitch);
        level.playSound(null, x, y, z, SoundEvents.SAND_STEP, SoundSource.NEUTRAL, 0.45F, 1.65F * pitch);
    }

    /** Beat-synced musical cue called each tick of Hestu's 1.6-second dance loop (tick 0..31). */
    public static void tickHestuDanceAudio(ServerLevel level, double x, double y, double z, int danceTick) {
        int step = danceTick % 32;
        switch (step) {
            case 0 -> {
                playMaracaShake(level, x, y + 1.5D, z, 1.0F);
                level.playSound(
                    null,
                    x,
                    y + 1.5D,
                    z,
                    SoundEvents.NOTE_BLOCK_XYLOPHONE.value(),
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.0F
                );
            }
            case 6 -> {
                playMaracaShake(level, x, y + 1.5D, z, 1.15F);
                level.playSound(
                    null,
                    x,
                    y + 1.5D,
                    z,
                    SoundEvents.NOTE_BLOCK_XYLOPHONE.value(),
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.122F
                );
            }
            case 12 -> {
                playMaracaShake(level, x, y + 1.5D, z, 1.28F);
                level.playSound(
                    null,
                    x,
                    y + 1.5D,
                    z,
                    SoundEvents.NOTE_BLOCK_XYLOPHONE.value(),
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.26F
                );
            }
            case 18 -> {
                playMaracaShake(level, x, y + 1.5D, z, 1.18F);
                level.playSound(
                    null,
                    x,
                    y + 1.5D,
                    z,
                    SoundEvents.NOTE_BLOCK_XYLOPHONE.value(),
                    SoundSource.NEUTRAL,
                    0.95F,
                    1.498F
                );
            }
            case 23 -> {
                // Big triumphant jump & maraca flourish!
                playMaracaShake(level, x, y + 2.0D, z, 1.38F);
                level.playSound(
                    null,
                    x,
                    y + 2.0D,
                    z,
                    SoundEvents.NOTE_BLOCK_CHIME.value(),
                    SoundSource.NEUTRAL,
                    1.0F,
                    1.498F
                );
                level.playSound(
                    null,
                    x,
                    y + 2.0D,
                    z,
                    SoundEvents.NOTE_BLOCK_XYLOPHONE.value(),
                    SoundSource.NEUTRAL,
                    1.0F,
                    1.782F
                );
                level.playSound(null, x, y + 2.0D, z, SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.45F, 1.45F);
                level.sendParticles(ParticleTypes.NOTE, x, y + 2.5D, z, 6, 0.7D, 0.4D, 0.7D, 0.25D);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 1.6D, z, 12, 0.9D, 0.8D, 0.9D, 0.08D);
                level.sendParticles(ParticleTypes.END_ROD, x, y + 2.0D, z, 8, 0.7D, 0.5D, 0.7D, 0.05D);
            }
            default -> {
                if (step % 4 == 0) {
                    level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 1.5D, z, 2, 0.6D, 0.5D, 0.6D, 0.04D);
                }
            }
        }
    }

    /** Joyful emerald leaf & golden sparkle confetti burst for Korok discoveries and reunions. */
    public static void spawnKorokConfetti(ServerLevel level, double x, double y, double z, int intensity) {
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.5D, z, 10 * intensity, 0.45D, 0.45D, 0.45D, 0.06D);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, x, y + 0.7D, z, 6 * intensity, 0.55D, 0.4D, 0.55D, 0.04D);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.6D, z, 5 * intensity, 0.35D, 0.35D, 0.35D, 0.05D);
        level.sendParticles(ParticleTypes.NOTE, x, y + 0.9D, z, 2 * intensity, 0.35D, 0.25D, 0.35D, 0.15D);
    }
}
