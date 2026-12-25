package net.bandit.hyrule_terrors.navi;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.CookingPotBlock;
import net.bandit.hyrule_terrors.block.GreatFairyFountainBlock;
import net.bandit.hyrule_terrors.block.HestusGiftBlock;
import net.bandit.hyrule_terrors.block.KorokCampMarkerBlock;
import net.bandit.hyrule_terrors.block.KorokFlowerBudBlock;
import net.bandit.hyrule_terrors.block.KorokLeafPileBlock;
import net.bandit.hyrule_terrors.block.KorokPinwheelStumpBlock;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonManager;
import net.bandit.hyrule_terrors.entity.mobs.*;
import net.bandit.hyrule_terrors.item.item.MasterSword;
import net.bandit.hyrule_terrors.kohga.KohgaHudManager;
import net.bandit.hyrule_terrors.ocarina.OcarinaSong;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * Server-side controller for Navi, the nostalgic floating blue Fairy companion:
 * <ul>
 * <li>Summoning, dismissing, respawn/dimension persistence, and optional first-join starter grant.</li>
 * <li>On-demand <b>Ask Navi ("Hey, Listen!")</b> gaze inspect for every Hyrule mob, boss, NPC, and puzzle block.</li>
 * <li>Strictly cooldown-gated, non-annoying contextual triggers (low health, Blood Moon, Master Sword awakening, Korok
 * puzzle radar, boss kills, Dubious Food gag, and dimension arrivals).</li>
 * </ul>
 */
public final class NaviManager {

    private static final double INSPECT_RANGE = 28.0D;

    private static final long INSPECT_COOLDOWN_TICKS = 35L;

    private static final Map<UUID, UUID> ACTIVE_ENTITY_BY_OWNER = new HashMap<>();

    private static final Map<UUID, Long> LAST_INSPECT_TICK = new HashMap<>();

    private static final Map<UUID, Long> LAST_AUTO_SPEAK_TICK = new HashMap<>();

    private static final Map<UUID, Long> LAST_LOW_HP_TICK = new HashMap<>();

    private static final Map<UUID, Set<String>> SEEN_EVENTS = new HashMap<>();

    private static final List<Predicate<ServerPlayer>> EXTRA_CHARM_CHECKS = new CopyOnWriteArrayList<>();

    private NaviManager() {}

    /**
     * Registers an optional accessory-slot lookup (e.g. Fabric Trinkets or Forge Curios) so Navi recognizes a Fairy
     * Charm equipped in a dedicated Charm slot.
     */
    public static void registerCharmCheck(Predicate<ServerPlayer> check) {
        EXTRA_CHARM_CHECKS.add(check);
    }

    public static void init() {
        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            NaviInspectPacket.CHANNEL_ID,
            (buf, context) -> context.queue(() -> {
                if (context.getPlayer() instanceof ServerPlayer sp) {
                    handleInspect(sp);
                }
            })
        );

