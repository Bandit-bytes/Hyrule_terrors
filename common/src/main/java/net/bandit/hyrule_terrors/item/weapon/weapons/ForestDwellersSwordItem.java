package net.bandit.hyrule_terrors.item.weapon.weapons;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * Forest Dweller's Sword — nimble Korok-carved wooden blade. Every 3rd strike unleashes a Woodland Flourish burst of
 * swirling emerald leaves for bonus nature damage and brief vine-tangle Slowness!
 */
public class ForestDwellersSwordItem extends SwordItem {

    private static final String TAG_COMBO = "ForestFlourishCombo";

    public ForestDwellersSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!attacker.level().isClientSide && attacker.level() instanceof ServerLevel sl) {
            int combo = 0;
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                combo = data.copyTag().getInt(TAG_COMBO);
            }
            combo++;
            boolean flourish = combo >= 3;
            final int nextCombo = flourish ? 0 : combo;
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_COMBO, nextCombo));

            if (flourish) {
                target.hurt(attacker.damageSources().magic(), 3.0F);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
                sl.sendParticles(
                    ParticleTypes.CHERRY_LEAVES,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.55D,
                    target.getZ(),
                    14,
                    0.45D,
                    0.4D,
                    0.45D,
                    0.06D
                );
                sl.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.6D,
                    target.getZ(),
                    8,
                    0.4D,
                    0.35D,
                    0.4D,
                    0.05D
                );
                sl.playSound(
                    null,
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    SoundEvents.AZALEA_LEAVES_BREAK,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.35F
                );
                sl.playSound(
                    null,
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    SoundEvents.NOTE_BLOCK_CHIME.value(),
                    SoundSource.PLAYERS,
                    0.55F,
                    1.4F
                );
            }
        }
        return result;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemTags.LOGS)
            || repair.is(Items.EMERALD)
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_sword.tooltip")
                    .withStyle(ChatFormatting.GREEN)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_sword.tooltip_flourish")
                    .withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_sword.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".forest_dwellers_sword.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GREEN)
            );
        }
    }
}
