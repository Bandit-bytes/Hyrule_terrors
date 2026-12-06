package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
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

public class ForestDwellersBowItem extends BowItem {

    private static final float SPREAD_ANGLE_DEGREES = 8.5F;

    public ForestDwellersBowItem(Properties properties) {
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

        int charge = this.getUseDuration(stack) - timeLeft;
        float power = getPowerForTime(charge);
        if (power < 0.1F) {
            return;
        }

        boolean creativeOrInfinity = infiniteAmmo && ammo.is(Items.ARROW);
        if (!level.isClientSide) {
            ArrowItem arrowItem = ammo.getItem() instanceof ArrowItem ai ? ai : (ArrowItem) Items.ARROW;
            float[] yawOffsets = power >= 0.5F
                ? new float[] { 0.0F, -SPREAD_ANGLE_DEGREES, SPREAD_ANGLE_DEGREES }
                : new float[] { 0.0F };

            int powerLvl = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
            int punchLvl = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
            boolean flaming = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0;

            for (int i = 0; i < yawOffsets.length; i++) {
                AbstractArrow arrow = arrowItem.createArrow(level, ammo, player);
                arrow.shootFromRotation(
                    player,
                    player.getXRot(),
                    player.getYRot() + yawOffsets[i],
                    0.0F,
                    power * 3.0F,
                    0.85F
                );
                if (power == 1.0F) {
                    arrow.setCritArrow(true);
                }
                if (powerLvl > 0) {
                    arrow.setBaseDamage(arrow.getBaseDamage() + powerLvl * 0.5D + 0.5D);
                }
                if (punchLvl > 0) {
                    arrow.setKnockback(punchLvl);
                }
                if (flaming) {
                    arrow.setSecondsOnFire(100);
                }
                if (i > 0 || creativeOrInfinity || player.getAbilities().instabuild) {
                    arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                }
                level.addFreshEntity(arrow);
            }

            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));

            if (level instanceof ServerLevel sl) {
                Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.8D));
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES, muzzle.x, muzzle.y, muzzle.z, 6, 0.15D, 0.12D, 0.15D, 0.04D);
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
        if (power >= 0.5F) {
            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.AZALEA_LEAVES_BREAK,
                SoundSource.PLAYERS,
                0.55F,
                1.45F
            );
        }

        if (!creativeOrInfinity && !player.getAbilities().instabuild) {
            ammo.shrink(1);
            if (ammo.isEmpty()) {
                player.getInventory().removeItem(ammo);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemTags.LOGS)
            || repair.is(ItemRegistry.KOROK_SEED.get())
            || super.isValidRepairItem(toRepair, repair);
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_bow.tooltip")
                    .withStyle(ChatFormatting.GREEN)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_bow.tooltip_triple")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_bow.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_bow.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GREEN)
            );
        }
    }
}
