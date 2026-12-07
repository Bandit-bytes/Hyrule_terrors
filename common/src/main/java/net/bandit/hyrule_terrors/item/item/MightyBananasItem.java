package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.armor.sets.KohgaMaskItem;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sweet tropical fruit native to Hyrule's jungles and prized by the Yiga Clan. Eating raw restores hunger and grants a
 * brief Strength boost; cooking in a Hyrule Cooking Pot or brewing with Chuchu Jelly unlocks stronger Mighty buffs.
 */
public class MightyBananasItem extends Item {

    private static final FoodProperties MIGHTY_BANANAS_FOOD = new FoodProperties.Builder()
        .nutrition(4)
        .saturationMod(0.6F)
        .alwaysEat()
        .effect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 45, 0), 1.0F)
        .build();

    public MightyBananasItem(Properties properties) {
        super(properties.food(MIGHTY_BANANAS_FOOD));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && KohgaMaskItem.isWearingMask(entity)) {
            // Kohga's Mask Mighty Banana Mastery: Strength II (1:15) + Speed I (0:45) + 2 bonus hearts!
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 75, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 45, 0));
            entity.heal(4.0F);
            if (level instanceof ServerLevel sl) {
                sl.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    entity.getX(),
                    entity.getY() + 1.6D,
                    entity.getZ(),
                    10,
                    0.4D,
                    0.35D,
                    0.4D,
                    0.05D
                );
                sl.playSound(
                    null,
                    entity.getX(),
                    entity.getY() + 1.2D,
                    entity.getZ(),
                    SoundEvents.NOTE_BLOCK_CHIME.value(),
                    SoundSource.PLAYERS,
                    0.85F,
                    1.35F
                );
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(
            Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".mighty_bananas.tooltip")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
        if (TooltipHelper.hasShiftDown()) {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".mighty_bananas.tooltip_effect")
                    .withStyle(ChatFormatting.BLUE)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".mighty_bananas.tooltip_cook")
                    .withStyle(ChatFormatting.GOLD)
            );
        } else {
            tooltipComponents.add(Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift"));
        }
    }
}
