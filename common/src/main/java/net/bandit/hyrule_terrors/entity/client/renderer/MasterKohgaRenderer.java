package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.MasterKohgaAnimator;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * AzureLib renderer for Master Kohga, Leader of the Yiga Clan. Renders his glowing crimson Yiga Barrier rings whenever
 * his barrier is active and dizzy orbiting gold stars above his head whenever he self-bonks into a stun!
 */
public class MasterKohgaRenderer extends AzEntityRenderer<MasterKohga> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource(
        "geo/entity/master_kohga.geo.json"
    );

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/master_kohga.png"
    );

    public MasterKohgaRenderer(EntityRendererProvider.Context context) {
        super(
            AzEntityRendererConfig.<MasterKohga>builder(MODEL, TEXTURE)
                .setAnimatorProvider(MasterKohgaAnimator::new)
                .setScale(0.92F)
                .setShadowRadius(0.65F)
                .build(),
            context
        );
    }

    @Override
    public ResourceLocation getTextureLocation(MasterKohga entity) {
        return TEXTURE;
    }

    @Override
    public void render(
        MasterKohga entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

        if (!entity.isAlive()) {
            return;
        }
        float time = entity.tickCount + partialTick;
        if (entity.hasBarrier()) {
            renderYigaBarrier(entity, time, poseStack, bufferSource);
        } else if (entity.getBossState() == MasterKohga.STATE_STUNNED) {
            renderDizzyStars(time, poseStack, bufferSource);
        }
    }

    private void renderYigaBarrier(
        MasterKohga entity,
        float time,
        PoseStack poseStack,
        MultiBufferSource bufferSource
    ) {
        boolean floating = entity.isLevitating();
        float centerY = floating ? 1.55F : 1.15F;
        float pulse = 0.96F + 0.05F * Mth.sin(time * 0.24F);
        float radius = 1.28F * pulse;

        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

        // Primary crimson hexagonal ward ring
        poseStack.pushPose();
        poseStack.translate(0.0F, centerY, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(time * 3.8F));
        poseStack.mulPose(Axis.XP.rotationDegrees(14.0F));
        Matrix4f m1 = poseStack.last().pose();
        KohgaBoulderRenderer.emitRing(vc, m1, radius, 0.075F, 6, 235, 32, 46, 170);
        KohgaBoulderRenderer.emitRing(vc, m1, radius * 0.96F, 0.035F, 6, 255, 196, 84, 210);
        poseStack.popPose();

        // Counter-rotating tilted outer Yiga sigil ring
        poseStack.pushPose();
        poseStack.translate(0.0F, centerY, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-time * 5.2F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(26.0F));
        Matrix4f m2 = poseStack.last().pose();
        KohgaBoulderRenderer.emitRing(vc, m2, radius * 1.06F, 0.055F, 6, 215, 22, 36, 130);
        poseStack.popPose();
    }

    private void renderDizzyStars(float time, PoseStack poseStack, MultiBufferSource bufferSource) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 2.05F, 0.0F);
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());
        for (int i = 0; i < 3; i++) {
            float angle = (time * 0.22F) + (i * (float) (Math.PI * 2.0D / 3.0D));
            float sx = Mth.cos(angle) * 0.62F;
            float sz = Mth.sin(angle) * 0.62F;
            float sy = Mth.sin(time * 0.35F + i * 2.0F) * 0.08F;
            GuardianStalkerRenderer.emitStarFlare(vc, mat, sx, sy, sz, 0.14F, 255, 224, 64, 240);
        }
        poseStack.popPose();
    }
}
