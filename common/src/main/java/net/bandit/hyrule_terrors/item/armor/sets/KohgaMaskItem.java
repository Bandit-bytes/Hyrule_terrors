package net.bandit.hyrule_terrors.item.armor.sets;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.armor.ZeldaArmorMaterials;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Kohga's Mask — Master Kohga's iconic wearable 3D Yiga Clan Chief mask complete with flame horns, crimson hood, and
 * bobbing pom-pom topknot!
 * <ul>
 * <li>Grants permanent Yiga Master agility (Speed I) while worn.</li>
 * <li><b>Mighty Banana Mastery:</b> Eating Mighty Bananas while wearing Kohga's Mask upgrades them to Strength II,
 * Speed I, and +2 bonus hearts!</li>
 * <li><b>Yiga Technique Synergy:</b> Empowers both the Windcleaver's Wind-Slash crescent and the Yiga Earthwake
 * Scroll's seismic eruption while trimming their cooldowns.</li>
 * </ul>
 */
public class KohgaMaskItem extends ArmorItem {

    public KohgaMaskItem(Properties properties) {
        super(ZeldaArmorMaterials.YIGA_MASTER, Type.HELMET, properties);
    }

    public static boolean isWearingMask(LivingEntity entity) {
        return entity != null && entity.getItemBySlot(EquipmentSlot.HEAD).is(ItemRegistry.KOHGA_MASK.get());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide && entity instanceof Player player && isWearingMask(player)) {
            if (player.tickCount % 20 == 0) {
                MobEffectInstance existing = player.getEffect(MobEffects.MOVEMENT_SPEED);
                if (existing == null || (existing.getAmplifier() == 0 && existing.getDuration() < 60)) {
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false, true));
                }
            }
        }
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemRegistry.MIGHTY_BANANAS.get())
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".kohga_mask.tooltip")
                    .withStyle(ChatFormatting.RED)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".kohga_mask.tooltip_bananas")
                    .withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".kohga_mask.tooltip_synergy")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".kohga_mask.tooltip_repair")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".kohga_mask.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.RED)
            );
        }
    }
}
