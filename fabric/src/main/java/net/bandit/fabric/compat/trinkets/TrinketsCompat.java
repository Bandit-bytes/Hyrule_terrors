package net.bandit.fabric.compat.trinkets;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Optional Fabric Trinkets integration for the Fairy Charm. Loaded strictly when {@code trinkets} is present at
 * runtime.
 */
public final class TrinketsCompat {

    private TrinketsCompat() {}

    public static void init() {
        NaviManager.registerCharmCheck(TrinketsCompat::hasEquippedCharm);
        TrinketsApi.registerTrinket(
            ItemRegistry.FAIRY_CHARM.get(),
            new Trinket() {

                @Override
                public void onEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
                    if (!entity.level().isClientSide && entity instanceof ServerPlayer sp) {
                        NaviManager.onCharmEquipped(sp);
                    }
                }

                @Override
                public void onUnequip(ItemStack stack, SlotReference slot, LivingEntity entity) {
                    if (
                        !entity.level().isClientSide
                            && entity instanceof ServerPlayer sp
                            && !sp.hasDisconnected()
                            && !hasEquippedCharm(sp)
                    ) {
                        NaviManager.onCharmUnequipped(sp);
                    }
                }
            }
        );
    }

    public static boolean hasEquippedCharm(ServerPlayer player) {
        return TrinketsApi.getTrinketComponent(player)
            .map(comp -> comp.isEquipped(ItemRegistry.FAIRY_CHARM.get()))
            .orElse(false);
    }
}
