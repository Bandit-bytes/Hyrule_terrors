package net.bandit.hyrule_terrors.registry;

import dev.architectury.core.item.ArchitecturySpawnEggItem;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.FairyVariant;
import net.bandit.hyrule_terrors.item.HyruleWeaponMaterials;
import net.bandit.hyrule_terrors.item.armor.sets.*;
import net.bandit.hyrule_terrors.item.item.*;
import net.bandit.hyrule_terrors.item.weapon.weapons.BokoblinArm;
import net.bandit.hyrule_terrors.item.weapon.weapons.BoulderBreaker;
import net.bandit.hyrule_terrors.item.weapon.weapons.ForestDwellersSwordItem;
import net.bandit.hyrule_terrors.item.weapon.weapons.KnightsClaymore;
import net.bandit.hyrule_terrors.item.weapon.weapons.SilverLongsword;
import net.bandit.hyrule_terrors.item.weapon.weapons.SpikedMoblinClub;
import net.bandit.hyrule_terrors.item.weapon.weapons.WindcleaverItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;

import java.util.List;
import java.util.function.Supplier;

public class ItemRegistry {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(
        HyruleTerrorsMod.MOD_ID,
        Registries.ITEM
    );

    private static final int DIAMOND_DURABILITY = 33;

    private static final int NETHERITE_DURABILITY = 37;

    private static Item.Properties armorProps(ArmorItem.Type type, int multiplier, Rarity rarity) {
        return new Item.Properties()
            .durability(type.getDurability(multiplier))
            .rarity(rarity)
            .arch$tab(TabRegistry.HYRULE_TERRORS_TAB);
    }

