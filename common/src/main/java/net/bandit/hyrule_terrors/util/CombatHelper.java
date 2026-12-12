package net.bandit.hyrule_terrors.util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public final class CombatHelper {

    private CombatHelper() {}

    public static boolean dealBonusDamage(LivingEntity target, DamageSource source, float amount) {
        if (amount <= 0.0F || !target.isAlive()) {
            return false;
        }
        target.invulnerableTime = 0;
        return target.hurt(source, amount);
    }
}
