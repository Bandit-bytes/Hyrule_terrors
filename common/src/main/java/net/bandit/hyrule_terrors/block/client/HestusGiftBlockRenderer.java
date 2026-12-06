package net.bandit.hyrule_terrors.block.client;

import mod.azure.azurelib.common.render.block.AzBlockEntityRenderer;
import mod.azure.azurelib.common.render.block.AzBlockEntityRendererConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.entity.HestusGiftBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HestusGiftBlockRenderer extends AzBlockEntityRenderer<HestusGiftBlockEntity> {

    private static final ResourceLocation MODEL = HyruleTerrorsMod.modResource("geo/block/hestus_gift.geo.json");

    private static final ResourceLocation TEXTURE = HyruleTerrorsMod.modResource("textures/block/hestus_gift.png");

    public HestusGiftBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(
            AzBlockEntityRendererConfig.<HestusGiftBlockEntity>builder(be -> MODEL, be -> TEXTURE).build()
        );
    }
}
