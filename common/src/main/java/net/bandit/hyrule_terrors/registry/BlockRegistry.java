package net.bandit.hyrule_terrors.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.BokoblinHeadBlock;
import net.bandit.hyrule_terrors.block.BokoblinWallHeadBlock;
import net.bandit.hyrule_terrors.block.GreatFairyFountainBlock;
import net.bandit.hyrule_terrors.block.entity.GreatFairyFountainBlockEntity;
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

    public static void register() {
        BLOCKS.register();
        ITEMS.register();
        BLOCK_ENTITIES.register();
    }
}
