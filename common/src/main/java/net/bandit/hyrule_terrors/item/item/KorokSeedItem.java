package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Collectible golden Korok Seed discovered from hidden Korok puzzles and Lost Backpack reunions. Bring them to Hestu to
 * expand your Korok Satchel or trade for Forest Dweller gear and Hestu's Gift!
 */
public class KorokSeedItem extends Item {

    public KorokSeedItem(Properties properties) {
        super(properties);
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".korok_seed.tooltip")
                    .withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".korok_seed.tooltip_hestu")
                    .withStyle(ChatFormatting.GREEN)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".korok_seed.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GOLD)
            );
        }
    }
}
