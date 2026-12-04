package net.bandit.hyrule_terrors.bloodmoon;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Client-side Blood Moon visual controller. Smoothly ramps crimson sky/moon/fog intensity and spawns drifting crimson
 * ash & ember particles around the player outdoors.
 */
public final class BloodMoonClientState {

    private static boolean active = false;

    private static float intensity = 0.0F;

    private BloodMoonClientState() {}

    public static void registerNetworking() {
        NetworkManager.registerReceiver(
            NetworkManager.Side.S2C,
            BloodMoonSyncPacket.TYPE,
            BloodMoonSyncPacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> active = packet.active())
        );
    }

    public static void initClient() {
        ClientTickEvent.CLIENT_POST.register(BloodMoonClientState::onClientTick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> reset());
    }

    public static void reset() {
        active = false;
        intensity = 0.0F;
    }

    public static boolean isActive() {
        return active;
    }

    /** Returns smooth Blood Moon visual intensity in [0, 1], or 0 when visuals are disabled in config. */
    public static float getIntensity() {
        if (HyruleTerrorsMod.config != null && !HyruleTerrorsMod.config.bloodMoonVisuals) {
            return 0.0F;
        }
        return intensity;
    }

    private static void onClientTick(Minecraft mc) {
        ClientLevel level = mc.level;
        Player player = mc.player;
        if (level == null || player == null || !level.dimension().equals(Level.OVERWORLD)) {
            intensity = Math.max(0.0F, intensity - 0.05F);
            if (level == null) {
                active = false;
            }
            return;
        }

        boolean visualsEnabled = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.bloodMoonVisuals;
        float target = (active && visualsEnabled) ? 1.0F : 0.0F;
        intensity = Mth.approach(intensity, target, 0.015F);

        // Drifting crimson embers & ash outdoors during Blood Moon!
        if (intensity > 0.2F && !mc.isPaused() && level.canSeeSky(player.blockPosition().above())) {
            RandomSource rng = level.random;
            int count = intensity > 0.7F ? 4 : 2;
            for (int i = 0; i < count; i++) {
                double px = player.getX() + (rng.nextDouble() - 0.5D) * 28.0D;
                double py = player.getY() + rng.nextDouble() * 11.0D - 1.0D;
                double pz = player.getZ() + (rng.nextDouble() - 0.5D) * 28.0D;
                level.addParticle(
                    rng.nextFloat() < 0.65F ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.ASH,
                    px,
                    py,
                    pz,
                    (rng.nextDouble() - 0.5D) * 0.02D,
                    0.035D + rng.nextDouble() * 0.04D,
                    (rng.nextDouble() - 0.5D) * 0.02D
                );
            }
        }
    }
}
