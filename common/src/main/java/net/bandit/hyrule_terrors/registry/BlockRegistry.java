package net.bandit.hyrule_terrors.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.BokoblinHeadBlock;
import net.bandit.hyrule_terrors.block.BokoblinWallHeadBlock;
import net.bandit.hyrule_terrors.block.CookingPotBlock;
import net.bandit.hyrule_terrors.block.GreatFairyFountainBlock;
import net.bandit.hyrule_terrors.block.HestusGiftBlock;
import net.bandit.hyrule_terrors.block.KorokCampMarkerBlock;
import net.bandit.hyrule_terrors.block.KorokFlowerBudBlock;
import net.bandit.hyrule_terrors.block.KorokLeafPileBlock;
import net.bandit.hyrule_terrors.block.KorokPinwheelStumpBlock;
import net.bandit.hyrule_terrors.block.entity.CookingPotBlockEntity;
import net.bandit.hyrule_terrors.block.entity.GreatFairyFountainBlockEntity;
import net.bandit.hyrule_terrors.block.entity.HestusGiftBlockEntity;
import net.bandit.hyrule_terrors.block.entity.KorokCampMarkerBlockEntity;
import net.bandit.hyrule_terrors.item.item.BokoblinHeadItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockRegistry {

    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(HyruleTerrorsMod.MOD_ID, Registries.BLOCK);

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(HyruleTerrorsMod.MOD_ID, Registries.ITEM);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(HyruleTerrorsMod.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<Block> BOKOBLIN_HEAD = BLOCKS.register(
        "bokoblin_head",
        () -> new BokoblinHeadBlock(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion())
    );

    public static final RegistrySupplier<Block> BOKOBLIN_WALL_HEAD = BLOCKS.register(
        "bokoblin_wall_head",
        () -> new BokoblinWallHeadBlock(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion())
    );

    public static final RegistrySupplier<Item> BOKOBLIN_HEAD_ITEM = ITEMS.register(
        "bokoblin_head",
        () -> new BokoblinHeadItem(
            BOKOBLIN_HEAD.get(),
            BOKOBLIN_WALL_HEAD.get(),
            new Item.Properties()
                .stacksTo(1)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Block> GREAT_FAIRY_FOUNTAIN = BLOCKS.register(
        "great_fairy_fountain",
        () -> new GreatFairyFountainBlock(
            BlockBehaviour.Properties.of()
                .strength(4.0F, 1200.0F)
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 14)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> GREAT_FAIRY_FOUNTAIN_ITEM = ITEMS.register(
        "great_fairy_fountain",
        () -> new BlockItem(
            GREAT_FAIRY_FOUNTAIN.get(),
            new Item.Properties()
                .stacksTo(1)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<BlockEntityType<GreatFairyFountainBlockEntity>> GREAT_FAIRY_FOUNTAIN_BE =
        BLOCK_ENTITIES.register(
            "great_fairy_fountain",
            () -> BlockEntityType.Builder.of(GreatFairyFountainBlockEntity::new, GREAT_FAIRY_FOUNTAIN.get()).build(null)
        );

    public static final RegistrySupplier<Block> COOKING_POT = BLOCKS.register(
        "cooking_pot",
        () -> new CookingPotBlock(
            BlockBehaviour.Properties.of()
                .strength(3.5F, 6.0F)
                .sound(SoundType.LANTERN)
                .lightLevel(state -> state.getValue(CookingPotBlock.LIT) ? 13 : 0)
                .requiresCorrectToolForDrops()
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> COOKING_POT_ITEM = ITEMS.register(
        "cooking_pot",
        () -> new BlockItem(
            COOKING_POT.get(),
            new Item.Properties()
                .stacksTo(16)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<BlockEntityType<CookingPotBlockEntity>> COOKING_POT_BE =
        BLOCK_ENTITIES.register(
            "cooking_pot",
            () -> BlockEntityType.Builder.of(CookingPotBlockEntity::new, COOKING_POT.get()).build(null)
        );

    public static final RegistrySupplier<Block> HESTUS_GIFT = BLOCKS.register(
        "hestus_gift",
        () -> new HestusGiftBlock(
            BlockBehaviour.Properties.of()
                .strength(1.5F, 6.0F)
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 6)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> HESTUS_GIFT_ITEM = ITEMS.register(
        "hestus_gift",
        () -> new BlockItem(
            HESTUS_GIFT.get(),
            new Item.Properties()
                .stacksTo(1)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<BlockEntityType<HestusGiftBlockEntity>> HESTUS_GIFT_BE =
        BLOCK_ENTITIES.register(
            "hestus_gift",
            () -> BlockEntityType.Builder.of(HestusGiftBlockEntity::new, HESTUS_GIFT.get()).build(null)
        );

    public static final RegistrySupplier<Block> KOROK_LEAF_PILE = BLOCKS.register(
        "korok_leaf_pile",
        () -> new KorokLeafPileBlock(
            BlockBehaviour.Properties.of()
                .strength(0.2F)
                .sound(SoundType.AZALEA_LEAVES)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> KOROK_LEAF_PILE_ITEM = ITEMS.register(
        "korok_leaf_pile",
        () -> new BlockItem(
            KOROK_LEAF_PILE.get(),
            new Item.Properties()
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<Block> KOROK_FLOWER_BUD = BLOCKS.register(
        "korok_flower_bud",
        () -> new KorokFlowerBudBlock(
            BlockBehaviour.Properties.of()
                .instabreak()
                .noCollission()
                .sound(SoundType.GRASS)
                .lightLevel(state -> 5)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> KOROK_FLOWER_BUD_ITEM = ITEMS.register(
        "korok_flower_bud",
        () -> new BlockItem(
            KOROK_FLOWER_BUD.get(),
            new Item.Properties()
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<Block> KOROK_PINWHEEL_STUMP = BLOCKS.register(
        "korok_pinwheel_stump",
        () -> new KorokPinwheelStumpBlock(
            BlockBehaviour.Properties.of()
                .strength(1.5F, 3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> KOROK_PINWHEEL_STUMP_ITEM = ITEMS.register(
        "korok_pinwheel_stump",
        () -> new BlockItem(
            KOROK_PINWHEEL_STUMP.get(),
            new Item.Properties()
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
                .rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<Block> KOROK_CAMP_MARKER = BLOCKS.register(
        "korok_camp_marker",
        () -> new KorokCampMarkerBlock(
            BlockBehaviour.Properties.of()
                .strength(2.0F, 4.0F)
                .sound(SoundType.WOOD)
                .noOcclusion()
        )
    );

    public static final RegistrySupplier<Item> KOROK_CAMP_MARKER_ITEM = ITEMS.register(
        "korok_camp_marker",
        () -> new BlockItem(
            KOROK_CAMP_MARKER.get(),
            new Item.Properties()
        )
    );

    public static final RegistrySupplier<BlockEntityType<KorokCampMarkerBlockEntity>> KOROK_CAMP_MARKER_BE =
        BLOCK_ENTITIES.register(
            "korok_camp_marker",
            () -> BlockEntityType.Builder.of(KorokCampMarkerBlockEntity::new, KOROK_CAMP_MARKER.get()).build(null)
        );

    public static void register() {
        BLOCKS.register();
        ITEMS.register();
        BLOCK_ENTITIES.register();
    }
}
