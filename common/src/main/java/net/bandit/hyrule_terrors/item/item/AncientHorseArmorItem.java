package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.armor.ZeldaArmorMaterials;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Breath of the Wild Ancient Horse Armor (Ancient Bridle &amp; Ancient Saddle). Provides high protection (+14 armor),
 * enhances mounted speed, jump, step height, and fall resilience, and lets the rider teleport their bound steed to
 * their side from anywhere with the Ancient Call whistle key.
 */
public class AncientHorseArmorItem extends AnimalArmorItem {

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/horse/armor/ancient_horse_armor.png"
    );

    public AncientHorseArmorItem(Properties properties) {
        super(ZeldaArmorMaterials.ANCIENT_HORSE_ARMOR, BodyType.EQUESTRIAN, false, properties);
    }

    @Override
    public ResourceLocation getTexture() {
        return TEXTURE;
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_horse_armor.tooltip")
                    .withStyle(ChatFormatting.AQUA)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_horse_armor.tooltip_bridle")
                    .withStyle(ChatFormatting.GOLD)
            );
            tooltipComponents.add(
                Component.translatable(
                    "item." + HyruleTerrorsMod.MOD_ID + ".ancient_horse_armor.tooltip_saddle",
                    Component.keybind("key.hyrule_terrors.summon_ancient_horse").withStyle(ChatFormatting.WHITE)
                ).withStyle(ChatFormatting.AQUA)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_horse_armor.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
            );
        }
    }
}
