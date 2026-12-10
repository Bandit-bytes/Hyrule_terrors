package net.bandit.fabric.client;

import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.bandit.hyrule_terrors.HyruleTerrorsClientMod;
import net.bandit.hyrule_terrors.horse.AncientHorseClient;
import net.bandit.hyrule_terrors.navi.NaviClient;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public final class hyrule_terrorsHyruleTerrorsModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMappingRegistry.register(AncientHorseClient.SUMMON_KEY);
        KeyMappingRegistry.register(NaviClient.INSPECT_KEY);
        HyruleTerrorsClientMod.initClient();
        HyruleTerrorsClientMod.registerEntityRenderers(EntityRendererRegistry::register);
        HyruleTerrorsClientMod.registerBlockEntityRenderers(BlockEntityRenderers::register);
        HyruleTerrorsClientMod.initClientAzRenders();
        HyruleTerrorsClientMod.registerItemProperties();
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.BOKOBLIN_HEAD.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.BOKOBLIN_WALL_HEAD.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.GREAT_FAIRY_FOUNTAIN.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.COOKING_POT.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.KOROK_LEAF_PILE.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.KOROK_FLOWER_BUD.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.KOROK_PINWHEEL_STUMP.get(), RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockRegistry.KOROK_CAMP_MARKER.get(), RenderType.cutout());
    }
}
