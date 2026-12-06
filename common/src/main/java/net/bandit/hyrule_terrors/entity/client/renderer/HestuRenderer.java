package net.bandit.hyrule_terrors.entity.client.renderer;

import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.HestuAnimator;
import net.bandit.hyrule_terrors.entity.mobs.HestuEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HestuRenderer extends AzEntityRenderer<HestuEntity> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/entity/hestu.geo.json");

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/entity/hestu.png");

    public HestuRenderer(EntityRendererProvider.Context context) {
        super(
            AzEntityRendererConfig.<HestuEntity>builder(hestu -> MODEL, hestu -> TEXTURE)
                .setAnimatorProvider(HestuAnimator::new)
                .setScale(0.95F)
                .setShadowRadius(0.85F)
                .build(),
            context
        );
    }

    @Override
    public ResourceLocation getTextureLocation(HestuEntity entity) {
        return config().textureLocation(entity);
    }
}
