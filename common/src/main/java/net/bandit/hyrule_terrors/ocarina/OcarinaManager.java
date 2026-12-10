package net.bandit.hyrule_terrors.ocarina;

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
import net.bandit.hyrule_terrors.block.GreatFairyFountainBlock;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonManager;
import net.bandit.hyrule_terrors.entity.mobs.FairyEntity;
import net.bandit.hyrule_terrors.entity.mobs.FairyVariant;
import net.bandit.hyrule_terrors.entity.mobs.Stalmoblin;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-side controller for the Ocarina of Time:
 * <ul>
 * <li>Broadcasts live playable Ocarina notes and musical note particles to nearby players.</li>
 * <li>Executes the 4 canonical melodies (<b>Zelda's Lullaby</b>, <b>Sun's Song</b>, <b>Song of Storms</b>, and <b>Song
 * of Soaring</b>) with full multiplayer anti-grief protections: configurable personal &amp; global server cooldowns,
 * broadcast attribution, combat-interruptible Soaring windup, local-only fallback, and an optional majority-vote prompt
 * ({@code /hyruleterrors ocarina vote}).</li>
 * </ul>
 */
public final class OcarinaManager {

    private static final ResourceLocation OCARINA_ADVANCEMENT = HyruleTerrorsMod.modResource("ocarina_virtuoso");

    private static final int SOARING_CHANNEL_TICKS = 60; // 3.0s owl-wing windup (cancelled if hit!)

    private static final long VOTE_WINDOW_TICKS = 500L; // 25s multiplayer vote window

    private static final Map<UUID, Long> LAST_NOTE_TICK = new HashMap<>();

    private static final Map<UUID, Long> LAST_LULLABY_SEC = new HashMap<>();

    private static final Map<UUID, Long> LAST_SOARING_SEC = new HashMap<>();

    private static final Map<UUID, Long> LAST_LOCAL_WORLD_SONG_SEC = new HashMap<>();

    private static final Map<Long, Long> LAST_FOUNTAIN_FAIRY_SEC = new HashMap<>();

    private static final Map<UUID, PendingSoar> PENDING_SOARS = new HashMap<>();

    @Nullable
    private static ActiveWorldVote activeVote;

    private OcarinaManager() {}

