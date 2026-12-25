package net.bandit.hyrule_terrors;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

import java.util.List;

@Config(name = HyruleTerrorsMod.MOD_ID)
public class HyruleTerrorsConfig implements ConfigData {

    // Bokoblin
    @ConfigEntry.Category("bokoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int bokoblinHealth = 18;

    @ConfigEntry.Category("bokoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int bokoblinAttackDamage = 3;

    @ConfigEntry.Category("bokoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int bokoblinSpawnWeight = 5;

    @ConfigEntry.Category("bokoblin")
    @ConfigEntry.Gui.NoTooltip
    public double BokoblinMovementSpeed = 0.3;

    // Chuchu
    @ConfigEntry.Category("chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int chuchuHealth = 10;

    @ConfigEntry.Category("chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int chuchuAttackDamage = 2;

    @ConfigEntry.Category("chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int chuchuSpawnWeight = 5;

    // Chuchured
    @ConfigEntry.Category("red_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int chuchuRedHealth = 10;

    @ConfigEntry.Category("red_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int chuchuRedAttackDamage = 2;

    @ConfigEntry.Category("red_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int chuchuRedSpawnWeight = 3;

    // White (Ice) Chuchu
    @ConfigEntry.Category("white_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int chuchuWhiteHealth = 12;

    @ConfigEntry.Category("white_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int chuchuWhiteAttackDamage = 2;

    @ConfigEntry.Category("white_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int chuchuWhiteSpawnWeight = 4;

    // Yellow Chuchu
    @ConfigEntry.Category("yellow_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int chuchuYellowHealth = 10;

    @ConfigEntry.Category("yellow_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int chuchuYellowAttackDamage = 2;

    @ConfigEntry.Category("yellow_chuchu")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int chuchuYellowSpawnWeight = 3;

    // Keese
    @ConfigEntry.Category("keese")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int keeseHealth = 10;

    @ConfigEntry.Category("keese")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int keeseAttackDamage = 2;

    @ConfigEntry.Category("keese")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int keeseSpawnWeight = 5;

    @ConfigEntry.Category("keese")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int elementalKeeseSpawnWeight = 3;

    // Lizalfos
    @ConfigEntry.Category("lizalfos")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int lizalfosHealth = 20;

    @ConfigEntry.Category("lizalfos")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int lizalfosAttackDamage = 4;

    @ConfigEntry.Category("lizalfos")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int lizalfosSpawnWeight = 5;

    @ConfigEntry.Category("lizalfos")
    @ConfigEntry.Gui.NoTooltip
    public double lizalfosMovementSpeed = 0.3;

    // Stalmoblin
    @ConfigEntry.Category("stalmoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
    public int stalmoblinHealth = 30;

    @ConfigEntry.Category("stalmoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 20)
    public int stalmoblinAttackDamage = 6;

    @ConfigEntry.Category("stalmoblin")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int stalmoblinSpawnWeight = 18;

    @ConfigEntry.Category("stalmoblin")
    @ConfigEntry.Gui.NoTooltip
    public double stalmoblinMovementSpeed = 0.25;

    @ConfigEntry.Category("stalmoblin")
    @ConfigEntry.Gui.NoTooltip
    public boolean stalmoblinBurnsInDaylight = true;

    // Hinox (Overworld Boss)
    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 20, max = 1000)
    public int hinoxHealth = 260;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 50)
    public int hinoxAttackDamage = 14;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
    public int hinoxArmor = 6;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.NoTooltip
    public double hinoxMovementSpeed = 0.24;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 500)
    public int hinoxXpReward = 75;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    public boolean hinoxShowBossBar = true;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    public boolean hinoxSpawnsSleeping = true;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    public boolean hinoxAllowNecklaceStealing = true;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    public boolean hinoxThrowBoulders = true;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    public float hinoxEyeCritMultiplier = 2.0f;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 200)
    public int hinoxEyeStunDurationTicks = 64;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 20, max = 600)
    public int hinoxEyeStunCooldownTicks = 180;

    @ConfigEntry.Category("hinox")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int hinoxSpawnWeight = 0;

    // Guardian Stalker
    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 40, max = 1000)
    public int guardianHealth = 360;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
    public int guardianArmor = 14;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.NoTooltip
    public double guardianMovementSpeed = 0.34;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public float guardianLegHealth = 36.0f;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public float guardianLaserDamage = 28.0f;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public float guardianLaserSpeed = 2.70f;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
    public int guardianLockOnTicks = 22;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
    public int guardianLaserCooldownTicks = 22;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 2, max = 30)
    public int guardianPerfectParryWindowTicks = 8;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean guardianLaserBlockDamage = false;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 500)
    public int guardianXpReward = 120;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean guardianShowBossBar = true;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean guardianSpawnsDormant = true;

    @ConfigEntry.Category("guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int guardianSpawnWeight = 0;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 40, max = 1000)
    public int maliceGuardianHealth = 440;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
    public int maliceGuardianArmor = 16;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.NoTooltip
    public double maliceGuardianMovementSpeed = 0.36;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public float maliceGuardianLegHealth = 44.0f;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public float maliceGuardianLaserDamage = 32.0f;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public float maliceGuardianLaserSpeed = 2.85f;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
    public int maliceGuardianLockOnTicks = 20;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 10, max = 200)
    public int maliceGuardianLaserCooldownTicks = 20;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean maliceGuardianLaserIgnites = true;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 500)
    public int maliceGuardianXpReward = 180;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean maliceGuardianShowBossBar = true;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    public boolean maliceGuardianSpawnsDormant = true;

    @ConfigEntry.Category("malice_guardian")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int maliceGuardianSpawnWeight = 0;

    // Master Kohga (Yiga Hideout Boss)
    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 40, max = 1000)
    public int kohgaHealth = 380;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.NoTooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 30)
    public int kohgaArmor = 10;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    public float kohgaBoulderDamage = 13.0f;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 20, max = 240)
    public int kohgaStunDurationTicks = 80;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 500)
    public int kohgaXpReward = 100;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    public boolean kohgaShowBossBar = true;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    public boolean kohgaDialogue = true;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    public boolean kohgaBossMusic = true;

    @ConfigEntry.Category("master_kohga")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(max = 100)
    public int kohgaSpawnWeight = 0;

    // Master Sword
    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordEnable = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordAwakenInNetherOrEnd = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordAwakenNearSculk = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordAwakenNearBosses = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordAwakenNearEvilMobsTag = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
    public int masterSwordCheckRadius = 16;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
    public int masterSwordSculkScanRadius = 10;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 60)
    public int masterSwordCheckIntervalTicks = 10; // every 0.5s

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public float masterSwordBonusDamageVsEvil = 6.0f;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public double masterSwordKnockbackResistBonus = 0.25D;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public List<String> masterSwordExtraBossEntityIds = java.util.List.of();

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public boolean masterSwordBeamEnable = true;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    public float masterSwordBeamDamage = 8.0f;

    @ConfigEntry.Category("master_sword")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 5, max = 200)
    public int masterSwordBeamCooldownTicks = 20;

    // Blood Moon
    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonEnable = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 30)
    public int bloodMoonIntervalDays = 8;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public float bloodMoonChance = 1.0f;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 6)
    public int bloodMoonExtraSpawnPacks = 2;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public float bloodMoonBonusDropChance = 0.45f;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonRespawnHinox = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonRespawnGuardians = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonRespawnKohga = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonVisuals = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonPlaySound = true;

    @ConfigEntry.Category("blood_moon")
    @ConfigEntry.Gui.Tooltip
    public boolean bloodMoonShowAnnouncement = true;

    // Great Fairy Fountain
    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean greatFairyPlayMusic = true;

    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 6, max = 48)
    public int greatFairyMusicRadius = 22;

    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean greatFairyHealingSpring = true;

    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean greatFairyArmorUpgrades = true;

    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    public double greatFairyArmorBonusPerStar = 1.0D;

    @ConfigEntry.Category("great_fairy")
    @ConfigEntry.Gui.Tooltip
    public double greatFairyToughnessBonusPerStar = 0.5D;

    // Catchable Fairies
    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean fairySpawningAtFountains = true;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 1, max = 8)
    public int fairyMaxPerFountain = 4;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean fairyFleesUnlessSneaking = true;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean fairyRequireGlassBottle = true;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    public boolean fairyAutoRevive = true;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 2, max = 20)
    public int fairyReviveHalfHearts = 10;

    @ConfigEntry.Category("fairy")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 20)
    public int fairyNaturalSpawnWeight = 2;

    // Cooking Pot
    @ConfigEntry.Category("cooking")
    @ConfigEntry.Gui.Tooltip
    public boolean cookingBloodMoonCritical = true;

    // Koroks & Hestu
    @ConfigEntry.Category("korok")
    @ConfigEntry.Gui.Tooltip
    public boolean korokCompanionCropBoost = true;

    @ConfigEntry.Category("korok")
    @ConfigEntry.Gui.Tooltip
    public boolean korokSunriseCelebration = true;

    @ConfigEntry.Category("korok")
    @ConfigEntry.Gui.Tooltip
    public boolean korokSeedPuzzleBonusLoot = true;

    @ConfigEntry.Category("korok")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 20)
    public int hestuNaturalSpawnWeight = 1;

    // Navi Companion
    @ConfigEntry.Category("navi")
    @ConfigEntry.Gui.Tooltip
    public boolean naviStartWithPlayer = false;

    @ConfigEntry.Category("navi")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 2)
    public int naviChatterMode = 0;

    @ConfigEntry.Category("navi")
    @ConfigEntry.Gui.Tooltip
    public boolean naviPlayVoice = true;

    @ConfigEntry.Category("navi")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 15, max = 300)
    public int naviCooldownSeconds = 60;

    @ConfigEntry.Category("navi")
    @ConfigEntry.Gui.Tooltip
    public boolean naviKorokRadar = true;

    // Ocarina of Time
    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    public boolean ocarinaEnable = true;

    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 2)
    public int ocarinaWorldSongsMode = 0;

    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 3600)
    public int ocarinaGlobalWorldCooldownSeconds = 600;

    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 1800)
    public int ocarinaSoaringCooldownSeconds = 300;

    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    @ConfigEntry.BoundedDiscrete(min = 0, max = 900)
    public int ocarinaLullabyCooldownSeconds = 120;

    @ConfigEntry.Category("ocarina")
    @ConfigEntry.Gui.Tooltip
    public boolean ocarinaSoaringCrossDimension = true;

    // Loot
    @ConfigEntry.Category("loot")
    @ConfigEntry.Gui.Tooltip
    public boolean addLegendaryChestLoot = true;

}
