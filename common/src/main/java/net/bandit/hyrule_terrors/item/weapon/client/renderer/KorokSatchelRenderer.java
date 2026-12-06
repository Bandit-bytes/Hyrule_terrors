package net.bandit.hyrule_terrors.item.weapon.client.renderer;

import mod.azure.azurelib.common.render.item.AzItemRenderer;
import mod.azure.azurelib.common.render.item.AzItemRendererConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.resources.ResourceLocation;

public class KorokSatchelRenderer extends AzItemRenderer {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/item/korok_satchel.geo.json");

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/item/korok_satchel_3d.png");

    public KorokSatchelRenderer() {
        super(
            AzItemRendererConfig.builder(itemStack -> MODEL, itemStack -> TEXTURE)
                .useEntityGuiLighting()
                .useNewOffset(true)
                .build()
        );
    }
}
