package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

/**
 * Ground-tracking Yiga Earthwake seismic shockwave conjured by the Yiga Earthwake Scroll. Races across the terrain
 * toward its locked target (or forward aim), kicking up crimson talisman dust &amp; stone rumble before erupting in an
 * upward stone-and-crimson geyser that launches and damages nearby enemies (zero block griefing).
 */
public class EarthwakeWaveEntity extends Entity {

    private static final int MAX_TRAVEL_TICKS = 26;

    private static final DustParticleOptions CRIMSON_DUST = new DustParticleOptions(
        new Vector3f(0.92F, 0.14F, 0.18F),
        1.45F
    );

    private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(
        new Vector3f(1.0F, 0.78F, 0.24F),
        1.55F
    );

    private static final EntityDataAccessor<Boolean> DATA_EMPOWERED = SynchedEntityData.defineId(
        EarthwakeWaveEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Boolean> DATA_ERUPTING = SynchedEntityData.defineId(
        EarthwakeWaveEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    @Nullable
    private UUID ownerUuid;

    @Nullable
    private UUID targetUuid;

    private double dirX;

    private double dirZ;

    private float damage = 12.0F;

    private int eruptTicks = 0;

    public EarthwakeWaveEntity(EntityType<? extends EarthwakeWaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public EarthwakeWaveEntity(
        Level level,
        LivingEntity owner,
        @Nullable LivingEntity lockedTarget,
        boolean empowered,
        float damage
    ) {
        this(EntityRegistry.EARTHWAKE_WAVE.get(), level);
        this.ownerUuid = owner.getUUID();
        this.targetUuid = lockedTarget != null ? lockedTarget.getUUID() : null;
        this.damage = damage;
        this.entityData.set(DATA_EMPOWERED, empowered);

        Vec3 look = owner.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        if (flat.lengthSqr() < 1.0E-4D) {
            flat = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            flat = flat.normalize();
        }
        this.dirX = flat.x;
        this.dirZ = flat.z;
        double sx = owner.getX() + flat.x * 1.4D;
        double sz = owner.getZ() + flat.z * 1.4D;
        double sy = snapToSurface(sx, owner.getY(), sz);
        this.setPos(sx, sy, sz);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_EMPOWERED, false);
        builder.define(DATA_ERUPTING, false);
    }

    public boolean isEmpowered() {
        return this.entityData.get(DATA_EMPOWERED);
    }

    public boolean isErupting() {
        return this.entityData.get(DATA_ERUPTING);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }

        if (isErupting()) {
            this.eruptTicks++;
            if (this.eruptTicks == 1) {
                performEruption(sl);
            }
            if (this.eruptTicks >= 8) {
                this.discard();
            }
            return;
        }

        LivingEntity owner = resolveLiving(sl, this.ownerUuid);
        LivingEntity target = resolveLiving(sl, this.targetUuid);
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double dist = Math.hypot(dx, dz);
            if (dist <= 1.35D) {
                this.setPos(target.getX(), snapToSurface(target.getX(), target.getY(), target.getZ()), target.getZ());
                this.entityData.set(DATA_ERUPTING, true);
                return;
            }
            if (dist > 0.05D) {
                double ndx = dx / dist;
                double ndz = dz / dist;
                this.dirX = Mth.lerp(0.32D, this.dirX, ndx);
                this.dirZ = Mth.lerp(0.32D, this.dirZ, ndz);
                double len = Math.max(0.01D, Math.hypot(this.dirX, this.dirZ));
                this.dirX /= len;
                this.dirZ /= len;
            }
        }

        double speed = isEmpowered() ? 0.88D : 0.78D;
        double nx = this.getX() + this.dirX * speed;
        double nz = this.getZ() + this.dirZ * speed;
        double ny = snapToSurface(nx, this.getY(), nz);
        if (Math.abs(ny - this.getY()) > 3.5D) {
            // Cliff wall or deep chasm -> erupt right at the edge!
            this.entityData.set(DATA_ERUPTING, true);
            return;
        }
        this.setPos(nx, ny, nz);

        // Trailing stone chips + glowing Yiga crimson dust + seismic rumble!
        BlockState ground = sl.getBlockState(BlockPos.containing(nx, ny - 0.5D, nz));
        if (ground.isAir()) {
            ground = Blocks.RED_SANDSTONE.defaultBlockState();
        }
        sl.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, ground),
            nx,
            ny + 0.15D,
            nz,
            8,
            0.35D,
            0.15D,
            0.35D,
            0.14D
        );
        sl.sendParticles(isEmpowered() ? GOLD_DUST : CRIMSON_DUST, nx, ny + 0.25D, nz, 6, 0.4D, 0.12D, 0.4D, 0.03D);
        if (this.tickCount % 3 == 0) {
            sl.playSound(null, nx, ny, nz, SoundEvents.STONE_STEP, SoundSource.PLAYERS, 0.9F, 0.55F);
        }

        // Erupt automatically if we pass right under any hostile/living entity along the ground path!
        if (this.tickCount >= 2) {
            List<LivingEntity> underfoot = sl.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(nx - 1.15D, ny - 0.5D, nz - 1.15D, nx + 1.15D, ny + 2.2D, nz + 1.15D),
                e -> e.isAlive() && (owner == null || e != owner)
            );
            if (!underfoot.isEmpty()) {
                this.entityData.set(DATA_ERUPTING, true);
                return;
            }
        }

        if (this.tickCount >= MAX_TRAVEL_TICKS) {
            this.entityData.set(DATA_ERUPTING, true);
        }
    }

    private void performEruption(ServerLevel sl) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        BlockState ground = sl.getBlockState(BlockPos.containing(x, y - 0.5D, z));
        if (ground.isAir()) {
            ground = Blocks.RED_SANDSTONE.defaultBlockState();
        }

        // Towering roaring stone-and-crimson Earthwake geyser burst!
        sl.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, ground),
            x,
            y + 1.1D,
            z,
            46,
            0.65D,
            1.35D,
            0.65D,
            0.28D
        );
        sl.sendParticles(isEmpowered() ? GOLD_DUST : CRIMSON_DUST, x, y + 1.4D, z, 28, 0.65D, 1.25D, 0.65D, 0.08D);
        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.5D, z, 10, 0.55D, 0.35D, 0.55D, 0.04D);

        sl.playSound(null, x, y, z, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.PLAYERS, 1.45F, 0.55F);
        sl.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.8F, 1.15F);

        LivingEntity owner = resolveLiving(sl, this.ownerUuid);
        DamageSource src = owner instanceof Player p
            ? damageSources().playerAttack(p)
            : (owner != null ? damageSources().mobAttack(owner) : damageSources().magic());

        double radius = isEmpowered() ? 2.65D : 2.25D;
        AABB hitBox = new AABB(x - radius, y - 0.8D, z - radius, x + radius, y + 3.4D, z + radius);
        List<LivingEntity> victims = sl.getEntitiesOfClass(
            LivingEntity.class,
            hitBox,
            e -> e.isAlive() && (owner == null || e != owner)
        );
        for (LivingEntity victim : victims) {
            if (victim.hurt(src, this.damage)) {
                victim.push(0.0D, isEmpowered() ? 0.96D : 0.82D, 0.0D);
                victim.hurtMarked = true;
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            }
        }
    }

    private double snapToSurface(double x, double refY, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int topY = Math.min(this.level().getMaxBuildHeight() - 2, Mth.floor(refY) + 3);
        int minY = Math.max(this.level().getMinBuildHeight() + 1, Mth.floor(refY) - 4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(bx, topY, bz);
        for (int y = topY; y >= minY; y--) {
            cursor.setY(y);
            if (this.level().getBlockState(cursor).isSolid() && !this.level().getBlockState(cursor.above()).isSolid()) {
                return y + 1.0D;
            }
        }
        return refY;
    }

    @Nullable
    private LivingEntity resolveLiving(ServerLevel sl, @Nullable UUID uuid) {
        if (uuid == null) {
            return null;
        }
        Entity e = sl.getEntity(uuid);
        return e instanceof LivingEntity living ? living : null;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        if (tag.hasUUID("Target")) {
            this.targetUuid = tag.getUUID("Target");
        }
        this.dirX = tag.getDouble("DirX");
        this.dirZ = tag.getDouble("DirZ");
        if (tag.contains("Damage")) {
            this.damage = tag.getFloat("Damage");
        }
        this.entityData.set(DATA_EMPOWERED, tag.getBoolean("Empowered"));
        this.entityData.set(DATA_ERUPTING, tag.getBoolean("Erupting"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        if (this.targetUuid != null) {
            tag.putUUID("Target", this.targetUuid);
        }
        tag.putDouble("DirX", this.dirX);
        tag.putDouble("DirZ", this.dirZ);
        tag.putFloat("Damage", this.damage);
        tag.putBoolean("Empowered", isEmpowered());
        tag.putBoolean("Erupting", isErupting());
    }
}