    // Eggies
    public static final RegistrySupplier<Item> BOKOBLIN_SPAWN_EGG = ITEMS.register(
        "bokoblin_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.BOKOBLIN,
            0xCF6E11,
            0xA85807,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // Orange

    public static final RegistrySupplier<Item> LIZALFOS_SPAWN_EGG = ITEMS.register(
        "lizalfos_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.LIZALFOS,
            0x7CA81F,
            0xF2C849,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // Green/Yellow

    public static final RegistrySupplier<Item> STALMOBLIN_SPAWN_EGG = ITEMS.register(
        "stalmoblin_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.STALMOBLIN,
            0xD6C78A,
            0x3B3220,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // Bone/Dark spots

    public static final RegistrySupplier<Item> CHUCHU_SPAWN_EGG = ITEMS.register(
        "chuchu_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.CHUCHU,
            0x3A89CF,
            0x9DD3F7,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // Blue/Cyan/Light Blue

    public static final RegistrySupplier<Item> RED_CHUCHU_SPAWN_EGG = ITEMS.register(
        "red_chuchu_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.CHUCHU_RED,
            0xB71C1C,
            0xFF6D00,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // red/orange

    public static final RegistrySupplier<Item> YELLOW_CHUCHU_SPAWN_EGG = ITEMS.register(
        "yellow_chuchu_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.CHUCHU_YELLOW,
            0xE4C51A,
            0xFFF28A,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // yellow/light yellow

    public static final RegistrySupplier<Item> KEESE_SPAWN_EGG = ITEMS.register(
        "keese_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.KEESE,
            0x3A3A3A,
            0x888888,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    ); // Black/Gray

    public static final RegistrySupplier<Item> WHITE_CHUCHU_SPAWN_EGG = ITEMS.register(
        "white_chuchu_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.CHUCHU_WHITE,
            0xE8F6FF,
            0x9FD8F5,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> FIRE_KEESE_SPAWN_EGG = ITEMS.register(
        "fire_keese_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.FIRE_KEESE,
            0x3A1A12,
            0xFF7A1F,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> ICE_KEESE_SPAWN_EGG = ITEMS.register(
        "ice_keese_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.ICE_KEESE,
            0x24384A,
            0x9FE3FF,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> ELECTRIC_KEESE_SPAWN_EGG = ITEMS.register(
        "electric_keese_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.ELECTRIC_KEESE,
            0x2E2A14,
            0xF2D53C,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> HINOX_SPAWN_EGG = ITEMS.register(
        "hinox_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.HINOX,
            0x823131,
            0xF2D43C,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE)
        )
    ); // Reddish-maroon skin / yellow cyclops eye

    public static final RegistrySupplier<Item> GUARDIAN_STALKER_SPAWN_EGG = ITEMS.register(
        "guardian_stalker_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.GUARDIAN_STALKER,
            0x3E3B3E,
            0xFF288C,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    ); // Weathered ancient stone / glowing magenta Malice conduits

    // Items

    public static final RegistrySupplier<Item> BOKOBLIN_FANG = ITEMS.register(
        "bokoblin_fang",
        () -> new BokoblinFang(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE))
    );

    public static final RegistrySupplier<Item> KEESE_EYEBALL = ITEMS.register(
        "keese_eyeball",
        () -> new KeeseEyeball(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON))
    );

    public static final RegistrySupplier<Item> RUPEE = ITEMS.register(
        "rupee",
        () -> new RupeeItem(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON), 1)
    );

    public static final RegistrySupplier<Item> RUPEE_BLUE = ITEMS.register(
        "rupee_blue",
        () -> new RupeeItem(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE), 5)
    );

    public static final RegistrySupplier<Item> RUPEE_RED = ITEMS.register(
        "rupee_red",
        () -> new RupeeItem(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC), 20)
    );

    public static final RegistrySupplier<Item> STEEL = ITEMS.register(
        "steel",
        () -> new SteelIngot(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).stacksTo(64).rarity(Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> BOKOBLIN_HORN = ITEMS.register(
        "bokoblin_horn",
        () -> new BokoblinHorn(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE))
    );

    public static final RegistrySupplier<Item> LIZALFOS_HORN = ITEMS.register(
        "lizalfos_horn",
        () -> new LizalfosHorn(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE))
    );

    public static final RegistrySupplier<Item> LIZALFOS_TAIL = ITEMS.register(
        "lizalfos_tail",
        () -> new LizalfosTail(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB))
    );

    public static final RegistrySupplier<Item> LIZALFOS_TALON = ITEMS.register(
        "lizalfos_talon",
        () -> new LizalfosTalon(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE))
    );

    public static final RegistrySupplier<Item> HINOX_TOENAIL = ITEMS.register(
        "hinox_toenail",
        () -> new HinoxPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON),
            "hinox_toenail"
        )
    );

    public static final RegistrySupplier<Item> HINOX_TOOTH = ITEMS.register(
        "hinox_tooth",
        () -> new HinoxPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE),
            "hinox_tooth"
        )
    );

    public static final RegistrySupplier<Item> HINOX_GUTS = ITEMS.register(
        "hinox_guts",
        () -> new HinoxPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC),
            "hinox_guts"
        )
    );

    // Ancient Sheikah Parts
    public static final RegistrySupplier<Item> ANCIENT_SCREW = ITEMS.register(
        "ancient_screw",
        () -> new AncientPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON),
            "ancient_screw"
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_SPRING = ITEMS.register(
        "ancient_spring",
        () -> new AncientPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON),
            "ancient_spring"
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_GEAR = ITEMS.register(
        "ancient_gear",
        () -> new AncientPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE),
            "ancient_gear"
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_CORE = ITEMS.register(
        "ancient_core",
        () -> new AncientPartItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC),
            "ancient_core"
        )
    );

    public static final RegistrySupplier<Item> CHUCHU_JELLY = ITEMS.register(
        "chuchu_jelly",
        () -> new ChuchuJelly(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON))
    );

    public static final RegistrySupplier<Item> CHUCHU_JELLY_RED = ITEMS.register(
        "chuchu_jelly_red",
        () -> new ChuchuJellyRed(new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON))
    );

    public static final RegistrySupplier<Item> CHUCHU_JELLY_YELLOW = ITEMS.register(
        "chuchu_jelly_yellow",
        () -> new ChuchuJellyYellow(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<Item> CHUCHU_JELLY_WHITE = ITEMS.register(
        "chuchu_jelly_white",
        () -> new ChuchuJellyWhite(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON)
        )
    );

    // Elixirs
    private static final int ELIXIR_MINUTES_3 = 20 * 60 * 3;

    private static final int ELIXIR_MINUTES_5 = 20 * 60 * 5;

    private static RegistrySupplier<Item> elixir(String name, Supplier<List<MobEffectInstance>> effects) {
        return ITEMS.register(
            name,
            () -> new ElixirItem(
                new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON),
                effects
            )
        );
    }

    public static final RegistrySupplier<Item> HEARTY_ELIXIR = elixir(
        "hearty_elixir",
        () -> List.of(
            new MobEffectInstance(MobEffects.HEAL, 1, 1),
            new MobEffectInstance(MobEffects.ABSORPTION, 20 * 120, 2)
        )
    );

    public static final RegistrySupplier<Item> MIGHTY_ELIXIR = elixir(
        "mighty_elixir",
        () -> List.of(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ELIXIR_MINUTES_3, 0))
    );

    public static final RegistrySupplier<Item> TOUGH_ELIXIR = elixir(
        "tough_elixir",
        () -> List.of(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ELIXIR_MINUTES_3, 0))
    );

    public static final RegistrySupplier<Item> HASTY_ELIXIR = elixir(
        "hasty_elixir",
        () -> List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ELIXIR_MINUTES_3, 1))
    );

    public static final RegistrySupplier<Item> SNEAKY_ELIXIR = elixir(
        "sneaky_elixir",
        () -> List.of(new MobEffectInstance(MobEffects.INVISIBILITY, ELIXIR_MINUTES_3, 0))
    );

    public static final RegistrySupplier<Item> FIREPROOF_ELIXIR = elixir(
        "fireproof_elixir",
        () -> List.of(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, ELIXIR_MINUTES_5, 0))
    );

    public static final RegistrySupplier<Item> ELECTRO_ELIXIR = elixir(
        "electro_elixir",
        () -> List.of(new MobEffectInstance(EffectRegistry.SHOCK_RESISTANCE, ELIXIR_MINUTES_5, 0))
    );

    public static final RegistrySupplier<Item> CHILLY_ELIXIR = elixir(
        "chilly_elixir",
        () -> List.of(new MobEffectInstance(EffectRegistry.FROST_RESISTANCE, ELIXIR_MINUTES_5, 0))
    );

    public static final ResourceKey<JukeboxSong> GREAT_FAIRY_FOUNTAIN_SONG = ResourceKey.create(
        Registries.JUKEBOX_SONG,
        HyruleTerrorsMod.modResource("great_fairy_fountain")
    );

    public static final RegistrySupplier<Item> MUSIC_DISC_GREAT_FAIRY_FOUNTAIN = ITEMS.register(
        "music_disc_great_fairy_fountain",
        () -> new Item(
            new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.RARE)
                .jukeboxPlayable(GREAT_FAIRY_FOUNTAIN_SONG)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final ResourceKey<JukeboxSong> MASTER_KOHGA_SONG = ResourceKey.create(
        Registries.JUKEBOX_SONG,
        HyruleTerrorsMod.modResource("master_kohga")
    );

    public static final RegistrySupplier<Item> MUSIC_DISC_MASTER_KOHGA = ITEMS.register(
        "music_disc_master_kohga",
        () -> new Item(
            new Item.Properties()
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .jukeboxPlayable(MASTER_KOHGA_SONG)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    private static RegistrySupplier<Item> bottledFairy(String id, FairyVariant variant) {
        return ITEMS.register(
            id,
            () -> new BottledFairyItem(
                variant,
                new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
            )
        );
    }

    public static final RegistrySupplier<Item> BOTTLED_FAIRY = bottledFairy("bottled_fairy", FairyVariant.PINK);

    public static final RegistrySupplier<Item> BOTTLED_BLUE_FAIRY = bottledFairy(
        "bottled_blue_fairy",
        FairyVariant.BLUE
    );

    public static final RegistrySupplier<Item> BOTTLED_YELLOW_FAIRY = bottledFairy(
        "bottled_yellow_fairy",
        FairyVariant.YELLOW
    );

    public static final RegistrySupplier<Item> BOTTLED_GREEN_FAIRY = bottledFairy(
        "bottled_green_fairy",
        FairyVariant.GREEN
    );

    public static final RegistrySupplier<Item> BOTTLED_PURPLE_FAIRY = bottledFairy(
        "bottled_purple_fairy",
        FairyVariant.PURPLE
    );

    public static final RegistrySupplier<Item> FAIRY_CHARM = ITEMS.register(
        "fairy_charm",
        () -> new FairyCharmItem(
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE).arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> OCARINA_OF_TIME = ITEMS.register(
        "ocarina_of_time",
        () -> new OcarinaOfTimeItem(
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> FAIRY_SPAWN_EGG = ITEMS.register(
        "fairy_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.FAIRY,
            0xFF88CC,
            0xFFF2B8,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KOROK_MAPLE_SPAWN_EGG = ITEMS.register(
        "korok_maple_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.KOROK_MAPLE,
            0x6E9B3B,
            0xD99638,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KOROK_HEART_SPAWN_EGG = ITEMS.register(
        "korok_heart_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.KOROK_HEART,
            0x568B3C,
            0xE6C64C,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KOROK_TALL_SPAWN_EGG = ITEMS.register(
        "korok_tall_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.KOROK_TALL,
            0x7D603D,
            0x87C44A,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KOROK_BACKPACK_SPAWN_EGG = ITEMS.register(
        "korok_backpack_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.KOROK_BACKPACK,
            0x8B5A2B,
            0x74BA45,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> HESTU_SPAWN_EGG = ITEMS.register(
        "hestu_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.HESTU,
            0xD9D4A7,
            0xD12E28,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> MASTER_KOHGA_SPAWN_EGG = ITEMS.register(
        "master_kohga_spawn_egg",
        () -> new ArchitecturySpawnEggItem(
            EntityRegistry.MASTER_KOHGA,
            0xB51C22,
            0xF2E8D5,
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    );

    // Korok Rewards & Gear
    public static final RegistrySupplier<Item> KOROK_SEED = ITEMS.register(
        "korok_seed",
        () -> new KorokSeedItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON)
        )
    );

    public static final RegistrySupplier<Item> KOROK_SATCHEL = ITEMS.register(
        "korok_satchel",
        () -> new KorokSatchelItem(
            new Item.Properties().stacksTo(1).arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> FOREST_DWELLERS_SWORD = ITEMS.register(
        "forest_dwellers_sword",
        () -> new ForestDwellersSwordItem(
            Tiers.DIAMOND,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.0F))
                .durability(850)
                .rarity(Rarity.RARE)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> FOREST_DWELLERS_BOW = ITEMS.register(
        "forest_dwellers_bow",
        () -> new ForestDwellersBowItem(
            new Item.Properties().durability(640).rarity(Rarity.RARE).arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    /** Render-only item used by the Master Sword's beam projectile. Not shown in the creative tab. */
    public static final RegistrySupplier<Item> SWORD_BEAM = ITEMS.register(
        "sword_beam",
        () -> new Item(new Item.Properties())
    );

    // ARMOR

    public static final RegistrySupplier<Item> ZORA_HELMET = ITEMS.register(
        "zora_helmet",
        () -> new ZoraArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> ZORA_CHESTPLATE = ITEMS.register(
        "zora_chestplate",
        () -> new ZoraArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> ZORA_LEGGINGS = ITEMS.register(
        "zora_leggings",
        () -> new ZoraArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> ZORA_BOOTS = ITEMS.register(
        "zora_boots",
        () -> new ZoraArmorItem(ArmorItem.Type.BOOTS, armorProps(ArmorItem.Type.BOOTS, DIAMOND_DURABILITY, Rarity.RARE))
    );

    // Hero Set

    public static final RegistrySupplier<Item> HERO_HELMET = ITEMS.register(
        "hero_helmet",
        () -> new HeroArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> HERO_CHESTPLATE = ITEMS.register(
        "hero_chestplate",
        () -> new HeroArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> HERO_LEGGINGS = ITEMS.register(
        "hero_leggings",
        () -> new HeroArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> HERO_BOOTS = ITEMS.register(
        "hero_boots",
        () -> new HeroArmorItem(ArmorItem.Type.BOOTS, armorProps(ArmorItem.Type.BOOTS, DIAMOND_DURABILITY, Rarity.RARE))
    );

    // Barbarian Armor
    public static final RegistrySupplier<Item> BARBARIAN_HELMET = ITEMS.register(
        "barbarian_helmet",
        () -> new BarbarianArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> BARBARIAN_CHESTPLATE = ITEMS.register(
        "barbarian_chestplate",
        () -> new BarbarianArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> BARBARIAN_LEGGINGS = ITEMS.register(
        "barbarian_leggings",
        () -> new BarbarianArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> BARBARIAN_BOOTS = ITEMS.register(
        "barbarian_boots",
        () -> new BarbarianArmorItem(
            ArmorItem.Type.BOOTS,
            armorProps(ArmorItem.Type.BOOTS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    // Knight Armor
    public static final RegistrySupplier<Item> KNIGHT_HELMET = ITEMS.register(
        "knight_helmet",
        () -> new KnightArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> KNIGHT_CHESTPLATE = ITEMS.register(
        "knight_chestplate",
        () -> new KnightArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> KNIGHT_LEGGINGS = ITEMS.register(
        "knight_leggings",
        () -> new KnightArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> KNIGHT_BOOTS = ITEMS.register(
        "knight_boots",
        () -> new KnightArmorItem(
            ArmorItem.Type.BOOTS,
            armorProps(ArmorItem.Type.BOOTS, DIAMOND_DURABILITY, Rarity.RARE)
        )
    );

    // Evil Spirit Armor
    public static final RegistrySupplier<Item> EVIL_SPIRIT_HELMET = ITEMS.register(
        "evil_spirit_helmet",
        () -> new EvilSpiritArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, NETHERITE_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> EVIL_SPIRIT_CHESTPLATE = ITEMS.register(
        "evil_spirit_chestplate",
        () -> new EvilSpiritArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, NETHERITE_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> EVIL_SPIRIT_LEGGINGS = ITEMS.register(
        "evil_spirit_leggings",
        () -> new EvilSpiritArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, NETHERITE_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> EVIL_SPIRIT_BOOTS = ITEMS.register(
        "evil_spirit_boots",
        () -> new EvilSpiritArmorItem(
            ArmorItem.Type.BOOTS,
            armorProps(ArmorItem.Type.BOOTS, NETHERITE_DURABILITY, Rarity.EPIC)
        )
    );

    // Phantom Armor
    public static final RegistrySupplier<Item> PHANTOM_HELMET = ITEMS.register(
        "phantom_helmet",
        () -> new PhantomArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, DIAMOND_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> PHANTOM_CHESTPLATE = ITEMS.register(
        "phantom_chestplate",
        () -> new PhantomArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, DIAMOND_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> PHANTOM_LEGGINGS = ITEMS.register(
        "phantom_leggings",
        () -> new PhantomArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, DIAMOND_DURABILITY, Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> PHANTOM_BOOTS = ITEMS.register(
        "phantom_boots",
        () -> new PhantomArmorItem(
            ArmorItem.Type.BOOTS,
            armorProps(ArmorItem.Type.BOOTS, DIAMOND_DURABILITY, Rarity.EPIC)
        )
    );

    // Sheikah Stealth Armor
    private static final int STEALTH_DURABILITY = 26;

    public static final RegistrySupplier<Item> STEALTH_HELMET = ITEMS.register(
        "stealth_helmet",
        () -> new StealthArmorItem(
            ArmorItem.Type.HELMET,
            armorProps(ArmorItem.Type.HELMET, STEALTH_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> STEALTH_CHESTPLATE = ITEMS.register(
        "stealth_chestplate",
        () -> new StealthArmorItem(
            ArmorItem.Type.CHESTPLATE,
            armorProps(ArmorItem.Type.CHESTPLATE, STEALTH_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> STEALTH_LEGGINGS = ITEMS.register(
        "stealth_leggings",
        () -> new StealthArmorItem(
            ArmorItem.Type.LEGGINGS,
            armorProps(ArmorItem.Type.LEGGINGS, STEALTH_DURABILITY, Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> STEALTH_BOOTS = ITEMS.register(
        "stealth_boots",
        () -> new StealthArmorItem(
            ArmorItem.Type.BOOTS,
            armorProps(ArmorItem.Type.BOOTS, STEALTH_DURABILITY, Rarity.RARE)
        )
    );

    // BotW Ingredients & 3D Cooked Foods
    public static final RegistrySupplier<Item> MIGHTY_BANANAS = ITEMS.register(
        "mighty_bananas",
        () -> new MightyBananasItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.UNCOMMON)
        )
    );

    private static RegistrySupplier<Item> cookedFood(
        String id,
        Rarity rarity,
        int nutrition,
        float saturation,
        boolean alwaysEdible,
        float healHp,
        boolean drinkable,
        boolean returnBottle,
        Supplier<List<MobEffectInstance>> effects
    ) {
        return ITEMS.register(
            id,
            () -> new HyruleFoodItem(
                new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(rarity),
                nutrition,
                saturation,
                alwaysEdible,
                healHp,
                drinkable,
                returnBottle,
                effects
            )
        );
    }

    public static final RegistrySupplier<Item> SIMMERED_FRUIT = cookedFood(
        "simmered_fruit",
        Rarity.COMMON,
        8,
        0.85F,
        false,
        4.0F,
        false,
        false,
        List::of
    );

    public static final RegistrySupplier<Item> MEAT_SKEWER = cookedFood(
        "meat_skewer",
        Rarity.COMMON,
        10,
        1.0F,
        false,
        5.0F,
        false,
        false,
        List::of
    );

    public static final RegistrySupplier<Item> SEAFOOD_SKEWER = cookedFood(
        "seafood_skewer",
        Rarity.UNCOMMON,
        9,
        0.9F,
        false,
        4.0F,
        false,
        false,
        () -> List.of(
            new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20 * 45, 0),
            new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 45, 0)
        )
    );

    public static final RegistrySupplier<Item> MUSHROOM_SKEWER = cookedFood(
        "mushroom_skewer",
        Rarity.UNCOMMON,
        7,
        0.8F,
        false,
        3.0F,
        false,
        false,
        () -> List.of(
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60, 0),
            new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0)
        )
    );

    public static final RegistrySupplier<Item> HEARTY_SIMMERED_FRUIT = cookedFood(
        "hearty_simmered_fruit",
        Rarity.RARE,
        10,
        1.1F,
        true,
        10.0F,
        false,
        false,
        () -> List.of(
            new MobEffectInstance(MobEffects.HEAL, 1, 1),
            new MobEffectInstance(MobEffects.ABSORPTION, 20 * 180, 2)
        )
    );

    public static final RegistrySupplier<Item> MIGHTY_MEAT_SKEWER = cookedFood(
        "mighty_meat_skewer",
        Rarity.UNCOMMON,
        10,
        1.0F,
        true,
        4.0F,
        false,
        false,
        () -> List.of(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 150, 1))
    );

    public static final RegistrySupplier<Item> TOUGH_MEAT_SKEWER = cookedFood(
        "tough_meat_skewer",
        Rarity.UNCOMMON,
        10,
        1.0F,
        true,
        4.0F,
        false,
        false,
        () -> List.of(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 150, 1))
    );

    public static final RegistrySupplier<Item> FAIRY_TONIC = cookedFood(
        "fairy_tonic",
        Rarity.RARE,
        4,
        0.5F,
        true,
        14.0F,
        true,
        true,
        () -> List.of(
            new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 1),
            new MobEffectInstance(MobEffects.ABSORPTION, 20 * 120, 0)
        )
    );

    public static final RegistrySupplier<Item> DUBIOUS_FOOD = cookedFood(
        "dubious_food",
        Rarity.COMMON,
        2,
        0.2F,
        true,
        1.0F,
        false,
        false,
        List::of
    );

    public static final RegistrySupplier<Item> HYLIAN_SHIELD = ITEMS.register(
        "hylian_shield",
        () -> new HylianShieldItem(
            new Item.Properties().durability(1936).arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_SHIELD = ITEMS.register(
        "ancient_shield",
        () -> new AncientShieldItem(
            new Item.Properties().durability(720).arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_BOW = ITEMS.register(
        "ancient_bow",
        () -> new AncientBowItem(
            new Item.Properties().durability(1200).arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_ARROW = ITEMS.register(
        "ancient_arrow",
        () -> new AncientArrowItem(
            new Item.Properties().arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.RARE)
        )
    );

    public static final RegistrySupplier<Item> ANCIENT_HORSE_ARMOR = ITEMS.register(
        "ancient_horse_armor",
        () -> new AncientHorseArmorItem(
            new Item.Properties().stacksTo(1).arch$tab(TabRegistry.HYRULE_TERRORS_TAB).rarity(Rarity.EPIC)
        )
    );

    public static final RegistrySupplier<Item> MASTER_SWORD = ITEMS.register(
        "mastersword",
        () -> new MasterSword(
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 9, -2.0F))
                .rarity(Rarity.EPIC)
                .durability(2031) // Netherite
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> LIZALFOS_HORN_DAGGER = ITEMS.register(
        "lizalfos_horn_dagger",
        () -> new SwordItem(
            Tiers.IRON,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 2, -1.5F))
                .rarity(Rarity.UNCOMMON)
                .durability(461)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> SILVER_LONGSWORD = ITEMS.register(
        "silver_longsword",
        () -> new SilverLongsword(
            Tiers.DIAMOND,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.DIAMOND, 4, -2.5F))
                .rarity(Rarity.RARE)
                .durability(1561) // Diamond
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> LIZAL_SPEAR = ITEMS.register(
        "lizal_spear",
        () -> new LizalSpear(
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.5F))
                .rarity(Rarity.RARE)
                .durability(1561)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KNIGHTS_CLAYMORE = ITEMS.register(
        "knights_claymore",
        () -> new KnightsClaymore(
            Tiers.DIAMOND,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.DIAMOND, 9, -3.0F))
                .rarity(Rarity.RARE)
                .durability(1561) // Diamond
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> BOULDER_BREAKER = ITEMS.register(
        "boulder_breaker",
        () -> new BoulderBreaker(
            Tiers.NETHERITE,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 9, -3.0F))
                .rarity(Rarity.EPIC)
                .durability(2031) // Netherite
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> BOKOBLIN_ARM = ITEMS.register(
        "bokoblin_arm",
        () -> new BokoblinArm(
            new Item.Properties().attributes(SwordItem.createAttributes(HyruleWeaponMaterials.BOKOBLIN_TIER, 2, -1f))
                .durability(100) // intentionally weak joke weapon
                .rarity(Rarity.UNCOMMON)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> SPIKED_MOBLIN_CLUB = ITEMS.register(
        "spiked_moblin_club",
        () -> new SpikedMoblinClub(
            HyruleWeaponMaterials.MOBLIN_CLUB_TIER,
            new Item.Properties().attributes(
                SwordItem.createAttributes(HyruleWeaponMaterials.MOBLIN_CLUB_TIER, 6, -3.1F)
            )
                .rarity(Rarity.UNCOMMON)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    // Master Kohga & Yiga Clan Rewards
    public static final RegistrySupplier<Item> WINDCLEAVER = ITEMS.register(
        "windcleaver",
        () -> new WindcleaverItem(
            Tiers.NETHERITE,
            new Item.Properties().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.1F))
                .durability(1850)
                .rarity(Rarity.EPIC)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> EARTHWAKE_SCROLL = ITEMS.register(
        "earthwake_scroll",
        () -> new EarthwakeScrollItem(
            new Item.Properties().stacksTo(1)
                .durability(64)
                .rarity(Rarity.EPIC)
                .arch$tab(TabRegistry.HYRULE_TERRORS_TAB)
        )
    );

    public static final RegistrySupplier<Item> KOHGA_MASK = ITEMS.register(
        "kohga_mask",
        () -> new KohgaMaskItem(armorProps(ArmorItem.Type.HELMET, NETHERITE_DURABILITY, Rarity.EPIC))
    );

    public static void register() {
        ITEMS.register();
    }
}
