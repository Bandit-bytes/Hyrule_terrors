package net.bandit.hyrule_terrors.entity.client.renderer;

import mod.azure.azurelib.common.render.entity.AzEntityRenderer;
import mod.azure.azurelib.common.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.common.render.layer.AzAutoGlowingLayer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.FairyAnimator;
import net.bandit.hyrule_terrors.entity.mobs.FairyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class FairyRenderer extends AzEntityRenderer<FairyEntity> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/entity/fairy.geo.json");

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/entity/fairy.png");

    public FairyRenderer(EntityRendererProvider.Context context) {
        super(
            AzEntityRendererConfig.<FairyEntity>builder(MODEL, TEXTURE)
                .setAnimatorProvider(FairyAnimator::new)
                .addRenderLayer(new AzAutoGlowingLayer<>())
                .setScale(0.75F)
                .setShadowRadius(0.15F)
                .build(),
            context
        );
    }
}
