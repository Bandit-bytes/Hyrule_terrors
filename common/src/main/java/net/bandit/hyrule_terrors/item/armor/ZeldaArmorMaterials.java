package net.bandit.hyrule_terrors.item.armor;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;

public class ZeldaArmorMaterials {

    public static final Holder<ArmorMaterial> ZORA_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "zora_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 2);
            enumMap.put(ArmorItem.Type.LEGGINGS, 5);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 6);
            enumMap.put(ArmorItem.Type.HELMET, 2);
            enumMap.put(ArmorItem.Type.BODY, 5);
        }),
        12,
        SoundEvents.ARMOR_EQUIP_IRON,
        1.0F,
        0.2F,
        () -> Ingredient.of(Items.IRON_INGOT)
    );

    public static final Holder<ArmorMaterial> HERO_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "hero_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 2);
            enumMap.put(ArmorItem.Type.LEGGINGS, 5);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 6);
            enumMap.put(ArmorItem.Type.HELMET, 2);
            enumMap.put(ArmorItem.Type.BODY, 5);
        }),
        15,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        1.0F,
        0.2F,
        () -> Ingredient.of(Items.LEATHER)
    );

    public static final Holder<ArmorMaterial> EVIL_SPIRIT = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "evil_spirit",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 4);
            enumMap.put(ArmorItem.Type.LEGGINGS, 7);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 9);
            enumMap.put(ArmorItem.Type.HELMET, 4);
            enumMap.put(ArmorItem.Type.BODY, 7);
        }),
        15,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        2.0F,
        0.5F,
        () -> Ingredient.of(Items.NETHERITE_INGOT)
    );

    public static final Holder<ArmorMaterial> KNIGHT_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "knight_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 3);
            enumMap.put(ArmorItem.Type.LEGGINGS, 6);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 8);
            enumMap.put(ArmorItem.Type.HELMET, 3);
            enumMap.put(ArmorItem.Type.BODY, 6);
        }),
        10,
        SoundEvents.ARMOR_EQUIP_DIAMOND,
        1.5F,
        0.4F,
        () -> Ingredient.of(Items.DIAMOND)
    );

    public static final Holder<ArmorMaterial> PHANTOM_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "phantom_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 3);
            enumMap.put(ArmorItem.Type.LEGGINGS, 7);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 8);
            enumMap.put(ArmorItem.Type.HELMET, 3);
            enumMap.put(ArmorItem.Type.BODY, 7);
        }),
        12,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        2.0F,
        0.4F,
        () -> Ingredient.of(Items.DIAMOND)
    );

    public static final Holder<ArmorMaterial> BARBARIAN_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "barbarian_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 1);
            enumMap.put(ArmorItem.Type.LEGGINGS, 4);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 6);
            enumMap.put(ArmorItem.Type.HELMET, 4);
            enumMap.put(ArmorItem.Type.BODY, 6);
        }),
        12,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        3.5F,
        0.6F,
        () -> Ingredient.of(Items.DIAMOND)
    );

    public static final Holder<ArmorMaterial> STEALTH_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "stealth_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 2);
            enumMap.put(ArmorItem.Type.LEGGINGS, 4);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 5);
            enumMap.put(ArmorItem.Type.HELMET, 2);
            enumMap.put(ArmorItem.Type.BODY, 4);
        }),
        16,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        0.5F,
        0.0F,
        () -> Ingredient.of(Items.LEATHER)
    );

    public static final Holder<ArmorMaterial> ANCIENT_HORSE_ARMOR = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "ancient_horse_armor",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 3);
            enumMap.put(ArmorItem.Type.LEGGINGS, 6);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 8);
            enumMap.put(ArmorItem.Type.HELMET, 3);
            enumMap.put(ArmorItem.Type.BODY, 14);
        }),
        15,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        3.0F,
        0.3F,
        () -> Ingredient.of(ItemRegistry.ANCIENT_GEAR.get())
    );

    public static final Holder<ArmorMaterial> YIGA_MASTER = ZeldaArmorMaterialsRegister.registerArmorMaterial(
        HyruleTerrorsMod.MOD_ID,
        "yiga_master",
        Util.make(new EnumMap<ArmorItem.Type, Integer>(ArmorItem.Type.class), enumMap -> {
            enumMap.put(ArmorItem.Type.BOOTS, 3);
            enumMap.put(ArmorItem.Type.LEGGINGS, 6);
            enumMap.put(ArmorItem.Type.CHESTPLATE, 8);
            enumMap.put(ArmorItem.Type.HELMET, 4);
            enumMap.put(ArmorItem.Type.BODY, 6);
        }),
        18,
        SoundEvents.ARMOR_EQUIP_LEATHER,
        2.0F,
        0.15F,
        () -> Ingredient.of(ItemRegistry.MIGHTY_BANANAS.get())
    );
}
