package net.bandit.hyrule_terrors.util;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public final class ArmorSetHelper {

    public static final int REFRESH_INTERVAL = 20;

    private ArmorSetHelper() {}

    public static boolean hasFullSet(LivingEntity entity, Class<? extends ArmorItem> setClass) {
        return setClass.isInstance(entity.getItemBySlot(EquipmentSlot.HEAD).getItem())
            && setClass.isInstance(entity.getItemBySlot(EquipmentSlot.CHEST).getItem())
            && setClass.isInstance(entity.getItemBySlot(EquipmentSlot.LEGS).getItem())
            && setClass.isInstance(entity.getItemBySlot(EquipmentSlot.FEET).getItem());
    }

    public static boolean shouldTickSetBonus(ItemStack stack, Player player) {
        return !player.level().isClientSide()
            && player.tickCount % REFRESH_INTERVAL == 0
            && player.getItemBySlot(EquipmentSlot.CHEST) == stack;
    }
}
