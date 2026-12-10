package net.bandit.hyrule_terrors.bloodmoon;

import com.mojang.brigadier.CommandDispatcher;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.AbstractFlyTerrorMob;
import net.bandit.hyrule_terrors.entity.mobs.AbstractTerrorMob;
import net.bandit.hyrule_terrors.entity.mobs.GuardianStalker;
import net.bandit.hyrule_terrors.entity.mobs.Hinox;
import net.bandit.hyrule_terrors.entity.mobs.MasterKohga;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.Iterator;
import java.util.List;

/**
 * Server-side Breath of the Wild Blood Moon manager.
 * <ul>
 * <li>Rises automatically on configurable night intervals (default every 8 nights) at dusk and fades at dawn.</li>
 * <li>Syncs active state to clients for crimson moon/sky/fog visuals and floating crimson embers.</li>
 * <li>Spawns extra Hyrule ambush packs, showers bonus Rupees/parts on Hyrule mob kills, and resurrects defeated
 * persistent Hinoxes back asleep in their forest clearings.</li>
 * <li>Exposes {@code /hyruleterrors bloodmoon start|stop|status} for admins and testing.</li>
 * </ul>
 */
public final class BloodMoonManager {

    private static final long DUSK_START = 12600L;

    private static final long DAWN_END = 23000L;

    private static final ResourceLocation BLOOD_MOON_ADVANCEMENT = HyruleTerrorsMod.modResource("blood_moon");

    private BloodMoonManager() {}

    public static void init() {
        // Networking: register S2C receiver on client, payload type only on dedicated server
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(BloodMoonSyncPacket.TYPE, BloodMoonSyncPacket.STREAM_CODEC);
        }
        EnvExecutor.runInEnv(Env.CLIENT, () -> BloodMoonClientState::registerNetworking);

