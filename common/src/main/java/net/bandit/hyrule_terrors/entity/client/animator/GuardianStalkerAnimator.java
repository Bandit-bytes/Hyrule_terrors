package net.bandit.hyrule_terrors.entity.client.animator;

import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import mod.azure.azurelib.common.animation.pose.AzPoseBone;
import mod.azure.azurelib.common.animation.pose.AzPoseModifierRegistry;
import mod.azure.azurelib.common.model.AzBakedModel;
import mod.azure.azurelib.common.model.AzBone;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.GuardianStalker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3fc;

public class GuardianStalkerAnimator extends AzEntityAnimator<GuardianStalker> {

    private static final ResourceLocation ANIMATIONS = HyruleTerrorsMod.modResource(
        "animations/entity/guardian_stalker.animation.json"
    );

    private static final String[] LEG_BONES = { "leg_1", "leg_2", "leg_3", "leg_4", "leg_5", "leg_6" };

    private static final String[] LEG_MID_BONES = {
        "leg_1_mid",
        "leg_2_mid",
        "leg_3_mid",
        "leg_4_mid",
        "leg_5_mid",
        "leg_6_mid"
    };

    private static final String[] LEG_LOW_BONES = {
        "leg_1_low",
        "leg_2_low",
        "leg_3_low",
        "leg_4_low",
        "leg_5_low",
        "leg_6_low"
    };

    public GuardianStalkerAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<GuardianStalker> container) {
        container.add(
            AzAnimationController.builder(this, "base_controller")
                .setTransitionLength(2)
                .build()
        );
    }

    /**
     * Independent 360-degree turret head tracking via AzureLib's pose layer so both the main textured pass and
     * {@code AzAutoGlowingLayer} share the exact same head + eye rotation without polluting animation transitions or
     * bone-cache snapshots across frames.
     */
    @Override
    protected void registerPoseModifiers(AzPoseModifierRegistry<GuardianStalker> registry) {
        registry.add("leg_loss_collapse", pose -> {
            GuardianStalker guardian = pose.animatable();
            int state = guardian.getGuardianState();
            if (state == GuardianStalker.STATE_DORMANT) {
                return;
            }

            float partialTicks = pose.partialTick();
            float dropY = guardian.getInterpolatedBodyDrop(partialTicks);
            float tiltX = guardian.getInterpolatedTiltX(partialTicks);
            float tiltZ = guardian.getInterpolatedTiltZ(partialTicks);
            if (Math.abs(dropY) < 0.01F && Math.abs(tiltX) < 0.001F && Math.abs(tiltZ) < 0.001F) {
                return;
            }

            AzPoseBone body = pose.bone("body");
            if (!body.exists()) {
                return;
            }

            // Clamp combined vertical drop so eye_stun / death never sink the hull underground
            Vector3fc animPos = body.animatedPosition();
            float clampedY = Math.max(GuardianStalker.GROUND_FLOOR_DROP, animPos.y() + dropY);
            body.setPosition(animPos.x(), clampedY, animPos.z());

            // Damp leg-loss tilt during death so death's own collapse tilt doesn't over-rotate
            float tiltScale = state == GuardianStalker.STATE_DEAD ? 0.35F : 1.0F;
            float appliedTiltX = tiltX * tiltScale;
            float appliedTiltZ = tiltZ * tiltScale;
            body.rotate(appliedTiltX, 0.0F, appliedTiltZ);

            // Flex surviving legs so low/side legs crouch neatly and high-side legs reach down to brace
            float tiltMag = Mth.sqrt(appliedTiltX * appliedTiltX + appliedTiltZ * appliedTiltZ);
            float dirX = tiltMag > 1.0E-4F ? -appliedTiltZ / tiltMag : 0.0F;
            float dirZ = tiltMag > 1.0E-4F ? appliedTiltX / tiltMag : 0.0F;

            for (int i = 0; i < 6; i++) {
                if (!guardian.isLegIntact(i)) {
                    continue;
                }
                float legRad = GuardianStalker.getLegAngleDeg(i) * Mth.DEG_TO_RAD;
                float lx = Mth.sin(legRad);
                float lz = -Mth.cos(legRad);
                float dot = lx * dirX + lz * dirZ;
                float bodyLift = -dot * tiltMag;
                float unfoldedFootShift = dropY + 30.0F * Mth.sin(bodyLift);

                float fold = Mth.clamp(-unfoldedFootShift / 12.0F, 0.0F, 1.0F);
                float reach = Mth.clamp(unfoldedFootShift / 13.0F, 0.0F, 0.85F);
                if (fold < 0.01F && reach < 0.01F) {
                    continue;
                }

                AzPoseBone upper = pose.bone(LEG_BONES[i]);
                AzPoseBone mid = pose.bone(LEG_MID_BONES[i]);
                AzPoseBone low = pose.bone(LEG_LOW_BONES[i]);
                if (upper.exists()) {
                    upper.rotateDegrees(36.0F * fold - 26.0F * reach, 0.0F, 0.0F);
                }
                if (mid.exists()) {
                    mid.rotateDegrees(-24.0F * fold + 16.0F * reach, 0.0F, 0.0F);
                }
                if (low.exists()) {
                    low.rotateDegrees(38.0F * fold, 0.0F, 0.0F);
                }
            }
        });

        registry.add("turret_head_tracking", pose -> {
            GuardianStalker guardian = pose.animatable();
            int state = guardian.getGuardianState();
            if (state == GuardianStalker.STATE_DORMANT) {
                return;
            }

            AzPoseBone head = pose.bone("head");
            if (!head.exists()) {
                return;
            }

            float partialTicks = pose.partialTick();
            float bodyYaw = Mth.rotLerp(partialTicks, guardian.yBodyRotO, guardian.yBodyRot);
            float turretYaw = guardian.getInterpolatedTurretYaw(partialTicks);
            float relYawRad = -Mth.wrapDegrees(turretYaw - bodyYaw) * Mth.DEG_TO_RAD;

            if (
                state == GuardianStalker.STATE_ACTIVE
                    || state == GuardianStalker.STATE_TARGET_LOCK
                    || state == GuardianStalker.STATE_LASER_FIRE
            ) {
                // Keep animated pitch/roll stabilization while locking turret yaw dead-center on target / scan yaw
                Vector3fc animRot = head.animatedRotation();
                head.setRotation(animRot.x(), relYawRad, animRot.z());
            } else {
                // Additive during awaken / eye_stun / death so animated flinches & spins start from current aim
                head.rotate(0.0F, relYawRad, 0.0F);
            }
        });
    }

    @Override
    public void setCustomAnimations(GuardianStalker guardian, float partialTicks) {
        super.setCustomAnimations(guardian, partialTicks);

        AzBakedModel model = this.context().boneCache().getBakedModel();
        if (model == null) {
            return;
        }

        // Hide severed spider leg chains while leaving persistent hip stumps visible
        for (int i = 0; i < 6; i++) {
            AzBone leg = model.getBoneOrNull(LEG_BONES[i]);
            if (leg != null) {
                leg.setHidden(!guardian.isLegIntact(i));
            }
        }
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(GuardianStalker animatable) {
        return ANIMATIONS;
    }
}
