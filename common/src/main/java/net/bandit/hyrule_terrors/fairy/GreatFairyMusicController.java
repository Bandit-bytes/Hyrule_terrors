package net.bandit.hyrule_terrors.fairy;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/**
 * Client-side proximity Minecraft Note Block sequencer for the Great Fairy Fountain sanctuary.
 * <p>
 * Plays a calm, dreamy 8-bar D-minor Great Fairy Fountain arrangement ({@code Gm -> F -> E° -> Dm}) at 75 BPM
 * ({@code Tranquillo}, 4 ticks per 16th-note arpeggio step) using vanilla Note Block instruments ({@code HARP}, warm
 * {@code BASS}, airy {@code FLUTE}, and sparkling {@code BELL}/{@code CHIME}).
 */
public final class GreatFairyMusicController {

    /** 4 ticks (0.20s) per 16th-note step = 75 BPM calm, dreamy Tranquillo tempo. */
    private static final int TICKS_PER_STEP = 4;

    /**
     * 8-bar (128-step) cascading arpeggio sequence in D minor (clicks relative to F#3 = 0; notes 25=G5 and 27=A5 sit
     * just above Harp's max click 24=F#5 and are voiced cleanly via Bell + Flute + Harp octave undertone).
     * <p>
     * Opening chromatic melody: A - G - F# - G | G - F - E - F | F - E - D# - E | E - D - C# - D
     */
    private static final int[] MELODY_ARP = {
        // Bar 1: Gm (G - Bb - D) | A5 - G5 - F#5 - G5
        27,
        20,
        16,
        13,
        25,
        20,
        16,
        13,
        24,
        20,
        16,
        13,
        25,
        20,
        16,
        13,
        // Bar 2: F (F - A - C) | G5 - F5 - E5 - F5
        25,
        18,
        15,
        11,
        23,
        18,
        15,
        11,
        22,
        18,
        15,
        11,
        23,
        18,
        15,
        11,
        // Bar 3: E° (E - G - Bb) | F5 - E5 - D#5 - E5
        23,
        16,
        13,
        10,
        22,
        16,
        13,
        10,
        21,
        16,
        13,
        10,
        22,
        16,
        13,
        10,
        // Bar 4: Dm (D - F - A) | E5 - D5 - C#5 - D5
        22,
        15,
        11,
        8,
        20,
        15,
        11,
        8,
        19,
        15,
        11,
        8,
        20,
        15,
        11,
        8,
        // Bar 5: Bbmaj7 (Bb - D - F) | A5 - G5 - F5 - G5
        27,
        20,
        16,
        11,
        25,
        20,
        16,
        11,
        23,
        20,
        16,
        11,
        25,
        20,
        16,
        11,
        // Bar 6: Am7 (A - C - E) | G5 - F5 - E5 - F5
        25,
        18,
        15,
        10,
        23,
        18,
        15,
        10,
        22,
        18,
        15,
        10,
        23,
        18,
        15,
        10,
        // Bar 7: E° / Gm7 (E - G - Bb) | F5 - E5 - D#5 - E5
        23,
        16,
        13,
        10,
        22,
        16,
        13,
        10,
        21,
        16,
        13,
        10,
        22,
        16,
        13,
        10,
        // Bar 8: Dm -> A7 turnaround (D - F - A -> A - C# - E) | E5 - D5 - C#5 - E5
        22,
        15,
        11,
        8,
        20,
        15,
        11,
        8,
        19,
        15,
        10,
        7,
        22,
        19,
        15,
        10
    };

    /**
     * Warm Note Block Bass progression in D minor (1 entry per beat = 32 beats; Bass clicks 0=F#1 .. 24=F#3).
     */
    private static final int[] BASS_BEATS = {
        // Bar 1 (Gm): G2 - D3 - G2 - Bb2
        13,
        20,
        13,
        16,
        // Bar 2 (F): F2 - C3 - F2 - A2
        11,
        18,
        11,
        15,
        // Bar 3 (E°): E2 - Bb2 - E2 - G2
        10,
        16,
        10,
        13,
        // Bar 4 (Dm): D2 - A2 - D2 - F2
        8,
        15,
        8,
        11,
        // Bar 5 (Bbmaj7): Bb1 - F2 - Bb2 - D3
        4,
        11,
        16,
        20,
        // Bar 6 (Am7): A1 - E2 - A2 - C3
        3,
        10,
        15,
        18,
        // Bar 7 (Gm7 -> E°): G2 - Bb2 - E2 - G2
        13,
        16,
        10,
        13,
        // Bar 8 (Dm -> A7): D2 - A2 - A1 - A2
        8,
        15,
        3,
        15
    };

    private static double nearestDistSq = Double.MAX_VALUE;

    private static BlockPos nearestFountainPos = null;

    private static int ticksSinceHeartbeat = 100;

    private static float currentGain = 0.0F;

    private static int tickAccumulator = 0;

    private static int stepIndex = 0;

    private GreatFairyMusicController() {}

    public static void initClient() {
        GreatFairyMusicBridge.setHeartbeatHandler(GreatFairyMusicController::onFountainHeartbeat);
        ClientTickEvent.CLIENT_POST.register(GreatFairyMusicController::onClientTick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> reset());
    }