        TickEvent.SERVER_LEVEL_POST.register(BloodMoonManager::onLevelTick);
        PlayerEvent.PLAYER_JOIN.register(BloodMoonManager::onPlayerJoin);
        PlayerEvent.CHANGE_DIMENSION.register(
            (player, oldLevel, newLevel) -> syncPlayer(player)
        );
        EntityEvent.LIVING_DEATH.register(BloodMoonManager::onLivingDeath);
        CommandRegistrationEvent.EVENT.register(
            (dispatcher, registry, selection) -> registerCommands(dispatcher)
        );
    }

    public static boolean isBloodMoonActive(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        return BloodMoonSavedData.get(level).isActive();
    }

    private static void onPlayerJoin(ServerPlayer player) {
        syncPlayer(player);
    }

    private static void syncPlayer(ServerPlayer player) {
        boolean active = player.level() instanceof ServerLevel sl && isBloodMoonActive(sl);
        NetworkManager.sendToPlayer(player, new BloodMoonSyncPacket(active));
    }

    private static void syncOverworldPlayers(ServerLevel level, boolean active) {
        BloodMoonSyncPacket packet = new BloodMoonSyncPacket(active);
        for (ServerPlayer player : level.players()) {
            NetworkManager.sendToPlayer(player, packet);
        }
    }

    private static void onLevelTick(ServerLevel level) {
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        BloodMoonSavedData data = BloodMoonSavedData.get(level);

        if (cfg != null && !cfg.bloodMoonEnable) {
            if (data.isActive()) {
                endBloodMoon(level, data, false);
            }
            return;
        }

        long gameTime = level.getGameTime();
        long dayTime = level.getDayTime();
        long day = dayTime / 24000L;
        long timeOfDay = dayTime % 24000L;
        boolean isNightWindow = timeOfDay >= DUSK_START && timeOfDay < DAWN_END;

        // Check dusk trigger once per night
        if (isNightWindow && !data.isActive() && day > data.getLastCheckedDay()) {
            int interval = cfg != null ? Math.max(1, cfg.bloodMoonIntervalDays) : 8;
            long daysSinceLast = data.getLastBloodMoonDay() < 0 ? day : (day - data.getLastBloodMoonDay());
            if (day >= interval && daysSinceLast >= interval) {
                data.setLastCheckedDay(day);
                float chance = cfg != null ? Math.max(0.0F, Math.min(1.0F, cfg.bloodMoonChance)) : 1.0F;
                if (level.random.nextFloat() <= chance) {
                    startBloodMoon(level, false);
                }
            } else {
                data.setLastCheckedDay(day);
            }
        }

        // End cleanly at dawn
        if (data.isActive() && !isNightWindow) {
            endBloodMoon(level, data, true);
        }

        // Periodic Blood Moon ambush packs while active
        if (data.isActive() && gameTime % 240L == 0L) {
            spawnAmbushPacks(level);
        }

        // Periodically resurrect any pending cleared Hinox glades, Guardian ruins & Yiga arenas once their chunks load!
        if (gameTime % 60L == 0L) {
            if (cfg == null || cfg.bloodMoonRespawnHinox) {
                processPendingHinoxRespawns(level, data);
            }
            if (cfg == null || cfg.bloodMoonRespawnGuardians) {
                processPendingGuardianRespawns(level, data);
            }
            if (cfg == null || cfg.bloodMoonRespawnKohga) {
                processPendingKohgaRespawns(level, data);
            }
        }
    }

    public static void startBloodMoon(ServerLevel level, boolean forcedByCommand) {
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        BloodMoonSavedData data = BloodMoonSavedData.get(level);

        // If forced during daytime, shift to nightfall so the crimson moon rises immediately!
        if (forcedByCommand) {
            long dayTime = level.getDayTime();
            long timeOfDay = dayTime % 24000L;
            if (timeOfDay < DUSK_START || timeOfDay >= DAWN_END) {
                long dayStart = (dayTime / 24000L) * 24000L;
                level.setDayTime(dayStart + 13500L);
            }
        }

        long currentDay = level.getDayTime() / 24000L;
        data.setActive(true);
        data.setLastBloodMoonDay(currentDay);
        data.setLastCheckedDay(currentDay);

        if (cfg == null || cfg.bloodMoonRespawnHinox) {
            data.queueAllGladesForRespawn();
            processPendingHinoxRespawns(level, data);
        }
        if (cfg == null || cfg.bloodMoonRespawnGuardians) {
            data.queueAllGuardianRuinsForRespawn();
            processPendingGuardianRespawns(level, data);
        }
        if (cfg == null || cfg.bloodMoonRespawnKohga) {
            data.queueAllYigaArenasForRespawn();
            processPendingKohgaRespawns(level, data);
        }

        syncOverworldPlayers(level, true);

        boolean playSound = cfg == null || cfg.bloodMoonPlaySound;
        boolean announce = cfg == null || cfg.bloodMoonShowAnnouncement;
        AdvancementHolder adv = level.getServer().getAdvancements().get(BLOOD_MOON_ADVANCEMENT);

        for (ServerPlayer player : level.players()) {
            if (playSound) {
                level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundRegistry.BLOOD_MOON_RISE.get(),
                    SoundSource.AMBIENT,
                    1.35F,
                    1.0F
                );
            }
            if (announce) {
                player.sendSystemMessage(
                    Component.translatable("message.hyrule_terrors.blood_moon_rise")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC)
                );
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.blood_moon_banner")
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                    true
                );
            }
            if (adv != null) {
                for (String criterion : player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                    player.getAdvancements().award(adv, criterion);
                }
            }
        }
        NaviManager.onBloodMoonStarted(level);
    }

    public static void endBloodMoon(ServerLevel level, BloodMoonSavedData data, boolean sendDawnMessage) {
        data.setActive(false);
        syncOverworldPlayers(level, false);
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (sendDawnMessage && (cfg == null || cfg.bloodMoonShowAnnouncement)) {
            for (ServerPlayer player : level.players()) {
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.blood_moon_fade").withStyle(ChatFormatting.GRAY),
                    true
                );
            }
        }
    }

    private static void spawnAmbushPacks(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int packBudget = cfg != null ? cfg.bloodMoonExtraSpawnPacks : 2;
        if (packBudget <= 0) {
            return;
        }

        RandomSource rng = level.random;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            // Only ambush players near the surface (not deep underground)
            if (!level.canSeeSky(player.blockPosition().above(2))) {
                continue;
            }
            AABB checkArea = player.getBoundingBox().inflate(42.0D);
            int nearbyTerrors = level.getEntitiesOfClass(
                Mob.class,
                checkArea,
                m -> m instanceof AbstractTerrorMob || m instanceof AbstractFlyTerrorMob
            ).size();
            if (nearbyTerrors >= 12) {
                continue;
            }

            // Spawn 1 small Hyrule monster pack per player cycle (size scaled by config)
            int count = Math.min(packBudget + 1, 4);
            double angle = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 22.0D + rng.nextDouble() * 14.0D;
            int baseX = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int baseZ = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);

            if (!level.hasChunkAt(new BlockPos(baseX, player.getBlockY(), baseZ))) {
                continue;
            }

            EntityType<? extends Mob> packType = pickBloodMoonMob(rng);
            for (int i = 0; i < count; i++) {
                int sx = baseX + rng.nextInt(7) - 3;
                int sz = baseZ + rng.nextInt(7) - 3;
                int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);
                BlockPos spawnPos = new BlockPos(sx, sy, sz);
                if (
                    !level.getBlockState(spawnPos.below()).isSolid()
                        || !level.getBlockState(spawnPos).isAir()
                        || !level.getBlockState(spawnPos.above()).isAir()
                ) {
                    continue;
                }
                if (packType == EntityRegistry.KEESE.get()) {
                    sy += 3;
                }
                Mob mob = packType.create(level);
                if (mob != null) {
                    mob.moveTo(sx + 0.5D, sy, sz + 0.5D, rng.nextFloat() * 360.0F, 0.0F);
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null);
                    level.addFreshEntity(mob);
                    level.sendParticles(
                        ParticleTypes.CRIMSON_SPORE,
                        sx + 0.5D,
                        sy + 1.0D,
                        sz + 0.5D,
                        10,
                        0.4D,
                        0.5D,
                        0.4D,
                        0.05D
                    );
                }
            }
        }
    }

    private static EntityType<? extends Mob> pickBloodMoonMob(RandomSource rng) {
        int r = rng.nextInt(100);
        if (r < 34) {
            return EntityRegistry.BOKOBLIN.get();
        } else if (r < 62) {
            return EntityRegistry.STALMOBLIN.get();
        } else if (r < 84) {
            return EntityRegistry.LIZALFOS.get();
        } else {
            return EntityRegistry.KEESE.get();
        }
    }

    private static void processPendingHinoxRespawns(ServerLevel level, BloodMoonSavedData data) {
        List<BloodMoonSavedData.GladeEntry> glades = data.getHinoxGlades();
        if (glades.isEmpty()) {
            return;
        }
        boolean modified = false;
        Iterator<BloodMoonSavedData.GladeEntry> it = glades.iterator();
        while (it.hasNext()) {
            BloodMoonSavedData.GladeEntry entry = it.next();
            if (!entry.pendingRespawn || !level.isLoaded(entry.pos)) {
                continue;
            }
            // Don't double-spawn if a Hinox is already nearby
            List<Hinox> existing = level.getEntitiesOfClass(
                Hinox.class,
                new AABB(entry.pos).inflate(26.0D),
                Entity::isAlive
            );
            if (!existing.isEmpty()) {
                entry.pendingRespawn = false;
                modified = true;
                continue;
            }
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.pos.getX(), entry.pos.getZ());
            BlockPos spawnPos = new BlockPos(entry.pos.getX(), Math.max(entry.pos.getY(), sy), entry.pos.getZ());
            Hinox hinox = EntityRegistry.HINOX.get().create(level);
            if (hinox != null) {
                hinox.moveTo(
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F,
                    0.0F
                );
                hinox.setHomeGlade(entry.pos);
                hinox.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.STRUCTURE, null);
                level.addFreshEntity(hinox);
                level.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY() + 1.5D,
                    spawnPos.getZ() + 0.5D,
                    36,
                    1.6D,
                    1.2D,
                    1.6D,
                    0.08D
                );
            }
            entry.pendingRespawn = false;
            modified = true;
        }
        if (modified) {
            data.setDirty();
        }
    }

    private static void processPendingGuardianRespawns(ServerLevel level, BloodMoonSavedData data) {
        List<BloodMoonSavedData.GladeEntry> ruins = data.getGuardianRuins();
        if (ruins.isEmpty()) {
            return;
        }
        boolean modified = false;
        for (BloodMoonSavedData.GladeEntry entry : ruins) {
            if (!entry.pendingRespawn || !level.isLoaded(entry.pos)) {
                continue;
            }
            List<GuardianStalker> existing = level.getEntitiesOfClass(
                GuardianStalker.class,
                new AABB(entry.pos).inflate(26.0D),
                Entity::isAlive
            );
            if (!existing.isEmpty()) {
                entry.pendingRespawn = false;
                modified = true;
                continue;
            }
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.pos.getX(), entry.pos.getZ());
            BlockPos spawnPos = new BlockPos(entry.pos.getX(), Math.max(entry.pos.getY(), sy), entry.pos.getZ());
            GuardianStalker guardian = EntityRegistry.GUARDIAN_STALKER.get().create(level);
            if (guardian != null) {
                guardian.moveTo(
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F,
                    0.0F
                );
                guardian.setHomeRuin(entry.pos);
                guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.STRUCTURE, null);
                level.addFreshEntity(guardian);
                level.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY() + 1.5D,
                    spawnPos.getZ() + 0.5D,
                    36,
                    1.6D,
                    1.2D,
                    1.6D,
                    0.08D
                );
            }
            entry.pendingRespawn = false;
            modified = true;
        }
        if (modified) {
            data.setDirty();
        }
    }

    private static void processPendingKohgaRespawns(ServerLevel level, BloodMoonSavedData data) {
        List<BloodMoonSavedData.GladeEntry> arenas = data.getYigaArenas();
        if (arenas.isEmpty()) {
            return;
        }
        boolean modified = false;
        for (BloodMoonSavedData.GladeEntry entry : arenas) {
            if (!entry.pendingRespawn || !level.isLoaded(entry.pos)) {
                continue;
            }
            List<MasterKohga> existing = level.getEntitiesOfClass(
                MasterKohga.class,
                new AABB(entry.pos).inflate(26.0D),
                Entity::isAlive
            );
            if (!existing.isEmpty()) {
                entry.pendingRespawn = false;
                modified = true;
                continue;
            }
            int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entry.pos.getX(), entry.pos.getZ());
            BlockPos spawnPos = new BlockPos(entry.pos.getX(), Math.max(entry.pos.getY(), sy), entry.pos.getZ());
            MasterKohga kohga = EntityRegistry.MASTER_KOHGA.get().create(level);
            if (kohga != null) {
                kohga.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
                kohga.setHomeArena(entry.pos);
                kohga.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.STRUCTURE, null);
                level.addFreshEntity(kohga);
                level.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY() + 1.5D,
                    spawnPos.getZ() + 0.5D,
                    36,
                    1.2D,
                    1.2D,
                    1.2D,
                    0.08D
                );
            }
            entry.pendingRespawn = false;
            modified = true;
        }
        if (modified) {
            data.setDirty();
        }
    }

    private static EventResult onLivingDeath(LivingEntity entity, DamageSource source) {
        if (!(entity.level() instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) {
            return EventResult.pass();
        }

        // Track cleared Hinox Clearing & Guardian Ruin homes so future Blood Moons resurrect them!
        if (entity instanceof Hinox hinox && hinox.isPersistenceRequired()) {
            BlockPos home = hinox.getHomeGlade() != null ? hinox.getHomeGlade() : hinox.blockPosition();
            BloodMoonSavedData.get(level).recordClearedHinoxGlade(home);
        }
        if (entity instanceof GuardianStalker guardian && guardian.isPersistenceRequired()) {
            BlockPos home = guardian.getHomeRuin() != null ? guardian.getHomeRuin() : guardian.blockPosition();
            BloodMoonSavedData.get(level).recordClearedGuardianRuin(home);
        }
        if (entity instanceof MasterKohga kohga && kohga.isPersistenceRequired()) {
            BlockPos home = kohga.getHomeArena() != null ? kohga.getHomeArena() : kohga.blockPosition();
            BloodMoonSavedData.get(level).recordClearedYigaArena(home);
        }

        // Blood Moon bonus drops on Hyrule monster kills by players!
        if (
            isBloodMoonActive(level)
                && source.getEntity() instanceof Player
                && (entity instanceof AbstractTerrorMob || entity instanceof AbstractFlyTerrorMob
                    || entity instanceof Hinox || entity instanceof GuardianStalker || entity instanceof MasterKohga)
        ) {
            HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
            float chance = cfg != null ? Math.max(0.0F, Math.min(1.0F, cfg.bloodMoonBonusDropChance)) : 0.45F;
            if (level.random.nextFloat() < chance) {
                ItemStack bonus;
                if (entity instanceof GuardianStalker) {
                    bonus = level.random.nextFloat() < 0.45F
                        ? new ItemStack(ItemRegistry.ANCIENT_CORE.get(), 1)
                        : new ItemStack(ItemRegistry.ANCIENT_GEAR.get(), 2 + level.random.nextInt(2));
                } else if (entity instanceof MasterKohga) {
                    bonus = level.random.nextFloat() < 0.5F
                        ? new ItemStack(ItemRegistry.MIGHTY_BANANAS.get(), 4 + level.random.nextInt(4))
                        : new ItemStack(ItemRegistry.RUPEE_RED.get(), 2 + level.random.nextInt(3));
                } else if (entity instanceof Hinox) {
                    bonus = new ItemStack(ItemRegistry.RUPEE_RED.get(), 2 + level.random.nextInt(3));
                } else {
                    int roll = level.random.nextInt(100);
                    if (roll < 55) {
                        bonus = new ItemStack(ItemRegistry.RUPEE.get(), 1 + level.random.nextInt(2));
                    } else if (roll < 88) {
                        bonus = new ItemStack(ItemRegistry.RUPEE_BLUE.get(), 1);
                    } else {
                        bonus = new ItemStack(ItemRegistry.RUPEE_RED.get(), 1);
                    }
                }
                level.addFreshEntity(
                    new ItemEntity(level, entity.getX(), entity.getY() + 0.4D, entity.getZ(), bonus)
                );
            }
        }
        return EventResult.pass();
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("hyruleterrors")
                .requires(src -> src.hasPermission(2))
                .then(
                    Commands.literal("bloodmoon")
                        .then(
                            Commands.literal("start")
                                .executes(ctx -> {
                                    ServerLevel overworld = ctx.getSource().getServer().overworld();
                                    startBloodMoon(overworld, true);
                                    ctx.getSource()
                                        .sendSuccess(
                                            () -> Component.translatable("command.hyrule_terrors.bloodmoon.started")
                                                .withStyle(ChatFormatting.RED),
                                            true
                                        );
                                    return 1;
                                })
                        )
                        .then(
                            Commands.literal("stop")
                                .executes(ctx -> {
                                    ServerLevel overworld = ctx.getSource().getServer().overworld();
                                    BloodMoonSavedData data = BloodMoonSavedData.get(overworld);
                                    endBloodMoon(overworld, data, false);
                                    ctx.getSource()
                                        .sendSuccess(
                                            () -> Component.translatable("command.hyrule_terrors.bloodmoon.stopped")
                                                .withStyle(ChatFormatting.GREEN),
                                            true
                                        );
                                    return 1;
                                })
                        )
                        .then(
                            Commands.literal("status")
                                .executes(ctx -> {
                                    ServerLevel overworld = ctx.getSource().getServer().overworld();
                                    BloodMoonSavedData data = BloodMoonSavedData.get(overworld);
                                    HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
                                    int interval = cfg != null ? Math.max(1, cfg.bloodMoonIntervalDays) : 8;
                                    long day = overworld.getDayTime() / 24000L;
                                    long daysLeft = data.isActive()
                                        ? 0L
                                        : Math.max(
                                            0L,
                                            interval - (data.getLastBloodMoonDay() < 0
                                                ? day
                                                : (day - data.getLastBloodMoonDay()))
                                        );
                                    ctx.getSource()
                                        .sendSuccess(
                                            () -> Component.translatable(
                                                "command.hyrule_terrors.bloodmoon.status",
                                                data.isActive() ? "ACTIVE" : "inactive",
                                                daysLeft,
                                                data.getHinoxGlades().size()
                                            ).withStyle(data.isActive() ? ChatFormatting.RED : ChatFormatting.GOLD),
                                            false
                                        );
                                    return 1;
                                })
                        )
                )
        );
    }
}
