package net.bandit.hyrule_terrors.entity.client.animator;

import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class MasterKohgaAnimator extends AzEntityAnimator<MasterKohga> {

    private static final ResourceLocation ANIMATIONS = HyruleTerrorsMod.modResource(
        "animations/entity/master_kohga.animation.json"
    );

    public MasterKohgaAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<MasterKohga> container) {
        container.add(
            AzAnimationController.builder(this, "base_controller")
                .setTransitionLength(3)
                .build()
        );
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(MasterKohga animatable) {
        return ANIMATIONS;
    }
}
