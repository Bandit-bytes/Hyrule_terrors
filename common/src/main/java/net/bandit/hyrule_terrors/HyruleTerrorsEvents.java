package net.bandit.hyrule_terrors;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LootEvent;
import dev.architectury.event.events.common.TickEvent;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.item.item.BottledFairyItem;
import net.bandit.hyrule_terrors.item.item.HylianShieldItem;
import net.bandit.hyrule_terrors.item.item.MasterSword;
import net.bandit.hyrule_terrors.registry.EffectRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Loader-agnostic gameplay hooks, registered once from {@link HyruleTerrorsMod#init()}. */
public final class HyruleTerrorsEvents {

    private HyruleTerrorsEvents() {}

    public static void init() {
        TickEvent.PLAYER_POST.register(HyruleTerrorsEvents::onPlayerTick);
        EntityEvent.LIVING_HURT.register(HyruleTerrorsEvents::onLivingHurt);
        EntityEvent.LIVING_DEATH.register(HyruleTerrorsEvents::onLivingDeath);
        LootEvent.MODIFY_LOOT_TABLE.register(HyruleTerrorsEvents::onModifyLootTable);
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            if (
                hand == net.minecraft.world.InteractionHand.MAIN_HAND && KorokEntity.tryPlaceCarriedKorok(
                    player,
                    pos,
                    face
                )
            ) {
                return EventResult.interruptTrue();
            }
            return EventResult.pass();
        });
    }

    private static void onPlayerTick(Player player) {
        MasterSword.tickKnockbackCleanup(player);

        // Frost Resistance thaws the player every tick.
        if (player.getTicksFrozen() > 0 && player.hasEffect(EffectRegistry.FROST_RESISTANCE)) {
            player.setTicksFrozen(0);
        }
    }

    private static EventResult onLivingHurt(LivingEntity entity, DamageSource source, float amount) {
        boolean electric = source.is(DamageTypeTags.IS_LIGHTNING);
        if (
            electric && (entity.hasEffect(EffectRegistry.SHOCK_RESISTANCE) || HylianShieldItem.shouldNegateLightning(
                entity
            ))
        ) {
            return EventResult.interruptFalse();
        }
        if (source.is(DamageTypes.FREEZE) && entity.hasEffect(EffectRegistry.FROST_RESISTANCE)) {
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private static EventResult onLivingDeath(LivingEntity entity, DamageSource source) {
        if (entity instanceof Player player && BottledFairyItem.tryAutoRevive(player, source)) {
            return EventResult.interruptFalse();
        }
        return EventResult.pass();
    }

    private static void onModifyLootTable(
        ResourceKey<LootTable> key,
        LootEvent.LootTableModificationContext context,
        boolean builtin
    ) {
        if (!builtin) {
            return;
        }

        // Natural Jungle Leaves occasionally drop Mighty Bananas (excluding Shears and player-placed persistent
        // leaves).
        if (key.equals(Blocks.JUNGLE_LEAVES.getLootTable())) {
            context.addPool(
                LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.JUNGLE_LEAVES)
                            .setProperties(
                                StatePropertiesPredicate.Builder.properties()
                                    .hasProperty(LeavesBlock.PERSISTENT, false)
                            )
                    )
                    .when(
                        InvertedLootItemCondition.invert(
                            MatchTool.toolMatches(ItemPredicate.Builder.item().of(Items.SHEARS))
                        )
                    )
                    .when(LootItemRandomChanceCondition.randomChance(0.04F))
                    .add(LootItem.lootTableItem(ItemRegistry.MIGHTY_BANANAS.get()))
            );
        }

        if (HyruleTerrorsMod.config == null || !HyruleTerrorsMod.config.addLegendaryChestLoot) {
            return;
        }

        // The Master Sword sleeps deep in the Ancient Cities, where it senses the sculk's corruption.
        if (key.equals(BuiltInLootTables.ANCIENT_CITY)) {
            context.addPool(rarePool(ItemRegistry.MASTER_SWORD.get(), 4, 96));
        }
        // The Hylian Shield turns up in forgotten strongholds.
        if (key.equals(BuiltInLootTables.STRONGHOLD_CORRIDOR) || key.equals(BuiltInLootTables.STRONGHOLD_CROSSING)) {
            context.addPool(rarePool(ItemRegistry.HYLIAN_SHIELD.get(), 5, 95));
        }
        // Jungle Temples hold stashes of Mighty Bananas.
        if (key.equals(BuiltInLootTables.JUNGLE_TEMPLE)) {
            context.addPool(
                LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(
                        LootItem.lootTableItem(ItemRegistry.MIGHTY_BANANAS.get())
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))
                            .setWeight(45)
                    )
                    .add(EmptyLootItem.emptyItem().setWeight(55))
            );
        }
        // Rupees, Mighty Bananas, and elixirs make dungeon loot feel Hylian.
        if (
            key.equals(BuiltInLootTables.SIMPLE_DUNGEON) || key.equals(BuiltInLootTables.ABANDONED_MINESHAFT)
                || key.equals(BuiltInLootTables.DESERT_PYRAMID) || key.equals(BuiltInLootTables.JUNGLE_TEMPLE)
        ) {
            context.addPool(
                LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ItemRegistry.RUPEE.get()).setWeight(30))
                    .add(LootItem.lootTableItem(ItemRegistry.RUPEE_BLUE.get()).setWeight(12))
                    .add(LootItem.lootTableItem(ItemRegistry.RUPEE_RED.get()).setWeight(3))
                    .add(LootItem.lootTableItem(ItemRegistry.HEARTY_ELIXIR.get()).setWeight(5))
                    .add(LootItem.lootTableItem(ItemRegistry.MIGHTY_ELIXIR.get()).setWeight(5))
                    .add(
                        LootItem.lootTableItem(ItemRegistry.MIGHTY_BANANAS.get())
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                            .setWeight(8)
                    )
                    .add(LootItem.lootTableItem(ItemRegistry.MUSIC_DISC_GREAT_FAIRY_FOUNTAIN.get()).setWeight(4))
                    .add(LootItem.lootTableItem(ItemRegistry.OCARINA_OF_TIME.get()).setWeight(4))
                    .add(EmptyLootItem.emptyItem().setWeight(45))
            );
        }
    }

    private static LootPool.Builder rarePool(net.minecraft.world.item.Item item, int weight, int emptyWeight) {
        return LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1))
            .add(LootItem.lootTableItem(item).setWeight(weight))
            .add(EmptyLootItem.emptyItem().setWeight(emptyWeight));
    }
}
