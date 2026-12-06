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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Breath of the Wild Forest Dweller's Bow — Korok-crafted triple-shot recurve bow! Drawing to at least half charge
 * fires 3 arrows in a tight woodland spread while consuming only 1 arrow.
 */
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
        ItemStack ammoStack = player.getProjectile(stack);
        if (ammoStack.isEmpty()) {
            return;
        }
        int charge = this.getUseDuration(stack, entityLiving) - timeLeft;
        float power = getPowerForTime(charge);
        if (power < 0.1F) {
            return;
        }

        List<ItemStack> drawn = draw(stack, ammoStack, player);
        if (level instanceof ServerLevel serverLevel && !drawn.isEmpty()) {
            List<ItemStack> volley = new ArrayList<>(drawn);
            // Triple-shot fan when drawn >= 50% (consumes only 1 arrow!)
            if (power >= 0.5F && drawn.size() == 1) {
                ItemStack template = drawn.get(0);
                volley.add(template.copy());
                volley.add(template.copy());
            }

            this.shoot(
                serverLevel,
                player,
                player.getUsedItemHand(),
                stack,
                volley,
                power * 3.0F,
                0.85F,
                power == 1.0F,
                null
            );

            Vec3 muzzle = player.getEyePosition().add(player.getLookAngle().scale(0.8D));
            serverLevel.sendParticles(
                ParticleTypes.CHERRY_LEAVES,
                muzzle.x,
                muzzle.y,
                muzzle.z,
                6,
                0.15D,
                0.12D,
                0.15D,
                0.04D
            );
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
        player.awardStat(Stats.ITEM_USED.get(this));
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
        // Fan the 3 arrows cleanly: center (0°), left (-8.5°), right (+8.5°)
        float spreadAngle = switch (index) {
            case 1 -> -SPREAD_ANGLE_DEGREES;
            case 2 -> SPREAD_ANGLE_DEGREES;
            default -> angle;
        };
        if (index > 0 && projectile instanceof AbstractArrow arrow) {
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, spreadAngle, target);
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
        TooltipContext context,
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
