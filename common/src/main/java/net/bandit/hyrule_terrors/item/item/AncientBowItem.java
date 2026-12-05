package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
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
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        if (!(entityLiving instanceof Player player)) {
            return;
        }
        boolean infiniteAmmo = player.getAbilities().instabuild
            || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0;
        ItemStack ammo = player.getProjectile(stack);
        if (ammo.isEmpty() && !infiniteAmmo) {
            return;
        }
        if (ammo.isEmpty()) {
            ammo = new ItemStack(Items.ARROW);
        }

        int drawTicks = this.getUseDuration(stack) - timeLeft;
        float power = getPowerForTime(drawTicks);
        if (power < 0.1F) {
            return;
        }

        boolean creativeOrInfinity = infiniteAmmo && ammo.is(Items.ARROW);
        if (!level.isClientSide) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem ai ? ai : (ArrowItem) Items.ARROW;
            AbstractArrow arrow = arrowItem.createArrow(level, ammo, player);
            arrow.setBaseDamage(arrow.getBaseDamage() * DAMAGE_MULTIPLIER);
            // Laser-flat BotW Ancient Bow precision sniper launch!
            arrow.shootFromRotation(
                player,
                player.getXRot(),
                player.getYRot(),
                0.0F,
                power * 3.0F * VELOCITY_MULTIPLIER,
                0.15F
            );
            if (power == 1.0F) {
                arrow.setCritArrow(true);
            }

            int powerLvl = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            if (powerLvl > 0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + powerLvl * 0.5D + 0.5D);
            }
            int punchLvl = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            if (punchLvl > 0) {
                arrow.setKnockback(punchLvl);
            }
            if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
                arrow.setSecondsOnFire(100);
            }

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            if (creativeOrInfinity || player.getAbilities().instabuild) {
                arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }

            level.addFreshEntity(arrow);

            if (level instanceof ServerLevel sl) {
                Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.85D));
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

        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.ARROW_SHOOT,
            SoundSource.PLAYERS,
            1.0F,
            1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F
        );

        if (!creativeOrInfinity && !player.getAbilities().instabuild) {
            ammo.shrink(1);
            if (ammo.isEmpty()) {
                player.getInventory().removeItem(ammo);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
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
        @Nullable Level level,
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
