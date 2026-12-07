package net.bandit.hyrule_terrors.entity.mobs;

import mod.azure.azurelib.util.MoveAnalysis;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.ai.TerrorTargeting;
import net.bandit.hyrule_terrors.entity.projectile.KohgaBoulderEntity;
import net.bandit.hyrule_terrors.helper.MasterKohgaAnimationDispatcher;
import net.bandit.hyrule_terrors.kohga.KohgaHudManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.bandit.hyrule_terrors.world.BossClearingSanitizer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Master Kohga, Leader of the Yiga Clan — 3-phase puzzle/action boss residing in the Yiga Hideout Canyon Arena.
 * <ul>
 * <li><b>Crimson Yiga Barrier:</b> Protects him while floating; drops during boulder cast windows, dizzy self-bonk
 * stuns, and Mighty Banana distractions.</li>
 * <li><b>Phase 1 (100%-66% HP):</b> Teleports in crimson talisman bursts, floats, and summons a Spiky Stone Boulder
 * overhead (shoot him or the boulder to bonk him into a stun, or deflect the thrown boulder back).</li>
 * <li><b>Phase 2 (66%-33% HP):</b> Summons two orbiting Spiky Stone Boulders and weaves ground-tracking Yiga Earthwake
 * sandstone shockwave pillars.</li>
 * <li><b>Phase 3 (33%-0% HP):</b> Unleashes "The Big One!" — a giant rolling spiked iron ball that can be interrupted
 * during summon, deflected back with a shield/weapon, or kited straight back into Master Kohga.</li>
 * <li><b>Mighty Bananas Bait:</b> Dropping Mighty Bananas nearby causes Kohga to drop his barrier and eagerly waddle
 * over to snack, giving melee-only players a faithful, reliable opening!</li>
 * </ul>
 */
public class MasterKohga extends Monster {

    public static final int STATE_IDLE = 0;

    public static final int STATE_TAUNT = 1;

    public static final int STATE_FLOAT_BARRIER = 2;

    public static final int STATE_CAST_STONE = 3;

    public static final int STATE_CAST_ORBIT = 4;

    public static final int STATE_CAST_IRON = 5;

    public static final int STATE_EARTHWAKE = 6;

    public static final int STATE_BANANA_BAIT = 7;

    public static final int STATE_STUNNED = 8;

    private static final DustParticleOptions YIGA_RED_DUST = new DustParticleOptions(
        new Vector3f(0.92F, 0.12F, 0.16F),
        1.45F
    );

    private static final DustParticleOptions YIGA_GOLD_DUST = new DustParticleOptions(
        new Vector3f(1.0F, 0.80F, 0.22F),
        1.25F
    );

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(
        MasterKohga.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_ACTION_SEQ = SynchedEntityData.defineId(
        MasterKohga.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Boolean> DATA_BARRIER = SynchedEntityData.defineId(
        MasterKohga.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(
        MasterKohga.class,
        EntityDataSerializers.INT
    );

    private final ServerBossEvent bossEvent;

    public final MasterKohgaAnimationDispatcher animationDispatcher;

    public final MoveAnalysis moveAnalysis;

    // Server-side boss fight tracking
    private boolean engaged = false;

    private boolean arenaSanitized = false;

    @Nullable
    private BlockPos homeArena;

    private int stateTicks = 0;

    private int stateDuration = 0;

    private int attackCooldown = 25;

    private int earthwakeCooldown = 80;

    private int bananaCooldown = 0;

    private int barrierHintCooldown = 0;

    private float stunDamageTaken = 0.0F;

    private boolean midOrbitWakeFired = false;

    private double targetHoverY = 0.0D;

    private boolean ironBallReleased = false;

    private boolean firstOrbitThrown = false;

    private boolean secondOrbitThrown = false;

    // Active owned boulders (Phase 1-3)
    private final List<UUID> ownedBoulders = new ArrayList<>();

    // Active Earthwake shockwave pillar telegraphs
    private final List<EarthwakePillar> activePillars = new ArrayList<>();

    // Tracked dropped Mighty Bananas target
    @Nullable
    private UUID baitBananaUuid;

    private boolean ateBaitBanana = false;

    // Client-side animation tracking
    private int lastAnimState = -1;

    private int lastActionSeq = -1;

    private boolean lastMoving = false;

    private static final class EarthwakePillar {

        final double x;

        final double y;

        final double z;

        int fuseTicks;

        EarthwakePillar(double x, double y, double z, int fuseTicks) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.fuseTicks = fuseTicks;
        }
    }

    public MasterKohga(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaXpReward : 100;
        this.bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.NOTCHED_6
        );
        this.bossEvent.setVisible(false);
        this.animationDispatcher = new MasterKohgaAnimationDispatcher(this);
        this.moveAnalysis = new MoveAnalysis(this);
        this.setMaxUpStep(1.1F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        double maxHp = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaHealth : 380.0;
        double armor = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaArmor : 10.0;
        return Monster.createMobAttributes()
            .add(Attributes.MAX_HEALTH, maxHp)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
            .add(Attributes.ARMOR, armor)
            .add(Attributes.ARMOR_TOUGHNESS, 4.0)
            .add(Attributes.FOLLOW_RANGE, 36.0)
            .add(Attributes.MOVEMENT_SPEED, 0.29);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_IDLE);
        this.entityData.define(DATA_ACTION_SEQ, 0);
        this.entityData.define(DATA_BARRIER, false);
        this.entityData.define(DATA_PHASE, 1);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 18.0F) {

            @Override
            public boolean canUse() {
                return MasterKohga.this.getBossState() == STATE_IDLE && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {

            @Override
            public boolean canUse() {
                return MasterKohga.this.getBossState() == STATE_IDLE && super.canUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(
            2,
            new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                10,
                true,
                false,
                entity -> this.engaged || this.distanceToSqr(entity) <= 18.0D * 18.0D
            )
        );
        this.targetSelector.addGoal(
            3,
            new NearestAttackableTargetGoal<>(
                this,
                LivingEntity.class,
                10,
                true,
                false,
                entity -> this.engaged && TerrorTargeting.isWhitelistedTarget(entity)
            )
        );
    }

    // ------------------------------------------------------------------ state & accessors

    public int getBossState() {
        return this.entityData.get(DATA_STATE);
    }

    public boolean hasBarrier() {
        return this.entityData.get(DATA_BARRIER);
    }

    public void setBarrier(boolean active) {
        this.entityData.set(DATA_BARRIER, active);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public boolean isLevitating() {
        int s = getBossState();
        return s == STATE_FLOAT_BARRIER || s == STATE_CAST_STONE || s == STATE_CAST_ORBIT || s == STATE_CAST_IRON;
    }

    @Nullable
    public BlockPos getHomeArena() {
        return this.homeArena;
    }

    public void setHomeArena(@Nullable BlockPos pos) {
        this.homeArena = pos != null ? pos.immutable() : null;
    }

    private void transitionState(int newState, int durationTicks, boolean barrierOn, boolean levitate) {
        this.entityData.set(DATA_STATE, newState);
        this.entityData.set(DATA_ACTION_SEQ, this.entityData.get(DATA_ACTION_SEQ) + 1);
        this.stateTicks = 0;
        this.stateDuration = durationTicks;
        setBarrier(barrierOn);
        this.setNoGravity(levitate);
        if (!levitate) {
            this.targetHoverY = 0.0D;
        }
        this.ironBallReleased = false;
        this.firstOrbitThrown = false;
        this.secondOrbitThrown = false;
        this.midOrbitWakeFired = false;
        if (newState == STATE_STUNNED || newState == STATE_BANANA_BAIT) {
            this.stunDamageTaken = 0.0F;
        }
    }

    private void setHoverAltitude(double heightAboveFloor) {
        double floorY = findArenaFloorY(this.getX(), this.getZ());
        this.targetHoverY = floorY + heightAboveFloor;
    }

    // ------------------------------------------------------------------ spawning & boss bar

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        MobSpawnType reason,
        @Nullable SpawnGroupData spawnData,
        @Nullable CompoundTag tag
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        if (reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.CHUNK_GENERATION) {
            this.setPersistenceRequired();
            if (this.homeArena == null) {
                this.homeArena = this.blockPosition().immutable();
            }
            this.arenaSanitized = false;
        } else {
            if (this.homeArena == null) {
                this.homeArena = this.blockPosition().immutable();
            }
            this.arenaSanitized = true;
        }
        transitionState(STATE_IDLE, 0, false, false);
        return data;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions size) {
        return 1.75F;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    // ------------------------------------------------------------------ damage, barrier & self-bonk

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || !this.isAlive()) {
            return false;
        }
        // Always let /kill and void pass through
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }

        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        if (
            !this.engaged && attacker != null && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))
        ) {
            engageFight(attacker);
        }

