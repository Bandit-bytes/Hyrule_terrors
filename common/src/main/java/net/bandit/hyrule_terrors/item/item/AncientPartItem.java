package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Ancient Sheikah salvage parts dropped by Guardian Stalkers (Screw, Spring, Gear, Core). */
public class AncientPartItem extends Item {

    private final String tooltipKey;

    public AncientPartItem(Properties properties, String itemId) {
        super(properties);
        this.tooltipKey = "item." + HyruleTerrorsMod.MOD_ID + "." + itemId + ".tooltip";
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        if (TooltipHelper.hasShiftDown()) {
            tooltipComponents.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.AQUA));
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
        }
    }
}
