package net.bandit.hyrule_terrors.registry;

import dev.architectury.registry.level.biome.BiomeModifications;
import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.level.entity.SpawnPlacementsRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.*;
import net.bandit.hyrule_terrors.entity.projectile.AncientArrowEntity;
import net.bandit.hyrule_terrors.entity.projectile.EarthwakeWaveEntity;
import net.bandit.hyrule_terrors.entity.projectile.GuardianLaserEntity;
import net.bandit.hyrule_terrors.entity.projectile.HinoxBoulder;
import net.bandit.hyrule_terrors.entity.projectile.KohgaBoulderEntity;
import net.bandit.hyrule_terrors.entity.projectile.SwordBeam;
import net.bandit.hyrule_terrors.entity.projectile.WindSlashEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class EntityRegistry {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(
        HyruleTerrorsMod.MOD_ID,
        Registries.ENTITY_TYPE
    );

    public static final RegistrySupplier<EntityType<Lizalfos>> LIZALFOS = ENTITIES.register(
        "lizalfos",
        () -> EntityType.Builder.of(Lizalfos::new, MobCategory.MONSTER)
            .sized(1.5f, 2.0f)
            .build(HyruleTerrorsMod.modResource("lizalfos").toString())
    );

    public static final RegistrySupplier<EntityType<Chuchu>> CHUCHU = ENTITIES.register(
        "chuchu",
        () -> EntityType.Builder.of(Chuchu::new, MobCategory.MONSTER)
            .sized(0.60f, 0.75f)
            .build(HyruleTerrorsMod.modResource("chuchu").toString())
    );

    public static final RegistrySupplier<EntityType<ChuchuRed>> CHUCHU_RED = ENTITIES.register(
        "chuchu_red",
        () -> EntityType.Builder.of(ChuchuRed::new, MobCategory.MONSTER)
            .sized(0.60f, 0.75f)
            .build(HyruleTerrorsMod.modResource("chuchu_red").toString())
    );

    public static final RegistrySupplier<EntityType<ChuchuYellow>> CHUCHU_YELLOW = ENTITIES.register(
        "chuchu_yellow",
        () -> EntityType.Builder.of(ChuchuYellow::new, MobCategory.MONSTER)
            .sized(0.60f, 0.75f)
            .build(HyruleTerrorsMod.modResource("chuchu_yellow").toString())
    );

    public static final RegistrySupplier<EntityType<Keese>> KEESE = ENTITIES.register(
        "keese",
        () -> EntityType.Builder.of(Keese::new, MobCategory.MONSTER)
            .sized(0.55f, 0.75f)
            .build(HyruleTerrorsMod.modResource("keese").toString())
    );

    public static final RegistrySupplier<EntityType<Bokoblin>> BOKOBLIN = ENTITIES.register(
        "bokoblin",
        () -> EntityType.Builder.of(Bokoblin::new, MobCategory.MONSTER)
            .sized(0.75f, 1.75f)
            .build(HyruleTerrorsMod.modResource("bokoblin").toString())
    );

    public static final RegistrySupplier<EntityType<Stalmoblin>> STALMOBLIN = ENTITIES.register(
        "stalmoblin",
        () -> EntityType.Builder.of(Stalmoblin::new, MobCategory.MONSTER)
            .sized(0.95f, 2.45f)
            .eyeHeight(1.95f)
            .clientTrackingRange(10)
            .build(HyruleTerrorsMod.modResource("stalmoblin").toString())
    );

    public static final RegistrySupplier<EntityType<ChuchuWhite>> CHUCHU_WHITE = ENTITIES.register(
        "chuchu_white",
        () -> EntityType.Builder.of(ChuchuWhite::new, MobCategory.MONSTER)
            .sized(0.60f, 0.75f)
            .build(HyruleTerrorsMod.modResource("chuchu_white").toString())
    );

    public static final RegistrySupplier<EntityType<ElementalKeese>> FIRE_KEESE = ENTITIES.register(
        "fire_keese",
        () -> EntityType.Builder.of(ElementalKeese::fire, MobCategory.MONSTER)
            .sized(0.55f, 0.75f)
            .fireImmune()
            .build(HyruleTerrorsMod.modResource("fire_keese").toString())
    );

    public static final RegistrySupplier<EntityType<ElementalKeese>> ICE_KEESE = ENTITIES.register(
        "ice_keese",
        () -> EntityType.Builder.of(ElementalKeese::ice, MobCategory.MONSTER)
            .sized(0.55f, 0.75f)
            .immuneTo(Blocks.POWDER_SNOW)
            .build(HyruleTerrorsMod.modResource("ice_keese").toString())
    );

    public static final RegistrySupplier<EntityType<ElementalKeese>> ELECTRIC_KEESE = ENTITIES.register(
        "electric_keese",
        () -> EntityType.Builder.of(ElementalKeese::electric, MobCategory.MONSTER)
            .sized(0.55f, 0.75f)
            .build(HyruleTerrorsMod.modResource("electric_keese").toString())
    );

    public static final RegistrySupplier<EntityType<Hinox>> HINOX = ENTITIES.register(
        "hinox",
        () -> EntityType.Builder.of(Hinox::new, MobCategory.MONSTER)
            .sized(3.2f, 6.1f)
            .eyeHeight(4.8f)
            .clientTrackingRange(12)
            .build(HyruleTerrorsMod.modResource("hinox").toString())
    );

    public static final RegistrySupplier<EntityType<HinoxBoulder>> HINOX_BOULDER = ENTITIES.register(
        "hinox_boulder",
        () -> EntityType.Builder.<HinoxBoulder>of(HinoxBoulder::new, MobCategory.MISC)
            .sized(1.1f, 1.1f)
            .clientTrackingRange(8)
            .updateInterval(5)
            .build(HyruleTerrorsMod.modResource("hinox_boulder").toString())
    );

    public static final RegistrySupplier<EntityType<FairyEntity>> FAIRY = ENTITIES.register(
        "fairy",
        () -> EntityType.Builder.of(FairyEntity::new, MobCategory.AMBIENT)
            .sized(0.48f, 0.48f)
            .eyeHeight(0.32f)
            .clientTrackingRange(8)
            .build(HyruleTerrorsMod.modResource("fairy").toString())
    );

    public static final RegistrySupplier<EntityType<NaviEntity>> NAVI = ENTITIES.register(
        "navi",
        () -> EntityType.Builder.of(NaviEntity::new, MobCategory.AMBIENT)
            .sized(0.40f, 0.45f)
            .eyeHeight(0.28f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("navi").toString())
    );

    public static final RegistrySupplier<EntityType<SwordBeam>> SWORD_BEAM = ENTITIES.register(
        "sword_beam",
        () -> EntityType.Builder.<SwordBeam>of(SwordBeam::new, MobCategory.MISC)
            .sized(0.6f, 0.6f)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build(HyruleTerrorsMod.modResource("sword_beam").toString())
    );

    public static final RegistrySupplier<EntityType<GuardianStalker>> GUARDIAN_STALKER = ENTITIES.register(
        "guardian_stalker",
        () -> EntityType.Builder.of(GuardianStalker::new, MobCategory.MONSTER)
            .sized(4.1f, 6.2f)
            .eyeHeight(5.20f)
            .fireImmune()
            .clientTrackingRange(12)
            .build(HyruleTerrorsMod.modResource("guardian_stalker").toString())
    );

    public static final RegistrySupplier<EntityType<MaliceGuardian>> MALICE_GUARDIAN = ENTITIES.register(
        "malice_guardian",
        () -> EntityType.Builder.of(MaliceGuardian::new, MobCategory.MONSTER)
            .sized(4.1f, 6.2f)
            .eyeHeight(5.20f)
            .fireImmune()
            .clientTrackingRange(12)
            .build(HyruleTerrorsMod.modResource("malice_guardian").toString())
    );

    public static final RegistrySupplier<EntityType<GuardianLaserEntity>> GUARDIAN_LASER = ENTITIES.register(
        "guardian_laser",
        () -> EntityType.Builder.<GuardianLaserEntity>of(GuardianLaserEntity::new, MobCategory.MISC)
            .sized(0.55f, 0.55f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("guardian_laser").toString())
    );

    public static final RegistrySupplier<EntityType<AncientArrowEntity>> ANCIENT_ARROW = ENTITIES.register(
        "ancient_arrow",
        () -> EntityType.Builder.<AncientArrowEntity>of(AncientArrowEntity::new, MobCategory.MISC)
            .sized(0.5f, 0.5f)
            .eyeHeight(0.13f)
            .clientTrackingRange(6)
            .updateInterval(5)
            .build(HyruleTerrorsMod.modResource("ancient_arrow").toString())
    );

    public static final RegistrySupplier<EntityType<KorokEntity>> KOROK_MAPLE = ENTITIES.register(
        "korok_maple",
        () -> EntityType.Builder.of(KorokEntity::maple, MobCategory.CREATURE)
            .sized(0.65f, 0.95f)
            .eyeHeight(0.68f)
            .clientTrackingRange(8)
            .build(HyruleTerrorsMod.modResource("korok_maple").toString())
    );

    public static final RegistrySupplier<EntityType<KorokEntity>> KOROK_HEART = ENTITIES.register(
        "korok_heart",
        () -> EntityType.Builder.of(KorokEntity::heart, MobCategory.CREATURE)
            .sized(0.65f, 0.95f)
            .eyeHeight(0.68f)
            .clientTrackingRange(8)
            .build(HyruleTerrorsMod.modResource("korok_heart").toString())
    );

    public static final RegistrySupplier<EntityType<KorokEntity>> KOROK_TALL = ENTITIES.register(
        "korok_tall",
        () -> EntityType.Builder.of(KorokEntity::tall, MobCategory.CREATURE)
            .sized(0.65f, 1.12f)
            .eyeHeight(0.82f)
            .clientTrackingRange(8)
            .build(HyruleTerrorsMod.modResource("korok_tall").toString())
    );

    public static final RegistrySupplier<EntityType<KorokEntity>> KOROK_BACKPACK = ENTITIES.register(
        "korok_backpack",
        () -> EntityType.Builder.of(KorokEntity::backpack, MobCategory.CREATURE)
            .sized(0.85f, 1.05f)
            .eyeHeight(0.72f)
            .clientTrackingRange(10)
            .build(HyruleTerrorsMod.modResource("korok_backpack").toString())
    );

    public static final RegistrySupplier<EntityType<HestuEntity>> HESTU = ENTITIES.register(
        "hestu",
        () -> EntityType.Builder.of(HestuEntity::new, MobCategory.CREATURE)
            .sized(1.45f, 2.75f)
            .eyeHeight(2.05f)
            .clientTrackingRange(10)
            .build(HyruleTerrorsMod.modResource("hestu").toString())
    );

    public static final RegistrySupplier<EntityType<MasterKohga>> MASTER_KOHGA = ENTITIES.register(
        "master_kohga",
        () -> EntityType.Builder.of(MasterKohga::new, MobCategory.MONSTER)
            .sized(1.05f, 2.25f)
            .eyeHeight(1.75f)
            .clientTrackingRange(12)
            .build(HyruleTerrorsMod.modResource("master_kohga").toString())
    );

    public static final RegistrySupplier<EntityType<KohgaBoulderEntity>> KOHGA_SPIKY_BOULDER = ENTITIES.register(
        "kohga_spiky_boulder",
        () -> EntityType.Builder.<KohgaBoulderEntity>of(KohgaBoulderEntity::new, MobCategory.MISC)
            .sized(1.25f, 1.25f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("kohga_spiky_boulder").toString())
    );

    public static final RegistrySupplier<EntityType<KohgaBoulderEntity>> KOHGA_IRON_BOULDER = ENTITIES.register(
        "kohga_iron_boulder",
        () -> EntityType.Builder.<KohgaBoulderEntity>of(KohgaBoulderEntity::new, MobCategory.MISC)
            .sized(2.05f, 2.05f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("kohga_iron_boulder").toString())
    );

    public static final RegistrySupplier<EntityType<WindSlashEntity>> WIND_SLASH = ENTITIES.register(
        "wind_slash",
        () -> EntityType.Builder.<WindSlashEntity>of(WindSlashEntity::new, MobCategory.MISC)
            .sized(2.6f, 0.7f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("wind_slash").toString())
    );

    public static final RegistrySupplier<EntityType<EarthwakeWaveEntity>> EARTHWAKE_WAVE = ENTITIES.register(
        "earthwake_wave",
        () -> EntityType.Builder.<EarthwakeWaveEntity>of(EarthwakeWaveEntity::new, MobCategory.MISC)
            .sized(1.4f, 0.6f)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(HyruleTerrorsMod.modResource("earthwake_wave").toString())
    );

    private static <T extends Mob> void addSpawn(
        RegistrySupplier<EntityType<T>> type,
        SpawnPlacementType placement,
        SpawnPlacements.SpawnPredicate<T> predicate,
        TagKey<Biome> biomes,
        int weight,
        int min,
        int max
    ) {
        SpawnPlacementsRegistry.register(type, placement, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, predicate);
        if (weight <= 0) {
            return;
        }
        BiomeModifications.addProperties(
            b -> b.hasTag(biomes),
            (ctx, b) -> b.getSpawnProperties()
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(type.get(), weight, min, max))
        );
    }

    private static void initSpawns() {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        addSpawn(
            BOKOBLIN,
            SpawnPlacementTypes.ON_GROUND,
            Bokoblin::checkMobSpawnRules,
            TagRegistry.BOKOBLIN_BIOMES,
            cfg.bokoblinSpawnWeight,
            1,
            3
        );
        addSpawn(
            CHUCHU,
            SpawnPlacementTypes.ON_GROUND,
            Chuchu::checkMobSpawnRules,
            TagRegistry.CHUCHU_BIOMES,
            cfg.chuchuSpawnWeight,
            2,
            5
        );
        addSpawn(
            CHUCHU_YELLOW,
            SpawnPlacementTypes.ON_GROUND,
            ChuchuYellow::checkMobSpawnRules,
            TagRegistry.CHUCHU_YELLOW_BIOMES,
            cfg.chuchuYellowSpawnWeight,
            1,
            3
        );
        addSpawn(
            CHUCHU_RED,
            SpawnPlacementTypes.ON_GROUND,
            ChuchuRed::checkMobSpawnRules,
            TagRegistry.CHUCHU_RED_BIOMES,
            cfg.chuchuRedSpawnWeight,
            1,
            3
        );
        addSpawn(
            CHUCHU_WHITE,
            SpawnPlacementTypes.ON_GROUND,
            ChuchuWhite::checkMobSpawnRules,
            TagRegistry.CHUCHU_WHITE_BIOMES,
            cfg.chuchuWhiteSpawnWeight,
            1,
            3
        );
        addSpawn(
            LIZALFOS,
            SpawnPlacementTypes.ON_GROUND,
            Lizalfos::checkMobSpawnRules,
            TagRegistry.LIZALFOS_BIOMES,
            cfg.lizalfosSpawnWeight,
            1,
            3
        );
        addSpawn(
            STALMOBLIN,
            SpawnPlacementTypes.ON_GROUND,
            Stalmoblin::checkStalmoblinSpawnRules,
            TagRegistry.STALMOBLIN_BIOMES,
            cfg.stalmoblinSpawnWeight,
            1,
            2
        );
        addSpawn(
            KEESE,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Keese::checkMobSpawnRules,
            TagRegistry.KEESE_BIOMES,
            cfg.keeseSpawnWeight,
            2,
            4
        );
        addSpawn(
            FIRE_KEESE,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Keese::checkMobSpawnRules,
            TagRegistry.FIRE_KEESE_BIOMES,
            cfg.elementalKeeseSpawnWeight,
            1,
            3
        );
        addSpawn(
            ICE_KEESE,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Keese::checkMobSpawnRules,
            TagRegistry.ICE_KEESE_BIOMES,
            cfg.elementalKeeseSpawnWeight,
            1,
            3
        );
        addSpawn(
            ELECTRIC_KEESE,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Keese::checkMobSpawnRules,
            TagRegistry.ELECTRIC_KEESE_BIOMES,
            cfg.elementalKeeseSpawnWeight,
            1,
            3
        );
        addSpawn(
            HINOX,
            SpawnPlacementTypes.ON_GROUND,
            Hinox::checkMobSpawnRules,
            TagRegistry.HINOX_BIOMES,
            cfg.hinoxSpawnWeight,
            1,
            1
        );
        addSpawn(
            GUARDIAN_STALKER,
            SpawnPlacementTypes.ON_GROUND,
            GuardianStalker::checkMobSpawnRules,
            TagRegistry.GUARDIAN_BIOMES,
            cfg.guardianSpawnWeight,
            1,
            1
        );
        addSpawn(
            MALICE_GUARDIAN,
            SpawnPlacementTypes.ON_GROUND,
            MaliceGuardian::checkMobSpawnRules,
            TagRegistry.MALICE_GUARDIAN_BIOMES,
            cfg.maliceGuardianSpawnWeight,
            1,
            1
        );
        addSpawn(
            MASTER_KOHGA,
            SpawnPlacementTypes.ON_GROUND,
            MasterKohga::checkMobSpawnRules,
            TagRegistry.YIGA_BIOMES,
            cfg.kohgaSpawnWeight,
            1,
            1
        );
        SpawnPlacementsRegistry.register(
            FAIRY,
            SpawnPlacementTypes.NO_RESTRICTIONS,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            FairyEntity::checkFairySpawnRules
        );
        if (cfg.fairyNaturalSpawnWeight > 0) {
            BiomeModifications.addProperties(
                b -> b.hasTag(TagRegistry.FAIRY_BIOMES),
                (ctx, b) -> b.getSpawnProperties()
                    .addSpawn(
                        MobCategory.AMBIENT,
                        new MobSpawnSettings.SpawnerData(FAIRY.get(), cfg.fairyNaturalSpawnWeight, 1, 2)
                    )
            );
        }
        SpawnPlacementsRegistry.register(
            KOROK_MAPLE,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            KorokEntity::checkKorokSpawnRules
        );
        SpawnPlacementsRegistry.register(
            KOROK_HEART,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            KorokEntity::checkKorokSpawnRules
        );
        SpawnPlacementsRegistry.register(
            KOROK_TALL,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            KorokEntity::checkKorokSpawnRules
        );
        SpawnPlacementsRegistry.register(
            KOROK_BACKPACK,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            KorokEntity::checkKorokSpawnRules
        );
        SpawnPlacementsRegistry.register(
            HESTU,
            SpawnPlacementTypes.ON_GROUND,
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            HestuEntity::checkHestuSpawnRules
        );
        if (cfg.hestuNaturalSpawnWeight > 0) {
            BiomeModifications.addProperties(
                b -> b.hasTag(TagRegistry.KOROK_BIOMES),
                (ctx, b) -> b.getSpawnProperties()
                    .addSpawn(
                        MobCategory.CREATURE,
                        new MobSpawnSettings.SpawnerData(HESTU.get(), cfg.hestuNaturalSpawnWeight, 1, 1)
                    )
            );
        }
    }

    private static void initAttributes() {
        EntityAttributeRegistry.register(BOKOBLIN, Bokoblin::createAttributes);
        EntityAttributeRegistry.register(CHUCHU, Chuchu::createAttributes);
        EntityAttributeRegistry.register(CHUCHU_RED, ChuchuRed::createAttributes);
        EntityAttributeRegistry.register(CHUCHU_YELLOW, ChuchuYellow::createAttributes);
        EntityAttributeRegistry.register(LIZALFOS, Lizalfos::createAttributes);
        EntityAttributeRegistry.register(STALMOBLIN, Stalmoblin::createAttributes);
        EntityAttributeRegistry.register(KEESE, Keese::createAttributes);
        EntityAttributeRegistry.register(CHUCHU_WHITE, ChuchuWhite::createAttributes);
        EntityAttributeRegistry.register(FIRE_KEESE, ElementalKeese::createElementalAttributes);
        EntityAttributeRegistry.register(ICE_KEESE, ElementalKeese::createElementalAttributes);
        EntityAttributeRegistry.register(ELECTRIC_KEESE, ElementalKeese::createElementalAttributes);
        EntityAttributeRegistry.register(HINOX, Hinox::createAttributes);
        EntityAttributeRegistry.register(GUARDIAN_STALKER, GuardianStalker::createAttributes);
        EntityAttributeRegistry.register(MALICE_GUARDIAN, MaliceGuardian::createAttributes);
        EntityAttributeRegistry.register(FAIRY, FairyEntity::createAttributes);
        EntityAttributeRegistry.register(NAVI, NaviEntity::createAttributes);
        EntityAttributeRegistry.register(KOROK_MAPLE, KorokEntity::createAttributes);
        EntityAttributeRegistry.register(KOROK_HEART, KorokEntity::createAttributes);
        EntityAttributeRegistry.register(KOROK_TALL, KorokEntity::createAttributes);
        EntityAttributeRegistry.register(KOROK_BACKPACK, KorokEntity::createAttributes);
        EntityAttributeRegistry.register(HESTU, HestuEntity::createAttributes);
        EntityAttributeRegistry.register(MASTER_KOHGA, MasterKohga::createAttributes);
    }

    public static void init() {
        ENTITIES.register();
        initAttributes();
        initSpawns();
    }
}
