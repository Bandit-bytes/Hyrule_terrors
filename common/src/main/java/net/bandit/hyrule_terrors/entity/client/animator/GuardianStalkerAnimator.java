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
