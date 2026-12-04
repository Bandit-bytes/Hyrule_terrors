package net.bandit.hyrule_terrors.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonClientState;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererBloodMoonMixin {

    @Shadow
    private static float fogRed;

    @Shadow
    private static float fogGreen;

    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void hyruleTerrors$tintBloodMoonFog(
        Camera camera,
        float partialTicks,
        ClientLevel level,
        int renderDistanceChunks,
        float bossColorModifier,
        CallbackInfo ci
    ) {
        float t = BloodMoonClientState.getIntensity();
        if (t <= 0.001F || camera.getFluidInCamera() != FogType.NONE) {
            return;
        }
        float blend = 0.72F * t;
        fogRed = Mth.lerp(blend, fogRed, 0.42F);
        fogGreen = Mth.lerp(blend, fogGreen, 0.04F);
        fogBlue = Mth.lerp(blend, fogBlue, 0.06F);
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }
}
