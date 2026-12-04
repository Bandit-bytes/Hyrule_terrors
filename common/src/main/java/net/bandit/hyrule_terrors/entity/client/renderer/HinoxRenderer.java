package net.bandit.hyrule_terrors.entity.client.renderer;

import mod.azure.azurelib.render.entity.AzEntityRenderer;
import mod.azure.azurelib.render.entity.AzEntityRendererConfig;
import mod.azure.azurelib.render.layer.AzAutoGlowingLayer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.client.animator.HinoxAnimator;
import net.bandit.hyrule_terrors.entity.client.renderer.layer.HinoxItemLayer;
import net.bandit.hyrule_terrors.entity.mobs.Hinox;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HinoxRenderer extends AzEntityRenderer<Hinox> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource(
        "geo/entity/hinox.geo.json"
    );

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/hinox.png"
    );

    public HinoxRenderer(EntityRendererProvider.Context context) {
        super(
            AzEntityRendererConfig.<Hinox>builder(MODEL, TEXTURE)
                .setAnimatorProvider(HinoxAnimator::new)
                .addRenderLayer(new AzAutoGlowingLayer<>())
                .addRenderLayer(new HinoxItemLayer())
                .setScale(1.38F)
                .setDeathMaxRotation(0.0F)
                .setShadowRadius(2.6F)
                .build(),
            context
        );
    }

    @Override
    public ResourceLocation getTextureLocation(Hinox entity) {
        return config().textureLocation(entity);
    }
}
