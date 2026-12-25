package net.bandit.hyrule_terrors.entity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.GuardianStalkerAnimator;
import net.bandit.hyrule_terrors.entity.mobs.GuardianStalker;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Guardian Stalker renderer:
 * <ul>
 * <li>Emissive cyan eye &amp; magenta Malice conduit glowmask via {@link AzAutoGlowingLayer}.</li>
 * <li>Hides severed {@code leg_1..leg_6} bones while keeping persistent {@code stump_1..stump_6} hip sockets.</li>
 * <li>Independent 360-degree rotating turret {@code head} tracking the synced turret yaw.</li>
 * <li>Live Stage-1 raycasted BotW targeting laser beam &amp; growing eye charge flare during target lock-on.</li>
 * </ul>
 */
public class GuardianStalkerRenderer extends AzEntityRenderer<GuardianStalker> {

    protected static final ResourceLocation MODEL = HyruleTerrorsMod.modResource(
        "geo/entity/guardian_stalker.geo.json"
    );

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/guardian_stalker.png"
    );

    public GuardianStalkerRenderer(EntityRendererProvider.Context context) {
        this(context, TEXTURE);
    }

    protected GuardianStalkerRenderer(EntityRendererProvider.Context context, ResourceLocation texture) {
        super(
            AzEntityRendererConfig.<GuardianStalker>builder(MODEL, texture)
                .setAnimatorProvider(GuardianStalkerAnimator::new)
                .addRenderLayer(new AzAutoGlowingLayer<>())
                .setScale(1.85F)
                .setDeathMaxRotation(0.0F)
                .setShadowRadius(3.25F)
                .build(),
            context
        );
    }

    @Override
    public ResourceLocation getTextureLocation(GuardianStalker entity) {
        return config().textureLocation(entity);
    }

    @Override
    public boolean shouldRender(GuardianStalker entity, Frustum frustum, double camX, double camY, double camZ) {
        if (entity.getGuardianState() == GuardianStalker.STATE_TARGET_LOCK && entity.getLockTicks() > 0) {
            return true;
        }
        return super.shouldRender(entity, frustum, camX, camY, camZ);
    }

    @Override
    public void render(
        GuardianStalker entity,
        float entityYaw,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight
    ) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);

        if (entity.getGuardianState() == GuardianStalker.STATE_TARGET_LOCK && entity.getLockTicks() > 0) {
            renderTargetingLaser(entity, partialTick, poseStack, bufferSource);
        }
    }

    private void renderTargetingLaser(
        GuardianStalker guardian,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource bufferSource
    ) {
        int targetId = guardian.getTargetEntityId();
        Entity target = targetId >= 0 ? guardian.level().getEntity(targetId) : null;
        if (target == null || !target.isAlive()) {
            return;
        }

        double entX = Mth.lerp(partialTick, guardian.xo, guardian.getX());
        double entY = Mth.lerp(partialTick, guardian.yo, guardian.getY());
        double entZ = Mth.lerp(partialTick, guardian.zo, guardian.getZ());

        Vec3 start = guardian.getLaserEyePos(partialTick);
        Vec3 targetCenter = new Vec3(
            Mth.lerp(partialTick, target.xo, target.getX()),
            Mth.lerp(partialTick, target.yo, target.getY()) + target.getBbHeight() * 0.52D,
            Mth.lerp(partialTick, target.zo, target.getZ())
        );

        // Clip beam against solid blocks so cover visibly blocks the targeting laser!
        HitResult blockHit = guardian.level()
            .clip(new ClipContext(start, targetCenter, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, guardian));
        Vec3 end = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : targetCenter;

        Vec3 delta = end.subtract(start);
        double len = delta.length();
        if (len < 0.05D) {
            return;
        }
        Vec3 dir = delta.scale(1.0D / len);

        // Build two orthogonal axes perpendicular to the laser direction
        Vec3 upRef = Math.abs(dir.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 side1 = dir.cross(upRef).normalize();
        Vec3 side2 = dir.cross(side1).normalize();

        float progress = guardian.getLockProgress();
        float time = guardian.tickCount + partialTick;
        float pulse = 0.85F + 0.15F * Mth.sin(time * (0.45F + progress * 1.4F));

        // Beam narrows as lock sharpens and flashes right before discharge!
        boolean finalFlash = progress > 0.80F;
        boolean malice = guardian.isMaliceVariant();
        float outerRadius = Mth.lerp(progress, 0.088F, 0.040F) * pulse;
        float innerRadius = outerRadius * 0.46F;

        int outerR = malice ? (finalFlash ? 255 : 235) : (finalFlash ? 65 : 255);
        int outerG = malice
            ? (finalFlash ? 165 : (int) (22 + progress * 40))
            : (finalFlash ? 225 : (int) (35 + progress * 45));
        int outerB = malice ? (finalFlash ? 40 : 25) : (finalFlash ? 255 : (int) (95 + progress * 45));
        int outerA = (int) (130 + progress * 85);

        int coreR = malice ? 255 : (finalFlash ? 225 : 255);
        int coreG = malice
            ? (finalFlash ? 240 : (int) (85 + progress * 95))
            : (finalFlash ? 252 : (int) (90 + progress * 110));
        int coreB = malice
            ? (finalFlash ? 165 : (int) (30 + progress * 45))
            : (finalFlash ? 255 : (int) (115 + progress * 120));
        int coreA = 235;

        poseStack.pushPose();
        poseStack.translate(start.x - entX, start.y - entY, start.z - entZ);
        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(RenderType.lightning());

        // Crossed outer glow + inner core targeting beam
        emitCrossBeam(vc, mat, delta, side1, side2, outerRadius, outerR, outerG, outerB, outerA);
        emitCrossBeam(vc, mat, delta, side1, side2, innerRadius, coreR, coreG, coreB, coreA);

        // Glowing eye plasma charge flare growing in front of the cyclops lens!
        if (progress > 0.20F) {
            float flareSize = Mth.lerp((progress - 0.20F) / 0.80F, 0.16F, 0.64F) * pulse;
            emitStarFlare(
                vc,
                mat,
                0.0F,
                0.0F,
                0.0F,
                flareSize,
                malice ? 255 : (finalFlash ? 160 : 50),
                malice ? (finalFlash ? 175 : 55) : 235,
                malice ? (finalFlash ? 45 : 20) : 255,
                (int) (180 + progress * 75)
            );
            emitStarFlare(
                vc,
                mat,
                0.0F,
                0.0F,
                0.0F,
                flareSize * 0.52F,
                malice ? 255 : 240,
                malice ? 235 : 255,
                malice ? 165 : 255,
                245
            );
        }

        // Laser reticle dot at the target / wall impact point
        float dotSize = 0.115F + 0.055F * pulse;
        emitStarFlare(
            vc,
            mat,
            (float) delta.x,
            (float) delta.y,
            (float) delta.z,
            dotSize,
            malice ? 255 : (finalFlash ? 140 : 255),
            malice ? (finalFlash ? 200 : 35) : (finalFlash ? 245 : 40),
            malice ? (finalFlash ? 60 : 25) : (finalFlash ? 255 : 80),
            230
        );

        poseStack.popPose();
    }

    static void emitCrossBeam(
        VertexConsumer vc,
        Matrix4f mat,
        Vec3 delta,
        Vec3 s1,
        Vec3 s2,
        float radius,
        int r,
        int g,
        int b,
        int a
    ) {
        emitBeamQuad(vc, mat, delta, s1.scale(radius), r, g, b, a);
        emitBeamQuad(vc, mat, delta, s2.scale(radius), r, g, b, a);
    }

    private static void emitBeamQuad(
        VertexConsumer vc,
        Matrix4f mat,
        Vec3 delta,
        Vec3 off,
        int r,
        int g,
        int b,
        int a
    ) {
        float ox = (float) off.x;
        float oy = (float) off.y;
        float oz = (float) off.z;
        float dx = (float) delta.x;
        float dy = (float) delta.y;
        float dz = (float) delta.z;

        // Double-sided quad so beam is luminous from every viewing angle
        vc.vertex(mat, -ox, -oy, -oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, ox, oy, oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, dx + ox, dy + oy, dz + oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, dx - ox, dy - oy, dz - oz).color(r, g, b, a).endVertex();

        vc.vertex(mat, dx - ox, dy - oy, dz - oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, dx + ox, dy + oy, dz + oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, ox, oy, oz).color(r, g, b, a).endVertex();
        vc.vertex(mat, -ox, -oy, -oz).color(r, g, b, a).endVertex();
    }

    static void emitStarFlare(
        VertexConsumer vc,
        Matrix4f mat,
        float cx,
        float cy,
        float cz,
        float rSize,
        int r,
        int g,
        int b,
        int a
    ) {
        // 3 orthogonal glowing diamond planes forming a crisp fullbright energy orb/star
        emitDiamond(vc, mat, cx, cy, cz, rSize, 0, 0, 0, rSize, 0, r, g, b, a);
        emitDiamond(vc, mat, cx, cy, cz, 0, 0, rSize, 0, rSize, 0, r, g, b, a);
        emitDiamond(vc, mat, cx, cy, cz, rSize, 0, 0, 0, 0, rSize, r, g, b, a);
    }

    private static void emitDiamond(
        VertexConsumer vc,
        Matrix4f mat,
        float cx,
        float cy,
        float cz,
        float ux,
        float uy,
        float uz,
        float vx,
        float vy,
        float vz,
        int r,
        int g,
        int b,
        int a
    ) {
        vc.vertex(mat, cx - ux, cy - uy, cz - uz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx - vx, cy - vy, cz - vz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx + ux, cy + uy, cz + uz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx + vx, cy + vy, cz + vz).color(r, g, b, a).endVertex();

        vc.vertex(mat, cx + vx, cy + vy, cz + vz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx + ux, cy + uy, cz + uz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx - vx, cy - vy, cz - vz).color(r, g, b, a).endVertex();
        vc.vertex(mat, cx - ux, cy - uy, cz - uz).color(r, g, b, a).endVertex();
    }
}
