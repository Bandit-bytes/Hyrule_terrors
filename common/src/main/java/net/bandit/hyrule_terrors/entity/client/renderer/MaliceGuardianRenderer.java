package net.bandit.hyrule_terrors.entity.client.renderer;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class MaliceGuardianRenderer extends GuardianStalkerRenderer {

    private static final ResourceLocation MALICE_TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/malice_guardian.png"
    );

    public MaliceGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, MALICE_TEXTURE);
    }
}
