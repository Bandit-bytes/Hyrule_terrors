package net.bandit.hyrule_terrors.item.weapon.weapons;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.WindSlashEntity;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Windcleaver — signature katana of the Yiga Blademasters &amp; Master Kohga's clan. Right-clicking slices the air to
 * launch a piercing horizontal crimson wind-slash crescent; wearing Kohga's Mask empowers its damage and trims
 * cooldown.
 */
public class WindcleaverItem extends SwordItem {

    public WindcleaverItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean masked = KohgaMaskItem.isWearingMask(player);
        int cooldown = masked ? 18 : 25;

        if (!level.isClientSide) {
            float slashDmg = masked ? 11.5F : 9.0F;
            WindSlashEntity slash = new WindSlashEntity(level, player, masked, slashDmg);
            level.addFreshEntity(slash);
            level.playSound(
                null,
                player.getX(),
                player.getEyeY(),
                player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS,
                1.1F,
                masked ? 1.25F : 1.05F
            );
            level.playSound(
                null,
                player.getX(),
                player.getEyeY(),
                player.getZ(),
                SoundEvents.TRIDENT_THROW,
                SoundSource.PLAYERS,
                0.85F,
                1.3F
            );
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
            }
        }

        player.getCooldowns().addCooldown(this, cooldown);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.DIAMOND)
            || repair.is(Items.NETHERITE_SCRAP)
            || repair.is(ItemRegistry.RUPEE_RED.get())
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".windcleaver.tooltip")
                    .withStyle(ChatFormatting.RED)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".windcleaver.tooltip_ability")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".windcleaver.tooltip_synergy")
                    .withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".windcleaver.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".windcleaver.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.RED)
            );
        }
    }
}
