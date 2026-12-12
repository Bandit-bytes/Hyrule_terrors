package net.bandit.hyrule_terrors.neoforge;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.neoforge.compat.curios.CuriosCompat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import static net.bandit.hyrule_terrors.HyruleTerrorsMod.MOD_ID;

@Mod(MOD_ID)
public final class HyruleTerrorsNeoForge {

    public HyruleTerrorsNeoForge(IEventBus modEventBus) {
        HyruleTerrorsMod.init();
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(HyruleTerrorsMod::initAzIdentityRegistry);
        if (ModList.get().isLoaded("curios")) {
            event.enqueueWork(CuriosCompat::init);
        }
    }
}
