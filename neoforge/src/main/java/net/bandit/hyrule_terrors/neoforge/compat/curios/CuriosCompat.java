package net.bandit.hyrule_terrors.neoforge.compat.curios;

import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Optional NeoForge Curios integration for the Fairy Charm. Loaded strictly when {@code curios} is present at runtime.
 */
public final class CuriosCompat {

    private CuriosCompat() {}

    public static void init() {
        NaviManager.registerCharmCheck(CuriosCompat::hasEquippedCharm);
        CuriosApi.registerCurio(
            ItemRegistry.FAIRY_CHARM.get(),
            new ICurioItem() {

                @Override
                public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
                    if (
                        !prevStack.is(stack.getItem())
                            && slotContext.entity() instanceof ServerPlayer sp
                            && !sp.level().isClientSide
                    ) {
                        NaviManager.onCharmEquipped(sp);
                    }
                }

                @Override
                public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
                    if (
                        !newStack.is(stack.getItem())
                            && slotContext.entity() instanceof ServerPlayer sp
                            && !sp.level().isClientSide
                            && !sp.hasDisconnected()
                            && !hasEquippedCharm(sp)
                    ) {
                        NaviManager.onCharmUnequipped(sp);
                    }
                }

                @Override
                public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
                    // Keep right-clicking the charm in hand as a smooth summon/dismiss toggle.
                    return false;
                }

                @Override
                public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
                    return new ICurio.SoundInfo(SoundRegistry.NAVI_CHIME.get(), 0.75F, 1.15F);
                }
            }
        );
    }

    public static boolean hasEquippedCharm(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
            .map(inv -> inv.isEquipped(ItemRegistry.FAIRY_CHARM.get()))
            .orElse(false);
    }
}
