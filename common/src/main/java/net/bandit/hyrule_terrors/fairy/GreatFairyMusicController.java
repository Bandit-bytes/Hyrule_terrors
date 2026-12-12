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

public final class GreatFairyMusicController {

    private static final int TICKS_PER_STEP = 4;

    private static final int[] MELODY_ARP = {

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

    private static final int[] BASS_BEATS = {

        13,
        20,
        13,
        16,

        11,
        18,
        11,
        15,

        10,
        16,
        10,
        13,

        8,
        15,
        8,
        11,

        4,
        11,
        16,
        20,

        3,
        10,
        15,
        18,

        13,
        16,
        10,
        13,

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

        float harpVol = (isBeat ? 0.72F : 0.48F) * gain;
        if (note <= 24) {
            playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), note, harpVol);
        } else {
            int highClick = note - 24;
            playNote(mc, SoundEvents.NOTE_BLOCK_BELL.value(), highClick, 0.62F * gain);
            playNote(mc, SoundEvents.NOTE_BLOCK_HARP.value(), note - 12, 0.34F * gain);
        }

        if (isBeat) {
            int beatIndex = step / 4;
            int bassNote = BASS_BEATS[beatIndex];
            float bassVol = (isBarStart ? 0.94F : (isHalfBar ? 0.80F : 0.66F)) * gain;
            playNote(mc, SoundEvents.NOTE_BLOCK_BASS.value(), bassNote, bassVol);

            int fluteNote = note - 12;
            if (fluteNote >= 0 && fluteNote <= 24) {
                float fluteVol = (note > 24 ? 0.40F : 0.28F) * gain;
                playNote(mc, SoundEvents.NOTE_BLOCK_FLUTE.value(), fluteNote, fluteVol);
            }

            if (isBarStart && note >= 24) {
                playNote(mc, SoundEvents.NOTE_BLOCK_CHIME.value(), note - 24, 0.30F * gain);
            } else if (isHalfBar && note >= 12) {
                int sparkle = note >= 24 ? (note - 24) : (note - 12);
                playNote(mc, SoundEvents.NOTE_BLOCK_CHIME.value(), sparkle, 0.20F * gain);
            }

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
