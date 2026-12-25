package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.GuardianLaserEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Renders the Stage-2 Guardian plasma laser bolt as a blazing multi-layered glowing energy beam aligned to its travel
 * vector (intense Sheikah cyan + magenta outer aura when fired; blazing gold-cyan when Perfect-Parried back!).
 */
public class GuardianLaserRenderer extends EntityRenderer<GuardianLaserEntity> {

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/guardian_stalker.png"
    );

    public GuardianLaserRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
        GuardianLaserEntity entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        Vec3 vel = entity.getDeltaMovement();
        if (vel.lengthSqr() < 1.0E-5D) {
            return;
        }
        Vec3 dir = vel.normalize();
        Vec3 upRef = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 side1 = dir.cross(upRef).normalize();
        Vec3 side2 = dir.cross(side1).normalize();

        boolean reflected = entity.isReflected();
        boolean malice = entity.isMalice();
        double beamLen = reflected ? 4.8D : 4.2D;
        Vec3 tailStart = dir.scale(-beamLen);
        Vec3 beamDelta = dir.scale(beamLen + 0.45D);

        poseStack.pushPose();
        poseStack.translate(tailStart.x, tailStart.y, tailStart.z);
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

        if (reflected) {
            if (malice) {
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.36F, 255, 195, 50, 185);
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.21F, 255, 115, 45, 230);
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.11F, 255, 252, 225, 255);
            } else {
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.36F, 255, 200, 55, 175);
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.21F, 120, 245, 255, 225);
                GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.11F, 250, 255, 255, 255);
            }
        } else if (malice) {
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.35F, 220, 20, 32, 165);
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.21F, 255, 85, 22, 230);
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.10F, 255, 240, 175, 255);
        } else {
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.33F, 255, 45, 145, 140);
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.20F, 35, 215, 255, 220);
            GuardianStalkerRenderer.emitCrossBeam(vc, mat, beamDelta, side1, side2, 0.10F, 235, 255, 255, 255);
        }

        int flareR = (reflected || malice) ? 255 : 140;
        int flareG = malice ? (reflected ? 225 : 110) : 245;
        int flareB = malice ? (reflected ? 120 : 35) : 255;
        GuardianStalkerRenderer.emitStarFlare(
            vc,
            mat,
            (float) beamDelta.x,
            (float) beamDelta.y,
            (float) beamDelta.z,
            reflected ? 0.54F : 0.46F,
            flareR,
            flareG,
            flareB,
            245
        );

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(GuardianLaserEntity entity) {
        return TEXTURE;
    }
}
