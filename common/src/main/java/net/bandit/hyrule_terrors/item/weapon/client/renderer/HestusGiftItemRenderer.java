package net.bandit.hyrule_terrors.item.weapon.client.renderer;

import mod.azure.azurelib.common.render.item.AzItemRenderer;
import mod.azure.azurelib.common.render.item.AzItemRendererConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.resources.ResourceLocation;

public class HestusGiftItemRenderer extends AzItemRenderer {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/block/hestus_gift.geo.json");

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/block/hestus_gift.png");

    public HestusGiftItemRenderer() {
        super(
            AzItemRendererConfig.builder(itemStack -> MODEL, itemStack -> TEXTURE)
                .useEntityGuiLighting()
                .useNewOffset(true)
                .build()
        );
    }
}
