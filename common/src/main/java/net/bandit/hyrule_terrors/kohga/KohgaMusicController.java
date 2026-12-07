package net.bandit.hyrule_terrors.kohga;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Client-side Minecraft Note Block boss music sequencer for Master Kohga!
 * <p>
 * Plays a 100% original, streamer-safe 8-bar (64-step) Japanese-pentatonic / Hyrule-clan mischievous boss theme in A
 * Minor / A Miyako-bushi using vanilla Minecraft Note Block instruments:
 * <ul>
 * <li>{@code BANJO} (plucked shamisen lead &amp; rhythmic chords)</li>
 * <li>{@code FLUTE} (soaring shinobue ninja melody)</li>
 * <li>{@code BASS} &amp; {@code DIDGERIDOO} (bouncy pompous Kohga bassline)</li>
 * <li>{@code BASEDRUM}, {@code SNARE}, {@code HAT} &amp; {@code COW_BELL} (taiko &amp; kabuki percussion)</li>
 * <li><b>Dynamic Boss Adaptation:</b> Drops into a goofy comic stagger groove when Kohga is stunned or chasing Mighty
 * Bananas, accelerates tempo &amp; adds {@code PLING} / {@code BELL} urgency in Phase 3 ("The Big One!"), and plays a
 * crisp Note Block victory fanfare on defeat.</li>
 * </ul>
 */
public final class KohgaMusicController {

    private static final double MUSIC_RADIUS = 44.0D;

    /**
     * Original 8-bar (64 eighth-note steps) Japanese-pentatonic mischievous ninja boss melody in A minor / A
     * Miyako-bushi (clicks relative to F#3 = 0; -1 = rest).
     */
    private static final int[] LEAD_MELODY = {
        // Bar 1 (Am): cheeky staccato clan swagger
        15,
        -1,
        15,
        18,
        17,
        15,
        10,
        -1,
        // Bar 2 (Bb -> Am): Japanese Miyako-bushi sneaky half-step crouch
        16,
        -1,
        15,
        -1,
        11,
        10,
        15,
        -1,
        // Bar 3 (Dm -> Am): playful leaping shamisen phrase
        20,
        -1,
        18,
        17,
        15,
        13,
        10,
        13,
        // Bar 4 (E7): dramatic kabuki tension snap
        14,
        -1,
        17,
        -1,
        22,
        -1,
        17,
        14,
        // Bar 5 (Am): bold soaring chorus crest
        22,
        -1,
        22,
        23,
        22,
        20,
        18,
        17,
        // Bar 6 (F -> G): triumphant adventure lift
        18,
        -1,
        15,
        18,
        20,
        -1,
        17,
        13,
        // Bar 7 (Dm -> Bb): dramatic clan drop & cheeky Phrygian slide
        15,
        18,
        20,
        23,
        22,
        20,
        16,
        15,
        // Bar 8 (E7 -> Am): driving kabuki turnaround climax
        14,
        15,
        17,
        20,
        22,
        -1,
        14,
        -1
    };

    /**
     * Plucked Shamisen ({@code BANJO}) rhythmic counter-riff weaving beneath the lead melody.
     */
    private static final int[] SHAMISEN_RIFF = {
        // Bar 1 (Am)
        10,
        15,
        10,
        15,
        10,
        15,
        12,
        10,
        // Bar 2 (Bb -> Am)
        11,
        16,
        11,
        16,
        10,
        15,
        10,
        -1,
        // Bar 3 (Dm -> Am)
        8,
        15,
        8,
        15,
        10,
        15,
        10,
        13,
        // Bar 4 (E7)
        10,
        14,
        10,
        14,
        17,
        14,
        10,
        -1,
        // Bar 5 (Am)
        15,
        10,
        15,
        18,
        15,
        10,
        13,
        10,
        // Bar 6 (F -> G)
        11,
        15,
        11,
        15,
        13,
        17,
        13,
        17,
        // Bar 7 (Dm -> Bb)
        8,
        15,
        8,
        15,
        4,
        11,
        16,
        11,
        // Bar 8 (E7)
        10,
        14,
        17,
        14,
        10,
        14,
        17,
        14
    };

    /**
     * Bouncy low bassline ({@code BASS} &amp; cheeky {@code DIDGERIDOO} accents).
     */
    private static final int[] BASS_LINE = {
        // Bar 1 (Am)
        3,
        -1,
        10,
        -1,
        3,
        -1,
        10,
        13,
        // Bar 2 (Bb -> Am)
        4,
        -1,
        11,
        -1,
        3,
        -1,
        10,
        -1,
        // Bar 3 (Dm -> Am)
        8,
        -1,
        3,
        -1,
        6,
        -1,
        10,
        -1,
        // Bar 4 (E7)
        10,
        -1,
        5,
        -1,
        10,
        14,
        5,
        -1,
        // Bar 5 (Am)
        3,
        3,
        10,
        -1,
        3,
        -1,
        13,
        -1,
        // Bar 6 (F -> G)
        11,
        -1,
        6,
        -1,
        13,
        -1,
        8,
        -1,
        // Bar 7 (Dm -> Bb)
        8,
        -1,
        3,
        -1,
        4,
        -1,
        11,
        -1,
        // Bar 8 (E7)
        10,
        -1,
        14,
        -1,
        10,
        10,
        10,
        -1
    };

