package net.bandit.hyrule_terrors.block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.bandit.hyrule_terrors.block.entity.CookingPotBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renders tossed-in ingredients sitting inside the Cooking Pot and bouncing/swirling joyfully in rhythm while the pot
 * sings and cooks!
 */
public class CookingPotRenderer implements BlockEntityRenderer<CookingPotBlockEntity> {

    private final ItemRenderer itemRenderer;

    public CookingPotRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(
        CookingPotBlockEntity pot,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay
    ) {
        NonNullList<ItemStack> items = pot.getIngredients();
        int count = pot.getIngredientCount();
        if (count == 0) {
            return;
        }

        long gameTime = pot.getLevel() != null ? pot.getLevel().getGameTime() : 0L;
        float time = (gameTime % 24000L) + partialTick;
        boolean cooking = pot.isCooking();
        float cookProgress = cooking
            ? Math.min(1.0F, (pot.getCookingTicks() + partialTick) / CookingPotBlockEntity.COOK_DURATION_TICKS)
            : 0.0F;

        int renderedIdx = 0;
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            float baseAngle = (float) (renderedIdx * (Math.PI * 2.0D / Math.max(1, count)));
            float radius = count == 1 ? 0.0F : 0.16F;
            float angle;
            float yOffset;
            float spinDeg;

            if (cooking) {
                // Swirling & rhythmic bouncing pot hops accelerating toward the finish pop!
                float swirlSpeed = 0.22F + cookProgress * 0.35F;
                angle = baseAngle + time * swirlSpeed;
                float hopPhase = Math.abs((float) Math.sin((time * 0.48F) + renderedIdx * 0.9F));
                yOffset = 0.62F + hopPhase * (0.18F + cookProgress * 0.16F);
                spinDeg = time * (12.0F + cookProgress * 18.0F) + renderedIdx * 55.0F;
                radius *= (1.0F - cookProgress * 0.45F);
            } else {
                angle = baseAngle + time * 0.03F;
                yOffset = 0.59F + (float) Math.sin(time * 0.12F + renderedIdx) * 0.025F;
                spinDeg = (float) Math.toDegrees(angle) + 35.0F;
            }

            double ix = 0.5D + Math.cos(angle) * radius;
            double iz = 0.5D + Math.sin(angle) * radius;

            poseStack.pushPose();
            poseStack.translate(ix, yOffset, iz);
            poseStack.mulPose(Axis.YP.rotationDegrees(spinDeg));
            if (cooking) {
                poseStack.mulPose(Axis.XP.rotationDegrees((float) Math.sin(time * 0.5F + renderedIdx) * 28.0F));
            } else {
                poseStack.mulPose(Axis.XP.rotationDegrees(72.0F));
            }
            poseStack.scale(0.42F, 0.42F, 0.42F);

            this.itemRenderer.renderStatic(
                stack,
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                pot.getLevel() != null ? pot.getLevel() : Minecraft.getInstance().level,
                (int) pot.getBlockPos().asLong() + i
            );
            poseStack.popPose();
            renderedIdx++;
        }
    }
}
