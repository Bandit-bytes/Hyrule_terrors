package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

/**
 * Telekinetic spiked stone boulder (Phases 1-2) and giant spiked iron ball ("The Big One!", Phase 3) conjured by Master
 * Kohga.
 * <ul>
 * <li>Hovering/orbiting boulders can be shot or struck to drop straight onto Kohga's head for a comic self-bonk
 * stun.</li>
 * <li>Thrown and rolling boulders can be deflected back into Kohga with a shield block or well-timed strike.</li>
 * <li>Phase 3's giant iron ball rolls along the arena floor and can also be kited right back into Master Kohga.</li>
 * </ul>
 */
public class KohgaBoulderEntity extends Entity {

    public static final int MODE_HOVER = 0;

    public static final int MODE_ORBIT = 1;

    public static final int MODE_FALL_ON_KOHGA = 2;

    public static final int MODE_THROWN = 3;

    public static final int MODE_ROLLING = 4;

    public static final int MODE_REFLECTED = 5;

    private static final DustParticleOptions YIGA_CRIMSON_DUST = new DustParticleOptions(
        new Vector3f(0.92F, 0.14F, 0.16F),
        1.35F
    );

    private static final DustParticleOptions REFLECT_GOLD_DUST = new DustParticleOptions(
        new Vector3f(1.0F, 0.82F, 0.22F),
        1.5F
    );

    private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(
        KohgaBoulderEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_OWNER_ID = SynchedEntityData.defineId(
        KohgaBoulderEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Boolean> DATA_IRON = SynchedEntityData.defineId(
        KohgaBoulderEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    @Nullable
    private UUID ownerUuid;

    @Nullable
    private MasterKohga cachedOwner;

    @Nullable
    private UUID reflectorUuid;

    private int modeTicks;

    private float orbitAngle;

    private float orbitRadius = 3.2F;

    private float hoverHeight = 3.2F;

    private float orbitSpeed = 0.11F;

    private float damage = 11.0F;

    private int rollingHitsRemaining = 2;

    private int playerHitCooldown = 0;

    public KohgaBoulderEntity(EntityType<? extends KohgaBoulderEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = false;
        this.entityData.set(DATA_IRON, type == EntityRegistry.KOHGA_IRON_BOULDER.get());
    }

    public static KohgaBoulderEntity createStone(Level level, MasterKohga owner, float damage) {
        KohgaBoulderEntity boulder = new KohgaBoulderEntity(EntityRegistry.KOHGA_SPIKY_BOULDER.get(), level);
        boulder.setOwner(owner);
        boulder.entityData.set(DATA_IRON, false);
        boulder.damage = damage;
        boulder.setMode(MODE_HOVER);
        boulder.hoverHeight = 3.35F;
        boulder.setPos(owner.getX(), owner.getY() + boulder.hoverHeight, owner.getZ());
        return boulder;
    }

    public static KohgaBoulderEntity createIron(Level level, MasterKohga owner, float damage) {
        KohgaBoulderEntity boulder = new KohgaBoulderEntity(EntityRegistry.KOHGA_IRON_BOULDER.get(), level);
        boulder.setOwner(owner);
        boulder.entityData.set(DATA_IRON, true);
        boulder.damage = damage;
        boulder.setMode(MODE_HOVER);
        boulder.hoverHeight = 3.6F;
        boulder.setPos(owner.getX(), owner.getY() + boulder.hoverHeight, owner.getZ());
        return boulder;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_MODE, MODE_HOVER);
        builder.define(DATA_OWNER_ID, -1);
        builder.define(DATA_IRON, false);
    }

    public int getMode() {
        return this.entityData.get(DATA_MODE);
    }

    public void setMode(int mode) {
        this.entityData.set(DATA_MODE, mode);
        this.modeTicks = 0;
        this.noPhysics = (mode == MODE_HOVER || mode == MODE_ORBIT || mode == MODE_FALL_ON_KOHGA);
    }

    public boolean isIron() {
        return this.entityData.get(DATA_IRON);
    }

    public int getOwnerEntityId() {
        return this.entityData.get(DATA_OWNER_ID);
    }

    public void setOwner(@Nullable MasterKohga owner) {
        this.cachedOwner = owner;
        this.ownerUuid = owner != null ? owner.getUUID() : null;
        this.entityData.set(DATA_OWNER_ID, owner != null ? owner.getId() : -1);
    }

    @Nullable
    public MasterKohga getOwnerEntity() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        }
        if (this.level() instanceof ServerLevel sl && this.ownerUuid != null) {
            Entity found = sl.getEntity(this.ownerUuid);
            if (found instanceof MasterKohga kohga) {
                this.cachedOwner = kohga;
                this.entityData.set(DATA_OWNER_ID, kohga.getId());
                return kohga;
            }
        }
        int id = getOwnerEntityId();
        if (id >= 0 && this.level().getEntity(id) instanceof MasterKohga kohga) {
            this.cachedOwner = kohga;
            return kohga;
        }
        return null;
    }

