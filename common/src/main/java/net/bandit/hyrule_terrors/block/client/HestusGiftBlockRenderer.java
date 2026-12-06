package net.bandit.hyrule_terrors.block.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.bandit.hyrule_terrors.block.HestusGiftBlock;
import net.bandit.hyrule_terrors.block.entity.HestusGiftBlockEntity;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.HestusGiftItemRenderer;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class HestusGiftBlockRenderer implements BlockEntityRenderer<HestusGiftBlockEntity> {

    private final HestusGiftItemRenderer itemRenderer = new HestusGiftItemRenderer();
    private ItemStack renderStack;

    public HestusGiftBlockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(
        HestusGiftBlockEntity blockEntity,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay
    ) {
        if (this.renderStack == null) {
            this.renderStack = new ItemStack(BlockRegistry.HESTUS_GIFT_ITEM.get());
        }
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(HestusGiftBlock.FACING)
            ? state.getValue(HestusGiftBlock.FACING)
            : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        switch (facing) {
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
            default -> {}
        }
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        this.itemRenderer.renderByItem(this.renderStack, ItemDisplayContext.NONE, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
