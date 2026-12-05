package net.bandit.hyrule_terrors.mixin;

import net.bandit.hyrule_terrors.horse.AncientHorseManager;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseAncientMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void hyruleTerrors$tickAncientHorseArmor(CallbackInfo ci) {
        AncientHorseManager.tickHorse((AbstractHorse) (Object) this);
    }

    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float hyruleTerrors$reduceFallDistance(float fallDistance) {
        if (AncientHorseManager.isWearingAncientArmor((AbstractHorse) (Object) this)) {
            return Math.max(0.0F, fallDistance - 4.0F);
        }
        return fallDistance;
    }
}
