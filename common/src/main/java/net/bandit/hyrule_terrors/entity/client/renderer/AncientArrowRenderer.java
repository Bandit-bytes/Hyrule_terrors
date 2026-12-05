package net.bandit.hyrule_terrors.entity.client.renderer;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.projectile.AncientArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Renders the Ancient Arrow projectile with a fullbright luminous cyan Sheikah daggerhead tip. */
public class AncientArrowRenderer extends ArrowRenderer<AncientArrowEntity> {

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/projectiles/ancient_arrow.png"
    );

    public AncientArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(AncientArrowEntity entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(AncientArrowEntity entity, BlockPos pos) {
        return 15;
    }
}
