package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.bandit.hyrule_terrors.entity.projectile.KohgaBoulderEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * AzureLib renderer for Master Kohga's spiked stone boulder (Phases 1-2) and Phase 3 giant spiked iron ball. Spins
 * smoothly around the true geometric center of the boulder and renders a crimson telekinetic aura (shifting to radiant
 * gold when deflected back at Master Kohga!).
 */
public class KohgaBoulderRenderer extends AzEntityRenderer<KohgaBoulderEntity> {

    private static final ResourceLocation STONE_MODEL = HyruleTerrorsMod.modResource(
        "geo/entity/kohga_spiky_boulder.geo.json"
    );

    private static final ResourceLocation STONE_TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/kohga_spiky_boulder.png"
    );

    private static final ResourceLocation IRON_MODEL = HyruleTerrorsMod.modResource(
        "geo/entity/kohga_iron_boulder.geo.json"
    );

    private static final ResourceLocation IRON_TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/kohga_iron_boulder.png"
    );

    private final boolean iron;

    public KohgaBoulderRenderer(EntityRendererProvider.Context context, boolean iron) {
        super(
            AzEntityRendererConfig.<KohgaBoulderEntity>builder(
                iron ? IRON_MODEL : STONE_MODEL,
                iron ? IRON_TEXTURE : STONE_TEXTURE
            )
                .addRenderLayer(new AzAutoGlowingLayer<>())
                .setScale(1.0F)
                .setShadowRadius(iron ? 1.15F : 0.65F)
                .build(),
            context
        );
        this.iron = iron;
    }

    @Override
    public ResourceLocation getTextureLocation(KohgaBoulderEntity entity) {
        return this.iron ? IRON_TEXTURE : STONE_TEXTURE;
    }

    @Override
    public void render(
        KohgaBoulderEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        float time = entity.tickCount + partialTick;
        float centerY = this.iron ? 1.1875F : 0.6875F;
        int mode = entity.getMode();

        poseStack.pushPose();
        poseStack.translate(0.0F, centerY, 0.0F);
        if (mode == KohgaBoulderEntity.MODE_ROLLING) {
            Vec3 vel = entity.getDeltaMovement();
            float travelYaw = (float) (Mth.atan2(vel.z, vel.x) * (180.0D / Math.PI)) - 90.0F;
            poseStack.mulPose(Axis.YP.rotationDegrees(-travelYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(time * 22.0F));
        } else if (mode == KohgaBoulderEntity.MODE_THROWN || mode == KohgaBoulderEntity.MODE_REFLECTED) {
            Vec3 vel = entity.getDeltaMovement();
            float travelYaw = vel.horizontalDistanceSqr() > 1.0E-4D
                ? (float) (Mth.atan2(vel.z, vel.x) * (180.0D / Math.PI)) - 90.0F
                : entityYaw;
            // Face the glowing front Yiga Eye toward its flight path while spiraling menacingly!
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - travelYaw));
            poseStack.mulPose(Axis.ZP.rotationDegrees(time * 20.0F));
        } else if (mode == KohgaBoulderEntity.MODE_FALL_ON_KOHGA) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(time * 14.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(time * 18.0F));
        } else {
            // Keep the front-only glowing Yiga Eye staring forward in Kohga's facing direction with a menacing float
            // sway!
            MasterKohga owner = entity.getOwnerEntity();
            float facingYaw = owner != null ? Mth.lerp(partialTick, owner.yBodyRotO, owner.yBodyRot) : entityYaw;
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - facingYaw + Mth.sin(time * 0.09F) * 16.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(time * 0.12F) * 10.0F));
        }
        poseStack.translate(0.0F, -centerY, 0.0F);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();

        // Luminous crimson telekinetic ring (turns radiant gold when reflected back at Kohga!)
        if (
            mode == KohgaBoulderEntity.MODE_HOVER
                || mode == KohgaBoulderEntity.MODE_ORBIT
                || mode == KohgaBoulderEntity.MODE_REFLECTED
        ) {
            renderAuraRing(entity, time, centerY, mode == KohgaBoulderEntity.MODE_REFLECTED, poseStack, bufferSource);
        }
    }

    private void renderAuraRing(
        KohgaBoulderEntity entity,
        float time,
        float centerY,
        boolean reflected,
        PoseStack poseStack,
        MultiBufferSource bufferSource
    ) {
        float radius = (this.iron ? 1.42F : 0.88F) + 0.06F * Mth.sin(time * 0.25F);
        int r = reflected ? 255 : 230;
        int g = reflected ? 215 : 34;
        int b = reflected ? 60 : 48;
        int a = reflected ? 210 : 145;

        poseStack.pushPose();
        poseStack.translate(0.0F, centerY, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * (reflected ? 12.0F : 4.5F)));
        poseStack.mulPose(Axis.XP.rotationDegrees(22.0F * Mth.sin(time * 0.09F)));
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
        emitRing(vc, mat, radius, 0.085F, 12, r, g, b, a);
        poseStack.popPose();
    }

    static void emitRing(
        VertexConsumer vc,
        Matrix4f mat,
        float radius,
        float halfThickness,
        int segments,
        int r,
        int g,
        int b,
        int a
    ) {
        float step = (float) (Math.PI * 2.0D / segments);
        for (int i = 0; i < segments; i++) {
            float a0 = i * step;
            float a1 = (i + 1) * step;
            float x0 = Mth.cos(a0) * radius;
            float z0 = Mth.sin(a0) * radius;
            float x1 = Mth.cos(a1) * radius;
            float z1 = Mth.sin(a1) * radius;

            // Double-sided vertical energy band
            vc.vertex(mat, x0, -halfThickness, z0).color(r, g, b, a).endVertex();
            vc.vertex(mat, x0, halfThickness, z0).color(r, g, b, a).endVertex();
            vc.vertex(mat, x1, halfThickness, z1).color(r, g, b, a).endVertex();
            vc.vertex(mat, x1, -halfThickness, z1).color(r, g, b, a).endVertex();

            vc.vertex(mat, x1, -halfThickness, z1).color(r, g, b, a).endVertex();
            vc.vertex(mat, x1, halfThickness, z1).color(r, g, b, a).endVertex();
            vc.vertex(mat, x0, halfThickness, z0).color(r, g, b, a).endVertex();
            vc.vertex(mat, x0, -halfThickness, z0).color(r, g, b, a).endVertex();
        }
    }
}
