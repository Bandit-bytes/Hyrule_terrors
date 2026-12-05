package net.bandit.hyrule_terrors.item.armor.sets;

import net.bandit.hyrule_terrors.item.armor.ZeldaArmorMaterials;
import net.bandit.hyrule_terrors.util.ArmorSetHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Sheikah Stealth Armor Set (BotW): lightweight shinobi cloth that silences footsteps around Fairies and sleeping
 * Hinoxes, lets you pilfer Hinox necklace weapons cleanly, and grants Night Speed Up after sunset.
 */
public class StealthArmorItem extends ZeldaSetArmorItem {

    public StealthArmorItem(Type type, Properties properties) {
        super(ZeldaArmorMaterials.STEALTH_ARMOR, type, properties, "stealth_armor");
    }

    @Override
    protected void applySetBonus(Player player) {
        if (!player.level().isDay()) {
            // BotW Night Speed Up
            refresh(player, MobEffects.MOVEMENT_SPEED, 1);
        } else if (player.isCrouching()) {
            // Nimble crouching agility during the day
            refresh(player, MobEffects.MOVEMENT_SPEED, 0);
        }
    }

    public static boolean hasFullStealthSet(LivingEntity entity) {
        return entity != null && ArmorSetHelper.hasFullSet(entity, StealthArmorItem.class);
    }

    public static boolean isSilenced(LivingEntity entity) {
        return entity != null
            && (entity.hasEffect(MobEffects.INVISIBILITY) || hasFullStealthSet(entity));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.LEATHER);
    }
}
