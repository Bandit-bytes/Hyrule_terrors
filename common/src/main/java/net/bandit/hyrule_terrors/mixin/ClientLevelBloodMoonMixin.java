package net.bandit.hyrule_terrors.mixin;

import net.bandit.hyrule_terrors.bloodmoon.BloodMoonClientState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientLevelBloodMoonMixin {

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void hyruleTerrors$tintBloodMoonSky(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        float t = BloodMoonClientState.getIntensity();
        if (t <= 0.001F) {
            return;
        }
        Vec3 base = cir.getReturnValue();
        double blend = 0.78D * t;
        cir.setReturnValue(
            new Vec3(
                Mth.lerp(blend, base.x, 0.36D),
                Mth.lerp(blend, base.y, 0.03D),
                Mth.lerp(blend, base.z, 0.05D)
            )
        );
    }

    @Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
    private void hyruleTerrors$tintBloodMoonClouds(float partialTick, CallbackInfoReturnable<Vec3> cir) {
        float t = BloodMoonClientState.getIntensity();
        if (t <= 0.001F) {
            return;
        }
        Vec3 base = cir.getReturnValue();
        double blend = 0.82D * t;
        cir.setReturnValue(
            new Vec3(
                Mth.lerp(blend, base.x, 0.44D),
                Mth.lerp(blend, base.y, 0.06D),
                Mth.lerp(blend, base.z, 0.07D)
            )
        );
    }
}
