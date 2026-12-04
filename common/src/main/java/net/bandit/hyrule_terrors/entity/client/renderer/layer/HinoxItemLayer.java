package net.bandit.hyrule_terrors.entity.client.renderer.layer;

import com.mojang.math.Axis;
import mod.azure.azurelib.common.model.AzBone;
import mod.azure.azurelib.common.render.AzRendererPipelineContext;
import mod.azure.azurelib.common.render.layer.AzBlockAndItemLayer;
import net.bandit.hyrule_terrors.entity.mobs.Hinox;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Renders the Hinox's grabbed tree log / boulder on RightItem during its throw windup, and visibly hangs its stealable
 * Hyrule Terrors weapons on the 3 necklace locator bones!
 */
public class HinoxItemLayer extends AzBlockAndItemLayer<UUID, Hinox> {

    private static final String BONE_RIGHT_HAND = "RightItem";

    private static final String BONE_NECK_LEFT = "NecklaceLeft";

    private static final String BONE_NECK_CENTER = "NecklaceCenter";

    private static final String BONE_NECK_RIGHT = "NecklaceRight";

    @Override
    public ItemStack itemStackForBone(AzBone bone, Hinox animatable) {
        String name = bone.getName();
        if (BONE_RIGHT_HAND.equals(name)) {
            ItemStack held = animatable.getMainHandItem();
            return held.isEmpty() ? null : held;
        }
        if (BONE_NECK_LEFT.equals(name)) {
            ItemStack stack = animatable.getNecklaceItem(0);
            return stack.isEmpty() ? null : stack;
        }
        if (BONE_NECK_CENTER.equals(name)) {
            ItemStack stack = animatable.getNecklaceItem(1);
            return stack.isEmpty() ? null : stack;
        }
        if (BONE_NECK_RIGHT.equals(name)) {
            ItemStack stack = animatable.getNecklaceItem(2);
            return stack.isEmpty() ? null : stack;
        }
        return null;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(AzBone bone, ItemStack stack, Hinox animatable) {
        if (BONE_RIGHT_HAND.equals(bone.getName())) {
            return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        }
        return ItemDisplayContext.FIXED;
    }

    @Override
    protected void renderItemForBone(
        AzRendererPipelineContext<UUID, Hinox> context,
        AzBone bone,
        ItemStack itemStack,
        Hinox animatable
    ) {
        String name = bone.getName();
        if (BONE_RIGHT_HAND.equals(name)) {
            // Scale up the grabbed boulder / oak log so it fits a giant's fist!
            context.poseStack().scale(1.9F, 1.9F, 1.9F);
            context.poseStack().mulPose(Axis.XP.rotationDegrees(270));
            context.poseStack().translate(0.0D, 0.0D, -0.05D);
        } else {
            // Hang weapons vertically downward from the braided chest rope like BotW!
            context.poseStack().translate(0.0D, -0.25D, -0.06D);
            context.poseStack().mulPose(Axis.ZP.rotationDegrees(135));
            context.poseStack().scale(0.85F, 0.85F, 0.85F);
        }
        super.renderItemForBone(context, bone, itemStack, animatable);
    }
}
