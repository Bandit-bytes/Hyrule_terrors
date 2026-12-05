package net.bandit.hyrule_terrors.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.item.AncientHorseArmorItem;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HorseArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Enhances vanilla {@link HorseArmorLayer} when a horse wears {@link AncientHorseArmorItem}:
 * <ol>
 * <li>Draws a fullbright emissive glow pass for the glowing cyan Sheikah neck cores, chest core, and fiery-orange
 * saddle/croup flame runes.</li>
 * <li>Draws zero-mixel 3D BotW Ancient Bridle &amp; Saddle crests (curved Sheikah brow horn, twin mane scroll crests,
 * sculpted saddle pommel/cantle, and croup arch) locked to the horse's animated head and body parts.</li>
 * </ol>
 */
@Mixin(HorseArmorLayer.class)
public abstract class HorseArmorLayerAncientMixin {

    @Unique
    private static final ResourceLocation ANCIENT_GLOW_TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/horse/armor/ancient_horse_armor_glowmask.png"
    );

    @Unique
    private static final ResourceLocation ANCIENT_CRESTS_TEXTURE = HyruleTerrorsMod.modResource(
        "textures/entity/horse/armor/ancient_horse_armor_crests.png"
    );

    @Unique
    private static ModelPart hyruleTerrors$headCrests;

    @Unique
    private static ModelPart hyruleTerrors$bodyCrests;

    @Shadow
    @Final
    private HorseModel<Horse> model;

    @Inject(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/horse/Horse;FFFFFF)V",
        at = @At("TAIL")
    )
    private void hyruleTerrors$renderAncientExtras(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        int packedLight,
        Horse horse,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch,
        CallbackInfo ci
    ) {
        if (!(horse.getArmor().getItem() instanceof AncientHorseArmorItem)) {
            return;
        }

        // 1. Fullbright emissive Sheikah cyan cores & fiery-orange flame runes
        VertexConsumer glowConsumer = bufferSource.getBuffer(RenderType.eyes(ANCIENT_GLOW_TEXTURE));
        this.model.renderToBuffer(
            poseStack,
            glowConsumer,
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );

        // 2. Zero-mixel 3D BotW Ancient Bridle & Saddle crests anchored to animated horse bones
        hyruleTerrors$ensureCrestsBaked();
        HorseModelAccessor accessor = (HorseModelAccessor) this.model;
        VertexConsumer crestConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(ANCIENT_CRESTS_TEXTURE));

        poseStack.pushPose();
        if (horse.isBaby()) {
            poseStack.scale(0.71428573F, 0.71428573F, 0.71428573F);
            poseStack.translate(0.0F, 0.75F, 0.0F);
        }
        accessor.hyruleTerrors$getHeadParts().translateAndRotate(poseStack);
        hyruleTerrors$headCrests.render(poseStack, crestConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        poseStack.pushPose();
        if (horse.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0F, 1.5F, 0.0F);
        }
        accessor.hyruleTerrors$getBody().translateAndRotate(poseStack);
        hyruleTerrors$bodyCrests.render(poseStack, crestConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    @Unique
    private static void hyruleTerrors$ensureCrestsBaked() {
        if (hyruleTerrors$headCrests != null && hyruleTerrors$bodyCrests != null) {
            return;
        }
        MeshDefinition headMesh = new MeshDefinition();
        PartDefinition headRoot = headMesh.getRoot();
        // 100% solid stepped-voxel Sheikah brow horn (3 solid cubes -> zero hollow transparent faces!)
        headRoot.addOrReplaceChild(
            "horn_base",
            CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -13.0F, -3.5F, 1.0F, 2.0F, 3.0F),
            PartPose.ZERO
        );
        headRoot.addOrReplaceChild(
            "horn_mid",
            CubeListBuilder.create().texOffs(10, 0).addBox(-0.5F, -15.0F, -5.0F, 1.0F, 2.0F, 2.0F),
            PartPose.ZERO
        );
        headRoot.addOrReplaceChild(
            "horn_tip",
            CubeListBuilder.create().texOffs(18, 0).addBox(-0.5F, -16.0F, -6.5F, 1.0F, 1.0F, 2.0F),
            PartPose.ZERO
        );
        // Twin 100% solid stepped-voxel Sheikah mane scroll crests
        headRoot.addOrReplaceChild(
            "mane_top_stem",
            CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -9.5F, 6.2F, 1.0F, 3.0F, 2.0F),
            PartPose.ZERO
        );
        headRoot.addOrReplaceChild(
            "mane_top_crown",
            CubeListBuilder.create().texOffs(10, 8).addBox(-0.5F, -10.5F, 7.2F, 1.0F, 2.0F, 2.0F),
            PartPose.ZERO
        );
        headRoot.addOrReplaceChild(
            "mane_bot_stem",
            CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -4.5F, 6.2F, 1.0F, 3.0F, 2.0F),
            PartPose.ZERO
        );
        headRoot.addOrReplaceChild(
            "mane_bot_crown",
            CubeListBuilder.create().texOffs(10, 8).addBox(-0.5F, -5.5F, 7.2F, 1.0F, 2.0F, 2.0F),
            PartPose.ZERO
        );
        hyruleTerrors$headCrests = LayerDefinition.create(headMesh, 32, 32).bakeRoot();

        MeshDefinition bodyMesh = new MeshDefinition();
        PartDefinition bodyRoot = bodyMesh.getRoot();
        bodyRoot.addOrReplaceChild(
            "saddle_pommel",
            CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -9.6F, -9.6F, 8.0F, 1.0F, 1.0F),
            PartPose.ZERO
        );
        bodyRoot.addOrReplaceChild(
            "saddle_cantle",
            CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, -9.6F, -0.6F, 8.0F, 1.0F, 1.0F),
            PartPose.ZERO
        );
        bodyRoot.addOrReplaceChild(
            "croup_arch",
            CubeListBuilder.create().texOffs(0, 20).addBox(-5.0F, -9.2F, 0.8F, 10.0F, 1.0F, 2.0F),
            PartPose.ZERO
        );
        hyruleTerrors$bodyCrests = LayerDefinition.create(bodyMesh, 32, 32).bakeRoot();
    }
}
