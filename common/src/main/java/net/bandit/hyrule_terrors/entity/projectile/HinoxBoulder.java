package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Heavy boulder or tree log hurled by the Hinox when targets try to kite from afar. Renders as a giant thrown block
 * item and shatters into splinters/rubble with splash knockback on impact.
 */
public class HinoxBoulder extends ThrowableItemProjectile {

    private static final int MAX_LIFETIME = 120;

    private float damage = 14.0F;

    public HinoxBoulder(EntityType<? extends HinoxBoulder> type, Level level) {
        super(type, level);
    }

    public HinoxBoulder(Level level, LivingEntity owner, ItemStack thrownBlock, float damage) {
        super(EntityRegistry.HINOX_BOULDER.get(), owner, level);
        this.setItem(thrownBlock.isEmpty() ? new ItemStack(Items.MOSSY_COBBLESTONE) : thrownBlock.copyWithCount(1));
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.MOSSY_COBBLESTONE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.055D;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > MAX_LIFETIME) {
            shatter();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = getOwner();
        if (target == owner) {
            return;
        }
        float hitDamage = this.damage > 0.0F
            ? this.damage
            : (HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxAttackDamage : 14.0F);
        if (target.hurt(damageSources().thrown(this, owner), hitDamage)) {
            Vec3 push = this.getDeltaMovement().normalize();
            target.push(push.x * 1.1D, 0.45D, push.z * 1.1D);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) {
            return;
        }
        if (result instanceof EntityHitResult ehr && ehr.getEntity() == getOwner()) {
            return;
        }

        // Splash impact shockwave so near misses still rattle players like a BotW thrown tree/rock.
        Entity owner = getOwner();
        AABB splash = this.getBoundingBox().inflate(2.5D);
        List<LivingEntity> nearby = level().getEntitiesOfClass(
            LivingEntity.class,
            splash,
            e -> e != owner && e.isAlive()
        );
        for (LivingEntity entity : nearby) {
            if (result instanceof EntityHitResult ehr && ehr.getEntity() == entity) {
                continue;
            }
            entity.hurt(damageSources().thrown(this, owner), Math.max(4.0F, this.damage * 0.55F));
            Vec3 away = entity.position().subtract(this.position());
            double horiz = Math.max(0.1D, Math.hypot(away.x, away.z));
            entity.push((away.x / horiz) * 0.75D, 0.35D, (away.z / horiz) * 0.75D);
        }
        shatter();
    }

    private void shatter() {
        if (level() instanceof ServerLevel serverLevel) {
            boolean isLog = this.getItem().is(Items.OAK_LOG);
            BlockState blockState = isLog
                ? Blocks.OAK_LOG.defaultBlockState()
                : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, blockState),
                getX(),
                getY(),
                getZ(),
                26,
                0.55D,
                0.45D,
                0.55D,
                0.15D
            );
            serverLevel.sendParticles(
                ParticleTypes.CAMPFIRE_COSY_SMOKE,
                getX(),
                getY(),
                getZ(),
                6,
                0.35D,
                0.25D,
                0.35D,
                0.03D
            );
            serverLevel.playSound(
                null,
                getX(),
                getY(),
                getZ(),
                isLog ? SoundEvents.WOOD_BREAK : SoundEvents.STONE_BREAK,
                SoundSource.HOSTILE,
                1.6F,
                0.65F
            );
            serverLevel.playSound(
                null,
                getX(),
                getY(),
                getZ(),
                SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.HOSTILE,
                0.65F,
                0.8F
            );
        }
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("BoulderDamage", this.damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("BoulderDamage")) {
            this.damage = tag.getFloat("BoulderDamage");
        }
    }
}