        PlayerEvent.PLAYER_JOIN.register(NaviManager::onPlayerJoin);
        PlayerEvent.PLAYER_QUIT.register(NaviManager::onPlayerQuit);
        PlayerEvent.PLAYER_RESPAWN.register((player, conqueredEnd) -> onPlayerRespawn(player));
        PlayerEvent.CHANGE_DIMENSION.register(NaviManager::onChangeDimension);
        TickEvent.PLAYER_POST.register(NaviManager::onPlayerTick);
        EntityEvent.LIVING_DEATH.register(NaviManager::onLivingDeath);
    }

    public static boolean isPrimaryNavi(UUID ownerId, UUID entityId) {
        UUID active = ACTIVE_ENTITY_BY_OWNER.get(ownerId);
        return active != null && active.equals(entityId);
    }

    /** Adopts an unowned Navi spawned via /summon so command-based testing bonds cleanly to the nearest player. */
    public static void adoptOrphanNavi(ServerPlayer player, NaviEntity navi) {
        MinecraftServer server = player.getServer();
        if (server == null || findActiveNavi(player) != null) {
            return;
        }
        navi.setOwnerUuid(player.getUUID());
        navi.setPersistenceRequired();
        ACTIVE_ENTITY_BY_OWNER.put(player.getUUID(), navi.getUUID());
        NaviSavedData.get(server).setActive(player.getUUID(), true);
    }

    /** Summons Navi when a player equips a Fairy Charm into an optional Trinkets or Curios Charm slot. */
    public static void onCharmEquipped(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !player.isAlive()) {
            return;
        }
        NaviSavedData data = NaviSavedData.get(server);
        if (data.isActive(player.getUUID()) && findActiveNavi(player) != null) {
            return;
        }
        NaviEntity navi = summonNavi(player, true);
        if (navi != null) {
            speak(player, navi, "message.hyrule_terrors.navi_summon", NaviEntity.MOOD_IDLE, 88, true);
        }
    }

    /** Dismisses Navi when a player removes their Fairy Charm from an optional Trinkets or Curios Charm slot. */
    public static void onCharmUnequipped(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || player.hasDisconnected()) {
            return;
        }
        NaviSavedData data = NaviSavedData.get(server);
        if (!data.isActive(player.getUUID())) {
            return;
        }
        dismissNavi(player, true);
    }

    /** Toggles Navi on/off when the player right-clicks their Fairy Charm. Returns {@code true} if summoned. */
    public static boolean toggleNavi(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        NaviSavedData data = NaviSavedData.get(server);
        if (data.isActive(player.getUUID())) {
            dismissNavi(player, true);
            return false;
        } else {
            NaviEntity navi = summonNavi(player, true);
            if (navi != null) {
                speak(player, navi, "message.hyrule_terrors.navi_summon", NaviEntity.MOOD_IDLE, 88, true);
            }
            return true;
        }
    }

    @Nullable
    public static NaviEntity summonNavi(ServerPlayer player, boolean persistActive) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return null;
        }
        despawnExisting(server, player.getUUID());

        ServerLevel level = player.serverLevel();
        NaviEntity navi = EntityRegistry.NAVI.get().create(level);
        if (navi == null) {
            return null;
        }
        Vec3 spawnPos = player.getEyePosition().add(player.getLookAngle().scale(1.15D));
        navi.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, player.getYRot(), 0.0F);
        navi.setOwnerUuid(player.getUUID());
        navi.setMood(NaviEntity.MOOD_IDLE);
        navi.setPersistenceRequired();
        level.addFreshEntity(navi);

        ACTIVE_ENTITY_BY_OWNER.put(player.getUUID(), navi.getUUID());
        if (persistActive) {
            NaviSavedData.get(server).setActive(player.getUUID(), true);
        }
        spawnFairyBurst(level, spawnPos);
        return navi;
    }

    public static void dismissNavi(ServerPlayer player, boolean persistInactive) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        NaviEntity existing = findActiveNavi(player);
        if (existing != null && existing.level() instanceof ServerLevel sl) {
            spawnFairyBurst(sl, existing.position().add(0.0D, 0.2D, 0.0D));
            sl.playSound(
                null,
                existing.getX(),
                existing.getY(),
                existing.getZ(),
                SoundRegistry.NAVI_CHIME.get(),
                SoundSource.NEUTRAL,
                0.7F,
                0.85F
            );
        }
        despawnExisting(server, player.getUUID());
        if (persistInactive) {
            NaviSavedData.get(server).setActive(player.getUUID(), false);
        }
    }

    private static void despawnExisting(MinecraftServer server, UUID ownerId) {
        UUID oldId = ACTIVE_ENTITY_BY_OWNER.remove(ownerId);
        if (oldId != null) {
            for (ServerLevel lvl : server.getAllLevels()) {
                Entity e = lvl.getEntity(oldId);
                if (e != null) {
                    e.discard();
                }
            }
        }
    }

    @Nullable
    public static NaviEntity findActiveNavi(ServerPlayer player) {
        UUID entityId = ACTIVE_ENTITY_BY_OWNER.get(player.getUUID());
        if (entityId != null && player.serverLevel().getEntity(entityId) instanceof NaviEntity navi && navi.isAlive()) {
            return navi;
        }
        return null;
    }

    // ------------------------------------------------------------------ lifecycle events

    private static void onPlayerJoin(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        NaviSavedData data = NaviSavedData.get(server);
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if (cfg != null && cfg.naviStartWithPlayer && !data.hasStarterGranted(player.getUUID())) {
            data.markStarterGranted(player.getUUID());
            ItemStack charm = new ItemStack(ItemRegistry.FAIRY_CHARM.get());
            if (!player.addItem(charm)) {
                player.drop(charm, false);
            }
            NaviEntity navi = summonNavi(player, true);
            if (navi != null) {
                speak(player, navi, "message.hyrule_terrors.navi_welcome", NaviEntity.MOOD_IDLE, 100, true);
            }
            return;
        }

        if (data.isActive(player.getUUID()) || hasEquippedAccessoryCharm(player)) {
            summonNavi(player, hasEquippedAccessoryCharm(player));
        }
    }

    private static void onPlayerQuit(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            despawnExisting(server, player.getUUID());
        }
        LAST_INSPECT_TICK.remove(player.getUUID());
        LAST_AUTO_SPEAK_TICK.remove(player.getUUID());
        LAST_LOW_HP_TICK.remove(player.getUUID());
        SEEN_EVENTS.remove(player.getUUID());
    }

    private static void onPlayerRespawn(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null && NaviSavedData.get(server).isActive(player.getUUID())) {
            summonNavi(player, false);
        }
    }

    private static void onChangeDimension(
        ServerPlayer player,
        net.minecraft.resources.ResourceKey<Level> oldLevel,
        net.minecraft.resources.ResourceKey<Level> newLevel
    ) {
        MinecraftServer server = player.getServer();
        if (server == null || !NaviSavedData.get(server).isActive(player.getUUID())) {
            return;
        }
        NaviEntity navi = summonNavi(player, false);
        if (navi == null) {
            return;
        }
        if (newLevel.equals(Level.NETHER)) {
            tryAutoAlert(
                player,
                navi,
                "dim_nether",
                "message.hyrule_terrors.navi_auto_nether",
                NaviEntity.MOOD_HOSTILE,
                false,
                false
            );
        } else if (newLevel.equals(Level.END)) {
            tryAutoAlert(
                player,
                navi,
                "dim_end",
                "message.hyrule_terrors.navi_auto_end",
                NaviEntity.MOOD_BOSS,
                false,
                false
            );
        }
    }

    private static void onPlayerTick(Player player) {
        if (!(player instanceof ServerPlayer sp) || sp.tickCount % 20 != 0 || !sp.isAlive()) {
            return;
        }
        MinecraftServer server = sp.getServer();
        if (server == null || !NaviSavedData.get(server).isActive(sp.getUUID())) {
            return;
        }
        NaviEntity navi = findActiveNavi(sp);
        if (navi == null) {
            navi = summonNavi(sp, false);
            if (navi == null) {
                return;
            }
        }

        // Low-health warning (strict 2.5-minute per-player cooldown so it never nags!)
        if (!sp.isCreative() && !sp.isSpectator() && sp.getHealth() <= 6.0F) {
            long now = sp.serverLevel().getGameTime();
            long lastLow = LAST_LOW_HP_TICK.getOrDefault(sp.getUUID(), -99999L);
            if (now - lastLow >= 3000L) {
                if (
                    tryAutoAlert(
                        sp,
                        navi,
                        null,
                        "message.hyrule_terrors.navi_auto_low_health",
                        NaviEntity.MOOD_BOSS,
                        true,
                        true
                    )
                ) {
                    LAST_LOW_HP_TICK.put(sp.getUUID(), now);
                }
            }
        }
    }

    private static EventResult onLivingDeath(LivingEntity entity, DamageSource source) {
        if (
            !(source.getEntity() instanceof ServerPlayer sp)
                || !(entity instanceof MasterKohga || entity instanceof Hinox || entity instanceof GuardianStalker)
        ) {
            return EventResult.pass();
        }
        NaviEntity navi = findActiveNavi(sp);
        if (navi != null) {
            tryAutoAlert(
                sp,
                navi,
                null,
                "message.hyrule_terrors.navi_auto_boss_defeat",
                NaviEntity.MOOD_DISCOVERY,
                false,
                false
            );
        }
        return EventResult.pass();
    }

    // ------------------------------------------------------------------ external gameplay hooks

    public static void onBloodMoonStarted(ServerLevel level) {
        for (ServerPlayer sp : level.players()) {
            NaviEntity navi = findActiveNavi(sp);
            if (navi != null) {
                tryAutoAlert(
                    sp,
                    navi,
                    null,
                    "message.hyrule_terrors.navi_auto_blood_moon",
                    NaviEntity.MOOD_BOSS,
                    true,
                    true
                );
            }
        }
    }

    public static void onPlayerAteDubiousFood(ServerPlayer sp) {
        NaviEntity navi = findActiveNavi(sp);
        if (navi != null) {
            tryAutoAlert(
                sp,
                navi,
                null,
                "message.hyrule_terrors.navi_auto_dubious_food",
                NaviEntity.MOOD_HOSTILE,
                false,
                false
            );
        }
    }

    public static void onKorokDiscovered(ServerPlayer sp) {
        NaviEntity navi = findActiveNavi(sp);
        if (navi != null) {
            tryAutoAlert(
                sp,
                navi,
                null,
                "message.hyrule_terrors.navi_auto_korok_found",
                NaviEntity.MOOD_DISCOVERY,
                false,
                false
            );
        }
    }

    public static void onOcarinaSongPlayed(ServerPlayer sp, OcarinaSong song) {
        NaviEntity navi = findActiveNavi(sp);
        if (navi != null) {
            tryAutoAlert(
                sp,
                navi,
                null,
                "message.hyrule_terrors.navi_auto_ocarina_" + song.slug,
                song == OcarinaSong.SONG_OF_STORMS ? NaviEntity.MOOD_HOSTILE : NaviEntity.MOOD_DISCOVERY,
                false,
                false
            );
        }
    }

    // ------------------------------------------------------------------ auto-trigger gatekeeper (zero annoyance!)

    /**
     * Fires an automatic Navi dialogue line only if chatter config, global cooldown, and optional once-per-event memory
     * allow it.
     */
    public static boolean tryAutoAlert(
        ServerPlayer player,
        NaviEntity navi,
        @Nullable String onceKey,
        String messageKey,
        int mood,
        boolean isHelpfulAlert,
        boolean allowVoice
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        int mode = cfg != null ? cfg.naviChatterMode : 0;
        // mode 2 = Quiet (never speaks automatically; Inspect keybind still works!)
        if (mode >= 2) {
            return false;
        }
        // mode 1 = Helpful Only (skip playful/flavor quips)
        if (mode == 1 && !isHelpfulAlert) {
            return false;
        }

        if (onceKey != null) {
            Set<String> seen = SEEN_EVENTS.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
            if (seen.contains(onceKey)) {
                return false;
            }
        }

        long now = player.serverLevel().getGameTime();
        long cooldownTicks = (cfg != null ? Math.max(15, cfg.naviCooldownSeconds) : 60) * 20L;
        long lastSpeak = LAST_AUTO_SPEAK_TICK.getOrDefault(player.getUUID(), -99999L);
        if (now - lastSpeak < cooldownTicks) {
            return false;
        }

        if (onceKey != null) {
            SEEN_EVENTS.computeIfAbsent(player.getUUID(), id -> new HashSet<>()).add(onceKey);
        }
        LAST_AUTO_SPEAK_TICK.put(player.getUUID(), now);
        speak(player, navi, messageKey, mood, 92, allowVoice);
        return true;
    }

    // ------------------------------------------------------------------ On-Demand "Hey, Listen!" Inspect Keybind!

    public static void handleInspect(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        NaviEntity navi = findActiveNavi(player);
        if (navi == null) {
            // If player carries a Fairy Charm, summon Navi right away on pressing N!
            if (hasFairyCharm(player)) {
                navi = summonNavi(player, true);
                if (navi != null) {
                    speak(player, navi, "message.hyrule_terrors.navi_summon", NaviEntity.MOOD_IDLE, 88, true);
                }
            } else {
                KohgaHudManager.sendNaviDialogue(
                    player,
                    "message.hyrule_terrors.navi_need_charm",
                    80,
                    NaviEntity.moodAccentRgb(NaviEntity.MOOD_IDLE)
                );
            }
            return;
        }

        long now = player.serverLevel().getGameTime();
        long last = LAST_INSPECT_TICK.getOrDefault(player.getUUID(), -99999L);
        if (now - last < INSPECT_COOLDOWN_TICKS) {
            return;
        }
        LAST_INSPECT_TICK.put(player.getUUID(), now);

        // 1. Check for looked-at Entity within 28 blocks (forgiving gaze cone!)
        Entity gazed = findLookedAtEntity(player, INSPECT_RANGE);
        if (gazed != null) {
            InspectTip tip = tipForEntity(gazed);
            Vec3 hoverAbove = gazed.position().add(0.0D, gazed.getBbHeight() + 0.65D, 0.0D);
            navi.focusOn(hoverAbove, tip.mood, 68);
            speak(player, navi, tip.langKey, tip.mood, 105, true);
            return;
        }

        // 2. Check for looked-at Hyrule Block within 14 blocks
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(14.0D));
        BlockHitResult blockHit = player.serverLevel()
            .clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = blockHit.getBlockPos();
            InspectTip blockTip = tipForBlock(player.serverLevel().getBlockState(pos).getBlock());
            if (blockTip != null) {
                navi.focusOn(Vec3.atCenterOf(pos).add(0.0D, 1.15D, 0.0D), blockTip.mood, 64);
                speak(player, navi, blockTip.langKey, blockTip.mood, 100, true);
                return;
            }
        }

        // 3. Open-sky / general contextual status check!
        InspectTip ambient = pickContextualStatusTip(player, navi);
        speak(player, navi, ambient.langKey, ambient.mood, 96, true);
    }

    private record InspectTip(
        String langKey,
        int mood
    ) {}

    private static InspectTip tipForEntity(Entity entity) {
        if (entity instanceof MasterKohga) {
            return new InspectTip("message.hyrule_terrors.navi_tip_kohga", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof MaliceGuardian) {
            return new InspectTip("message.hyrule_terrors.navi_tip_malice_guardian", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof GuardianStalker) {
            return new InspectTip("message.hyrule_terrors.navi_tip_guardian", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof Hinox) {
            return new InspectTip("message.hyrule_terrors.navi_tip_hinox", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof Bokoblin) {
            return new InspectTip("message.hyrule_terrors.navi_tip_bokoblin", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof Stalmoblin) {
            return new InspectTip("message.hyrule_terrors.navi_tip_stalmoblin", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof Lizalfos) {
            return new InspectTip("message.hyrule_terrors.navi_tip_lizalfos", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof ChuchuYellow) {
            return new InspectTip("message.hyrule_terrors.navi_tip_chuchu_yellow", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof ChuchuRed) {
            return new InspectTip("message.hyrule_terrors.navi_tip_chuchu_red", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof ChuchuWhite) {
            return new InspectTip("message.hyrule_terrors.navi_tip_chuchu_white", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof Chuchu) {
            return new InspectTip("message.hyrule_terrors.navi_tip_chuchu", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof ElementalKeese) {
            return new InspectTip("message.hyrule_terrors.navi_tip_elemental_keese", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof Keese) {
            return new InspectTip("message.hyrule_terrors.navi_tip_keese", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof KorokEntity korok) {
            if (korok.getVariant() == KorokVariant.BACKPACK) {
                return new InspectTip("message.hyrule_terrors.navi_tip_korok_backpack", NaviEntity.MOOD_DISCOVERY);
            }
            return new InspectTip("message.hyrule_terrors.navi_tip_korok", NaviEntity.MOOD_DISCOVERY);
        }
        if (entity instanceof HestuEntity) {
            return new InspectTip("message.hyrule_terrors.navi_tip_hestu", NaviEntity.MOOD_DISCOVERY);
        }
        if (entity instanceof FairyEntity) {
            return new InspectTip("message.hyrule_terrors.navi_tip_fairy", NaviEntity.MOOD_DISCOVERY);
        }
        if (entity instanceof Warden) {
            return new InspectTip("message.hyrule_terrors.navi_tip_warden", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof WitherBoss || entity instanceof EnderDragon || entity instanceof ElderGuardian) {
            return new InspectTip("message.hyrule_terrors.navi_tip_vanilla_boss", NaviEntity.MOOD_BOSS);
        }
        if (entity instanceof Creeper) {
            return new InspectTip("message.hyrule_terrors.navi_tip_creeper", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof EnderMan) {
            return new InspectTip("message.hyrule_terrors.navi_tip_enderman", NaviEntity.MOOD_HOSTILE);
        }
        if (entity instanceof Monster) {
            return new InspectTip("message.hyrule_terrors.navi_tip_generic_monster", NaviEntity.MOOD_HOSTILE);
        }
        return new InspectTip("message.hyrule_terrors.navi_tip_friendly", NaviEntity.MOOD_DISCOVERY);
    }

    @Nullable
    private static InspectTip tipForBlock(Block block) {
        if (block instanceof CookingPotBlock) {
            return new InspectTip("message.hyrule_terrors.navi_tip_cooking_pot", NaviEntity.MOOD_DISCOVERY);
        }
        if (block instanceof GreatFairyFountainBlock) {
            return new InspectTip("message.hyrule_terrors.navi_tip_fountain", NaviEntity.MOOD_DISCOVERY);
        }
        if (
            block instanceof KorokLeafPileBlock || block instanceof KorokFlowerBudBlock
                || block instanceof KorokPinwheelStumpBlock || block instanceof KorokCampMarkerBlock
        ) {
            return new InspectTip("message.hyrule_terrors.navi_tip_korok_puzzle", NaviEntity.MOOD_DISCOVERY);
        }
        if (block instanceof HestusGiftBlock) {
            return new InspectTip("message.hyrule_terrors.navi_tip_hestus_gift", NaviEntity.MOOD_DISCOVERY);
        }
        return null;
    }

    private static InspectTip pickContextualStatusTip(ServerPlayer player, NaviEntity navi) {
        ServerLevel sl = player.serverLevel();
        if (BloodMoonManager.isBloodMoonActive(sl)) {
            return new InspectTip("message.hyrule_terrors.navi_status_blood_moon", NaviEntity.MOOD_BOSS);
        }
        BlockPos nearbySpot = NaviEntity.findNearbyDiscoveryBlock(sl, player.blockPosition(), 16);
        if (nearbySpot != null) {
            navi.focusOn(Vec3.atCenterOf(nearbySpot).add(0.0D, 1.35D, 0.0D), NaviEntity.MOOD_DISCOVERY, 64);
            return new InspectTip("message.hyrule_terrors.navi_auto_korok_puzzle", NaviEntity.MOOD_DISCOVERY);
        }
        if (player.getHealth() <= 8.0F && !player.isCreative()) {
            return new InspectTip("message.hyrule_terrors.navi_auto_low_health", NaviEntity.MOOD_BOSS);
        }
        if (
            player.getMainHandItem().getItem() instanceof MasterSword
                && MasterSword.isAwakened(player.getMainHandItem())
        ) {
            return new InspectTip("message.hyrule_terrors.navi_auto_master_sword", NaviEntity.MOOD_HOSTILE);
        }
        if (
            player.getMainHandItem().is(ItemRegistry.OCARINA_OF_TIME.get())
                || player.getOffhandItem().is(ItemRegistry.OCARINA_OF_TIME.get())
        ) {
            return new InspectTip("message.hyrule_terrors.navi_tip_ocarina", NaviEntity.MOOD_DISCOVERY);
        }
        if (sl.isThundering()) {
            return new InspectTip("message.hyrule_terrors.navi_status_storm", NaviEntity.MOOD_HOSTILE);
        }
        if (!sl.isDay() && sl.dimension().equals(Level.OVERWORLD)) {
            return new InspectTip("message.hyrule_terrors.navi_status_night", NaviEntity.MOOD_IDLE);
        }
        String[] idleKeys = {
            "message.hyrule_terrors.navi_idle_1",
            "message.hyrule_terrors.navi_idle_2",
            "message.hyrule_terrors.navi_idle_3",
            "message.hyrule_terrors.navi_idle_4"
        };
        String chosen = idleKeys[sl.random.nextInt(idleKeys.length)];
        return new InspectTip(chosen, NaviEntity.MOOD_IDLE);
    }

    @Nullable
    private static Entity findLookedAtEntity(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 end = eye.add(look.scale(range));
        AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.0D);
        List<Entity> candidates = player.serverLevel()
            .getEntities(
                player,
                search,
                e -> e.isAlive() && !(e instanceof NaviEntity) && e instanceof LivingEntity && player.hasLineOfSight(e)
            );

        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        for (Entity cand : candidates) {
            Vec3 center = cand.getBoundingBox().getCenter();
            Vec3 to = center.subtract(eye);
            double dist = to.length();
            if (dist < 0.5D || dist > range) {
                continue;
            }
            double dot = look.dot(to.scale(1.0D / dist));
            // Forgiving cone (~18 deg) OR direct ray intersection with expanded hitbox
            boolean hitBox = cand.getBoundingBox().inflate(0.55D).clip(eye, end).isPresent();
            if (!hitBox && dot < 0.945D) {
                continue;
            }
            double score = hitBox ? dist * 0.6D : dist * (2.0D - dot);
            if (score < bestScore) {
                bestScore = score;
                best = cand;
            }
        }
        return best;
    }

    private static boolean hasEquippedAccessoryCharm(ServerPlayer player) {
        for (Predicate<ServerPlayer> check : EXTRA_CHARM_CHECKS) {
            if (check.test(player)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasFairyCharm(ServerPlayer player) {
        if (hasEquippedAccessoryCharm(player)) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ItemRegistry.FAIRY_CHARM.get())) {
                return true;
            }
        }
        return false;
    }

    private static void speak(
        ServerPlayer player,
        NaviEntity navi,
        String messageKey,
        int mood,
        int durationTicks,
        boolean allowVoiceCall
    ) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean useVoice = allowVoiceCall && (cfg == null || cfg.naviPlayVoice);
        SoundEvent sound = useVoice ? SoundRegistry.NAVI_HEY_LISTEN.get() : SoundRegistry.NAVI_CHIME.get();
        float vol = useVoice ? 0.85F : 0.75F;
        float pitch = useVoice ? (0.98F + player.serverLevel().random.nextFloat() * 0.05F) : 1.05F;
        player.serverLevel()
            .playSound(null, navi.getX(), navi.getY(), navi.getZ(), sound, SoundSource.PLAYERS, vol, pitch);
        KohgaHudManager.sendNaviDialogue(player, messageKey, durationTicks, NaviEntity.moodAccentRgb(mood));
    }

    private static void spawnFairyBurst(ServerLevel level, Vec3 pos) {
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 14, 0.25D, 0.25D, 0.25D, 0.04D);
        level.sendParticles(FairyVariant.BLUE.dustParticle(1.0F), pos.x, pos.y, pos.z, 16, 0.28D, 0.28D, 0.28D, 0.03D);
    }
}
