package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.FairyEntity;
import net.bandit.hyrule_terrors.entity.mobs.FairyVariant;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Classic Zelda Bottled Fairy.
 * <ul>
 * <li>Passively revives the bearer from fatal damage anywhere in their inventory (returning the empty Glass
 * Bottle).</li>
 * <li>Right-click while injured to release the Fairy and restore health immediately.</li>
 * <li>Sneak + Right-click to release a persistent fluttering Fairy into the world.</li>
 * </ul>
 */
public class BottledFairyItem extends Item {

    private final FairyVariant variant;

    public BottledFairyItem(FairyVariant variant, Properties properties) {
        super(properties);
        this.variant = variant != null ? variant : FairyVariant.PINK;
    }

    public FairyVariant getVariant() {
        return this.variant;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // 1. Sneak + Right-Click: gently release the Fairy into the world!
        if (player.isCrouching()) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                Vec3 look = player.getLookAngle();
                Vec3 spawnPos = player.getEyePosition().add(look.scale(1.35D));
                FairyEntity fairy = EntityRegistry.FAIRY.get().create(sl);
                if (fairy != null) {
                    fairy.setVariant(this.variant);
                    fairy.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, player.getYRot(), 0.0F);
                    fairy.setHomePos(BlockPos.containing(spawnPos));
                    fairy.setPersistenceRequired();
                    sl.addFreshEntity(fairy);
                }
                sl.playSound(
                    null,
                    spawnPos.x,
                    spawnPos.y,
                    spawnPos.z,
                    SoundRegistry.FAIRY_CATCH.get(),
                    SoundSource.NEUTRAL,
                    0.9F,
                    1.18F
                );
                sl.sendParticles(
                    this.variant.dustParticle(1.0F),
                    spawnPos.x,
                    spawnPos.y + 0.2D,
                    spawnPos.z,
                    16,
                    0.3D,
                    0.3D,
                    0.3D,
                    0.04D
                );
                sl.sendParticles(
                    ParticleTypes.END_ROD,
                    spawnPos.x,
                    spawnPos.y + 0.2D,
                    spawnPos.z,
                    12,
                    0.3D,
                    0.3D,
                    0.3D,
                    0.05D
                );
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.fairy_released")
                        .withStyle(this.variant.chatColor()),
                    true
                );
                if (!player.getAbilities().instabuild) {
                    return InteractionResultHolder.sidedSuccess(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        // 2. Normal Right-Click while injured: immediate BotW Fairy heal!
        if (player.getHealth() < player.getMaxHealth()) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                float healAmount = getReviveHealth();
                player.heal(healAmount);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
                spawnFairyBlessingBurst(sl, player, this.variant);
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.fairy_healed")
                        .withStyle(this.variant.chatColor()),
                    true
                );
                if (!player.getAbilities().instabuild) {
                    return InteractionResultHolder.sidedSuccess(new ItemStack(Items.GLASS_BOTTLE), false);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        // At full health: don't waste the fairy — remind player of its uses!
        if (!level.isClientSide) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.fairy_full_health")
                    .withStyle(this.variant.chatColor()),
                true
            );
        }
        return InteractionResultHolder.pass(stack);
    }

    /**
     * Checks whether the dying player carries a Bottled Fairy anywhere in their inventory and, if enabled, consumes it
     * to cancel death and revive them.
     */
    public static boolean tryAutoRevive(Player player, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.fairyAutoRevive) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel sl)) {
            return false;
        }

        ItemStack fairyStack = findFairyInInventory(player);
        if (fairyStack.isEmpty()) {
            return false;
        }
        FairyVariant variant = fairyStack.getItem() instanceof BottledFairyItem bfi
            ? bfi.getVariant()
            : FairyVariant.PINK;

        // Consume 1 Bottled Fairy and return an empty Glass Bottle
        fairyStack.shrink(1);
        ItemStack emptyBottle = new ItemStack(Items.GLASS_BOTTLE);
        if (!player.addItem(emptyBottle)) {
            player.drop(emptyBottle, false);
        }

        float reviveHp = Math.min(player.getMaxHealth(), getReviveHealth());
        player.setHealth(reviveHp);
        player.removeAllEffects();
        player.clearFire();
        player.fallDistance = 0.0F;
        player.invulnerableTime = 40;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 160, 0));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0));

        spawnFairyBlessingBurst(sl, player, variant);
        player.displayClientMessage(
            Component.translatable("message.hyrule_terrors.fairy_revived")
                .withStyle(variant.chatColor(), ChatFormatting.BOLD),
            true
        );
        return true;
    }

    private static float getReviveHealth() {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        return cfg != null ? Math.max(2.0F, cfg.fairyReviveHalfHearts) : 10.0F;
    }

    private static ItemStack findFairyInInventory(Player player) {
        if (player.getOffhandItem().getItem() instanceof BottledFairyItem) {
            return player.getOffhandItem();
        }
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.getItem() instanceof BottledFairyItem) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void spawnFairyBlessingBurst(ServerLevel sl, Player player, FairyVariant variant) {
        double cx = player.getX();
        double cy = player.getY() + 1.0D;
        double cz = player.getZ();
        sl.playSound(null, cx, cy, cz, SoundRegistry.FAIRY_REVIVE.get(), SoundSource.PLAYERS, 1.15F, 1.0F);
        sl.sendParticles(variant.dustParticle(1.35F), cx, cy, cz, 36, 0.75D, 0.9D, 0.75D, 0.05D);
        sl.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 28, 0.7D, 0.9D, 0.7D, 0.08D);
        sl.sendParticles(ParticleTypes.HEART, cx, cy + 0.3D, cz, 14, 0.65D, 0.6D, 0.65D, 0.04D);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    ) {
        tooltip.add(
            Component.translatable("item.hyrule_terrors.bottled_fairy.tooltip")
                .withStyle(this.variant.chatColor(), ChatFormatting.ITALIC)
        );
        tooltip.add(
            Component.translatable("item.hyrule_terrors.bottled_fairy.tooltip1")
                .withStyle(ChatFormatting.GRAY)
        );
        tooltip.add(
            Component.translatable("item.hyrule_terrors.bottled_fairy.tooltip2")
                .withStyle(ChatFormatting.AQUA)
        );
    }
}