    /** Original celebratory 8-step Hyrule-style victory chime resolving cleanly to A5 (A4-C5-D5-E5 - D5-E5-A5). */
    private static final int[] VICTORY_FANFARE = { 15, 18, 20, 22, -1, 20, 22, 27 };

    private static float currentGain = 0.0F;

    private static int tickAccumulator = 0;

    private static int stepIndex = 0;

    private static int trackedKohgaId = -1;

    private static int fanfareStep = -1;

    private static int fanfareTicks = 0;

    private KohgaMusicController() {}

    public static void initClient() {
        ClientTickEvent.CLIENT_POST.register(KohgaMusicController::onClientTick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> reset());
    }

    public static void reset() {
        currentGain = 0.0F;
        tickAccumulator = 0;
        stepIndex = 0;
        trackedKohgaId = -1;
        fanfareStep = -1;
        fanfareTicks = 0;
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
        boolean enabled = cfg == null || cfg.kohgaBossMusic;
        if (!enabled) {
            currentGain = Mth.approach(currentGain, 0.0F, 0.06F);
            return;
        }

        // Play celebratory Note Block victory chime right after Master Kohga is defeated!
        if (fanfareStep >= 0) {
            tickVictoryFanfare(mc);
            return;
        }

        Player player = mc.player;
        List<MasterKohga> nearby = mc.level.getEntitiesOfClass(
            MasterKohga.class,
            player.getBoundingBox().inflate(MUSIC_RADIUS)
        );

        MasterKohga activeBoss = null;
        double bestDistSq = Double.MAX_VALUE;
        boolean trackedDied = false;
        for (MasterKohga kohga : nearby) {
            if (kohga.getId() == trackedKohgaId && (!kohga.isAlive() || kohga.getHealth() <= 0.0F)) {
                trackedDied = true;
            }
            if (kohga.isAlive() && kohga.getBossState() != MasterKohga.STATE_IDLE) {
                double d = player.distanceToSqr(kohga);
                if (d < bestDistSq) {
                    bestDistSq = d;
                    activeBoss = kohga;
                }
            }
        }

        if (trackedDied && activeBoss == null) {
            trackedKohgaId = -1;
            currentGain = 0.0F;
            fanfareStep = 0;
            fanfareTicks = 0;
            mc.getMusicManager().stopPlaying();
            return;
        }

        float targetGain = 0.0F;
        int phase = 1;
        boolean comicBreak = false;
        if (activeBoss != null) {
            trackedKohgaId = activeBoss.getId();
            phase = activeBoss.getPhase();
            int state = activeBoss.getBossState();
            comicBreak = (state == MasterKohga.STATE_STUNNED || state == MasterKohga.STATE_BANANA_BAIT);

            double dist = Math.sqrt(bestDistSq);
            double fullZone = MUSIC_RADIUS * 0.62D;
            if (dist <= fullZone) {
                targetGain = 1.0F;
            } else {
                float frac = (float) ((MUSIC_RADIUS - dist) / Math.max(1.0D, MUSIC_RADIUS - fullZone));
                targetGain = 0.5F - 0.5F * Mth.cos(Mth.clamp(frac, 0.0F, 1.0F) * Mth.PI);
            }
        }

        float fadeStep = targetGain > currentGain ? 0.06F : 0.03F;
        currentGain = Mth.approach(currentGain, targetGain, fadeStep);

        if (currentGain <= 0.015F) {
            if (targetGain <= 0.001F) {
                stepIndex = 0;
                tickAccumulator = 0;
                trackedKohgaId = -1;
            }
            return;
        }

        mc.getMusicManager().stopPlaying();

        // Phase 3 ("The Big One!") speeds up from 3 ticks/step (100 BPM) to urgent 2 ticks/step (150 BPM)!
        int ticksPerStep = (!comicBreak && phase >= 3) ? 2 : 3;
        if (tickAccumulator == 0) {
            playStep(mc, stepIndex, currentGain, phase, comicBreak);
            stepIndex = (stepIndex + 1) % LEAD_MELODY.length;
        }
        tickAccumulator = (tickAccumulator + 1) % ticksPerStep;
    }

