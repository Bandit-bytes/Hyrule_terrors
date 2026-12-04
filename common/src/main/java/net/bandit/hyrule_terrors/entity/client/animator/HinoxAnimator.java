package net.bandit.hyrule_terrors.entity.client.animator;

import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.Hinox;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class HinoxAnimator extends AzEntityAnimator<Hinox> {

    private static final ResourceLocation ANIMATIONS = HyruleTerrorsMod.modResource(
        "animations/entity/hinox.animation.json"
    );

    public HinoxAnimator() {
        super(AzAnimatorConfig.defaultConfig());
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<Hinox> container) {
        container.add(
            AzAnimationController.builder(this, "base_controller")
                .setTransitionLength(2)
                .build()
        );
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(Hinox animatable) {
        return ANIMATIONS;
    }
}
