package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.GuardianStalker;
import net.bandit.hyrule_terrors.item.item.AncientShieldItem;
import net.bandit.hyrule_terrors.item.item.HylianShieldItem;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Stage-2 Guardian Stalker plasma laser bolt. Travels fast in a straight line with zero gravity, explodes on impact,
 * and supports true-to-BotW Perfect Shield Parry (reflecting straight back into the Guardian's eye) as well as
 * automatic Ancient Shield reflection.
 */
public class GuardianLaserEntity extends ThrowableProjectile {

    private static final int MAX_LIFETIME_TICKS = 60;

    private static final EntityDataAccessor<Boolean> DATA_REFLECTED = SynchedEntityData.defineId(
        GuardianLaserEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Boolean> DATA_MALICE = SynchedEntityData.defineId(
        GuardianLaserEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private int originalShooterId = -1;

    public GuardianLaserEntity(EntityType<? extends GuardianLaserEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public GuardianLaserEntity(Level level, LivingEntity shooter, Vec3 startPos) {
        this(EntityRegistry.GUARDIAN_LASER.get(), level);
        this.setOwner(shooter);
        this.originalShooterId = shooter.getId();
        this.setPos(startPos.x, startPos.y, startPos.z);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_REFLECTED, false);
        this.entityData.define(DATA_MALICE, false);
    }

    public boolean isReflected() {
        return this.entityData.get(DATA_REFLECTED);
    }

    public boolean isMalice() {
        return this.entityData.get(DATA_MALICE);
    }

    public void setMalice(boolean malice) {
        this.entityData.set(DATA_MALICE, malice);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0D * 128.0D;
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && this.tickCount > MAX_LIFETIME_TICKS) {
            this.discard();
            return;
        }

        // Reflected Perfect Parry laser gently homes back straight into the firing Guardian's eye!
        if (!this.level().isClientSide && isReflected() && this.originalShooterId >= 0) {
            Entity orig = this.level().getEntity(this.originalShooterId);
            if (orig instanceof GuardianStalker guardian && guardian.isAlive()) {
                Vec3 toEye = guardian.getLaserEyePos(1.0F).subtract(this.position());
                if (toEye.lengthSqr() > 1.0E-4D) {
                    this.setDeltaMovement(toEye.normalize().scale(3.25D));
                }
            }
        }

        Vec3 preVel = this.getDeltaMovement();
        super.tick();
        if (this.isRemoved()) {
            return;
        }

        // Cancel ThrowableProjectile air/water drag so the plasma laser maintains crisp straight-line speed
        if (preVel.lengthSqr() > 1.0E-5D && !isReflected()) {
            this.setDeltaMovement(preVel);
        }

        if (this.level().isClientSide) {
            boolean ref = isReflected();
            boolean malice = isMalice();
            Vec3 vel = this.getDeltaMovement();
            for (int i = 0; i < 2; i++) {
                double frac = i * 0.5D;
                this.level()
                    .addParticle(
                        ref ? ParticleTypes.END_ROD : (malice ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME),
                        this.getX() - vel.x * frac,
                        this.getY() - vel.y * frac,
                        this.getZ() - vel.z * frac,
                        0.0D,
                        0.0D,
                        0.0D
                    );
                if (malice && !ref && i == 0) {
                    this.level()
                        .addParticle(
                            ParticleTypes.SMOKE,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            0.0D,
                            0.01D,
                            0.0D
                        );
                }
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        return target != this.getOwner();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        Entity hit = result.getEntity();

        // Check for Shield Block / Perfect Parry / Ancient Shield Auto-Reflect on Players!
        if (!isReflected() && hit instanceof Player player && tryShieldDeflect(player)) {
            return;
        }

        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        float damage;
        if (isMalice()) {
            damage = cfg != null ? cfg.maliceGuardianLaserDamage : 32.0F;
        } else {
            damage = cfg != null ? cfg.guardianLaserDamage : 28.0F;
        }
        if (isReflected()) {
            damage = Math.max(damage * 2.5F, 70.0F);
        }

        Entity owner = this.getOwner();
        hit.hurt(this.damageSources().indirectMagic(this, owner != null ? owner : this), damage);
        if (hit instanceof LivingEntity living && !living.fireImmune()) {
            living.setSecondsOnFire(isMalice() ? 7 : 5);
        }

        detonateImpact(result.getLocation());
        this.discard();
    }

    private boolean tryShieldDeflect(Player player) {
        if (!player.isUsingItem()) {
            return false;
        }
        ItemStack shield = player.getUseItem();
        if (!(shield.getItem() instanceof ShieldItem)) {
            return false;
        }

        // Verify the player is facing toward the incoming beam (generous front shield arc)
        Vec3 incoming = this.getDeltaMovement().normalize();
        Vec3 look = player.getViewVector(1.0F);
        // Incoming points TOWARD player, so -incoming points FROM player toward laser
        if (look.dot(incoming.scale(-1.0D)) < -0.15D) {
            return false;
        }

        int useTicks = player.getTicksUsingItem();
        boolean isAncientShield = shield.getItem() instanceof AncientShieldItem;
        boolean isHylianShield = shield.getItem() instanceof HylianShieldItem;

        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int baseWindow = cfg != null ? Math.max(2, cfg.guardianPerfectParryWindowTicks) : 8;
        int parryWindow = isHylianShield ? baseWindow + 4 : baseWindow;
        boolean timedParry = useTicks <= parryWindow;

        if (timedParry || isAncientShield) {
            // PERFECT PARRY OR ANCIENT SHIELD AUTO-REFLECT!
            this.entityData.set(DATA_REFLECTED, true);
            this.setOwner(player);
            this.tickCount = 0;

            Vec3 reflectDir = computeReflectDirection(player);
            this.setPos(
                player.getX() + reflectDir.x * 0.9D,
                player.getEyeY() - 0.15D,
                player.getZ() + reflectDir.z * 0.9D
            );
            this.setDeltaMovement(reflectDir.scale(3.25D));

            if (isAncientShield && !timedParry) {
                // Passive Ancient Shield auto-reflection costs a modest amount of durability (true to BotW)
                shield.hurtAndBreak(10, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            }
            // Timed Perfect Parry takes ZERO durability on ANY shield!

            if (this.level() instanceof ServerLevel sl) {
                sl.playSound(
                    null,
                    player.getX(),
                    player.getY() + 1.0D,
                    player.getZ(),
                    SoundRegistry.GUARDIAN_PARRY.get(),
                    SoundSource.PLAYERS,
                    1.65F,
                    1.0F
                );
                sl.sendParticles(
                    ParticleTypes.FLASH,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
                );
                sl.sendParticles(
                    ParticleTypes.ELECTRIC_SPARK,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    28,
                    0.45D,
                    0.45D,
                    0.45D,
                    0.25D
                );
                sl.sendParticles(
                    ParticleTypes.END_ROD,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    16,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.18D
                );
            }

            player.displayClientMessage(
                Component.translatable(
                    timedParry
                        ? "message.hyrule_terrors.guardian_perfect_parry"
                        : "message.hyrule_terrors.guardian_ancient_reflect"
                ).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                true
            );
            return true;
        }

        // PASSIVE BLOCK (shield held past parry window on non-Ancient Shield)
        int durabilityCost = isHylianShield ? 6 : 180;
        shield.hurtAndBreak(durabilityCost, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        if (!isHylianShield) {
            player.getCooldowns().addCooldown(shield.getItem(), 60);
            player.stopUsingItem();
        }

        Vec3 kb = this.getDeltaMovement().normalize();
        player.push(kb.x * 0.75D, 0.25D, kb.z * 0.75D);
        player.hurtMarked = true;

        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(
                null,
                player.getX(),
                player.getY() + 1.0D,
                player.getZ(),
                SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS,
                1.2F,
                0.85F
            );
            sl.sendParticles(
                ParticleTypes.FLAME,
                this.getX(),
                this.getY(),
                this.getZ(),
                14,
                0.35D,
                0.35D,
                0.35D,
                0.12D
            );
        }
        this.discard();
        return true;
    }

    private Vec3 computeReflectDirection(Player player) {
        if (this.originalShooterId >= 0) {
            Entity orig = this.level().getEntity(this.originalShooterId);
            if (orig instanceof GuardianStalker guardian && guardian.isAlive()) {
                Vec3 toEye = guardian.getLaserEyePos(1.0F).subtract(player.getEyePosition());
                if (toEye.lengthSqr() > 1.0E-4D) {
                    return toEye.normalize();
                }
            } else if (orig instanceof LivingEntity living && living.isAlive()) {
                Vec3 toBody = living.getEyePosition().subtract(player.getEyePosition());
                if (toBody.lengthSqr() > 1.0E-4D) {
                    return toBody.normalize();
                }
            }
        }
        return player.getViewVector(1.0F).normalize();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            detonateImpact(result.getLocation());
            this.discard();
        }
    }

    private void detonateImpact(Vec3 pos) {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean grief = cfg != null && cfg.guardianLaserBlockDamage && !isReflected();
        float power = isReflected() ? 2.4F : 3.0F;

        sl.explode(
            this,
            pos.x,
            pos.y,
            pos.z,
            power,
            grief,
            grief ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE
        );
        if (isMalice()) {
            sl.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 30, 0.55D, 0.55D, 0.55D, 0.16D);
            sl.sendParticles(ParticleTypes.LAVA, pos.x, pos.y, pos.z, 14, 0.45D, 0.45D, 0.45D, 0.14D);
            sl.sendParticles(ParticleTypes.CRIMSON_SPORE, pos.x, pos.y, pos.z, 22, 0.65D, 0.55D, 0.65D, 0.10D);
            boolean allowIgnite = (cfg == null || cfg.maliceGuardianLaserIgnites)
                && sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
            if (!isReflected() && allowIgnite) {
                igniteImpactPatch(sl, BlockPos.containing(pos));
            }
        } else {
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z, 22, 0.5D, 0.5D, 0.5D, 0.14D);
            sl.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 16, 0.45D, 0.45D, 0.45D, 0.12D);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 18, 0.55D, 0.55D, 0.55D, 0.2D);
        }
    }

    private void igniteImpactPatch(ServerLevel sl, BlockPos center) {
        int placed = 0;
        for (int attempt = 0; attempt < 7 && placed < 3; attempt++) {
            BlockPos candidate = attempt == 0
                ? center
                : center.offset(
                    this.random.nextIntBetweenInclusive(-2, 2),
                    this.random.nextIntBetweenInclusive(-1, 1),
                    this.random.nextIntBetweenInclusive(-2, 2)
                );
            if (sl.isEmptyBlock(candidate) && BaseFireBlock.canBePlacedAt(sl, candidate, Direction.UP)) {
                sl.setBlockAndUpdate(candidate, BaseFireBlock.getState(sl, candidate));
                placed++;
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Reflected", isReflected());
        tag.putBoolean("Malice", isMalice());
        tag.putInt("OriginalShooter", this.originalShooterId);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_REFLECTED, tag.getBoolean("Reflected"));
        this.entityData.set(DATA_MALICE, tag.getBoolean("Malice"));
        this.originalShooterId = tag.getInt("OriginalShooter");
    }

    @Nullable
    public Entity getOriginalShooter() {
        return this.originalShooterId >= 0 ? this.level().getEntity(this.originalShooterId) : null;
    }
}
