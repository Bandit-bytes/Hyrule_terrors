package net.bandit.hyrule_terrors.entity.client.renderer;

import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.NaviAnimator;
import net.bandit.hyrule_terrors.entity.mobs.NaviEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * AzureLib renderer for Navi, reusing the glowing Zelda Fairy model &amp; animations while dynamically shifting
 * fullbright glowing textures based on Navi's current mood (Blue Idle, Green Discovery, Yellow Hostile, Crimson-Rose
 * Boss).
 */
public class NaviRenderer extends AzEntityRenderer<NaviEntity> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/entity/fairy.geo.json");

    public NaviRenderer(EntityRendererProvider.Context context) {
        super(
            AzEntityRendererConfig.<NaviEntity>builder(navi -> MODEL, navi -> navi.getMoodVariant().texture())
                .setAnimatorProvider(NaviAnimator::new)
                .addRenderLayer(new AzAutoGlowingLayer<>())
                .setScale(0.68F)
                .setShadowRadius(0.10F)
                .build(),
            context
        );
    }

    @Override
    public ResourceLocation getTextureLocation(NaviEntity entity) {
        return config().textureLocation(entity);
    }
}
