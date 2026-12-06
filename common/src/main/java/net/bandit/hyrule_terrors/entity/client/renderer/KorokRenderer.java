package net.bandit.hyrule_terrors.entity.client.renderer;

import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.bandit.hyrule_terrors.entity.client.animator.KorokAnimator;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class KorokRenderer extends AzEntityRenderer<KorokEntity> {

    public KorokRenderer(EntityRendererProvider.Context context, KorokVariant variant) {
        super(
            AzEntityRendererConfig.<KorokEntity>builder(
                korok -> variant.modelLocation(),
                korok -> variant.textureLocation()
            )
                .setAnimatorProvider(() -> new KorokAnimator(variant))
                .setShadowRadius(variant == KorokVariant.BACKPACK ? 0.36F : 0.28F)
                .build(),
            context
        );
    }

    @Override
    public net.minecraft.resources.ResourceLocation getTextureLocation(KorokEntity entity) {
        return config().textureLocation(entity);
    }
}
