package net.bandit.hyrule_terrors.mixin;

import net.bandit.hyrule_terrors.horse.AncientHorseManager;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseAncientMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void hyruleTerrors$tickAncientHorseArmor(CallbackInfo ci) {
        AncientHorseManager.tickHorse((AbstractHorse) (Object) this);
    }
}
