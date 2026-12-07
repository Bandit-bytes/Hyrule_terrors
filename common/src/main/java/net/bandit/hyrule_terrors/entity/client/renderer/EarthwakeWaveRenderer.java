package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.EarthwakeWaveEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Renders the Yiga Earthwake Scroll's ground-tracking crimson seal ring (expanding into a blazing vertical stone-energy
 * pillar flash upon eruption!).
 */
public class EarthwakeWaveRenderer extends EntityRenderer<EarthwakeWaveEntity> {

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/item/earthwake_scroll.png");

    public EarthwakeWaveRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
        EarthwakeWaveEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        float time = entity.tickCount + partialTick;
        boolean empowered = entity.isEmpowered();
        boolean erupting = entity.isErupting();

        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
        int r = empowered ? 255 : 235;
        int g = empowered ? 190 : 36;
        int b = empowered ? 52 : 44;

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.14F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 14.0F));
        Matrix4f mat = poseStack.last().pose();

        if (erupting) {
            KohgaBoulderRenderer.emitRing(vc, mat, 1.85F, 0.22F, 8, r, g, b, 210);
            poseStack.translate(0.0F, 1.25F, 0.0F);
            Matrix4f topMat = poseStack.last().pose();
            KohgaBoulderRenderer.emitRing(vc, topMat, 1.15F, 1.15F, 6, 255, empowered ? 215 : 88, 60, 175);
        } else {
            KohgaBoulderRenderer.emitRing(vc, mat, 0.92F, 0.08F, 6, r, g, b, 195);
            KohgaBoulderRenderer.emitRing(vc, mat, 0.56F, 0.05F, 6, 255, 224, 108, 220);
        }

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(EarthwakeWaveEntity entity) {
        return TEXTURE;
    }
}
