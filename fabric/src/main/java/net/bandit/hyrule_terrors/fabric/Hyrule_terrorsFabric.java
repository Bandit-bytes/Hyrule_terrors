package net.bandit.hyrule_terrors.fabric;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.fabric.compat.trinkets.TrinketsCompat;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class Hyrule_terrorsFabric implements ModInitializer {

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
