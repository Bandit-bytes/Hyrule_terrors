package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Piercing horizontal crimson wind-slash crescent unleashed by the Yiga Blademaster's Windcleaver katana. Slices
 * cleanly through multiple enemies across a wide arc and gains gold-crimson empowerment when fired while wearing
 * Kohga's Mask.
 */
public class WindSlashEntity extends Entity {

    private static final int MAX_LIFETIME = 14;

    private static final DustParticleOptions CRIMSON_WIND = new DustParticleOptions(
        new Vector3f(0.92F, 0.16F, 0.22F),
        1.15F
    );

    private static final DustParticleOptions GOLD_WIND = new DustParticleOptions(
        new Vector3f(1.0F, 0.78F, 0.24F),
        1.25F
    );

    private static final EntityDataAccessor<Boolean> DATA_EMPOWERED = SynchedEntityData.defineId(
        WindSlashEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Float> DATA_YAW = SynchedEntityData.defineId(
        WindSlashEntity.class,
        EntityDataSerializers.FLOAT
    );

    private static final EntityDataAccessor<Float> DATA_PITCH = SynchedEntityData.defineId(
        WindSlashEntity.class,
        EntityDataSerializers.FLOAT
    );

    @Nullable
    private UUID ownerUuid;

    private float damage = 9.0F;

    private final Set<UUID> hitEntities = new HashSet<>();

    public WindSlashEntity(EntityType<? extends WindSlashEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public WindSlashEntity(Level level, LivingEntity owner, boolean empowered, float damage) {
        this(EntityRegistry.WIND_SLASH.get(), level);
        this.ownerUuid = owner.getUUID();
        this.damage = damage;
        this.entityData.set(DATA_EMPOWERED, empowered);
        Vec3 look = owner.getLookAngle().normalize();
        Vec3 start = owner.getEyePosition().add(look.scale(1.1D)).subtract(0.0D, 0.18D, 0.0D);
        this.setPos(start.x, start.y, start.z);
        this.setDeltaMovement(look.scale(empowered ? 1.82D : 1.62D));
        float yaw = (float) (Mth.atan2(look.z, look.x) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) -(Mth.atan2(look.y, Math.hypot(look.x, look.z)) * (180.0D / Math.PI));
        this.entityData.set(DATA_YAW, yaw);
        this.entityData.set(DATA_PITCH, pitch);
        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_EMPOWERED, false);
        builder.define(DATA_YAW, 0.0F);
        builder.define(DATA_PITCH, 0.0F);
    }

    public boolean isEmpowered() {
        return this.entityData.get(DATA_EMPOWERED);
    }

    public float getSlashYaw() {
        return this.entityData.get(DATA_YAW);
    }

    public float getSlashPitch() {
        return this.entityData.get(DATA_PITCH);
    }

    public int getMaxLifetime() {
        return MAX_LIFETIME;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 vel = this.getDeltaMovement();
        Vec3 start = this.position();
        Vec3 end = start.add(vel);

        if (this.level().isClientSide) {
            this.setPos(end.x, end.y, end.z);
            this.level()
                .addParticle(
                    isEmpowered() ? GOLD_WIND : CRIMSON_WIND,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 1.4D,
                    this.getY() + 0.25D + (this.random.nextDouble() - 0.5D) * 0.3D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 1.4D,
                    0.0D,
                    0.02D,
                    0.0D
                );
            return;
        }

        if (this.tickCount > MAX_LIFETIME || vel.lengthSqr() < 1.0E-4D) {
            this.discard();
            return;
        }

        // Check block impact along center line so crescent stops cleanly on walls (zero block griefing!)
        HitResult blockHit = this.level()
            .clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

        LivingEntity owner = resolveOwner();
        AABB sliceBox = this.getBoundingBox().expandTowards(vel).inflate(0.55D, 0.35D, 0.55D);
        List<Entity> targets = this.level()
            .getEntities(
                this,
                sliceBox,
                e -> e.isAlive()
                    && (e instanceof LivingEntity || e instanceof KohgaBoulderEntity)
                    && (owner == null || e != owner)
                    && !this.hitEntities.contains(e.getUUID())
            );

        DamageSource src = owner instanceof Player p
            ? damageSources().playerAttack(p)
            : (owner != null ? damageSources().mobAttack(owner) : damageSources().magic());

        for (Entity victim : targets) {
            this.hitEntities.add(victim.getUUID());
            if (victim.hurt(src, this.damage)) {
                Vec3 push = vel.normalize();
                victim.push(push.x * 0.65D, 0.24D, push.z * 0.65D);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(
                        ParticleTypes.SWEEP_ATTACK,
                        victim.getX(),
                        victim.getY() + victim.getBbHeight() * 0.55D,
                        victim.getZ(),
                        1,
                        0.0D,
                        0.0D,
                        0.0D,
                        0.0D
                    );
                    sl.sendParticles(
                        isEmpowered() ? GOLD_WIND : CRIMSON_WIND,
                        victim.getX(),
                        victim.getY() + victim.getBbHeight() * 0.5D,
                        victim.getZ(),
                        10,
                        0.35D,
                        0.35D,
                        0.35D,
                        0.05D
                    );
                }
            }
        }

        if (blockHit.getType() != HitResult.Type.MISS) {
            if (this.level() instanceof ServerLevel sl) {
                Vec3 loc = blockHit.getLocation();
                sl.sendParticles(
                    isEmpowered() ? GOLD_WIND : CRIMSON_WIND,
                    loc.x,
                    loc.y,
                    loc.z,
                    12,
                    0.4D,
                    0.25D,
                    0.4D,
                    0.06D
                );
                sl.playSound(
                    null,
                    loc.x,
                    loc.y,
                    loc.z,
                    SoundEvents.WIND_CHARGE_BURST.value(),
                    SoundSource.PLAYERS,
                    0.45F,
                    1.45F
                );
            }
            this.discard();
            return;
        }

        this.setPos(end.x, end.y, end.z);
    }

    @Nullable
    private LivingEntity resolveOwner() {
        if (this.level() instanceof ServerLevel sl && this.ownerUuid != null) {
            Entity e = sl.getEntity(this.ownerUuid);
            if (e instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        if (tag.contains("Damage")) {
            this.damage = tag.getFloat("Damage");
        }
        this.entityData.set(DATA_EMPOWERED, tag.getBoolean("Empowered"));
        this.entityData.set(DATA_YAW, tag.getFloat("SlashYaw"));
        this.entityData.set(DATA_PITCH, tag.getFloat("SlashPitch"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        tag.putFloat("Damage", this.damage);
        tag.putBoolean("Empowered", isEmpowered());
        tag.putFloat("SlashYaw", getSlashYaw());
        tag.putFloat("SlashPitch", getSlashPitch());
    }
}
