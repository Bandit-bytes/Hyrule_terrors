package net.bandit.hyrule_terrors.entity.client.animator;

import mod.azure.azurelib.common.animation.AzAnimatorConfig;
import mod.azure.azurelib.common.animation.controller.AzAnimationController;
import mod.azure.azurelib.common.animation.controller.AzAnimationControllerContainer;
import mod.azure.azurelib.common.animation.impl.AzEntityAnimator;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class KorokAnimator extends AzEntityAnimator<KorokEntity> {

    private final ResourceLocation animationLocation;

    public KorokAnimator(KorokVariant variant) {
        super(AzAnimatorConfig.defaultConfig());
        this.animationLocation = variant.animationLocation();
    }

    @Override
    public void registerControllers(AzAnimationControllerContainer<KorokEntity> container) {
        container.add(AzAnimationController.builder(this, "base_controller").build());
    }

    @Override
    public @NotNull ResourceLocation getAnimationLocation(KorokEntity animatable) {
        return animationLocation;
    }
}
