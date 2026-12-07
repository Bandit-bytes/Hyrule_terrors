package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.EarthwakeWaveEntity;
import net.bandit.hyrule_terrors.item.armor.sets.KohgaMaskItem;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Yiga Earthwake Scroll — secret Yiga Clan technique scroll taught to elite Blademasters. Right-clicking slams the
 * earth to unleash a ground-tracking crimson Earthwake wave that locks onto the nearest foe ahead and erupts into a
 * towering stone geyser! Wearing Kohga's Mask empowers its damage, radius, and cooldown.
 */
public class EarthwakeScrollItem extends Item {

    public EarthwakeScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean masked = KohgaMaskItem.isWearingMask(player);
        int cooldown = masked ? 40 : 60;

        if (!level.isClientSide) {
            LivingEntity locked = findTargetInCone(level, player);
            float dmg = masked ? 15.0F : 12.0F;
            EarthwakeWaveEntity wave = new EarthwakeWaveEntity(level, player, locked, masked, dmg);
            level.addFreshEntity(wave);

            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS,
                1.0F,
                0.78F
            );
            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.STONE_BREAK,
                SoundSource.PLAYERS,
                1.1F,
                0.62F
            );
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
        }

        player.getCooldowns().addCooldown(this, cooldown);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Nullable
    private LivingEntity findTargetInCone(Level level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        List<LivingEntity> candidates = level.getEntitiesOfClass(
            LivingEntity.class,
            player.getBoundingBox().inflate(22.0D, 8.0D, 22.0D),
            e -> e.isAlive() && e != player && !e.isAlliedTo(player) && player.hasLineOfSight(e)
        );
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity cand : candidates) {
            Vec3 to = cand.getEyePosition().subtract(eye);
            double dist = to.length();
            if (dist < 0.5D || dist > 22.0D) {
                continue;
            }
            double dot = look.dot(to.scale(1.0D / dist));
            if (dot < 0.78D) {
                continue;
            }
            double score = dist * (2.0D - dot);
            if (score < bestScore) {
                bestScore = score;
                best = cand;
            }
        }
        return best;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemRegistry.MIGHTY_BANANAS.get())
            || repair.is(ItemRegistry.RUPEE_RED.get())
            || repair.is(Items.AMETHYST_SHARD)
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".earthwake_scroll.tooltip")
                    .withStyle(ChatFormatting.RED)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".earthwake_scroll.tooltip_ability")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".earthwake_scroll.tooltip_synergy")
                    .withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".earthwake_scroll.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".earthwake_scroll.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.RED)
            );
        }
    }
}
