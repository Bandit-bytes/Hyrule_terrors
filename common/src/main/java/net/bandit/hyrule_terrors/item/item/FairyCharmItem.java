package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Fairy Charm — golden pendant cradling a luminous cyan-blue fairy core. Right-click to summon or tuck away Navi, your
 * floating blue Fairy companion!
 */
public class FairyCharmItem extends Item {

    public FairyCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            boolean summoned = NaviManager.toggleNavi(sp);
            sp.displayClientMessage(
                Component.translatable(
                    summoned ? "message.hyrule_terrors.navi_summoned_toast" : "message.hyrule_terrors.navi_dismissed"
                ).withStyle(ChatFormatting.AQUA),
                true
            );
            sp.getCooldowns().addCooldown(this, 16);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".fairy_charm.tooltip")
                    .withStyle(ChatFormatting.AQUA)
            );
            tooltipComponents.add(
                Component.translatable(
                    "item." + HyruleTerrorsMod.MOD_ID + ".fairy_charm.tooltip_keybind",
                    Component.keybind("key.hyrule_terrors.ask_navi").withStyle(ChatFormatting.WHITE)
                ).withStyle(ChatFormatting.YELLOW)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".fairy_charm.tooltip_colors")
                    .withStyle(ChatFormatting.GRAY)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".fairy_charm.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.AQUA)
            );
        }
    }
}
