package net.bandit.fabric;

import net.bandit.fabric.compat.trinkets.TrinketsCompat;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class hyrule_terrorsHyruleTerrorsModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        HyruleTerrorsMod.init();
        HyruleTerrorsMod.initAzIdentityRegistry();
        HTWandererTradesFabric.init();
        if (FabricLoader.getInstance().isModLoaded("trinkets")) {
            TrinketsCompat.init();
        }
    }
}
