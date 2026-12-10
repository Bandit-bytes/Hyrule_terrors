package net.bandit.hyrule_terrors.block.entity;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.FairyEntity;
import net.bandit.hyrule_terrors.entity.mobs.FairyVariant;
import net.bandit.hyrule_terrors.fairy.GreatFairyMusicBridge;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Powers the Great Fairy Fountain sanctuary: emits gentle fairy sparkles, drives proximity note-block fountain music on
 * the client, grants soothing spring regeneration, and periodically spawns catchable Fairies around the blossom pool.
 */
public class GreatFairyFountainBlockEntity extends BlockEntity {

    private int fairySpawnCooldown = 40;

    public GreatFairyFountainBlockEntity(BlockPos pos, BlockState state) {
        super(BlockRegistry.GREAT_FAIRY_FOUNTAIN_BE.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, GreatFairyFountainBlockEntity be) {
        GreatFairyMusicBridge.notifyNearbyFountain(pos);

        RandomSource rng = level.random;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.95D;
        double cz = pos.getZ() + 0.5D;

        if (level.getGameTime() % 3L == 0L) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double rad = 0.6D + rng.nextDouble() * 5.6D;
            level.addParticle(
                ParticleTypes.END_ROD,
                cx + Math.cos(ang) * rad,
                cy + rng.nextDouble() * 2.2D,
                cz + Math.sin(ang) * rad,
                (rng.nextDouble() - 0.5D) * 0.01D,
                0.025D + rng.nextDouble() * 0.025D,
                (rng.nextDouble() - 0.5D) * 0.01D
            );
        }
        if (level.getGameTime() % 6L == 0L) {
            level.addParticle(
                ParticleTypes.CHERRY_LEAVES,
                cx + (rng.nextDouble() - 0.5D) * 8.0D,
                cy + 3.2D + rng.nextDouble() * 2.2D,
                cz + (rng.nextDouble() - 0.5D) * 8.0D,
                0.0D,
                -0.02D,
                0.0D
            );
        }
        if (level.getGameTime() % 9L == 0L) {
            level.addParticle(
                ParticleTypes.ENCHANT,
                cx + (rng.nextDouble() - 0.5D) * 1.6D,
                cy + 0.6D,
                cz + (rng.nextDouble() - 0.5D) * 1.6D,
                0.0D,
                0.04D,
                0.0D
            );
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GreatFairyFountainBlockEntity be) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;

        // 1. Healing spring aura every second
        if (level.getGameTime() % 20L == 0L && (cfg == null || cfg.greatFairyHealingSpring)) {
            AABB sanctuary = new AABB(pos).inflate(11.0D, 5.0D, 11.0D);
            List<Player> players = level.getEntitiesOfClass(
                Player.class,
                sanctuary,
                p -> p.isAlive() && !p.isSpectator()
            );
            for (Player player : players) {
                if (player.isInWater() || player.blockPosition().closerThan(pos, 7.5D)) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
                }
            }
        }

        // 2. Spawn & gently replenish catchable BotW Fairies around the fountain!
        if (cfg != null && !cfg.fairySpawningAtFountains) {
            return;
        }
        if (be.fairySpawnCooldown > 0) {
            be.fairySpawnCooldown--;
            return;
        }
        if (!(level instanceof ServerLevel sl)) {
            return;
        }

        // Only maintain fairies while a player is within 36 blocks
        Player nearbyPlayer = sl.getNearestPlayer(
            pos.getX() + 0.5D,
            pos.getY() + 1.0D,
            pos.getZ() + 0.5D,
            36.0D,
            false
        );
        if (nearbyPlayer == null) {
            be.fairySpawnCooldown = 100;
            return;
        }

        int maxFairies = cfg != null ? Math.max(1, cfg.fairyMaxPerFountain) : 4;
        AABB fairyZone = new AABB(pos).inflate(14.0D, 8.0D, 14.0D);
        int currentCount = sl.getEntitiesOfClass(FairyEntity.class, fairyZone, FairyEntity::isAlive).size();
        if (currentCount >= maxFairies) {
            be.fairySpawnCooldown = 400;
            return;
        }

        // Greet a freshly discovered empty fountain with up to 3 fairies right away, then replenish 1 every ~30s
        int toSpawn = currentCount == 0 ? Math.min(3, maxFairies) : 1;
        RandomSource rng = sl.random;
        for (int i = 0; i < toSpawn; i++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double rad = 1.8D + rng.nextDouble() * 3.8D;
            double fx = pos.getX() + 0.5D + Math.cos(ang) * rad;
            double fy = pos.getY() + 1.2D + rng.nextDouble() * 2.2D;
            double fz = pos.getZ() + 0.5D + Math.sin(ang) * rad;
            FairyEntity fairy = EntityRegistry.FAIRY.get().create(sl);
            if (fairy != null) {
                FairyVariant variant = (currentCount == 0 && i == 0)
                    ? FairyVariant.PINK
                    : FairyVariant.randomWeighted(rng);
                fairy.setVariant(variant);
                fairy.moveTo(fx, fy, fz, rng.nextFloat() * 360.0F, 0.0F);
                fairy.setHomePos(pos);
                sl.addFreshEntity(fairy);
                sl.sendParticles(variant.dustParticle(1.0F), fx, fy + 0.2D, fz, 10, 0.25D, 0.25D, 0.25D, 0.03D);
                sl.sendParticles(ParticleTypes.END_ROD, fx, fy + 0.2D, fz, 8, 0.25D, 0.25D, 0.25D, 0.04D);
            }
        }
        be.fairySpawnCooldown = 600; // 30 seconds between replenishments
    }
}
