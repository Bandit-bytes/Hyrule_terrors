package net.bandit.hyrule_terrors;

import dev.architectury.registry.item.ItemPropertiesRegistry;
import mod.azure.azurelib.common.render.armor.AzArmorRendererRegistry;
import mod.azure.azurelib.common.render.item.AzItemRendererRegistry;
import net.bandit.hyrule_terrors.block.client.CookingPotRenderer;
import net.bandit.hyrule_terrors.block.client.HestusGiftBlockRenderer;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonClientState;
import net.bandit.hyrule_terrors.entity.client.renderer.*;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;
import net.bandit.hyrule_terrors.fairy.GreatFairyMusicController;
import net.bandit.hyrule_terrors.horse.AncientHorseClient;
import net.bandit.hyrule_terrors.item.armor.client.renderer.*;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.BokoblinArmRenderer;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.ForestDwellersSwordRenderer;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.HestusGiftItemRenderer;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.KorokSatchelRenderer;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.SpikedMoblinClubRenderer;
import net.bandit.hyrule_terrors.item.weapon.client.renderer.WindcleaverRenderer;
import net.bandit.hyrule_terrors.kohga.KohgaHudOverlay;
import net.bandit.hyrule_terrors.kohga.KohgaMusicController;
import net.bandit.hyrule_terrors.navi.NaviClient;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class HyruleTerrorsClientMod {

    /** Client-only setup shared by both loaders. */
    public static void initClient() {
        TooltipHelper.setShiftSupplier(Screen::hasShiftDown);
        BloodMoonClientState.initClient();
        GreatFairyMusicController.initClient();
        AncientHorseClient.initClient();
        KohgaHudOverlay.initClient();
        KohgaMusicController.initClient();
        NaviClient.initClient();
    }

    /** Entity renderers shared by both loaders; each loader passes its own registration callback. */
    public static void registerEntityRenderers(EntityRendererSink sink) {
        sink.register(EntityRegistry.BOKOBLIN.get(), BokoblinRenderer::new);
        sink.register(EntityRegistry.CHUCHU.get(), ChuchuRenderer::new);
        sink.register(EntityRegistry.CHUCHU_RED.get(), ChuchuRedRenderer::new);
        sink.register(EntityRegistry.CHUCHU_YELLOW.get(), ChuchuYellowRenderer::new);
        sink.register(EntityRegistry.CHUCHU_WHITE.get(), ChuchuWhiteRenderer::new);
        sink.register(EntityRegistry.LIZALFOS.get(), LizalfosRenderer::new);
        sink.register(EntityRegistry.STALMOBLIN.get(), StalmoblinRenderer::new);
        sink.register(EntityRegistry.HINOX.get(), HinoxRenderer::new);
        sink.register(EntityRegistry.GUARDIAN_STALKER.get(), GuardianStalkerRenderer::new);
        sink.register(EntityRegistry.GUARDIAN_LASER.get(), GuardianLaserRenderer::new);
        sink.register(EntityRegistry.ANCIENT_ARROW.get(), AncientArrowRenderer::new);
        sink.register(EntityRegistry.HINOX_BOULDER.get(), ctx -> new ThrownItemRenderer<>(ctx, 2.4F, false));
        sink.register(EntityRegistry.FAIRY.get(), FairyRenderer::new);
        sink.register(EntityRegistry.NAVI.get(), NaviRenderer::new);
        sink.register(EntityRegistry.KEESE.get(), KeeseRenderer::new);
        sink.register(EntityRegistry.FIRE_KEESE.get(), ctx -> new KeeseRenderer(ctx, KeeseRenderer.FIRE_TEXTURE));
        sink.register(EntityRegistry.ICE_KEESE.get(), ctx -> new KeeseRenderer(ctx, KeeseRenderer.ICE_TEXTURE));
        sink.register(
            EntityRegistry.ELECTRIC_KEESE.get(),
            ctx -> new KeeseRenderer(ctx, KeeseRenderer.ELECTRIC_TEXTURE)
        );
        sink.register(EntityRegistry.SWORD_BEAM.get(), ctx -> new ThrownItemRenderer<>(ctx, 1.5F, true));
        sink.register(EntityRegistry.KOROK_MAPLE.get(), ctx -> new KorokRenderer(ctx, KorokVariant.MAPLE));
        sink.register(EntityRegistry.KOROK_HEART.get(), ctx -> new KorokRenderer(ctx, KorokVariant.HEART));
        sink.register(EntityRegistry.KOROK_TALL.get(), ctx -> new KorokRenderer(ctx, KorokVariant.TALL));
        sink.register(EntityRegistry.KOROK_BACKPACK.get(), ctx -> new KorokRenderer(ctx, KorokVariant.BACKPACK));
        sink.register(EntityRegistry.HESTU.get(), HestuRenderer::new);
        sink.register(EntityRegistry.MASTER_KOHGA.get(), MasterKohgaRenderer::new);
        sink.register(EntityRegistry.KOHGA_SPIKY_BOULDER.get(), ctx -> new KohgaBoulderRenderer(ctx, false));
        sink.register(EntityRegistry.KOHGA_IRON_BOULDER.get(), ctx -> new KohgaBoulderRenderer(ctx, true));
        sink.register(EntityRegistry.WIND_SLASH.get(), WindSlashRenderer::new);
        sink.register(EntityRegistry.EARTHWAKE_WAVE.get(), EarthwakeWaveRenderer::new);
    }

    @FunctionalInterface
    public interface EntityRendererSink {

        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    public static void registerBlockEntityRenderers(BlockEntityRendererSink sink) {
        sink.register(BlockRegistry.COOKING_POT_BE.get(), CookingPotRenderer::new);
        sink.register(BlockRegistry.HESTUS_GIFT_BE.get(), HestusGiftBlockRenderer::new);
    }

    @FunctionalInterface
    public interface BlockEntityRendererSink {

        <T extends BlockEntity> void register(
            BlockEntityType<? extends T> type,
            BlockEntityRendererProvider<T> provider
        );
    }

    public static void initClientAzRenders() {
        AzItemRendererRegistry.register(ItemRegistry.BOKOBLIN_ARM.get(), BokoblinArmRenderer::new);
        AzItemRendererRegistry.register(ItemRegistry.SPIKED_MOBLIN_CLUB.get(), SpikedMoblinClubRenderer::new);
        AzItemRendererRegistry.register(ItemRegistry.FOREST_DWELLERS_SWORD.get(), ForestDwellersSwordRenderer::new);
        AzItemRendererRegistry.register(ItemRegistry.KOROK_SATCHEL.get(), KorokSatchelRenderer::new);
        AzItemRendererRegistry.register(ItemRegistry.WINDCLEAVER.get(), WindcleaverRenderer::new);
        AzItemRendererRegistry.register(BlockRegistry.HESTUS_GIFT_ITEM.get(), HestusGiftItemRenderer::new);
        AzArmorRendererRegistry.register(
            ZoraArmorRenderer::new,
            ItemRegistry.ZORA_HELMET.get(),
            ItemRegistry.ZORA_CHESTPLATE.get(),
            ItemRegistry.ZORA_LEGGINGS.get(),
            ItemRegistry.ZORA_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            EvilSpiritRenderer::new,
            ItemRegistry.EVIL_SPIRIT_HELMET.get(),
            ItemRegistry.EVIL_SPIRIT_CHESTPLATE.get(),
            ItemRegistry.EVIL_SPIRIT_LEGGINGS.get(),
            ItemRegistry.EVIL_SPIRIT_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            BarbarianArmorRenderer::new,
            ItemRegistry.BARBARIAN_HELMET.get(),
            ItemRegistry.BARBARIAN_CHESTPLATE.get(),
            ItemRegistry.BARBARIAN_LEGGINGS.get(),
            ItemRegistry.BARBARIAN_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            KnightArmorRenderer::new,
            ItemRegistry.KNIGHT_HELMET.get(),
            ItemRegistry.KNIGHT_CHESTPLATE.get(),
            ItemRegistry.KNIGHT_LEGGINGS.get(),
            ItemRegistry.KNIGHT_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            PhantomArmorRenderer::new,
            ItemRegistry.PHANTOM_HELMET.get(),
            ItemRegistry.PHANTOM_CHESTPLATE.get(),
            ItemRegistry.PHANTOM_LEGGINGS.get(),
            ItemRegistry.PHANTOM_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            HeroSetRenderer::new,
            ItemRegistry.HERO_HELMET.get(),
            ItemRegistry.HERO_CHESTPLATE.get(),
            ItemRegistry.HERO_LEGGINGS.get(),
            ItemRegistry.HERO_BOOTS.get()
        );
        AzArmorRendererRegistry.register(
            StealthArmorRenderer::new,
            ItemRegistry.STEALTH_HELMET.get(),
            ItemRegistry.STEALTH_CHESTPLATE.get(),
            ItemRegistry.STEALTH_LEGGINGS.get(),
            ItemRegistry.STEALTH_BOOTS.get()
        );
        AzArmorRendererRegistry.register(KohgaMaskRenderer::new, ItemRegistry.KOHGA_MASK.get());
    }

    public static void registerItemProperties() {
        ItemPropertiesRegistry.register(
            ItemRegistry.HYLIAN_SHIELD.get(),
            ResourceLocation.withDefaultNamespace("blocking"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                ? 1.0F
                : 0.0F
        );
        ItemPropertiesRegistry.register(
            ItemRegistry.ANCIENT_SHIELD.get(),
            ResourceLocation.withDefaultNamespace("blocking"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                ? 1.0F
                : 0.0F
        );
        ItemPropertiesRegistry.register(
            ItemRegistry.ANCIENT_BOW.get(),
            ResourceLocation.withDefaultNamespace("pull"),
            (stack, level, entity, seed) -> {
                if (entity == null || entity.getUseItem() != stack) {
                    return 0.0F;
                }
                return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        );
        ItemPropertiesRegistry.register(
            ItemRegistry.ANCIENT_BOW.get(),
            ResourceLocation.withDefaultNamespace("pulling"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                ? 1.0F
                : 0.0F
        );
        ItemPropertiesRegistry.register(
            ItemRegistry.FOREST_DWELLERS_BOW.get(),
            ResourceLocation.withDefaultNamespace("pull"),
            (stack, level, entity, seed) -> {
                if (entity == null || entity.getUseItem() != stack) {
                    return 0.0F;
                }
                return (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        );
        ItemPropertiesRegistry.register(
            ItemRegistry.FOREST_DWELLERS_BOW.get(),
            ResourceLocation.withDefaultNamespace("pulling"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                ? 1.0F
                : 0.0F
        );
    }

}
