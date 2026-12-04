package net.bandit.hyrule_terrors.fairy;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.armor.sets.ZeldaSetArmorItem;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;
import java.util.function.Supplier;

/**
 * Breath of the Wild 4-star Great Fairy armor enhancement system.
 * <p>
 * Stores the star tier (0..4) in {@link DataComponents#CUSTOM_DATA} under {@code HyruleFairyStars} and applies real
 * Armor + Armor Toughness modifiers via {@link DataComponents#ATTRIBUTE_MODIFIERS}.
 */
public final class FairyUpgradeHelper {

    public static final int MAX_STARS = 4;

    private static final String TAG_STARS = "HyruleFairyStars";

    private static final ResourceLocation FAIRY_ADVANCEMENT = HyruleTerrorsMod.modResource("great_fairy_blessing");

    public record CostEntry(
        Supplier<Item> item,
        int count
    ) {}

    private FairyUpgradeHelper() {}

    public static int getStars(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ZeldaSetArmorItem)) {
            return 0;
        }
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return 0;
        }
        CompoundTag tag = customData.copyTag();
        return Math.max(0, Math.min(MAX_STARS, tag.getInt(TAG_STARS)));
    }

    public static void setStars(ItemStack stack, int stars) {
        int clamped = Math.max(0, Math.min(MAX_STARS, stars));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(TAG_STARS, clamped));
        applyUpgradeModifiers(stack, clamped);
    }

    public static void applyUpgradeModifiers(ItemStack stack, int stars) {
        if (!(stack.getItem() instanceof ZeldaSetArmorItem armor)) {
            return;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        double armorPerStar = cfg != null ? Math.max(0.0D, cfg.greatFairyArmorBonusPerStar) : 1.0D;
        double toughnessPerStar = cfg != null ? Math.max(0.0D, cfg.greatFairyToughnessBonusPerStar) : 0.5D;

        ItemAttributeModifiers base = armor.getDefaultAttributeModifiers();
        if (stars <= 0) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, base);
            return;
        }

        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(armor.getType().getSlot());
        String slotName = armor.getType().getSlot().getName();
        ItemAttributeModifiers updated = base;
        if (armorPerStar > 0.0D) {
            updated = updated.withModifierAdded(
                Attributes.ARMOR,
                new AttributeModifier(
                    HyruleTerrorsMod.modResource("fairy_blessing_armor_" + slotName),
                    stars * armorPerStar,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                slotGroup
            );
        }
        if (toughnessPerStar > 0.0D) {
            updated = updated.withModifierAdded(
                Attributes.ARMOR_TOUGHNESS,
                new AttributeModifier(
                    HyruleTerrorsMod.modResource("fairy_blessing_toughness_" + slotName),
                    stars * toughnessPerStar,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                slotGroup
            );
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, updated);
    }

    public static List<CostEntry> getUpgradeCost(int targetStar) {
        return switch (targetStar) {
            case 1 -> List.of(
                new CostEntry(ItemRegistry.BOKOBLIN_HORN, 3),
                new CostEntry(ItemRegistry.RUPEE, 2)
            );
            case 2 -> List.of(
                new CostEntry(ItemRegistry.LIZALFOS_HORN, 3),
                new CostEntry(ItemRegistry.RUPEE_BLUE, 2)
            );
            case 3 -> List.of(
                new CostEntry(ItemRegistry.HINOX_TOENAIL, 2),
                new CostEntry(ItemRegistry.RUPEE_RED, 2)
            );
            case 4 -> List.of(
                new CostEntry(ItemRegistry.HINOX_GUTS, 1),
                new CostEntry(ItemRegistry.HINOX_TOOTH, 2),
                new CostEntry(ItemRegistry.RUPEE_RED, 3)
            );
            default -> List.of();
        };
    }

    public static String formatStars(int stars) {
        StringBuilder sb = new StringBuilder(MAX_STARS);
        for (int i = 0; i < MAX_STARS; i++) {
            sb.append(i < stars ? '\u2605' : '\u2606');
        }
        return sb.toString();
    }

    public static Component buildStarTooltip(int stars) {
        MutableComponent line = Component.translatable("tooltip.hyrule_terrors.fairy_blessing")
            .withStyle(ChatFormatting.LIGHT_PURPLE)
            .append(Component.literal(" "));
        for (int i = 0; i < MAX_STARS; i++) {
            line.append(
                Component.literal(i < stars ? "\u2605" : "\u2606")
                    .withStyle(i < stars ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY)
            );
        }
        return line;
    }

    /**
     * Attempts to enhance a held Hyrule Terrors armor piece at the Great Fairy Fountain.
     *
     * @return true if the interaction was handled (upgrade performed or informative feedback sent).
     */
    public static boolean tryUpgradeArmor(
        ServerLevel level,
        BlockPos fountainPos,
        ServerPlayer player,
        ItemStack stack
    ) {
        if (!(stack.getItem() instanceof ZeldaSetArmorItem)) {
            return false;
        }
        int current = getStars(stack);
        if (current >= MAX_STARS) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.great_fairy_maxed", formatStars(MAX_STARS))
                    .withStyle(ChatFormatting.GOLD),
                true
            );
            return true;
        }

        int nextStar = current + 1;
        List<CostEntry> cost = getUpgradeCost(nextStar);
        boolean free = player.isCreative();

        if (!free && !hasRequiredItems(player, cost)) {
            MutableComponent costText = formatCostComponent(cost);
            player.sendSystemMessage(
                Component.translatable(
                    "message.hyrule_terrors.great_fairy_missing_materials",
                    stack.getHoverName(),
                    formatStars(nextStar),
                    costText
                ).withStyle(ChatFormatting.LIGHT_PURPLE)
            );
            return true;
        }

        if (!free) {
            consumeRequiredItems(player, cost);
        }

        setStars(stack, nextStar);

        // Magical fairy celebration audio + sparkles!
        double cx = fountainPos.getX() + 0.5D;
        double cy = fountainPos.getY() + 1.15D;
        double cz = fountainPos.getZ() + 0.5D;
        level.playSound(null, cx, cy, cz, SoundRegistry.FAIRY_UPGRADE.get(), SoundSource.BLOCKS, 1.1F, 1.0F);
        level.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 36, 0.9D, 0.9D, 0.9D, 0.08D);
        level.sendParticles(ParticleTypes.HEART, cx, cy + 0.4D, cz, 12, 0.8D, 0.6D, 0.8D, 0.05D);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, cx, cy + 0.8D, cz, 28, 1.2D, 0.7D, 1.2D, 0.04D);

        player.displayClientMessage(
            Component.translatable(
                "message.hyrule_terrors.great_fairy_upgraded",
                stack.getHoverName(),
                formatStars(nextStar)
            ).withStyle(ChatFormatting.GOLD),
            true
        );

        // Reaching a 4-star master blessing also rewards the Great Fairy Fountain Music Disc!
        if (nextStar == MAX_STARS) {
            ItemStack disc = new ItemStack(ItemRegistry.MUSIC_DISC_GREAT_FAIRY_FOUNTAIN.get());
            if (!player.addItem(disc)) {
                player.drop(disc, false);
            }
            player.sendSystemMessage(
                Component.translatable("message.hyrule_terrors.great_fairy_gifted_disc")
                    .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
        }

        AdvancementHolder adv = level.getServer().getAdvancements().get(FAIRY_ADVANCEMENT);
        if (adv != null) {
            for (String criterion : player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                player.getAdvancements().award(adv, criterion);
            }
        }
        return true;
    }

    private static boolean hasRequiredItems(Player player, List<CostEntry> cost) {
        Inventory inv = player.getInventory();
        for (CostEntry entry : cost) {
            Item item = entry.item().get();
            if (inv.countItem(item) < entry.count()) {
                return false;
            }
        }
        return true;
    }

    private static void consumeRequiredItems(Player player, List<CostEntry> cost) {
        Inventory inv = player.getInventory();
        for (CostEntry entry : cost) {
            Item item = entry.item().get();
            int remaining = entry.count();
            for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
                ItemStack slot = inv.getItem(i);
                if (slot.is(item)) {
                    int take = Math.min(remaining, slot.getCount());
                    slot.shrink(take);
                    remaining -= take;
                }
            }
        }
        inv.setChanged();
    }

    private static MutableComponent formatCostComponent(List<CostEntry> cost) {
        MutableComponent out = Component.empty();
        for (int i = 0; i < cost.size(); i++) {
            if (i > 0) {
                out.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            }
            CostEntry c = cost.get(i);
            out.append(Component.literal(c.count() + "x ").withStyle(ChatFormatting.GOLD));
            out.append(c.item().get().getDescription().copy().withStyle(ChatFormatting.AQUA));
        }
        return out;
    }
}
