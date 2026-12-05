package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Breath of the Wild Ancient Bow — high-precision Sheikah compound recurve bow with an electric-blue hard-light
 * bowstring. Fires arrows with flatter, faster long-range velocity, pinpoint accuracy, and amplified ancient damage
 * while remaining fully compatible with vanilla Bow enchantments and Ancient Arrows.
 */
public class AncientBowItem extends BowItem {

    private static final float VELOCITY_MULTIPLIER = 1.32F;

    private static final double DAMAGE_MULTIPLIER = 1.35D;

    public AncientBowItem(Properties properties) {
        super(properties);
    }

    @Override
    protected Projectile createProjectile(
        Level level,
        LivingEntity shooter,
        ItemStack weapon,
        ItemStack ammo,
        boolean isCrit
    ) {
        Projectile proj = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (proj instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE_MULTIPLIER);
        }
        return proj;
    }

    @Override
    protected void shootProjectile(
        LivingEntity shooter,
        Projectile projectile,
        int index,
        float velocity,
        float inaccuracy,
        float angle,
        @Nullable LivingEntity target
    ) {
        // Laser-flat BotW Ancient Bow precision sniper launch!
        super.shootProjectile(
            shooter,
            projectile,
            index,
            velocity * VELOCITY_MULTIPLIER,
            Math.min(inaccuracy, 0.15F),
            angle,
            target
        );

        if (shooter.level() instanceof ServerLevel sl) {
            Vec3 muzzle = shooter.getEyePosition().add(shooter.getLookAngle().scale(0.85D));
            sl.sendParticles(
                ParticleTypes.SOUL_FIRE_FLAME,
                muzzle.x,
                muzzle.y,
                muzzle.z,
                5,
                0.08D,
                0.08D,
                0.08D,
                0.03D
            );
            sl.playSound(
                null,
                muzzle.x,
                muzzle.y,
                muzzle.z,
                SoundRegistry.ANCIENT_ARROW_HIT.get(),
                SoundSource.PLAYERS,
                0.38F,
                1.55F
            );
        }
    }

    @Override
    public int getDefaultProjectileRange() {
        return 24;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemRegistry.ANCIENT_GEAR.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        if (TooltipHelper.hasShiftDown()) {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_bow.tooltip")
                    .withStyle(ChatFormatting.AQUA)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_bow.tooltip_precision")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_bow.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_bow.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
            );
        }
    }
}
