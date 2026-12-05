package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.AncientArrowEntity;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Breath of the Wild Ancient Arrow — forged with an Ancient Core arrowhead. Instant-kills Guardian Stalkers on a direct
 * eye shot, deals heavy ancient burst damage to Guardian bodies & bosses, and obliterates ordinary foes in a burst of
 * Sheikah blue light.
 */
public class AncientArrowItem extends ArrowItem {

    public AncientArrowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow createArrow(
        Level level,
        ItemStack ammo,
        LivingEntity shooter,
        @Nullable ItemStack weapon
    ) {
        AncientArrowEntity arrow = new AncientArrowEntity(level, shooter, ammo.copyWithCount(1), weapon);
        arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        return arrow;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        AncientArrowEntity arrow = new AncientArrowEntity(
            level,
            pos.x(),
            pos.y(),
            pos.z(),
            stack.copyWithCount(1),
            null
        );
        arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        return arrow;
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
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_arrow.tooltip")
                    .withStyle(ChatFormatting.AQUA)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_arrow.tooltip_eye")
                    .withStyle(ChatFormatting.GOLD)
            );
        } else {
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY)
            );
            tooltipComponents.add(
                Component.translatable("item." + HyruleTerrorsMod.MOD_ID + ".ancient_arrow.tooltip_1")
                    .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
            );
        }
    }
}
