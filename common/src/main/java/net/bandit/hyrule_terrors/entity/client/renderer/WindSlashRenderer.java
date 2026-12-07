package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.WindSlashEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Renders the Windcleaver's piercing Wind-Slash projectile as a blazing curved 3D horizontal crimson-and-silver (or
 * gold-crimson when empowered by Kohga's Mask) crescent energy wave.
 */
public class WindSlashRenderer extends EntityRenderer<WindSlashEntity> {

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/weapon/windcleaver.png");

    public WindSlashRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
        WindSlashEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        float age = entity.tickCount + partialTick;
        float lifeFrac = Mth.clamp(1.0F - Math.max(0.0F, age - (entity.getMaxLifetime() - 4.0F)) / 4.0F, 0.0F, 1.0F);
        if (lifeFrac <= 0.02F) {
            return;
        }
        boolean empowered = entity.isEmpowered();

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.32F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getSlashYaw()));
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getSlashPitch()));
        // Dramatic slight katana diagonal cant!
        poseStack.mulPose(Axis.ZP.rotationDegrees(8.0F));

        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

        // Outer crimson wind aura crescent
        emitCrescentRibbon(vc, mat, 1.48F, 0.62F, 0.14F, 10, 225, 24, 38, (int) (145 * lifeFrac));
        // Core scarlet / Kohga gold-crimson crescent blade
        if (empowered) {
            emitCrescentRibbon(vc, mat, 1.38F, 0.42F, 0.08F, 10, 255, 184, 52, (int) (220 * lifeFrac));
        } else {
            emitCrescentRibbon(vc, mat, 1.38F, 0.42F, 0.08F, 10, 255, 76, 56, (int) (215 * lifeFrac));
        }
        // Razor white-silver cutting front edge
        emitCrescentRibbon(vc, mat, 1.32F, 0.18F, 0.03F, 10, 255, 245, 245, (int) (245 * lifeFrac));

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void emitCrescentRibbon(
        VertexConsumer vc,
        Matrix4f mat,
        float radius,
        float maxChord,
        float halfThicknessY,
        int segments,
        int r,
        int g,
        int b,
        int a
    ) {
        float startAngle = -1.12F;
        float endAngle = 1.12F;
        for (int i = 0; i < segments; i++) {
            float t0 = (float) i / segments;
            float t1 = (float) (i + 1) / segments;
            float ang0 = Mth.lerp(t0, startAngle, endAngle);
            float ang1 = Mth.lerp(t1, startAngle, endAngle);

            // Taper crescent smoothly to razor points at both wingtips!
            float w0 = Mth.sin(t0 * Mth.PI);
            float w1 = Mth.sin(t1 * Mth.PI);
            float innerR0 = radius - maxChord * w0;
            float innerR1 = radius - maxChord * w1;

            float ox0 = Mth.sin(ang0) * radius;
            float oz0 = Mth.cos(ang0) * radius - radius * 0.55F;
            float ox1 = Mth.sin(ang1) * radius;
            float oz1 = Mth.cos(ang1) * radius - radius * 0.55F;

            float ix0 = Mth.sin(ang0) * innerR0;
            float iz0 = Mth.cos(ang0) * innerR0 - radius * 0.55F;
            float ix1 = Mth.sin(ang1) * innerR1;
            float iz1 = Mth.cos(ang1) * innerR1 - radius * 0.55F;

            // Top & bottom double-sided horizontal wind-blade planes
            vc.vertex(mat, ox0, halfThicknessY, oz0).color(r, g, b, a).endVertex();
            vc.vertex(mat, ox1, halfThicknessY, oz1).color(r, g, b, a).endVertex();
            vc.vertex(mat, ix1, 0.0F, iz1).color(r, g, b, a / 2).endVertex();
            vc.vertex(mat, ix0, 0.0F, iz0).color(r, g, b, a / 2).endVertex();

            vc.vertex(mat, ix0, 0.0F, iz0).color(r, g, b, a / 2).endVertex();
            vc.vertex(mat, ix1, 0.0F, iz1).color(r, g, b, a / 2).endVertex();
            vc.vertex(mat, ox1, -halfThicknessY, oz1).color(r, g, b, a).endVertex();
            vc.vertex(mat, ox0, -halfThicknessY, oz0).color(r, g, b, a).endVertex();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(WindSlashEntity entity) {
        return TEXTURE;
    }
}