    private static void onFountainHeartbeat(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }
        double dx = player.getX() - (pos.getX() + 0.5D);
        double dy = player.getY() - (pos.getY() + 0.5D);
        double dz = player.getZ() - (pos.getZ() + 0.5D);
        double distSq = dx * dx + dy * dy + dz * dz;
        if (distSq < nearestDistSq) {
            nearestDistSq = distSq;
            nearestFountainPos = pos.immutable();
        }
        ticksSinceHeartbeat = 0;
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            reset();
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean enabled = cfg == null || cfg.greatFairyPlayMusic;
        double radius = cfg != null ? Math.max(6.0D, cfg.greatFairyMusicRadius) : 22.0D;

        float targetGain = 0.0F;
        BlockPos activePos = nearestFountainPos;
        if (enabled && ticksSinceHeartbeat <= 4 && nearestDistSq < radius * radius) {
            double dist = Math.sqrt(nearestDistSq);
            double fullZone = radius * 0.48D;
            if (dist <= fullZone) {
                targetGain = 1.0F;
            } else {
                float frac = (float) ((radius - dist) / Math.max(1.0D, radius - fullZone));
                targetGain = 0.5F - 0.5F * Mth.cos(Mth.clamp(frac, 0.0F, 1.0F) * Mth.PI);
            }
        }

        ticksSinceHeartbeat++;
        nearestDistSq = Double.MAX_VALUE;
        nearestFountainPos = null;

        float fadeStep = targetGain > currentGain ? 0.045F : 0.025F;
        currentGain = Mth.approach(currentGain, targetGain, fadeStep);

        if (currentGain <= 0.015F) {
            if (targetGain <= 0.001F) {
                stepIndex = 0;
                tickAccumulator = 0;
            }
            return;
        }

        mc.getMusicManager().stopPlaying();

        if (tickAccumulator == 0) {
            playStep(mc, stepIndex, currentGain, activePos);
            stepIndex = (stepIndex + 1) % MELODY_ARP.length;
        }
        tickAccumulator = (tickAccumulator + 1) % TICKS_PER_STEP;
    }

    private static void playStep(Minecraft mc, int step, float gain, BlockPos fountainPos) {
        int note = MELODY_ARP[step];
        boolean isBeat = (step % 4) == 0;
        boolean isBarStart = (step % 16) == 0;
        boolean isHalfBar = (step % 16) == 8;

        // 1. Cascading Harp arpeggio (notes 25=G5 & 27=A5 above Harp's ceiling use exact-pitch Bell + Flute + Harp
        // 8vb!)
        float harpVol = (isBeat ? 0.72F : 0.48F) * gain;
        if (note <= 24) {
            playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), note, harpVol);
        } else {
            int highClick = note - 24; // 1=G5, 3=A5 (exact pitch on Bell/Chime!)
            playNote(mc, SoundEvents.NOTE_BLOCK_BELL.value(), highClick, 0.62F * gain);
            playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), note - 12, 0.34F * gain);
        }

        // 2. Warm Bass + Airy Flute melody + Crystal Chime accents on every beat
        if (isBeat) {
            int beatIndex = step / 4;
            int bassNote = BASS_BEATS[beatIndex];
            float bassVol = (isBarStart ? 0.94F : (isHalfBar ? 0.80F : 0.66F)) * gain;
            playNote(mc, SoundEvents.NOTE_BLOCK_BASS.value(), bassNote, bassVol);

            // Airy Flute spans F#4(0)..F#6(24), covering the ENTIRE chromatic melody (C#5=7 .. A5=15) seamlessly!
            int fluteNote = note - 12;
            if (fluteNote >= 0 && fluteNote <= 24) {
                float fluteVol = (note > 24 ? 0.40F : 0.28F) * gain;
                playNote(mc, SoundEvents.NOTE_BLOCK_FLUTE.value(), fluteNote, fluteVol);
            }

            // Sparkling Chime on bar downbeats & half-bar crests
            if (isBarStart && note >= 24) {
                playNote(mc, SoundEvents.NOTE_BLOCK_CHIME.value(), note - 24, 0.30F * gain);
            } else if (isHalfBar && note >= 12) {
                int sparkle = note >= 24 ? (note - 24) : (note - 12);
                playNote(mc, SoundEvents.NOTE_BLOCK_CHIME.value(), sparkle, 0.20F * gain);
            }

            // Floating colorful music note particle above the fountain blossom!
            if (fountainPos != null && mc.level != null) {
                RandomSource rng = mc.level.random;
                double nx = fountainPos.getX() + 0.5D + (rng.nextDouble() - 0.5D) * 1.4D;
                double ny = fountainPos.getY() + 1.35D + rng.nextDouble() * 0.5D;
                double nz = fountainPos.getZ() + 0.5D + (rng.nextDouble() - 0.5D) * 1.4D;
                mc.level.addParticle(ParticleTypes.NOTE, nx, ny, nz, Math.min(24, note) / 24.0D, 0.0D, 0.0D);
            }
        }
    }

    private static void playNote(Minecraft mc, SoundEvent sound, int noteClicks, float volume) {
        if (volume <= 0.005F) {
            return;
        }
        float pitch = (float) Math.pow(2.0D, (noteClicks - 12) / 12.0D);
        SoundInstance instance = new SimpleSoundInstance(
            sound.getLocation(),
            SoundSource.RECORDS,
            volume,
            pitch,
            SoundInstance.createUnseededRandom(),
            false,
            0,
            SoundInstance.Attenuation.NONE,
            0.0D,
            0.0D,
            0.0D,
            true
        );
        mc.getSoundManager().play(instance);
    }

    public static void reset() {
        nearestDistSq = Double.MAX_VALUE;
        nearestFountainPos = null;
        ticksSinceHeartbeat = 100;
        currentGain = 0.0F;
        tickAccumulator = 0;
        stepIndex = 0;
    }
}