    public void configureOrbit(float startAngle, float radius, float heightOffset, float angularSpeed) {
        this.orbitAngle = startAngle;
        this.orbitRadius = radius;
        this.hoverHeight = heightOffset;
        this.orbitSpeed = angularSpeed;
        setMode(MODE_ORBIT);
    }

    public void setHoverHeight(float heightOffset) {
        this.hoverHeight = heightOffset;
    }

    public void launchToward(Vec3 targetPos, double speed) {
        Vec3 start = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
        Vec3 delta = targetPos.subtract(start);
        double horizDist = Math.hypot(delta.x, delta.z);
        // Subtle upward lob compensation so fast stone boulders feel crisp and threatening across the 25x25 arena
        double arcBoost = Math.min(0.28D, horizDist * 0.015D);
        Vec3 dir = delta.lengthSqr() > 1.0E-4D ? delta.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        this.setDeltaMovement(dir.x * speed, dir.y * speed + arcBoost, dir.z * speed);
        setMode(MODE_THROWN);
        this.level()
            .playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.RAVAGER_ATTACK,
                SoundSource.HOSTILE,
                1.2F,
                isIron() ? 0.55F : 0.85F
            );
    }

    public void startRollingToward(Vec3 targetPos, double speed) {
        Vec3 flat = new Vec3(targetPos.x - this.getX(), 0.0D, targetPos.z - this.getZ());
        Vec3 dir = flat.lengthSqr() > 1.0E-4D ? flat.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
        this.setDeltaMovement(dir.x * speed, -0.35D, dir.z * speed);
        setMode(MODE_ROLLING);
        this.level()
            .playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.IRON_GOLEM_REPAIR,
                SoundSource.HOSTILE,
                1.4F,
                0.52F
            );
    }

    public void triggerDropOnKohga(@Nullable Entity cause) {
        if (getMode() == MODE_FALL_ON_KOHGA || getMode() == MODE_REFLECTED) {
            return;
        }
        if (cause != null) {
            this.reflectorUuid = cause.getUUID();
        }
        setMode(MODE_FALL_ON_KOHGA);
        MasterKohga owner = getOwnerEntity();
        if (owner != null && owner.isAlive()) {
            // Pull hovering or orbiting boulders directly above Kohga's head before crashing down!
            Vec3 aboveHead = new Vec3(
                owner.getX(),
                Math.max(this.getY(), owner.getY() + owner.getBbHeight() + 1.1D),
                owner.getZ()
            );
            Vec3 pull = aboveHead.subtract(this.position());
            this.setDeltaMovement(pull.x * 0.35D, -0.52D, pull.z * 0.35D);
        } else {
            this.setDeltaMovement(0.0D, -0.55D, 0.0D);
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                ParticleTypes.CRIT,
                this.getX(),
                this.getY() + this.getBbHeight() * 0.5D,
                this.getZ(),
                14,
                0.45D,
                0.45D,
                0.45D,
                0.15D
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.CHAIN_BREAK,
                SoundSource.HOSTILE,
                1.2F,
                0.75F
            );
        }
    }

    public void reflectBack(@Nullable Entity reflector) {
        if (getMode() == MODE_REFLECTED) {
            return;
        }
        if (reflector != null) {
            this.reflectorUuid = reflector.getUUID();
        }
        setMode(MODE_REFLECTED);
        MasterKohga owner = getOwnerEntity();
        Vec3 aimDir;
        if (owner != null && owner.isAlive()) {
            Vec3 targetCenter = owner.position().add(0.0D, owner.getBbHeight() * 0.55D, 0.0D);
            Vec3 delta = targetCenter.subtract(this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D));
            aimDir = delta.lengthSqr() > 1.0E-4D ? delta.normalize() : new Vec3(0.0D, 0.1D, 1.0D);
        } else if (reflector != null) {
            aimDir = reflector.getLookAngle().normalize();
        } else {
            aimDir = this.getDeltaMovement().scale(-1.0D).normalize();
        }
        double speed = isIron() ? 1.15D : 1.45D;
        this.setDeltaMovement(aimDir.scale(speed));
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                REFLECT_GOLD_DUST,
                this.getX(),
                this.getY() + this.getBbHeight() * 0.5D,
                this.getZ(),
                22,
                0.55D,
                0.55D,
                0.55D,
                0.12D
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundRegistry.GUARDIAN_PARRY.get(),
                SoundSource.PLAYERS,
                1.15F,
                isIron() ? 0.8F : 1.1F
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.ANVIL_PLACE,
                SoundSource.PLAYERS,
                0.75F,
                1.35F
            );
        }
        if (owner != null && owner.isAlive()) {
            owner.onBoulderReflected();
        }
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public float getPickRadius() {
        return isIron() ? 0.45F : 0.35F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || this.isRemoved()) {
            return false;
        }
        Entity attacker = source.getEntity();
        MasterKohga owner = getOwnerEntity();
        if (attacker != null && attacker == owner) {
            return false;
        }
        int mode = getMode();
        if (mode == MODE_HOVER || mode == MODE_ORBIT) {
            // Hitting a hovering or orbiting boulder disrupts Kohga's concentration and drops it on his head!
            triggerDropOnKohga(attacker);
            return true;
        }
        if (mode == MODE_THROWN || mode == MODE_ROLLING) {
            // Melee swings, arrows, or Master Sword beams can bat thrown/rolling boulders right back into Kohga!
            reflectBack(attacker);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.modeTicks++;
        if (this.playerHitCooldown > 0) {
            this.playerHitCooldown--;
        }

        if (this.level().isClientSide) {
            spawnClientParticles();
            return;
        }

        int mode = getMode();
        MasterKohga owner = getOwnerEntity();

        switch (mode) {
            case MODE_HOVER -> tickHover(owner);
            case MODE_ORBIT -> tickOrbit(owner);
            case MODE_FALL_ON_KOHGA -> tickFallOnKohga(owner);
            case MODE_THROWN -> tickThrown(owner);
            case MODE_ROLLING -> tickRolling(owner);
            case MODE_REFLECTED -> tickReflected(owner);
            default -> shatter(false);
        }
    }

    private void tickHover(@Nullable MasterKohga owner) {
        if (owner == null || !owner.isAlive() || this.modeTicks > 240) {
            shatter(false);
            return;
        }
        double bob = Math.sin(this.tickCount * 0.16D) * 0.18D;
        double tx = owner.getX();
        double ty = owner.getY() + this.hoverHeight + bob;
        double tz = owner.getZ();
        this.setPos(
            Mth.lerp(0.35D, this.getX(), tx),
            Mth.lerp(0.35D, this.getY(), ty),
            Mth.lerp(0.35D, this.getZ(), tz)
        );
        this.setDeltaMovement(Vec3.ZERO);
        if (this.tickCount % 4 == 0 && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                YIGA_CRIMSON_DUST,
                this.getX(),
                this.getY() + this.getBbHeight() * 0.5D,
                this.getZ(),
                3,
                0.45D,
                0.35D,
                0.45D,
                0.02D
            );
        }
    }

    private void tickOrbit(@Nullable MasterKohga owner) {
        if (owner == null || !owner.isAlive() || this.modeTicks > 260) {
            shatter(false);
            return;
        }
        this.orbitAngle += this.orbitSpeed;
        double bob = Math.sin(this.tickCount * 0.14D + this.orbitAngle) * 0.22D;
        double tx = owner.getX() + Math.cos(this.orbitAngle) * this.orbitRadius;
        double ty = owner.getY() + this.hoverHeight + bob;
        double tz = owner.getZ() + Math.sin(this.orbitAngle) * this.orbitRadius;
        this.setPos(
            Mth.lerp(0.45D, this.getX(), tx),
            Mth.lerp(0.45D, this.getY(), ty),
            Mth.lerp(0.45D, this.getZ(), tz)
        );
        this.setDeltaMovement(Vec3.ZERO);

        // Orbiting boulders bruise players who carelessly dive directly into the ring!
        if (this.playerHitCooldown <= 0) {
            List<LivingEntity> victims = this.level()
                .getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().inflate(0.25D),
                    e -> e.isAlive() && e != owner && !(e instanceof MasterKohga)
                );
            for (LivingEntity victim : victims) {
                if (victim instanceof Player p && p.isBlocking()) {
                    p.getUseItem().hurtAndBreak(2, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
                    triggerDropOnKohga(p);
                    return;
                }
                if (victim.hurt(damageSources().mobAttack(owner), Math.max(5.0F, getEffectiveDamage() * 0.7F))) {
                    Vec3 away = victim.position().subtract(owner.position());
                    double len = Math.max(0.1D, Math.hypot(away.x, away.z));
                    victim.push((away.x / len) * 0.85D, 0.35D, (away.z / len) * 0.85D);
                    this.playerHitCooldown = 14;
                }
            }
        }
    }

    private void tickFallOnKohga(@Nullable MasterKohga owner) {
        if (this.modeTicks > 70) {
            shatter(false);
            return;
        }
        Vec3 vel = this.getDeltaMovement();
        if (owner != null && owner.isAlive()) {
            double dx = (owner.getX() - this.getX()) * 0.32D;
            double dz = (owner.getZ() - this.getZ()) * 0.32D;
            vel = new Vec3(dx, Math.max(-1.35D, vel.y - 0.14D), dz);
        } else {
            vel = new Vec3(vel.x * 0.92D, Math.max(-1.35D, vel.y - 0.14D), vel.z * 0.92D);
        }
        this.setDeltaMovement(vel);
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);

        if (owner != null && owner.isAlive()) {
            AABB kohgaHead = owner.getBoundingBox().inflate(isIron() ? 0.9D : 0.65D);
            if (this.getBoundingBox().intersects(kohgaHead) || this.getY() <= owner.getY() + 1.15D) {
                owner.onBoulderSelfBonk(this, isIron(), resolveReflector());
                shatter(true);
                return;
            }
        }
        if (this.level().getBlockState(this.blockPosition()).isSolid()) {
            shatter(false);
        }
    }

    private void tickThrown(@Nullable MasterKohga owner) {
        if (this.modeTicks > 110) {
            shatter(false);
            return;
        }
        Vec3 vel = this.getDeltaMovement().add(0.0D, -0.042D, 0.0D);
        Vec3 start = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
        Vec3 end = start.add(vel);

        // Check entity collisions along flight segment
        AABB sweepBox = this.getBoundingBox().expandTowards(vel).inflate(0.28D);
        List<LivingEntity> candidates = this.level()
            .getEntitiesOfClass(
                LivingEntity.class,
                sweepBox,
                e -> e.isAlive() && e != owner && !(e instanceof MasterKohga)
            );
        for (LivingEntity victim : candidates) {
            if (victim instanceof Player p && isShieldFacingBoulder(p)) {
                handleShieldImpact(p, vel, false);
                return;
            }
            float hitDamage = getEffectiveDamage();
            DamageSource src = owner != null ? damageSources().mobAttack(owner) : damageSources().generic();
            if (victim.hurt(src, hitDamage)) {
                Vec3 push = vel.lengthSqr() > 1.0E-4D ? vel.normalize() : Vec3.ZERO;
                victim.push(push.x * 1.15D, 0.45D, push.z * 1.15D);
            }
            shatter(false);
            return;
        }

        // Check solid terrain impact
        HitResult blockHit = this.level()
            .clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() != HitResult.Type.MISS) {
            this.setPos(blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
            splashDamageNearby(owner, 2.2D, getEffectiveDamage() * 0.55F);
            shatter(false);
            return;
        }

        this.setDeltaMovement(vel);
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
    }

    private void tickRolling(@Nullable MasterKohga owner) {
        if (this.modeTicks > 170) {
            shatter(false);
            return;
        }
        Vec3 vel = this.getDeltaMovement();
        // Gentle homing steer toward Kohga's target so the giant iron ball pressures players,
        // while keeping enough inertia that skilled players can kite it straight back into Master Kohga!
        LivingEntity target = owner != null ? owner.getTarget() : null;
        if (target != null && target.isAlive() && this.modeTicks < 145) {
            Vec3 toTarget = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
            if (toTarget.lengthSqr() > 1.0D) {
                Vec3 desired = toTarget.normalize().scale(0.66D);
                double steer = 0.085D;
                vel = new Vec3(
                    Mth.lerp(steer, vel.x, desired.x),
                    vel.y,
                    Mth.lerp(steer, vel.z, desired.z)
                );
            }
        }
        // Maintain crisp rolling momentum across the courtyard
        double horizSpeed = Math.hypot(vel.x, vel.z);
        if (horizSpeed > 0.02D && horizSpeed < 0.56D) {
            double scale = 0.56D / horizSpeed;
            vel = new Vec3(vel.x * scale, vel.y, vel.z * scale);
        }
        vel = new Vec3(vel.x, Math.max(-0.9D, vel.y - 0.08D), vel.z);

        Vec3 prevVel = vel;
        this.move(MoverType.SELF, vel);

        // Bounce cleanly off canyon arena walls instead of getting stuck!
        if (this.horizontalCollision) {
            // Try stepping up 1-block dais stairs first; otherwise ricochet off the wall!
            BlockPos ahead = BlockPos.containing(
                this.getX() + prevVel.x * 1.6D,
                this.getY() + 0.2D,
                this.getZ() + prevVel.z * 1.6D
            );
            if (!this.level().getBlockState(ahead.above()).isSolid() && this.onGround()) {
                this.setPos(this.getX(), this.getY() + 0.65D, this.getZ());
                vel = new Vec3(prevVel.x, 0.15D, prevVel.z);
            } else {
                vel = new Vec3(-prevVel.x * 0.95D, 0.12D, -prevVel.z * 0.95D);
                this.level()
                    .playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.ANVIL_LAND,
                        SoundSource.HOSTILE,
                        0.85F,
                        0.65F
                    );
            }
        } else if (this.onGround()) {
            vel = new Vec3(vel.x, 0.0D, vel.z);
        }
        this.setDeltaMovement(vel);

        // Rolling rumble + ground sparks
        if (this.tickCount % 6 == 0) {
            this.level()
                .playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.MINECART_RIDING,
                    SoundSource.HOSTILE,
                    0.55F,
                    0.55F
                );
        }
        if (this.tickCount % 2 == 0 && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_SANDSTONE.defaultBlockState()),
                this.getX(),
                this.getY() + 0.15D,
                this.getZ(),
                4,
                0.65D,
                0.15D,
                0.65D,
                0.12D
            );
        }

        // Check if player kited the giant iron ball right back into Master Kohga!
        if (owner != null && owner.isAlive() && this.modeTicks >= 24) {
            if (this.getBoundingBox().intersects(owner.getBoundingBox().inflate(0.75D))) {
                owner.onBoulderSelfBonk(this, true, resolveReflector());
                shatter(true);
                return;
            }
        }

        // Check hits on players/entities in its rolling path
        if (this.playerHitCooldown <= 0) {
            List<LivingEntity> victims = this.level()
                .getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().inflate(0.25D),
                    e -> e.isAlive() && e != owner && !(e instanceof MasterKohga)
                );
            for (LivingEntity victim : victims) {
                if (victim instanceof Player p && isShieldFacingBoulder(p)) {
                    handleShieldImpact(p, vel, true);
                    return;
                }
                float hitDamage = getEffectiveDamage() * 1.35F;
                DamageSource src = owner != null ? damageSources().mobAttack(owner) : damageSources().generic();
                if (victim.hurt(src, hitDamage)) {
                    Vec3 push = new Vec3(vel.x, 0.0D, vel.z);
                    if (push.lengthSqr() > 1.0E-4D) {
                        push = push.normalize();
                    }
                    victim.push(push.x * 1.45D, 0.55D, push.z * 1.45D);
                    this.playerHitCooldown = 16;
                    this.rollingHitsRemaining--;
                    if (this.rollingHitsRemaining <= 0) {
                        shatter(false);
                        return;
                    }
                }
            }
        }
    }

    private void tickReflected(@Nullable MasterKohga owner) {
        if (this.modeTicks > 90) {
            shatter(false);
            return;
        }
        Vec3 vel = this.getDeltaMovement();
        // Strong homing guidance back toward Master Kohga so reflections feel heroic & rewarding!
        if (owner != null && owner.isAlive()) {
            Vec3 targetCenter = owner.position().add(0.0D, owner.getBbHeight() * 0.55D, 0.0D);
            Vec3 toOwner = targetCenter.subtract(this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D));
            if (toOwner.lengthSqr() > 1.0E-4D) {
                double speed = isIron() ? 1.2D : 1.5D;
                Vec3 desired = toOwner.normalize().scale(speed);
                vel = vel.lerp(desired, 0.35D);
            }
        }
        this.setDeltaMovement(vel);
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);

        if (this.level() instanceof ServerLevel sl && this.tickCount % 2 == 0) {
            sl.sendParticles(
                REFLECT_GOLD_DUST,
                this.getX(),
                this.getY() + this.getBbHeight() * 0.5D,
                this.getZ(),
                4,
                0.35D,
                0.35D,
                0.35D,
                0.04D
            );
        }

        if (owner != null && owner.isAlive()) {
            if (this.getBoundingBox().intersects(owner.getBoundingBox().inflate(isIron() ? 1.05D : 0.85D))) {
                owner.onBoulderSelfBonk(this, isIron(), resolveReflector());
                shatter(true);
                return;
            }
        }
        if (this.level().getBlockState(this.blockPosition()).isSolid()) {
            shatter(false);
        }
    }

    private void handleShieldImpact(Player player, Vec3 incomingVel, boolean rollingIron) {
        // Timed Shield Parry (blocking within first 14 ticks / 0.7s) -> GOLDEN DEFLECT back at Master Kohga!
        if (player.getTicksUsingItem() <= 14) {
            player.getUseItem()
                .hurtAndBreak(rollingIron ? 3 : 1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
            reflectBack(player);
            return;
        }
        // Passive shield turtle-hold: blocks damage cleanly, but heavy impact knocks back & staggers on "The Big One!"
        player.getUseItem()
            .hurtAndBreak(rollingIron ? 10 : 4, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
        Vec3 push = new Vec3(incomingVel.x, 0.0D, incomingVel.z);
        if (push.lengthSqr() > 1.0E-4D) {
            push = push.normalize();
        }
        player.push(
            push.x * (rollingIron ? 1.35D : 0.85D),
            rollingIron ? 0.42D : 0.25D,
            push.z * (rollingIron ? 1.35D : 0.85D)
        );
        player.hurtMarked = true;
        this.level()
            .playSound(
                null,
                player.getX(),
                player.getY() + 1.0D,
                player.getZ(),
                rollingIron ? SoundEvents.SHIELD_BREAK : SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS,
                1.25F,
                rollingIron ? 0.75F : 0.9F
            );
        if (rollingIron) {
            // Giant spiked iron ball breaks a lazy passive guard briefly — time your raise or bat it with your sword!
            player.getCooldowns().addCooldown(player.getUseItem().getItem(), 35);
            player.stopUsingItem();
            this.playerHitCooldown = 18;
            this.setDeltaMovement(-incomingVel.x * 0.75D, 0.18D, -incomingVel.z * 0.75D);
        } else {
            shatter(false);
        }
    }

    private boolean isShieldFacingBoulder(Player player) {
        if (!player.isBlocking()) {
            return false;
        }
        Vec3 look = player.getViewVector(1.0F);
        Vec3 toBoulder = this.position().subtract(player.position());
        Vec3 flatLook = new Vec3(look.x, 0.0D, look.z);
        Vec3 flatTo = new Vec3(toBoulder.x, 0.0D, toBoulder.z);
        if (flatLook.lengthSqr() < 1.0E-4D || flatTo.lengthSqr() < 1.0E-4D) {
            return true;
        }
        return flatLook.normalize().dot(flatTo.normalize()) > 0.15D;
    }

    private void splashDamageNearby(@Nullable MasterKohga owner, double radius, float splashDmg) {
        AABB splash = this.getBoundingBox().inflate(radius);
        List<LivingEntity> nearby = this.level()
            .getEntitiesOfClass(
                LivingEntity.class,
                splash,
                e -> e.isAlive() && e != owner && !(e instanceof MasterKohga)
            );
        DamageSource src = owner != null ? damageSources().mobAttack(owner) : damageSources().generic();
        for (LivingEntity entity : nearby) {
            if (entity instanceof Player p && p.isBlocking()) {
                continue;
            }
            entity.hurt(src, Math.max(4.0F, splashDmg));
            Vec3 away = entity.position().subtract(this.position());
            double horiz = Math.max(0.1D, Math.hypot(away.x, away.z));
            entity.push((away.x / horiz) * 0.7D, 0.35D, (away.z / horiz) * 0.7D);
        }
    }

    private float getEffectiveDamage() {
        if (this.damage > 0.0F) {
            return this.damage;
        }
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaBoulderDamage : 11.0F;
    }

    @Nullable
    private LivingEntity resolveReflector() {
        if (this.level() instanceof ServerLevel sl && this.reflectorUuid != null) {
            Entity e = sl.getEntity(this.reflectorUuid);
            if (e instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    private void spawnClientParticles() {
        int mode = getMode();
        if (this.tickCount % 3 != 0) {
            return;
        }
        double cy = this.getY() + this.getBbHeight() * 0.5D;
        if (mode == MODE_REFLECTED) {
            this.level()
                .addParticle(
                    REFLECT_GOLD_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.8D,
                    cy + (this.random.nextDouble() - 0.5D) * 0.6D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.8D,
                    0.0D,
                    0.04D,
                    0.0D
                );
        } else if (mode == MODE_HOVER || mode == MODE_ORBIT) {
            this.level()
                .addParticle(
                    YIGA_CRIMSON_DUST,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.9D,
                    cy + (this.random.nextDouble() - 0.5D) * 0.6D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.9D,
                    0.0D,
                    0.03D,
                    0.0D
                );
        }
    }

    public void shatter(boolean bonkedKohga) {
        if (this.level() instanceof ServerLevel sl) {
            BlockState debris = isIron()
                ? Blocks.IRON_BLOCK.defaultBlockState()
                : Blocks.BLACKSTONE.defaultBlockState();
            double cy = this.getY() + this.getBbHeight() * 0.5D;
            int count = isIron() ? 42 : 26;
            sl.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, debris),
                this.getX(),
                cy,
                this.getZ(),
                count,
                isIron() ? 0.9D : 0.55D,
                isIron() ? 0.8D : 0.45D,
                isIron() ? 0.9D : 0.55D,
                0.22D
            );
            sl.sendParticles(
                bonkedKohga ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.CAMPFIRE_COSY_SMOKE,
                this.getX(),
                cy,
                this.getZ(),
                bonkedKohga ? 1 : 8,
                0.35D,
                0.3D,
                0.35D,
                0.04D
            );
            sl.playSound(
                null,
                this.getX(),
                cy,
                this.getZ(),
                isIron() ? SoundEvents.ANVIL_LAND : SoundEvents.STONE_BREAK,
                SoundSource.HOSTILE,
                isIron() ? 1.5F : 1.35F,
                isIron() ? 0.62F : 0.72F
            );
            sl.playSound(
                null,
                this.getX(),
                cy,
                this.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.HOSTILE,
                bonkedKohga ? 1.0F : 0.65F,
                isIron() ? 0.72F : 0.92F
            );
        }
        this.discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Mode")) {
            setMode(tag.getInt("Mode"));
        }
        if (tag.contains("Iron")) {
            this.entityData.set(DATA_IRON, tag.getBoolean("Iron"));
        }
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        if (tag.hasUUID("Reflector")) {
            this.reflectorUuid = tag.getUUID("Reflector");
        }
        if (tag.contains("Damage")) {
            this.damage = tag.getFloat("Damage");
        }
        this.orbitAngle = tag.getFloat("OrbitAngle");
        this.orbitRadius = tag.contains("OrbitRadius") ? tag.getFloat("OrbitRadius") : 3.2F;
        this.hoverHeight = tag.contains("HoverHeight") ? tag.getFloat("HoverHeight") : 3.2F;
        this.orbitSpeed = tag.contains("OrbitSpeed") ? tag.getFloat("OrbitSpeed") : 0.11F;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Mode", getMode());
        tag.putBoolean("Iron", isIron());
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        if (this.reflectorUuid != null) {
            tag.putUUID("Reflector", this.reflectorUuid);
        }
        tag.putFloat("Damage", this.damage);
        tag.putFloat("OrbitAngle", this.orbitAngle);
        tag.putFloat("OrbitRadius", this.orbitRadius);
        tag.putFloat("HoverHeight", this.hoverHeight);
        tag.putFloat("OrbitSpeed", this.orbitSpeed);
    }
}