    private static void playStep(Minecraft mc, int step, float gain, int phase, boolean comicBreak) {
        int bar = step / 8;
        int beatStep = step % 8;
        boolean isChorus = bar >= 4;
        int lead = LEAD_MELODY[step];
        int riff = SHAMISEN_RIFF[step];
        int bass = BASS_LINE[step];

        // 1. Goofy comic stagger mode while Kohga is dizzy-stunned or distracted by Mighty Bananas!
        if (comicBreak) {
            if (bass >= 0) {
                playNote(mc, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), bass, 0.55F * gain);
                playNote(mc, SoundEvents.NOTE_BLOCK_BASS.value(), bass, 0.62F * gain);
            }
            if (lead >= 0 && (beatStep % 2 == 0)) {
                playNote(mc, SoundEvents.NOTE_BLOCK_BANJO.value(), lead, 0.52F * gain);
            }
            if (beatStep == 2 || beatStep == 6) {
                playNote(mc, SoundEvents.NOTE_BLOCK_COW_BELL.value(), (step % 16 < 8) ? 15 : 17, 0.34F * gain);
            }
            return;
        }

        // 2. Plucked Shamisen (Banjo) rhythmic engine
        if (riff >= 0) {
            float riffVol = (beatStep % 2 == 0 ? 0.56F : 0.38F) * gain;
            playNote(mc, SoundEvents.NOTE_BLOCK_BANJO.value(), riff, riffVol);
        }

        // 3. Lead Ninja Melody (Shamisen Banjo + soaring Shinobue Flute in Chorus & Phase 2+)
        if (lead >= 0) {
            playNote(mc, SoundEvents.NOTE_BLOCK_BANJO.value(), lead, 0.78F * gain);
            if (isChorus || phase >= 2) {
                int fluteClick = Math.max(0, lead - 12);
                playNote(mc, SoundEvents.NOTE_BLOCK_FLUTE.value(), fluteClick, (isChorus ? 0.52F : 0.36F) * gain);
            }
            // Phase 3 urgency sparkle: crisp Pling/Bell double on downbeats & chorus peaks!
            if (phase >= 3 && (beatStep % 2 == 0 || isChorus)) {
                playNote(mc, SoundEvents.NOTE_BLOCK_PLING.value(), lead, 0.42F * gain);
            }
        }

        // 4. Bouncy Master Kohga Bassline (Bass + cheeky Didgeridoo swagger on bar downbeats)
        if (bass >= 0) {
            float bassVol = (beatStep == 0 ? 0.88F : 0.68F) * gain;
            playNote(mc, SoundEvents.NOTE_BLOCK_BASS.value(), bass, bassVol);
            if (beatStep == 0 || (isChorus && beatStep == 4)) {
                playNote(mc, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), bass, 0.44F * gain);
            }
        }

        // 5. Taiko War Drum & Kabuki Clapper Percussion Groove
        if (beatStep == 0 || beatStep == 4) {
            playNote(mc, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), beatStep == 0 ? 6 : 8, 0.86F * gain);
        } else if (beatStep == 3 && (isChorus || phase >= 2)) {
            playNote(mc, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 9, 0.62F * gain);
        }

        if (beatStep == 2 || beatStep == 6) {
            playNote(mc, SoundEvents.NOTE_BLOCK_SNARE.value(), beatStep == 2 ? 14 : 16, 0.62F * gain);
            if (isChorus || phase >= 3) {
                playNote(mc, SoundEvents.NOTE_BLOCK_COW_BELL.value(), beatStep == 2 ? 15 : 18, 0.28F * gain);
            }
        } else if (beatStep == 5 || (beatStep == 7 && (bar == 3 || bar == 7))) {
            playNote(
                mc,
                (bar == 3 || bar == 7) ? SoundEvents.NOTE_BLOCK_SNARE.value() : SoundEvents.NOTE_BLOCK_HAT.value(),
                18,
                0.44F * gain
            );
        }
    }

    private static void tickVictoryFanfare(Minecraft mc) {
        if (fanfareTicks % 3 == 0) {
            if (fanfareStep >= VICTORY_FANFARE.length) {
                fanfareStep = -1;
                fanfareTicks = 0;
                return;
            }
            int note = VICTORY_FANFARE[fanfareStep];
            if (note >= 0) {
                int harpClick = note > 24 ? (note - 12) : note;
                playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), harpClick, 0.85F);
                playNote(mc, SoundEvents.NOTE_BLOCK_FLUTE.value(), Mth.clamp(note - 12, 0, 24), 0.65F);
                if (fanfareStep == VICTORY_FANFARE.length - 1) {
                    // Shimmering tonic A octave + 5th chord (A2 + A4 + E5 + A5)
                    playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), 22, 0.55F);
                    playNote(mc, SoundEvents.NOTE_BLOCK_BELL.value(), 3, 0.78F);
                    playNote(mc, SoundEvents.NOTE_BLOCK_CHIME.value(), 3, 0.58F);
                    playNote(mc, SoundEvents.NOTE_BLOCK_BASS.value(), 15, 0.82F);
                }
            }
            fanfareStep++;
        }
        fanfareTicks++;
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
}
