package net.bandit.hyrule_terrors.entity.projectile;

import net.bandit.hyrule_terrors.entity.mobs.GuardianStalker;
import net.bandit.hyrule_terrors.entity.mobs.Hinox;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ancient Arrow projectile infused with Sheikah energy. Flies straighter than vanilla arrows with a glowing cyan trail,
 * vaporizes Guardian Stalkers on direct eye hits (handled in {@link GuardianStalker#hurt}), and releases a concentrated
 * Sheikah blue-energy burst on impact.
 */
public class AncientArrowEntity extends AbstractArrow {

    public AncientArrowEntity(EntityType<? extends AncientArrowEntity> type, Level level) {
        super(type, level);
        this.pickup = Pickup.CREATIVE_ONLY;
        this.setBaseDamage(6.5D);
    }

    public AncientArrowEntity(Level level, LivingEntity shooter, ItemStack pickupItem, @Nullable ItemStack weapon) {
        super(EntityRegistry.ANCIENT_ARROW.get(), shooter, level, pickupItem, weapon);
        this.pickup = Pickup.CREATIVE_ONLY;
        this.setBaseDamage(6.5D);
    }

    public AncientArrowEntity(
        Level level,
        double x,
        double y,
        double z,
        ItemStack pickupItem,
        @Nullable ItemStack weapon
    ) {
        super(EntityRegistry.ANCIENT_ARROW.get(), x, y, z, level, pickupItem, weapon);
        this.pickup = Pickup.CREATIVE_ONLY;
        this.setBaseDamage(6.5D);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.025D; // Flatter, high-tech Sheikah trajectory than vanilla arrows (0.05)
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide && !this.inGround) {
            this.level()
                .addParticle(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0.0D,
                    0.0D,
                    0.0D
                );
            if (this.tickCount % 2 == 0) {
                this.level()
                    .addParticle(
                        ParticleTypes.END_ROD,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        0.0D,
                        0.0D,
                        0.0D
                    );
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        // GuardianStalker handles Ancient Arrow eye instant-kill & body burst directly inside hurt()!
        if (target instanceof GuardianStalker) {
            super.onHitEntity(result);
            if (!this.level().isClientSide) {
                this.discard();
            }
            return;
        }

        if (!this.level().isClientSide && target instanceof LivingEntity living) {
            boolean bossOrPlayer = living instanceof Player
                || living instanceof EnderDragon
                || living instanceof WitherBoss
                || living instanceof Warden
                || living instanceof ElderGuardian
                || living instanceof Hinox;

            float ancientDamage = bossOrPlayer ? 22.0F : 48.0F;
            Entity owner = this.getOwner();
            boolean damaged = living.hurt(
                this.damageSources().arrow(this, owner != null ? owner : this),
                ancientDamage
            );
            if (damaged) {
                spawnSheikahBurst(result.getLocation(), !bossOrPlayer);
            }
            this.discard();
            return;
        }

        super.onHitEntity(result);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            spawnSheikahBurst(result.getLocation(), false);
            this.discard();
        }
    }

    private void spawnSheikahBurst(Vec3 pos, boolean intense) {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        sl.playSound(
            null,
            pos.x,
            pos.y,
            pos.z,
            SoundRegistry.ANCIENT_ARROW_HIT.get(),
            SoundSource.PLAYERS,
            intense ? 1.25F : 0.9F,
            intense ? 1.12F : 1.0F
        );
        sl.sendParticles(
            ParticleTypes.SOUL_FIRE_FLAME,
            pos.x,
            pos.y,
            pos.z,
            intense ? 28 : 12,
            0.45D,
            0.45D,
            0.45D,
            0.14D
        );
        sl.sendParticles(
            ParticleTypes.END_ROD,
            pos.x,
            pos.y,
            pos.z,
            intense ? 18 : 8,
            0.35D,
            0.35D,
            0.35D,
            0.12D
        );
        if (intense) {
            sl.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ItemRegistry.ANCIENT_ARROW.get());
    }
}
