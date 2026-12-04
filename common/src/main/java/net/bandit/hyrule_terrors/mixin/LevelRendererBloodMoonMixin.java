package net.bandit.hyrule_terrors.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonClientState;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererBloodMoonMixin {

    @Inject(
        method = "renderSky",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V",
            ordinal = 1,
            shift = At.Shift.AFTER
        )
    )
    private void hyruleTerrors$tintBloodMoonQuad(
        PoseStack poseStack,
        Matrix4f projectionMatrix,
        float partialTick,
        Camera camera,
        boolean isFoggy,
        Runnable skyFogSetup,
        CallbackInfo ci
    ) {
        float t = BloodMoonClientState.getIntensity();
        if (t > 0.001F) {
            RenderSystem.setShaderColor(1.0F, 1.0F - 0.86F * t, 1.0F - 0.90F * t, 1.0F);
        }
    }

    @Inject(
        method = "renderSky",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getStarBrightness(F)F"
        )
    )
    private void hyruleTerrors$resetAfterBloodMoon(
        PoseStack poseStack,
        Matrix4f projectionMatrix,
        float partialTick,
        Camera camera,
        boolean isFoggy,
        Runnable skyFogSetup,
        CallbackInfo ci
    ) {
        if (BloodMoonClientState.getIntensity() > 0.001F) {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