        // Crimson Yiga Barrier check: repels direct hits while barrier is up!
        if (hasBarrier()) {
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(
                    YIGA_RED_DUST,
                    this.getX(),
                    this.getY() + 1.2D,
                    this.getZ(),
                    16,
                    0.55D,
                    0.6D,
                    0.55D,
                    0.05D
                );
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY() + 1.1D,
                    this.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.HOSTILE,
                    1.15F,
                    0.75F
                );
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY() + 1.1D,
                    this.getZ(),
                    SoundEvents.SHIELD_BLOCK,
                    SoundSource.HOSTILE,
                    0.85F,
                    1.15F
                );
            }
            if (attacker != null && !(source.getDirectEntity() instanceof Projectile)) {
                Vec3 repel = attacker.position().subtract(this.position());
                double len = Math.max(0.1D, Math.hypot(repel.x, repel.z));
                attacker.push((repel.x / len) * 0.65D, 0.25D, (repel.z / len) * 0.65D);
            }
            if (attacker instanceof ServerPlayer sp && this.barrierHintCooldown <= 0) {
                this.barrierHintCooldown = 130;
                KohgaHudManager.sendDialogueToPlayer(sp, "message.hyrule_terrors.kohga_barrier_hint", 105, 0xD92B34);
            }
            return false;
        }

        // Hitting Kohga while he is casting/holding a boulder overhead immediately drops the boulder onto his head!
        int state = getBossState();
        if (state == STATE_CAST_STONE || state == STATE_CAST_ORBIT || state == STATE_CAST_IRON) {
            if (dropHoveringBouldersOnSelf(attacker)) {
                // Still register the interrupting hit!
                boolean hitOk = super.hurt(source, amount);
                checkPhaseTransitions();
                return hitOk;
            }
        }

        // Bonus punish damage while Master Kohga is dizzy and stunned on the ground!
        if (state == STATE_STUNNED) {
            amount *= 1.25F;
        } else if (state == STATE_BANANA_BAIT) {
            amount *= 1.10F;
        }

        float hpBefore = this.getHealth();
        boolean hurtOk = super.hurt(source, amount);
        if (hurtOk && this.isAlive()) {
            float dealt = Math.max(0.0F, hpBefore - this.getHealth());
            checkPhaseTransitions();
            if (state == STATE_STUNNED || state == STATE_BANANA_BAIT) {
                this.stunDamageTaken += dealt;
                // Prevent 1-stun melt with Awakened Master Sword: escape in a radial Yiga smoke-bomb blast!
                float burstCap = this.getMaxHealth() * 0.27F;
                if (this.stunDamageTaken >= burstCap) {
                    escapeWithSmokeBomb();
                    return true;
                }
            }
            // If hurt while idling or banana-eating (after eating), get back into action soon
            if (state == STATE_BANANA_BAIT && this.ateBaitBanana && this.stateTicks > 22) {
                poofTeleportAndFloat();
            }
        }
        return hurtOk;
    }

    /** Called by {@link KohgaBoulderEntity} when a player pulls off a timed shield deflect or sword bat! */
    public void onBoulderReflected() {
        if (!this.level().isClientSide && this.isAlive()) {
            broadcastQuip("message.hyrule_terrors.kohga_reflected", ChatFormatting.GOLD);
        }
    }

    private void escapeWithSmokeBomb() {
        if (this.level() instanceof ServerLevel sl) {
            spawnTalismanPoof(sl, this.getX(), this.getY() + 1.0D, this.getZ());
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.0D,
                this.getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE,
                0.9F,
                1.35F
            );
            // Push melee attackers back with the Yiga smoke burst so Kohga escapes cleanly!
            List<LivingEntity> nearby = sl.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(5.2D),
                e -> e.isAlive() && e != this && !(e instanceof MasterKohga)
            );
            for (LivingEntity e : nearby) {
                Vec3 away = e.position().subtract(this.position());
                double len = Math.max(0.1D, Math.hypot(away.x, away.z));
                e.push((away.x / len) * 1.05D, 0.38D, (away.z / len) * 1.05D);
                e.hurtMarked = true;
            }
        }
        broadcastQuip("message.hyrule_terrors.kohga_smoke_escape", ChatFormatting.RED);
        poofTeleportAndFloat();
    }

    /** Called by {@link KohgaBoulderEntity} when a dropped, reflected, or kited boulder slams right into Kohga! */
    public void onBoulderSelfBonk(KohgaBoulderEntity boulder, boolean giantIron, @Nullable LivingEntity cause) {
        if (!this.isAlive() || this.level().isClientSide) {
            return;
        }
        // Drop barrier immediately and clear any other hovering boulders cleanly
        setBarrier(false);
        clearOtherOwnedBoulders(boulder.getUUID());

        // Deal chunky slapstick self-bonk damage (bypasses barrier!)
        float selfDmg = giantIron ? 22.0F : 12.0F;
        DamageSource bonkSource = cause != null
            ? damageSources().mobAttack(cause)
            : damageSources().fallingBlock(boulder);
        super.hurt(bonkSource, selfDmg);

        if (!this.isAlive()) {
            return;
        }
        checkPhaseTransitions();

        int baseStun = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaStunDurationTicks : 90;
        int stunTicks = giantIron ? Math.max(baseStun + 24, 110) : Math.max(40, baseStun);

        // Drop swiftly onto the arena floor in a dizzy stun!
        transitionState(STATE_STUNNED, stunTicks, false, false);
        this.setDeltaMovement(0.0D, -0.45D, 0.0D);
        this.attackCooldown = 25;

        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                ParticleTypes.CRIT,
                this.getX(),
                this.getY() + 1.8D,
                this.getZ(),
                giantIron ? 34 : 22,
                0.6D,
                0.45D,
                0.6D,
                0.22D
            );
            sl.sendParticles(
                YIGA_GOLD_DUST,
                this.getX(),
                this.getY() + 1.9D,
                this.getZ(),
                18,
                0.55D,
                0.35D,
                0.55D,
                0.08D
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.5D,
                this.getZ(),
                SoundRegistry.HINOX_EYE_CRIT.get(),
                SoundSource.PLAYERS,
                1.2F,
                giantIron ? 0.82F : 1.05F
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.0D,
                this.getZ(),
                SoundEvents.VILLAGER_HURT,
                SoundSource.HOSTILE,
                1.3F,
                0.78F
            );
        }
        broadcastQuip(
            giantIron ? "message.hyrule_terrors.kohga_bonk_iron" : "message.hyrule_terrors.kohga_bonk_stone",
            ChatFormatting.GOLD
        );
    }

    private void checkPhaseTransitions() {
        float ratio = this.getHealth() / Math.max(1.0F, this.getMaxHealth());
        int curPhase = getPhase();
        if (curPhase < 2 && ratio <= 0.66F) {
            this.entityData.set(DATA_PHASE, 2);
            broadcastQuip("message.hyrule_terrors.kohga_phase_2", ChatFormatting.RED);
            spawnPhaseBurst();
        } else if (curPhase < 3 && ratio <= 0.33F) {
            this.entityData.set(DATA_PHASE, 3);
            broadcastQuip("message.hyrule_terrors.kohga_phase_3", ChatFormatting.DARK_RED);
            spawnPhaseBurst();
        }
    }

    private void spawnPhaseBurst() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                YIGA_RED_DUST,
                this.getX(),
                this.getY() + 1.2D,
                this.getZ(),
                36,
                1.1D,
                0.9D,
                1.1D,
                0.12D
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.0D,
                this.getZ(),
                SoundEvents.EVOKER_PREPARE_SUMMON,
                SoundSource.HOSTILE,
                1.4F,
                0.85F
            );
        }
    }

    // ------------------------------------------------------------------ main tick & animation sync

    @Override
    public void tick() {
        super.tick();
        this.moveAnalysis.update();

        if (this.level().isClientSide) {
            updateClientAnimation();
        }
    }

    private void updateClientAnimation() {
        int state = getBossState();
        int seq = this.entityData.get(DATA_ACTION_SEQ);

        if (state == STATE_IDLE || state == STATE_BANANA_BAIT) {
            boolean moving = this.moveAnalysis.isMovingHorizontally() && this.onGround();
            if (state != lastAnimState || seq != lastActionSeq || moving != lastMoving) {
                if (moving) {
                    animationDispatcher.walk();
                } else if (state == STATE_BANANA_BAIT && !moving) {
                    animationDispatcher.taunt();
                } else {
                    animationDispatcher.idle();
                }
                lastAnimState = state;
                lastActionSeq = seq;
                lastMoving = moving;
            }
            return;
        }

        if (state != lastAnimState || seq != lastActionSeq) {
            switch (state) {
                case STATE_TAUNT -> animationDispatcher.taunt();
                case STATE_FLOAT_BARRIER -> animationDispatcher.levitate();
                case STATE_CAST_STONE, STATE_CAST_ORBIT, STATE_CAST_IRON, STATE_EARTHWAKE -> animationDispatcher.cast();
                case STATE_STUNNED -> animationDispatcher.stun();
                default -> animationDispatcher.idle();
            }
            lastAnimState = state;
            lastActionSeq = seq;
            lastMoving = false;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (this.homeArena == null) {
            this.homeArena = this.blockPosition().immutable();
        }
        // Clear any stray wild desert cacti/trees inside the inner courtyard without touching perimeter Yiga towers
        if (!this.arenaSanitized && this.isPersistenceRequired() && this.level() instanceof ServerLevel sl) {
            this.arenaSanitized = true;
            if (this.blockPosition().closerThan(this.homeArena, 6.0D)) {
                BossClearingSanitizer.sanitize(sl, this.homeArena, 9, 10, 14, false);
            }
        }

        if (!this.isAlive()) {
            return;
        }

        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.earthwakeCooldown > 0) {
            this.earthwakeCooldown--;
        }
        if (this.bananaCooldown > 0) {
            this.bananaCooldown--;
        }
        if (this.barrierHintCooldown > 0) {
            this.barrierHintCooldown--;
        }

        tickEarthwakePillars();
        pruneOwnedBoulders();

        // Boss bar visibility & progress
        boolean allowBar = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.kohgaShowBossBar;
        this.bossEvent.setVisible(allowBar && this.engaged && this.isAlive());
        this.bossEvent.setProgress(Mth.clamp(this.getHealth() / Math.max(1.0F, this.getMaxHealth()), 0.0F, 1.0F));

        // Check for arena engagement when idle
        if (!this.engaged) {
            if (this.tickCount % 6 == 0) {
                Player challenger = this.level()
                    .getNearestPlayer(
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        18.0D,
                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                    );
                if (challenger != null && this.hasLineOfSight(challenger)) {
                    engageFight(challenger);
                }
            }
            return;
        }

        // Disengage cleanly if no valid combatant remains within 44 blocks
        LivingEntity target = refreshCombatTarget();
        if (target == null) {
            resetToIdle();
            return;
        }

        // Check Mighty Bananas distraction gimmick!
        int state = getBossState();
        if (
            this.bananaCooldown <= 0
                && state != STATE_STUNNED
                && state != STATE_BANANA_BAIT
                && this.tickCount % 6 == 0
        ) {
            ItemEntity bananas = findNearbyMightyBananas();
            if (bananas != null) {
                startBananaBait(bananas);
                return;
            }
        }

        // Smooth levitation height control when floating
        if (isLevitating()) {
            maintainHoverHeight();
        }

        // Face combat target smoothly (except when dizzy stunned or chasing bananas)
        if (state != STATE_STUNNED && state != STATE_BANANA_BAIT) {
            faceEntitySmooth(target, 16.0F);
        }

        this.stateTicks++;

        switch (state) {
            case STATE_TAUNT -> tickTaunt();
            case STATE_FLOAT_BARRIER -> tickFloatBarrier(target);
            case STATE_CAST_STONE -> tickCastStone(target);
            case STATE_CAST_ORBIT -> tickCastOrbit(target);
            case STATE_CAST_IRON -> tickCastIron(target);
            case STATE_EARTHWAKE -> tickEarthwake(target);
            case STATE_BANANA_BAIT -> tickBananaBait();
            case STATE_STUNNED -> tickStunned();
            default -> poofTeleportAndFloat();
        }
    }

    // ------------------------------------------------------------------ state handlers

    private void engageFight(LivingEntity challenger) {
        this.engaged = true;
        this.setTarget(challenger);
        transitionState(STATE_TAUNT, 36, true, false);
        if (this.level() instanceof ServerLevel sl) {
            KohgaHudManager.sendTitleCard(
                sl,
                this.getBoundingBox().inflate(42.0D),
                "title.hyrule_terrors.master_kohga",
                "title.hyrule_terrors.master_kohga.subtitle",
                76
            );
        }
        broadcastQuip("message.hyrule_terrors.kohga_intro", ChatFormatting.RED);
        this.playSound(SoundEvents.EVOKER_CELEBRATE, 1.35F, 0.92F);
        this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F, 0.95F);
    }

    private void resetToIdle() {
        clearOtherOwnedBoulders(null);
        this.activePillars.clear();
        this.engaged = false;
        this.setTarget(null);
        transitionState(STATE_IDLE, 0, false, false);
        if (this.homeArena != null && !this.blockPosition().closerThan(this.homeArena, 4.0D)) {
            teleportWithPoof(this.homeArena.getX() + 0.5D, this.homeArena.getY(), this.homeArena.getZ() + 0.5D);
        }
    }

    @Nullable
    private LivingEntity refreshCombatTarget() {
        LivingEntity target = this.getTarget();
        if (
            target != null && target.isAlive() && !target.isSpectator() && !(target instanceof Player p && p
                .isCreative())
        ) {
            if (this.distanceToSqr(target) <= 44.0D * 44.0D) {
                return target;
            }
        }
        Player nearest = this.level()
            .getNearestPlayer(
                this.getX(),
                this.getY(),
                this.getZ(),
                38.0D,
                e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
        if (nearest != null) {
            this.setTarget(nearest);
            return nearest;
        }
        return null;
    }

    private void tickTaunt() {
        this.getNavigation().stop();
        if (this.stateTicks == 10) {
            this.playSound(SoundEvents.EVOKER_CELEBRATE, 1.0F, 1.08F);
        }
        if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    private void tickFloatBarrier(LivingEntity target) {
        this.getNavigation().stop();
        if (this.stateTicks % 5 == 0 && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(YIGA_RED_DUST, this.getX(), this.getY() + 0.6D, this.getZ(), 3, 0.5D, 0.4D, 0.5D, 0.02D);
        }

        // Wait until any Phase 3 rolling iron ball is finished (or timeout) before summoning another
        boolean hasRollingIron = hasActiveRollingIronBall();
        if (hasRollingIron && this.stateTicks < 160) {
            // Keep pressure up from aloft with tracking Yiga Earthwake pillars while "The Big One!" chases the player!
            if (this.stateTicks == 34 || this.stateTicks == 84 || this.stateTicks == 134) {
                queueEarthwakeLine(target, 5);
                this.playSound(SoundEvents.EVOKER_CELEBRATE, 0.95F, 1.12F);
            }
            return;
        }

        if (this.attackCooldown <= 0 && this.stateTicks >= this.stateDuration) {
            chooseNextAttack(target);
        }
    }

    private void chooseNextAttack(LivingEntity target) {
        int phase = getPhase();

        // In Phase 2 & 3, mix in ground-tracking Yiga Earthwake pillar shockwaves!
        if (phase >= 2 && this.earthwakeCooldown <= 0 && this.random.nextFloat() < 0.36F) {
            startEarthwakeAttack(target);
            return;
        }

        if (phase == 1) {
            startCastStone();
        } else if (phase == 2) {
            if (this.random.nextFloat() < 0.72F) {
                startCastOrbit();
            } else {
                startCastStone();
            }
        } else {
            // Phase 3: signature "The Big One!" giant spiked iron ball, mixed with dual orbit!
            if (this.random.nextFloat() < 0.68F) {
                startCastIron();
            } else {
                startCastOrbit();
            }
        }
    }

    private void startCastStone() {
        clearOtherOwnedBoulders(null);
        transitionState(STATE_CAST_STONE, 56, true, true);
        setHoverAltitude(1.75D);
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.25F, 0.95F);
    }

    private void tickCastStone(LivingEntity target) {
        if (this.stateTicks == 10) {
            // Summon Smooth Yiga Iron Orb overhead & DROP BARRIER for the crisp BotW shot window!
            float dmg = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaBoulderDamage : 13.0F;
            KohgaBoulderEntity boulder = KohgaBoulderEntity.createStone(this.level(), this, dmg);
            boulder.setHoverHeight(3.35F);
            this.level().addFreshEntity(boulder);
            this.ownedBoulders.add(boulder.getUUID());
            setBarrier(false);
            this.playSound(SoundEvents.STONE_PLACE, 1.4F, 0.65F);
            this.playSound(SoundEvents.BEACON_ACTIVATE, 0.75F, 1.35F);
        } else if (this.stateTicks == 46) {
            // Launch the orb swiftly toward the target and snap barrier back up!
            setBarrier(true);
            for (KohgaBoulderEntity b : getOwnedBoulders()) {
                if (b.getMode() == KohgaBoulderEntity.MODE_HOVER) {
                    Vec3 aim = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
                    b.launchToward(aim, 1.34D);
                }
            }
            if (this.random.nextFloat() < 0.45F) {
                queueEarthwakeLine(target, 3);
            }
            this.attackCooldown = 24;
        } else if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    private void startCastOrbit() {
        clearOtherOwnedBoulders(null);
        transitionState(STATE_CAST_ORBIT, 86, true, true);
        setHoverAltitude(2.15D);
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.3F, 0.85F);
    }

    private void tickCastOrbit(LivingEntity target) {
        if (this.stateTicks == 12) {
            float dmg = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaBoulderDamage : 13.0F;
            for (int i = 0; i < 2; i++) {
                KohgaBoulderEntity boulder = KohgaBoulderEntity.createStone(this.level(), this, dmg);
                boulder.configureOrbit((float) (i * Math.PI), 3.1F, 1.65F, 0.165F);
                this.level().addFreshEntity(boulder);
                this.ownedBoulders.add(boulder.getUUID());
            }
            // Drop barrier while spinning dual orbs so sharp archers & melee deflectors have an opening!
            setBarrier(false);
            this.playSound(SoundEvents.BEACON_ACTIVATE, 0.85F, 1.2F);
        } else if (this.stateTicks == 36 && !this.midOrbitWakeFired) {
            // Pressure players with a mid-orbit Earthwake so they have to move while lining up their shot!
            this.midOrbitWakeFired = true;
            queueEarthwakeLine(target, 4);
        } else if (this.stateTicks == 56 && !this.firstOrbitThrown) {
            this.firstOrbitThrown = true;
            setBarrier(true);
            List<KohgaBoulderEntity> boulders = getOwnedBoulders();
            if (!boulders.isEmpty() && boulders.get(0).getMode() == KohgaBoulderEntity.MODE_ORBIT) {
                boulders.get(0).launchToward(target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D), 1.40D);
            }
        } else if (this.stateTicks == 72 && !this.secondOrbitThrown) {
            this.secondOrbitThrown = true;
            for (KohgaBoulderEntity b : getOwnedBoulders()) {
                if (b.getMode() == KohgaBoulderEntity.MODE_ORBIT) {
                    b.launchToward(target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D), 1.48D);
                }
            }
            this.attackCooldown = 26;
        } else if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    private void startCastIron() {
        clearOtherOwnedBoulders(null);
        transitionState(STATE_CAST_IRON, 64, true, true);
        setHoverAltitude(1.95D);
        broadcastQuip("message.hyrule_terrors.kohga_big_one", ChatFormatting.DARK_RED);
        this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.4F, 0.65F);
    }

    private void tickCastIron(LivingEntity target) {
        if (this.stateTicks == 12) {
            float dmg = (HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaBoulderDamage : 13.0F) * 1.38F;
            KohgaBoulderEntity iron = KohgaBoulderEntity.createIron(this.level(), this, dmg);
            iron.setHoverHeight(3.75F);
            this.level().addFreshEntity(iron);
            this.ownedBoulders.add(iron.getUUID());
            // Barrier drops briefly while Kohga strains to lift "The Big One!"
            setBarrier(false);
            this.playSound(SoundEvents.ANVIL_USE, 1.3F, 0.55F);
        } else if (this.stateTicks == 46 && !this.ironBallReleased) {
            this.ironBallReleased = true;
            setBarrier(true);
            for (KohgaBoulderEntity b : getOwnedBoulders()) {
                if (b.isIron() && b.getMode() == KohgaBoulderEntity.MODE_HOVER) {
                    Vec3 flatDir = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
                    if (flatDir.lengthSqr() > 1.0E-4D) {
                        flatDir = flatDir.normalize();
                    } else {
                        flatDir = new Vec3(0.0D, 0.0D, 1.0D);
                    }
                    double dropX = this.getX() + flatDir.x * 2.4D;
                    double dropZ = this.getZ() + flatDir.z * 2.4D;
                    double floorY = findArenaFloorY(dropX, dropZ);
                    b.setPos(dropX, floorY + 0.15D, dropZ);
                    b.startRollingToward(target.position(), 0.66D);
                }
            }
            this.attackCooldown = 32;
        } else if (this.stateTicks >= this.stateDuration) {
            transitionState(STATE_FLOAT_BARRIER, 40, true, true);
            setHoverAltitude(1.25D);
        }
    }

    private void startEarthwakeAttack(LivingEntity target) {
        transitionState(STATE_EARTHWAKE, 30, true, false);
        this.earthwakeCooldown = getPhase() >= 3 ? 95 : 120;
        this.playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.3F, 0.78F);
    }

    private void tickEarthwake(LivingEntity target) {
        this.getNavigation().stop();
        if (this.stateTicks == 12) {
            queueEarthwakeLine(target, 6);
            this.attackCooldown = 22;
        } else if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    private void queueEarthwakeLine(LivingEntity target, int count) {
        Vec3 flat = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        Vec3 dir = flat.lengthSqr() > 1.0E-4D ? flat.normalize() : Vec3.directionFromRotation(0.0F, this.yBodyRot);
        for (int i = 1; i <= count; i++) {
            double px = this.getX() + dir.x * (i * 2.35D);
            double pz = this.getZ() + dir.z * (i * 2.35D);
            double py = findArenaFloorY(px, pz);
            this.activePillars.add(new EarthwakePillar(px, py, pz, 7 + i * 3));
        }
        this.playSound(SoundEvents.STONE_BREAK, 1.4F, 0.58F);
    }

    private void tickEarthwakePillars() {
        if (this.activePillars.isEmpty() || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        Iterator<EarthwakePillar> it = this.activePillars.iterator();
        while (it.hasNext()) {
            EarthwakePillar p = it.next();
            p.fuseTicks--;
            if (p.fuseTicks > 0) {
                if (p.fuseTicks % 2 == 0) {
                    sl.sendParticles(YIGA_RED_DUST, p.x, p.y + 0.15D, p.z, 5, 0.45D, 0.08D, 0.45D, 0.02D);
                }
                continue;
            }
            // Erupt!
            sl.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_SANDSTONE.defaultBlockState()),
                p.x,
                p.y + 0.8D,
                p.z,
                26,
                0.45D,
                0.95D,
                0.45D,
                0.24D
            );
            sl.sendParticles(YIGA_RED_DUST, p.x, p.y + 1.2D, p.z, 12, 0.4D, 0.8D, 0.4D, 0.05D);
            sl.playSound(null, p.x, p.y, p.z, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.HOSTILE, 1.3F, 0.62F);

            AABB hitBox = new AABB(p.x - 1.15D, p.y - 0.5D, p.z - 1.15D, p.x + 1.15D, p.y + 2.6D, p.z + 1.15D);
            List<LivingEntity> victims = sl.getEntitiesOfClass(
                LivingEntity.class,
                hitBox,
                e -> e.isAlive() && e != this && !(e instanceof MasterKohga)
            );
            float dmg = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.kohgaBoulderDamage * 0.85F : 9.5F;
            for (LivingEntity victim : victims) {
                if (victim.hurt(damageSources().mobAttack(this), dmg)) {
                    victim.push(0.0D, 0.72D, 0.0D);
                }
            }
            it.remove();
        }
    }

    // ------------------------------------------------------------------ Mighty Bananas distraction gimmick!

    @Nullable
    private ItemEntity findNearbyMightyBananas() {
        List<ItemEntity> drops = this.level()
            .getEntitiesOfClass(
                ItemEntity.class,
                this.getBoundingBox().inflate(15.0D, 6.0D, 15.0D),
                item -> item.isAlive()
                    && !item.getItem().isEmpty()
                    && item.getItem().is(ItemRegistry.MIGHTY_BANANAS.get())
            );
        if (drops.isEmpty()) {
            return null;
        }
        ItemEntity closest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (ItemEntity drop : drops) {
            double d = this.distanceToSqr(drop);
            if (d < bestDistSq) {
                bestDistSq = d;
                closest = drop;
            }
        }
        return closest;
    }

    private void startBananaBait(ItemEntity bananaEntity) {
        clearOtherOwnedBoulders(null);
        this.baitBananaUuid = bananaEntity.getUUID();
        this.ateBaitBanana = false;
        // Immediately drop barrier & land on the ground to waddle eagerly toward the Mighty Bananas!
        transitionState(STATE_BANANA_BAIT, 105, false, false);
        this.bananaCooldown = 260;
        broadcastQuip("message.hyrule_terrors.kohga_banana_bait", ChatFormatting.YELLOW);
        this.playSound(SoundEvents.VILLAGER_YES, 1.35F, 1.12F);
    }

    private void tickBananaBait() {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        if (this.ateBaitBanana) {
            this.getNavigation().stop();
            if (this.stateTicks % 8 == 0) {
                sl.sendParticles(
                    ParticleTypes.HEART,
                    this.getX(),
                    this.getY() + 2.1D,
                    this.getZ(),
                    2,
                    0.3D,
                    0.2D,
                    0.3D,
                    0.02D
                );
            }
            if (this.stateTicks >= this.stateDuration) {
                poofTeleportAndFloat();
            }
            return;
        }

        Entity found = this.baitBananaUuid != null ? sl.getEntity(this.baitBananaUuid) : null;
        if (!(found instanceof ItemEntity banana) || !banana.isAlive() || banana.getItem().isEmpty()) {
            if (this.stateTicks > 20) {
                poofTeleportAndFloat();
            }
            return;
        }

        this.getLookControl().setLookAt(banana, 30.0F, 30.0F);
        this.getNavigation().moveTo(banana, 1.25D);

        if (this.distanceToSqr(banana) <= 2.35D * 2.35D) {
            // Munch 1 Mighty Banana with joyful particles, leaving Kohga gleeful & wide open for ~1.6s!
            ItemStack stack = banana.getItem();
            stack.shrink(1);
            if (stack.isEmpty()) {
                banana.discard();
            } else {
                banana.setItem(stack);
            }
            this.ateBaitBanana = true;
            this.stateTicks = 0;
            this.stateDuration = 34;
            this.getNavigation().stop();
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.4D,
                this.getZ(),
                SoundEvents.GENERIC_EAT,
                SoundSource.HOSTILE,
                1.3F,
                0.92F
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.4D,
                this.getZ(),
                SoundEvents.PLAYER_BURP,
                SoundSource.HOSTILE,
                1.0F,
                0.85F
            );
            sl.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                this.getX(),
                this.getY() + 1.8D,
                this.getZ(),
                10,
                0.4D,
                0.4D,
                0.4D,
                0.05D
            );
            return;
        }

        if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    private void tickStunned() {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (this.stateTicks % 10 == 0 && this.level() instanceof ServerLevel sl) {
            sl.sendParticles(
                YIGA_GOLD_DUST,
                this.getX(),
                this.getY() + 2.0D,
                this.getZ(),
                4,
                0.45D,
                0.15D,
                0.45D,
                0.02D
            );
        }
        if (this.stateTicks >= this.stateDuration) {
            poofTeleportAndFloat();
        }
    }

    // ------------------------------------------------------------------ teleport & levitation helpers

    private void poofTeleportAndFloat() {
        BlockPos anchor = this.homeArena != null ? this.homeArena : this.blockPosition();
        double destX = anchor.getX() + 0.5D;
        double destZ = anchor.getZ() + 0.5D;
        double destY = anchor.getY();

        LivingEntity target = this.getTarget();
        for (int attempt = 0; attempt < 14; attempt++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0D;
            double dist = 4.5D + this.random.nextDouble() * 5.5D;
            double cx = anchor.getX() + 0.5D + Math.cos(angle) * dist;
            double cz = anchor.getZ() + 0.5D + Math.sin(angle) * dist;
            // Prefer keeping some breathing room from the player when teleporting
            if (target != null && target.distanceToSqr(cx, target.getY(), cz) < 5.0D * 5.0D && attempt < 10) {
                continue;
            }
            double floorY = findArenaFloorY(cx, cz);
            BlockPos checkPos = BlockPos.containing(cx, floorY + 1.0D, cz);
            if (
                this.level().getBlockState(checkPos).isAir()
                    && this.level().getBlockState(checkPos.above()).isAir()
                    && this.level().getBlockState(checkPos.above(2)).isAir()
            ) {
                destX = cx;
                destY = floorY + 1.5D;
                destZ = cz;
                break;
            }
        }

        teleportWithPoof(destX, destY, destZ);
        // In Phase 2 & 3, pop 2 fake crimson talisman decoy smoke puffs elsewhere in the courtyard!
        if (getPhase() >= 2 && this.level() instanceof ServerLevel sl) {
            for (int i = 0; i < 2; i++) {
                double da = this.random.nextDouble() * Math.PI * 2.0D;
                double dd = 5.0D + this.random.nextDouble() * 5.0D;
                double fx = anchor.getX() + 0.5D + Math.cos(da) * dd;
                double fz = anchor.getZ() + 0.5D + Math.sin(da) * dd;
                double fy = findArenaFloorY(fx, fz) + 1.5D;
                spawnTalismanPoof(sl, fx, fy, fz);
            }
        }
        int floatWait = getPhase() >= 3 ? 16 : (getPhase() == 2 ? 20 : 24);
        transitionState(STATE_FLOAT_BARRIER, floatWait, true, true);
        setHoverAltitude(getPhase() >= 2 ? 1.95D : 1.65D);
        this.attackCooldown = Math.max(this.attackCooldown, 10);
    }

    private void teleportWithPoof(double x, double y, double z) {
        if (this.level() instanceof ServerLevel sl) {
            spawnTalismanPoof(sl, this.getX(), this.getY() + 1.1D, this.getZ());
            this.teleportTo(x, y, z);
            spawnTalismanPoof(sl, x, y + 1.1D, z);
            sl.playSound(null, x, y + 1.0D, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.05F, 1.25F);
            sl.playSound(null, x, y + 1.0D, z, SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 0.95F, 1.15F);
        } else {
            this.setPos(x, y, z);
        }
    }

    private void spawnTalismanPoof(ServerLevel sl, double x, double y, double z) {
        sl.sendParticles(YIGA_RED_DUST, x, y, z, 28, 0.55D, 0.75D, 0.55D, 0.08D);
        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 10, 0.35D, 0.55D, 0.35D, 0.03D);
        sl.sendParticles(ParticleTypes.FLAME, x, y, z, 8, 0.45D, 0.65D, 0.45D, 0.04D);
    }

    private void maintainHoverHeight() {
        double bob = Math.sin(this.tickCount * 0.14D) * 0.14D;
        double desiredY = (this.targetHoverY > 0.0D ? this.targetHoverY : this.getY()) + bob;
        double vy = Mth.clamp((desiredY - this.getY()) * 0.22D, -0.28D, 0.28D);
        Vec3 cur = this.getDeltaMovement();
        this.setDeltaMovement(cur.x * 0.75D, vy, cur.z * 0.75D);
    }

    private double findArenaFloorY(double x, double z) {
        BlockPos anchor = this.homeArena != null ? this.homeArena : this.blockPosition();
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int startY = Math.min(this.level().getMaxBuildHeight() - 3, anchor.getY() + 6);
        int minY = Math.max(this.level().getMinBuildHeight() + 1, anchor.getY() - 5);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(bx, startY, bz);
        for (int y = startY; y >= minY; y--) {
            cursor.setY(y);
            if (this.level().getBlockState(cursor).isSolid() && this.level().getBlockState(cursor.above()).isAir()) {
                return y + 1.0D;
            }
        }
        int hm = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        return Math.abs(hm - anchor.getY()) <= 8 ? hm : anchor.getY();
    }

    private void faceEntitySmooth(Entity target, float maxStepDeg) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float desiredYaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float stepped = Mth.approachDegrees(this.yBodyRot, desiredYaw, maxStepDeg);
        this.yBodyRot = stepped;
        this.setYRot(stepped);
        this.setYHeadRot(stepped);
    }

    // ------------------------------------------------------------------ boulder management

    private List<KohgaBoulderEntity> getOwnedBoulders() {
        List<KohgaBoulderEntity> out = new ArrayList<>();
        if (!(this.level() instanceof ServerLevel sl)) {
            return out;
        }
        for (UUID id : this.ownedBoulders) {
            Entity e = sl.getEntity(id);
            if (e instanceof KohgaBoulderEntity b && b.isAlive()) {
                out.add(b);
            }
        }
        return out;
    }

    private void pruneOwnedBoulders() {
        if (!(this.level() instanceof ServerLevel sl) || this.ownedBoulders.isEmpty()) {
            return;
        }
        this.ownedBoulders.removeIf(id -> {
            Entity e = sl.getEntity(id);
            return !(e instanceof KohgaBoulderEntity b) || !b.isAlive();
        });
    }

    private boolean hasActiveRollingIronBall() {
        for (KohgaBoulderEntity b : getOwnedBoulders()) {
            if (b.isIron() && b.getMode() == KohgaBoulderEntity.MODE_ROLLING) {
                return true;
            }
        }
        return false;
    }

    private boolean dropHoveringBouldersOnSelf(@Nullable Entity attacker) {
        boolean droppedAny = false;
        for (KohgaBoulderEntity b : getOwnedBoulders()) {
            int mode = b.getMode();
            if (mode == KohgaBoulderEntity.MODE_HOVER || mode == KohgaBoulderEntity.MODE_ORBIT) {
                b.triggerDropOnKohga(attacker);
                droppedAny = true;
            }
        }
        return droppedAny;
    }

    private void clearOtherOwnedBoulders(@Nullable UUID keepUuid) {
        for (KohgaBoulderEntity b : getOwnedBoulders()) {
            if (keepUuid == null || !keepUuid.equals(b.getUUID())) {
                b.shatter(false);
            }
        }
        this.ownedBoulders.clear();
    }

    // ------------------------------------------------------------------ dialogue & death

    private void broadcastQuip(String translationKey, ChatFormatting color) {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        int accent = switch (color) {
            case GOLD, YELLOW -> 0xF4B830;
            case DARK_RED -> 0xB5161E;
            default -> 0xD92B34;
        };
        KohgaHudManager.sendDialogue(sl, this.getBoundingBox().inflate(42.0D), translationKey, 92, accent);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        setBarrier(false);
        this.setNoGravity(false);
        clearOtherOwnedBoulders(null);
        this.activePillars.clear();
        this.bossEvent.setVisible(false);

        if (this.level() instanceof ServerLevel sl) {
            broadcastQuip("message.hyrule_terrors.kohga_defeat", ChatFormatting.GOLD);
            spawnTalismanPoof(sl, this.getX(), this.getY() + 1.0D, this.getZ());
            sl.sendParticles(
                ParticleTypes.EXPLOSION_EMITTER,
                this.getX(),
                this.getY() + 1.0D,
                this.getZ(),
                1,
                0,
                0,
                0,
                0
            );
            sl.playSound(
                null,
                this.getX(),
                this.getY() + 1.0D,
                this.getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE,
                1.2F,
                1.1F
            );
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossEvent.removeAllPlayers();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isPersistenceRequired();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Engaged", this.engaged);
        tag.putBoolean("ArenaSanitized", this.arenaSanitized);
        tag.putInt("Phase", getPhase());
        if (this.homeArena != null) {
            tag.putInt("HomeX", this.homeArena.getX());
            tag.putInt("HomeY", this.homeArena.getY());
            tag.putInt("HomeZ", this.homeArena.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.engaged = tag.getBoolean("Engaged");
        this.arenaSanitized = tag.getBoolean("ArenaSanitized");
        if (tag.contains("Phase")) {
            this.entityData.set(DATA_PHASE, Mth.clamp(tag.getInt("Phase"), 1, 3));
        }
        if (tag.contains("HomeX") && tag.contains("HomeY") && tag.contains("HomeZ")) {
            this.homeArena = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }
}