    public static void init() {
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(OcarinaOpenScreenPacket.TYPE, OcarinaOpenScreenPacket.STREAM_CODEC);
        }
        EnvExecutor.runInEnv(Env.CLIENT, () -> OcarinaClient::registerNetworking);

        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            OcarinaNotePacket.TYPE,
            OcarinaNotePacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> {
                if (context.getPlayer() instanceof ServerPlayer sp) {
                    handleLiveNote(sp, OcarinaNote.byId(packet.noteId()));
                }
            })
        );
        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            OcarinaPlaySongPacket.TYPE,
            OcarinaPlaySongPacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> {
                if (context.getPlayer() instanceof ServerPlayer sp) {
                    handleSongPlayed(sp, OcarinaSong.byId(packet.songId()));
                }
            })
        );

        TickEvent.SERVER_POST.register(OcarinaManager::onServerTick);
        EntityEvent.LIVING_HURT.register(OcarinaManager::onLivingHurt);
        PlayerEvent.PLAYER_QUIT.register(player -> {
            UUID id = player.getUUID();
            LAST_NOTE_TICK.remove(id);
            PENDING_SOARS.remove(id);
        });
        CommandRegistrationEvent.EVENT.register(
            (dispatcher, registry, selection) -> registerCommands(dispatcher)
        );
    }

    /** Opens the interactive Musical Staff HUD on the player's client with synced cooldown timers. */
    public static void openOcarinaScreen(ServerPlayer player) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.ocarinaEnable) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ocarina_disabled").withStyle(ChatFormatting.RED),
                true
            );
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long nowSec = System.currentTimeMillis() / 1000L;
        int mode = cfg != null ? cfg.ocarinaWorldSongsMode : 0;

        int lullabyRem = remainingSec(
            LAST_LULLABY_SEC.getOrDefault(player.getUUID(), 0L),
            cfg != null ? cfg.ocarinaLullabyCooldownSeconds : 120,
            nowSec
        );
        int soaringRem = remainingSec(
            LAST_SOARING_SEC.getOrDefault(player.getUUID(), 0L),
            cfg != null ? cfg.ocarinaSoaringCooldownSeconds : 300,
            nowSec
        );
        int worldRem = getWorldSongRemainingSec(server, player, nowSec);

        NetworkManager.sendToPlayer(
            player,
            new OcarinaOpenScreenPacket(lullabyRem, worldRem, worldRem, soaringRem, mode)
        );
    }

    // ------------------------------------------------------------------ live note jamming

    private static void handleLiveNote(ServerPlayer player, OcarinaNote note) {
        if (!isHoldingOcarina(player) || player.isSpectator()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        long tick = level.getGameTime();
        long last = LAST_NOTE_TICK.getOrDefault(player.getUUID(), -99L);
        if (tick - last < 2L) {
            return;
        }
        LAST_NOTE_TICK.put(player.getUUID(), tick);

        // Broadcast to nearby players so multiplayer servers can hear someone jamming live!
        // Sender plays their own note with zero latency on client; send to others around them.
        for (ServerPlayer other : level.players()) {
            if (other != player && other.distanceToSqr(player) <= 24.0D * 24.0D) {
                other.playNotifySound(note.sound(), SoundSource.PLAYERS, 0.72F, 1.0F);
            }
        }
        Vec3 head = player.getEyePosition().add(player.getLookAngle().scale(0.65D));
        level.sendParticles(
            ParticleTypes.NOTE,
            head.x,
            head.y + 0.25D,
            head.z,
            0,
            note.particleColor,
            0.0D,
            0.0D,
            1.0D
        );
    }

    // ------------------------------------------------------------------ song dispatch

    private static void handleSongPlayed(ServerPlayer player, OcarinaSong song) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && !cfg.ocarinaEnable) {
            return;
        }
        if (!isHoldingOcarina(player) || !player.isAlive() || player.isSpectator()) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        long nowSec = System.currentTimeMillis() / 1000L;

        switch (song) {
            case ZELDAS_LULLABY -> executeZeldasLullaby(player, nowSec);
            case SONG_OF_SOARING -> executeSongOfSoaring(player, nowSec);
            case SUNS_SONG -> executeWorldOrLocalSong(server, player, OcarinaSong.SUNS_SONG, nowSec);
            case SONG_OF_STORMS -> executeWorldOrLocalSong(server, player, OcarinaSong.SONG_OF_STORMS, nowSec);
        }
    }

    // ------------------------------------------------------------------ 1. Zelda's Lullaby

    private static void executeZeldasLullaby(ServerPlayer player, long nowSec) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int cd = cfg != null ? cfg.ocarinaLullabyCooldownSeconds : 120;
        int rem = remainingSec(LAST_LULLABY_SEC.getOrDefault(player.getUUID(), 0L), cd, nowSec);
        if (rem > 0 && !player.isCreative()) {
            sendCooldownMsg(player, OcarinaSong.ZELDAS_LULLABY, rem);
            return;
        }
        LAST_LULLABY_SEC.put(player.getUUID(), nowSec);

        ServerLevel level = player.serverLevel();
        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            OcarinaSong.ZELDAS_LULLABY.repriseSound(),
            SoundSource.PLAYERS,
            0.95F,
            1.0F
        );

        // Radiant golden Triforce ring particles
        spawnRingParticles(level, player.position().add(0.0D, 0.9D, 0.0D), 3.6D, 0xFFE066, ParticleTypes.END_ROD);

        AABB area = player.getBoundingBox().inflate(14.0D);
        // Heal & bless nearby players, tamed companions, and villagers
        for (
            LivingEntity ent : level.getEntitiesOfClass(
                LivingEntity.class,
                area,
                EntityLivingAlive -> EntityLivingAlive.isAlive()
            )
        ) {
            if (
                ent instanceof Player || ent instanceof AbstractVillager || (ent instanceof TamableAnimal t && t
                    .isTame())
            ) {
                ent.heal(6.0F);
                ent.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
                ent.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0));
                level.sendParticles(
                    ParticleTypes.HEART,
                    ent.getX(),
                    ent.getY() + ent.getBbHeight() + 0.3D,
                    ent.getZ(),
                    4,
                    0.35D,
                    0.25D,
                    0.35D,
                    0.02D
                );
            }
            // Calm angry neutral mobs (Iron Golems, Wolves, Endermen, Piglins, Bees, etc.)
            if (ent instanceof NeutralMob neutral && neutral.isAngry()) {
                neutral.stopBeingAngry();
                level.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    ent.getX(),
                    ent.getY() + ent.getBbHeight() + 0.2D,
                    ent.getZ(),
                    6,
                    0.4D,
                    0.3D,
                    0.4D,
                    0.02D
                );
            }
            // Gently repel hostile monsters with serene royal light
            if (ent instanceof Monster monster) {
                Vec3 push = monster.position().subtract(player.position());
                double len = push.horizontalDistance();
                if (len > 0.1D && len < 8.5D) {
                    monster.push((push.x / len) * 0.75D, 0.22D, (push.z / len) * 0.75D);
                }
            }
        }

        // Great Fairy Fountain synergy: standing near a Fountain (or on the sanctuary's Royal Triforce) refreshes
        // hunger & summons a fresh wild Fairy!
        BlockPos fountainPos = findNearbyFountain(level, player.blockPosition(), 14);
        if (fountainPos != null) {
            player.getFoodData().eat(8, 0.8F);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 0));
            long fKey = fountainPos.asLong();
            long lastSpawn = LAST_FOUNTAIN_FAIRY_SEC.getOrDefault(fKey, 0L);
            if (nowSec - lastSpawn >= 300L) {
                LAST_FOUNTAIN_FAIRY_SEC.put(fKey, nowSec);
                FairyEntity fairy = EntityRegistry.FAIRY.get().create(level);
                if (fairy != null) {
                    fairy.moveTo(
                        fountainPos.getX() + 0.5D,
                        fountainPos.getY() + 1.45D,
                        fountainPos.getZ() + 0.5D,
                        level.random.nextFloat() * 360.0F,
                        0.0F
                    );
                    fairy.setVariant(FairyVariant.randomWeighted(level.random));
                    level.addFreshEntity(fairy);
                }
                spawnRingParticles(
                    level,
                    Vec3.atCenterOf(fountainPos).add(0.0D, 1.1D, 0.0D),
                    2.2D,
                    0xFF8CE2,
                    ParticleTypes.END_ROD
                );
            }
        }

        onSongSucceeded(player, OcarinaSong.ZELDAS_LULLABY);
    }

    // ------------------------------------------------------------------ 2. Song of Soaring (3s windup -> Bed/Spawn)

    private static void executeSongOfSoaring(ServerPlayer player, long nowSec) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int cd = cfg != null ? cfg.ocarinaSoaringCooldownSeconds : 300;
        int rem = remainingSec(LAST_SOARING_SEC.getOrDefault(player.getUUID(), 0L), cd, nowSec);
        if (rem > 0 && !player.isCreative()) {
            sendCooldownMsg(player, OcarinaSong.SONG_OF_SOARING, rem);
            return;
        }
        if (PENDING_SOARS.containsKey(player.getUUID())) {
            return;
        }
        ServerLevel level = player.serverLevel();
        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            OcarinaSong.SONG_OF_SOARING.repriseSound(),
            SoundSource.PLAYERS,
            0.95F,
            1.0F
        );
        PENDING_SOARS.put(player.getUUID(), new PendingSoar(SOARING_CHANNEL_TICKS));
    }

    private static void finishSoaringWarp(MinecraftServer server, ServerPlayer player) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean allowCrossDim = cfg == null || cfg.ocarinaSoaringCrossDimension;

        ServerLevel targetLevel = server.overworld();
        Vec3 targetPos = null;

        BlockPos respawnPos = player.getRespawnPosition();
        ResourceKey<Level> respawnDim = player.getRespawnDimension();
        if (respawnPos != null) {
            ServerLevel bedLevel = server.getLevel(respawnDim);
            if (bedLevel != null && (allowCrossDim || bedLevel.equals(player.serverLevel()))) {
                BlockState bs = bedLevel.getBlockState(respawnPos);
                boolean validSpawnBlock = player.isRespawnForced()
                    || bs.getBlock() instanceof BedBlock
                    || (bs.getBlock() instanceof RespawnAnchorBlock
                        && bs.getValue(RespawnAnchorBlock.CHARGE) > 0);
                if (validSpawnBlock) {
                    targetLevel = bedLevel;
                    targetPos = findSafeLandingNear(bedLevel, respawnPos);
                }
            }
        }

        if (targetPos == null) {
            if (!allowCrossDim && !player.serverLevel().equals(server.overworld())) {
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.ocarina_soaring_same_dim_only")
                        .withStyle(ChatFormatting.YELLOW),
                    true
                );
                return;
            }
            targetLevel = server.overworld();
            BlockPos spawn = targetLevel.getSharedSpawnPos();
            targetPos = findSafeSurfaceSpot(targetLevel, spawn);
        }

        ServerLevel fromLevel = player.serverLevel();
        spawnRingParticles(fromLevel, player.position().add(0.0D, 1.0D, 0.0D), 1.8D, 0x62F5DA, ParticleTypes.CLOUD);

        player.stopRiding();
        player.fallDistance = 0.0F;
        player.teleportTo(targetLevel, targetPos.x, targetPos.y, targetPos.z, player.getYRot(), player.getXRot());
        player.fallDistance = 0.0F;

        targetLevel.playSound(
            null,
            targetPos.x,
            targetPos.y,
            targetPos.z,
            SoundEvents.ENDERMAN_TELEPORT,
            SoundSource.PLAYERS,
            0.75F,
            1.35F
        );
        spawnRingParticles(targetLevel, targetPos.add(0.0D, 1.0D, 0.0D), 1.8D, 0x62F5DA, ParticleTypes.END_ROD);

        LAST_SOARING_SEC.put(player.getUUID(), System.currentTimeMillis() / 1000L);
        onSongSucceeded(player, OcarinaSong.SONG_OF_SOARING);
    }

    // ------------------------------------------------------------------ 3 & 4. Sun's Song & Song of Storms
    // (Server-Safe!)

    private static void executeWorldOrLocalSong(
        MinecraftServer server,
        ServerPlayer player,
        OcarinaSong song,
        long nowSec
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int mode = cfg != null ? cfg.ocarinaWorldSongsMode : 0; // 0 = Global Cooldown, 1 = MP Vote, 2 = Local Only
        int globalCd = cfg != null ? cfg.ocarinaGlobalWorldCooldownSeconds : 600;
        int localCd = 90;

        ServerLevel level = player.serverLevel();
        boolean inOverworld = level.dimension().equals(Level.OVERWORLD);

        // Local-only check first (if outside Overworld OR config set to Local Only)
        if (!inOverworld || mode >= 2) {
            int rem = remainingSec(LAST_LOCAL_WORLD_SONG_SEC.getOrDefault(player.getUUID(), 0L), localCd, nowSec);
            if (rem > 0 && !player.isCreative()) {
                sendCooldownMsg(player, song, rem);
                return;
            }
            LAST_LOCAL_WORLD_SONG_SEC.put(player.getUUID(), nowSec);
            playReprise(level, player, song);
            if (song == OcarinaSong.SUNS_SONG) {
                applyLocalSunsRadiance(level, player);
            } else {
                applyLocalTempest(level, player);
            }
            onSongSucceeded(player, song);
            return;
        }

        // Check Blood Moon protection for Sun's Song (keeps Blood Moons unskippable, still sears undead!)
        if (song == OcarinaSong.SUNS_SONG && BloodMoonManager.isBloodMoonActive(level)) {
            int rem = remainingSec(LAST_LOCAL_WORLD_SONG_SEC.getOrDefault(player.getUUID(), 0L), localCd, nowSec);
            if (rem > 0 && !player.isCreative()) {
                sendCooldownMsg(player, song, rem);
                return;
            }
            LAST_LOCAL_WORLD_SONG_SEC.put(player.getUUID(), nowSec);
            playReprise(level, player, song);
            applyLocalSunsRadiance(level, player);
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ocarina_blood_moon_resists")
                    .withStyle(ChatFormatting.DARK_RED),
                true
            );
            onSongSucceeded(player, song);
            return;
        }

        // Global server cooldown check
        OcarinaSavedData data = OcarinaSavedData.get(server);
        int globalRem = remainingSec(data.getLastWorldSongEpochSec(), globalCd, nowSec);
        if (globalRem > 0 && !player.isCreative()) {
            // Still allow local dungeon/tempest effect on personal cooldown, or report global cooldown cleanly!
            sendCooldownMsg(player, song, globalRem);
            return;
        }

        // Mode 1 = Multiplayer Vote when >1 Overworld player is online
        List<ServerPlayer> overworldPlayers = server.overworld().players();
        if (mode == 1 && overworldPlayers.size() > 1) {
            startOrSupportVote(server, player, song);
            return;
        }

        // Execute full world shift + local effect!
        performWorldSongShift(server, player, song, nowSec);
    }

    private static void startOrSupportVote(MinecraftServer server, ServerPlayer player, OcarinaSong song) {
        long tick = server.overworld().getGameTime();
        if (activeVote != null && tick <= activeVote.expiresAtTick) {
            if (activeVote.song == song) {
                registerVote(server, player);
                return;
            }
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ocarina_vote_busy").withStyle(ChatFormatting.YELLOW),
                true
            );
            return;
        }

        activeVote = new ActiveWorldVote(
            song,
            player.getUUID(),
            player.getDisplayName().getString(),
            tick + VOTE_WINDOW_TICKS
        );
        activeVote.voters.add(player.getUUID());
        playReprise(player.serverLevel(), player, song);

        int online = server.overworld().players().size();
        int needed = (online + 1) / 2;
        Component songTitle = Component.translatable(song.nameKey()).withStyle(ChatFormatting.GOLD);
        Component agreeBtn = Component.translatable("message.hyrule_terrors.ocarina_vote_button")
            .withStyle(
                style -> style.withColor(ChatFormatting.GREEN)
                    .withBold(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hyruleterrors ocarina vote"))
                    .withHoverEvent(
                        new HoverEvent(
                            HoverEvent.Action.SHOW_TEXT,
                            Component.translatable("message.hyrule_terrors.ocarina_vote_hover")
                        )
                    )
            );
        Component msg = Component.translatable(
            "message.hyrule_terrors.ocarina_vote_started",
            player.getDisplayName(),
            songTitle,
            1,
            needed
        ).withStyle(ChatFormatting.AQUA).append(Component.literal(" ")).append(agreeBtn);

        for (ServerPlayer sp : server.overworld().players()) {
            sp.sendSystemMessage(msg);
        }
    }

    private static int registerVote(MinecraftServer server, ServerPlayer voter) {
        long tick = server.overworld().getGameTime();
        if (activeVote == null || tick > activeVote.expiresAtTick) {
            activeVote = null;
            voter.sendSystemMessage(
                Component.translatable("message.hyrule_terrors.ocarina_vote_none").withStyle(ChatFormatting.GRAY)
            );
            return 0;
        }
        if (!activeVote.voters.add(voter.getUUID())) {
            voter.sendSystemMessage(
                Component.translatable("message.hyrule_terrors.ocarina_vote_already").withStyle(ChatFormatting.GRAY)
            );
            return 0;
        }

        int online = Math.max(1, server.overworld().players().size());
        int needed = (online + 1) / 2;
        int count = activeVote.voters.size();
        if (count >= needed) {
            OcarinaSong passedSong = activeVote.song;
            ServerPlayer initiator = server.getPlayerList().getPlayer(activeVote.initiatorId);
            activeVote = null;
            performWorldSongShift(
                server,
                initiator != null ? initiator : voter,
                passedSong,
                System.currentTimeMillis() / 1000L
            );
        } else {
            Component update = Component.translatable(
                "message.hyrule_terrors.ocarina_vote_progress",
                voter.getDisplayName(),
                count,
                needed
            ).withStyle(ChatFormatting.AQUA);
            for (ServerPlayer sp : server.overworld().players()) {
                sp.sendSystemMessage(update);
            }
        }
        return 1;
    }

    private static void performWorldSongShift(
        MinecraftServer server,
        ServerPlayer player,
        OcarinaSong song,
        long nowSec
    ) {
        ServerLevel overworld = server.overworld();
        OcarinaSavedData.get(server).setLastWorldSongEpochSec(nowSec);
        playReprise(player.serverLevel(), player, song);

        if (song == OcarinaSong.SUNS_SONG) {
            applyLocalSunsRadiance(player.serverLevel(), player);
            long dayTime = overworld.getDayTime();
            long timeOfDay = dayTime % 24000L;
            long dayBase = (dayTime / 24000L) * 24000L;
            boolean toDawn = timeOfDay >= 12000L;
            long nextTime = toDawn ? (dayBase + 25000L) : (dayBase + 13000L);
            overworld.setDayTime(nextTime);

            String key = toDawn
                ? "message.hyrule_terrors.ocarina_suns_dawn"
                : "message.hyrule_terrors.ocarina_suns_dusk";
            broadcastOverworld(
                overworld,
                Component.translatable(key, player.getDisplayName()).withStyle(ChatFormatting.GOLD)
            );
        } else if (song == OcarinaSong.SONG_OF_STORMS) {
            applyLocalTempest(player.serverLevel(), player);
            boolean clearing = overworld.isRaining() || overworld.isThundering();
            if (clearing) {
                overworld.setWeatherParameters(12000, 0, false, false);
                broadcastOverworld(
                    overworld,
                    Component.translatable("message.hyrule_terrors.ocarina_storms_clear", player.getDisplayName())
                        .withStyle(ChatFormatting.AQUA)
                );
            } else {
                overworld.setWeatherParameters(0, 4800, true, true);
                broadcastOverworld(
                    overworld,
                    Component.translatable("message.hyrule_terrors.ocarina_storms_gather", player.getDisplayName())
                        .withStyle(ChatFormatting.BLUE)
                );
            }
        }

        onSongSucceeded(player, song);
    }

    /** Canon OoT dungeon effect: freezes & sears nearby Undead & Stalmoblins + grants Night Vision. */
    private static void applyLocalSunsRadiance(ServerLevel level, ServerPlayer player) {
        spawnRingParticles(level, player.position().add(0.0D, 1.0D, 0.0D), 4.0D, 0xFFD952, ParticleTypes.FLAME);
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0));

        AABB area = player.getBoundingBox().inflate(14.0D);
        for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (mob == player) {
                continue;
            }
            if (mob.getType().is(EntityTypeTags.UNDEAD) || mob instanceof Stalmoblin) {
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 4));
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 1));
                mob.igniteForSeconds(4.0F);
                mob.hurt(level.damageSources().magic(), 6.0F);
                level.sendParticles(
                    ParticleTypes.END_ROD,
                    mob.getX(),
                    mob.getY() + mob.getBbHeight() * 0.6D,
                    mob.getZ(),
                    10,
                    0.35D,
                    0.45D,
                    0.35D,
                    0.04D
                );
            }
        }
    }

    /** Local Song of Storms tempest: douses fires, hydrates nearby farmland, and zaps up to 2 nearby monsters! */
    private static void applyLocalTempest(ServerLevel level, ServerPlayer player) {
        spawnRingParticles(level, player.position().add(0.0D, 1.2D, 0.0D), 3.8D, 0x6AA3FF, ParticleTypes.SPLASH);

        // Extinguish nearby burning players/pets & fire blocks, hydrate dry farmland within 8 blocks
        BlockPos center = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                for (int dy = -2; dy <= 3; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState bs = level.getBlockState(cursor);
                    if (bs.getBlock() instanceof FireBlock) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 3);
                    } else if (bs.getBlock() instanceof FarmBlock && bs.getValue(FarmBlock.MOISTURE) < 7) {
                        level.setBlock(cursor, bs.setValue(FarmBlock.MOISTURE, 7), 2);
                    }
                }
            }
        }
        for (LivingEntity ent : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10.0D))) {
            if (ent instanceof Player || ent instanceof AbstractVillager || ent instanceof TamableAnimal) {
                ent.clearFire();
            }
        }

        // Strike up to 2 nearby hostile monsters with controlled visual-only lightning + magic shock (no grief/fire!)
        List<Monster> foes = level.getEntitiesOfClass(
            Monster.class,
            player.getBoundingBox().inflate(12.0D),
            LivingEntity::isAlive
        );
        int struck = 0;
        for (Monster foe : foes) {
            if (struck >= 2) {
                break;
            }
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(foe.getX(), foe.getY(), foe.getZ());
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            foe.hurt(level.damageSources().lightningBolt(), 8.0F);
            struck++;
        }
    }

    // ------------------------------------------------------------------ ticks, interrupt & commands

    private static void onServerTick(MinecraftServer server) {
        // Expire stale multiplayer votes
        if (activeVote != null && server.overworld().getGameTime() > activeVote.expiresAtTick) {
            Component expired = Component.translatable("message.hyrule_terrors.ocarina_vote_expired")
                .withStyle(ChatFormatting.GRAY);
            for (ServerPlayer sp : server.overworld().players()) {
                sp.sendSystemMessage(expired);
            }
            activeVote = null;
        }

        if (PENDING_SOARS.isEmpty()) {
            return;
        }
        var it = PENDING_SOARS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
            if (sp == null || !sp.isAlive()) {
                it.remove();
                continue;
            }
            PendingSoar soar = entry.getValue();
            soar.ticksLeft--;

            // Rising golden-cyan owl feather swirl during windup!
            if (soar.ticksLeft % 2 == 0) {
                double progress = 1.0D - (soar.ticksLeft / (double) SOARING_CHANNEL_TICKS);
                double angle = progress * Math.PI * 6.0D;
                double radius = 1.15D * (1.0D - progress * 0.45D);
                double px = sp.getX() + Math.cos(angle) * radius;
                double py = sp.getY() + 0.25D + progress * 2.1D;
                double pz = sp.getZ() + Math.sin(angle) * radius;
                ServerLevel sl = sp.serverLevel();
                sl.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.04D, 0.04D, 0.04D, 0.01D);
                sl.sendParticles(
                    new DustParticleOptions(new Vector3f(0.35F, 0.96F, 0.85F), 0.9F),
                    sp.getX() - Math.cos(angle) * radius,
                    py,
                    sp.getZ() - Math.sin(angle) * radius,
                    1,
                    0.04D,
                    0.04D,
                    0.04D,
                    0.01D
                );
            }

            if (soar.ticksLeft <= 0) {
                it.remove();
                finishSoaringWarp(server, sp);
            }
        }
    }

    private static EventResult onLivingHurt(LivingEntity entity, DamageSource source, float amount) {
        if (amount > 0.0F && entity instanceof ServerPlayer sp && PENDING_SOARS.remove(sp.getUUID()) != null) {
            sp.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ocarina_soaring_interrupted")
                    .withStyle(ChatFormatting.RED),
                true
            );
        }
        return EventResult.pass();
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("hyruleterrors")
                .then(
                    Commands.literal("ocarina")
                        .then(
                            Commands.literal("vote")
                                .executes(ctx -> {
                                    if (ctx.getSource().getEntity() instanceof ServerPlayer sp) {
                                        return registerVote(ctx.getSource().getServer(), sp);
                                    }
                                    return 0;
                                })
                        )
                )
        );
    }

    // ------------------------------------------------------------------ helpers

    private static void onSongSucceeded(ServerPlayer player, OcarinaSong song) {
        AdvancementHolder adv = player.server.getAdvancements().get(OCARINA_ADVANCEMENT);
        if (adv != null) {
            for (String c : player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                player.getAdvancements().award(adv, c);
            }
        }
        NaviManager.onOcarinaSongPlayed(player, song);
    }

    private static void playReprise(ServerLevel level, ServerPlayer player, OcarinaSong song) {
        level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            song.repriseSound(),
            SoundSource.PLAYERS,
            0.95F,
            1.0F
        );
    }

    private static void broadcastOverworld(ServerLevel overworld, Component msg) {
        for (ServerPlayer sp : overworld.players()) {
            sp.sendSystemMessage(msg);
        }
    }

    private static void sendCooldownMsg(ServerPlayer player, OcarinaSong song, int remainingSec) {
        player.displayClientMessage(
            Component.translatable(
                "message.hyrule_terrors.ocarina_cooldown",
                Component.translatable(song.nameKey()),
                formatSeconds(remainingSec)
            ).withStyle(ChatFormatting.YELLOW),
            true
        );
    }

    private static int getWorldSongRemainingSec(MinecraftServer server, ServerPlayer player, long nowSec) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int mode = cfg != null ? cfg.ocarinaWorldSongsMode : 0;
        if (!player.serverLevel().dimension().equals(Level.OVERWORLD) || mode >= 2) {
            return remainingSec(LAST_LOCAL_WORLD_SONG_SEC.getOrDefault(player.getUUID(), 0L), 90, nowSec);
        }
        int globalCd = cfg != null ? cfg.ocarinaGlobalWorldCooldownSeconds : 600;
        return remainingSec(OcarinaSavedData.get(server).getLastWorldSongEpochSec(), globalCd, nowSec);
    }

    private static int remainingSec(long lastSec, int cooldownSec, long nowSec) {
        if (lastSec <= 0L || cooldownSec <= 0) {
            return 0;
        }
        long elapsed = nowSec - lastSec;
        return elapsed >= cooldownSec ? 0 : (int) (cooldownSec - elapsed);
    }

    public static String formatSeconds(int sec) {
        int m = sec / 60;
        int s = sec % 60;
        return m > 0 ? String.format("%dm %02ds", m, s) : (s + "s");
    }

    private static boolean isHoldingOcarina(ServerPlayer player) {
        return player.getMainHandItem().is(ItemRegistry.OCARINA_OF_TIME.get())
            || player.getOffhandItem().is(ItemRegistry.OCARINA_OF_TIME.get());
    }

    @Nullable
    private static BlockPos findNearbyFountain(ServerLevel level, BlockPos center, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -3; dy <= 4; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.getBlockState(cursor).getBlock() instanceof GreatFairyFountainBlock) {
                        return cursor.immutable();
                    }
                }
            }
        }
        return null;
    }

    private static Vec3 findSafeLandingNear(ServerLevel level, BlockPos anchor) {
        BlockPos above = anchor.above();
        if (isPassable(level, above) && isPassable(level, above.above())) {
            return new Vec3(above.getX() + 0.5D, above.getY() + 0.1D, above.getZ() + 0.5D);
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos cand = anchor.offset(dx, 0, dz);
                if (isPassable(level, cand) && isPassable(level, cand.above())) {
                    return new Vec3(cand.getX() + 0.5D, cand.getY() + 0.1D, cand.getZ() + 0.5D);
                }
            }
        }
        return new Vec3(anchor.getX() + 0.5D, anchor.getY() + 1.0D, anchor.getZ() + 0.5D);
    }

    private static Vec3 findSafeSurfaceSpot(ServerLevel level, BlockPos pos) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return new Vec3(pos.getX() + 0.5D, Math.max(y, pos.getY()) + 0.1D, pos.getZ() + 0.5D);
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static void spawnRingParticles(
        ServerLevel level,
        Vec3 center,
        double radius,
        int rgb,
        net.minecraft.core.particles.SimpleParticleType sparkle
    ) {
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 1.15F);
        int pts = 28;
        for (int i = 0; i < pts; i++) {
            double ang = (Math.PI * 2.0D * i) / pts;
            double px = center.x + Math.cos(ang) * radius;
            double pz = center.z + Math.sin(ang) * radius;
            level.sendParticles(dust, px, center.y, pz, 1, 0.08D, 0.12D, 0.08D, 0.02D);
            if (i % 2 == 0) {
                level.sendParticles(sparkle, px, center.y + 0.2D, pz, 1, 0.05D, 0.15D, 0.05D, 0.03D);
            }
        }
    }

    private static final class PendingSoar {

        int ticksLeft;

        PendingSoar(int ticksLeft) {
            this.ticksLeft = ticksLeft;
        }
    }

    private static final class ActiveWorldVote {

        final OcarinaSong song;

        final UUID initiatorId;

        final String initiatorName;

        final long expiresAtTick;

        final Set<UUID> voters = new HashSet<>();

        ActiveWorldVote(OcarinaSong song, UUID initiatorId, String initiatorName, long expiresAtTick) {
            this.song = song;
            this.initiatorId = initiatorId;
            this.initiatorName = initiatorName;
            this.expiresAtTick = expiresAtTick;
        }
    }
}
