package net.bandit.hyrule_terrors.entity.mobs;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class MaliceGuardian extends GuardianStalker {

    private static final DustParticleOptions MALICE_EMBER_DUST = new DustParticleOptions(
        new Vector3f(0.95F, 0.14F, 0.18F),
        1.25F
    );

    public MaliceGuardian(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        double maxHp = cfg != null ? cfg.maliceGuardianHealth : 440.0D;
        double armor = cfg != null ? cfg.maliceGuardianArmor : 16.0D;
        double speed = cfg != null ? cfg.maliceGuardianMovementSpeed : 0.36D;
        return Monster.createMobAttributes()
            .add(Attributes.MAX_HEALTH, maxHp)
            .add(Attributes.ATTACK_DAMAGE, 16.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.98D)
            .add(Attributes.ARMOR, armor)
            .add(Attributes.ARMOR_TOUGHNESS, 10.0D)
            .add(Attributes.FOLLOW_RANGE, 56.0D)
            .add(Attributes.STEP_HEIGHT, 2.2D)
            .add(Attributes.MOVEMENT_SPEED, speed);
    }

    @Override
    protected BossEvent.BossBarColor getBossBarColor() {
        return BossEvent.BossBarColor.RED;
    }

    @Override
    protected int getConfiguredXpReward() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.maliceGuardianXpReward : 180;
    }

    @Override
    protected float getConfiguredLegHealth() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.maliceGuardianLegHealth : 44.0F;
    }

    @Override
    protected double getConfiguredBaseSpeed() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.maliceGuardianMovementSpeed : 0.36D;
    }

    @Override
    public int getMaxLockTicks() {
        return HyruleTerrorsMod.config != null ? Math.max(10, HyruleTerrorsMod.config.maliceGuardianLockOnTicks) : 20;
    }

    @Override
    protected float getConfiguredLaserSpeed() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.maliceGuardianLaserSpeed : 2.85F;
    }

    @Override
    protected int getConfiguredLaserCooldown() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.maliceGuardianLaserCooldownTicks : 20;
    }

    @Override
    protected boolean shouldShowBossBar() {
        return HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.maliceGuardianShowBossBar;
    }

    @Override
    protected boolean shouldSpawnDormant() {
        return HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.maliceGuardianSpawnsDormant;
    }

    @Override
    protected String getBossTitleKey() {
        return "title.hyrule_terrors.malice_guardian";
    }

    @Override
    protected String getBossSubtitleKey() {
        return "title.hyrule_terrors.malice_guardian.subtitle";
    }

    @Override
    protected int getBossTitleAccentRgb() {
        return 0xFF2B38;
    }

    @Override
    public boolean isMaliceVariant() {
        return true;
    }

    @Override
    protected float getAwakenSoundPitch() {
        return 0.78F;
    }

    @Override
    protected float getLaserSoundPitch() {
        return 0.80F;
    }

    @Override
    protected float getLockBeepPitchScale() {
        return 0.86F;
    }

    @Override
    protected void sanitizeHomeClearing(ServerLevel sl, BlockPos center) {}

    @Override
    protected void spawnAwakenParticles(ServerLevel serverLevel) {
        serverLevel.sendParticles(
            ParticleTypes.FLAME,
            this.getX(),
            this.getY() + 3.0D,
            this.getZ(),
            42,
            1.9D,
            1.5D,
            1.9D,
            0.14D
        );
        serverLevel.sendParticles(
            ParticleTypes.CRIMSON_SPORE,
            this.getX(),
            this.getY() + 2.4D,
            this.getZ(),
            48,
            2.4D,
            1.6D,
            2.4D,
            0.08D
        );
        serverLevel.sendParticles(
            ParticleTypes.LAVA,
            this.getX(),
            this.getY() + 2.2D,
            this.getZ(),
            16,
            1.6D,
            1.2D,
            1.6D,
            0.12D
        );
        serverLevel.sendParticles(
            ParticleTypes.LARGE_SMOKE,
            this.getX(),
            this.getY() + 0.8D,
            this.getZ(),
            26,
            2.2D,
            0.6D,
            2.2D,
            0.05D
        );
    }

    @Override
    protected void spawnLaserMuzzleParticles(ServerLevel serverLevel, Vec3 eye) {
        serverLevel.sendParticles(
            ParticleTypes.FLAME,
            eye.x,
            eye.y,
            eye.z,
            32,
            0.48D,
            0.48D,
            0.48D,
            0.16D
        );
        serverLevel.sendParticles(
            ParticleTypes.LAVA,
            eye.x,
            eye.y,
            eye.z,
            10,
            0.35D,
            0.35D,
            0.35D,
            0.12D
        );
        serverLevel.sendParticles(ParticleTypes.FLASH, eye.x, eye.y, eye.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void spawnClientAmbientParticles() {
        int state = getGuardianState();

        int emberInterval = state == STATE_DORMANT ? 8 : 3;
        if (this.tickCount % emberInterval == 0) {
            double angle = this.random.nextDouble() * Mth.TWO_PI;
            double radius = 1.1D + this.random.nextDouble() * 1.4D;
            double px = this.getX() + Math.cos(angle) * radius;
            double py = this.getY() + (state == STATE_DORMANT ? 0.8D : 1.6D) + this.random.nextDouble() * 2.8D;
            double pz = this.getZ() + Math.sin(angle) * radius;

            this.level().addParticle(MALICE_EMBER_DUST, px, py, pz, 0.0D, 0.03D, 0.0D);
            if (this.random.nextFloat() < 0.55F) {
                this.level().addParticle(ParticleTypes.ASH, px, py + 0.4D, pz, 0.0D, 0.02D, 0.0D);
            }
            if (state != STATE_DORMANT && this.random.nextFloat() < 0.45F) {
                this.level().addParticle(ParticleTypes.FLAME, px, py, pz, 0.0D, 0.04D, 0.0D);
            }
        }

        int missing = (~getLegMask()) & ALL_LEGS_MASK;
        if (missing != 0 && this.tickCount % 5 == 0) {
            for (int i = 0; i < 6; i++) {
                if ((missing & (1 << i)) != 0 && this.random.nextFloat() < 0.50F) {
                    float yawRad = (this.yBodyRot + getLegAngleDeg(i)) * Mth.DEG_TO_RAD;
                    double sx = this.getX() - Mth.sin(yawRad) * 1.80D;
                    double sy = Math.max(this.getY() + 0.35D, this.getY() + 2.05D + getClientBodyDropWorld());
                    double sz = this.getZ() + Mth.cos(yawRad) * 1.80D;
                    this.level().addParticle(ParticleTypes.SMOKE, sx, sy, sz, 0.0D, 0.045D, 0.0D);
                    if (this.random.nextFloat() < 0.45F) {
                        this.level().addParticle(ParticleTypes.FLAME, sx, sy, sz, 0.0D, 0.06D, 0.0D);
                    }
                }
            }
        }

        if (state == STATE_TARGET_LOCK && getLockProgress() > 0.30F && this.tickCount % 2 == 0) {
            Vec3 eye = getLaserEyePos(1.0F);
            this.level()
                .addParticle(
                    getLockProgress() > 0.75F ? ParticleTypes.LAVA : ParticleTypes.FLAME,
                    eye.x + (this.random.nextDouble() - 0.5D) * 0.85D,
                    eye.y + (this.random.nextDouble() - 0.5D) * 0.85D,
                    eye.z + (this.random.nextDouble() - 0.5D) * 0.85D,
                    0.0D,
                    0.03D,
                    0.0D
                );
            this.level()
                .addParticle(
                    MALICE_EMBER_DUST,
                    eye.x + (this.random.nextDouble() - 0.5D) * 0.65D,
                    eye.y + (this.random.nextDouble() - 0.5D) * 0.65D,
                    eye.z + (this.random.nextDouble() - 0.5D) * 0.65D,
                    0.0D,
                    0.02D,
                    0.0D
                );
        }
    }
}
