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

/** Monster part dropped by the Hinox (Toenail, Tooth, Guts) with Shift-to-inspect lore & usage tooltips. */
public class HinoxPartItem extends Item {

    private final String translationKey;

    public HinoxPartItem(Properties properties, String translationKey) {
        super(properties);
        this.translationKey = translationKey;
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + "." + translationKey + ".tooltip")
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + "." + translationKey + ".tooltip1")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift"));
        }
    }
}
