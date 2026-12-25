package net.bandit.hyrule_terrors.registry;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;

public class TagRegistry {

    public static final TagKey<EntityType<?>> TERROR_ATTACK_TARGETS = TagKey.create(
        Registries.ENTITY_TYPE,
        HyruleTerrorsMod.modResource("terror_attack_targets")
    );

    // MOB BIOME SPAWN TAGS
    public static TagKey<Biome> CHUCHU_BIOMES = TagKey.create(
        Registries.BIOME,
        HyruleTerrorsMod.modResource("chuchu_spawn_in")
    );

    public static TagKey<Biome> BOKOBLIN_BIOMES = TagKey.create(
        Registries.BIOME,
        HyruleTerrorsMod.modResource("bokoblin_spawn_in")
    );

    public static TagKey<Biome> KEESE_BIOMES = TagKey.create(
        Registries.BIOME,
        HyruleTerrorsMod.modResource("keese_spawn_in")
    );

    public static final TagKey<Biome> CHUCHU_YELLOW_BIOMES = biome("chuchu_yellow_spawn_in");

    public static final TagKey<Biome> CHUCHU_RED_BIOMES = biome("chuchu_red_spawn_in");

    public static final TagKey<Biome> CHUCHU_WHITE_BIOMES = biome("chuchu_white_spawn_in");

    public static final TagKey<Biome> FIRE_KEESE_BIOMES = biome("fire_keese_spawn_in");

    public static final TagKey<Biome> ICE_KEESE_BIOMES = biome("ice_keese_spawn_in");

    public static final TagKey<Biome> ELECTRIC_KEESE_BIOMES = biome("electric_keese_spawn_in");

    private static TagKey<Biome> biome(String path) {
        return TagKey.create(Registries.BIOME, HyruleTerrorsMod.modResource(path));
    }

    public static TagKey<Biome> LIZALFOS_BIOMES = TagKey.create(
        Registries.BIOME,
        HyruleTerrorsMod.modResource("lizalfos_spawn_in")
    );

    public static TagKey<Biome> STALMOBLIN_BIOMES = biome("stalmoblin_spawn_in");

    public static final TagKey<Biome> HINOX_BIOMES = biome("hinox_spawn_in");

    public static final TagKey<Biome> GUARDIAN_BIOMES = biome("guardian_spawn_in");

    public static final TagKey<Biome> MALICE_GUARDIAN_BIOMES = biome("malice_guardian_spawn_in");

    public static final TagKey<Biome> GREAT_FAIRY_BIOMES = biome("great_fairy_spawn_in");

    public static final TagKey<Biome> FAIRY_BIOMES = biome("fairy_spawn_in");

    public static final TagKey<Biome> KOROK_BIOMES = biome("korok_spawn_in");

    public static final TagKey<Biome> YIGA_BIOMES = biome("yiga_spawn_in");
}
