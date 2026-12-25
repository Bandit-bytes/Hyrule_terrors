package net.bandit.hyrule_terrors.entity.mobs;

import mod.azure.azurelib.util.MoveAnalysis;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.ai.TerrorTargeting;
import net.bandit.hyrule_terrors.entity.projectile.AncientArrowEntity;
import net.bandit.hyrule_terrors.entity.projectile.GuardianLaserEntity;
import net.bandit.hyrule_terrors.helper.GuardianAnimationDispatcher;
import net.bandit.hyrule_terrors.item.armor.sets.StealthArmorItem;
import net.bandit.hyrule_terrors.item.item.MasterSword;
import net.bandit.hyrule_terrors.kohga.KohgaHudManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.bandit.hyrule_terrors.world.BossClearingSanitizer;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Breath of the Wild Guardian Stalker — ancient Sheikah six-legged war machine.
 * <ul>
 * <li>Spawns dormant in Ancient Guardian Ruins (hidden boss bar until awakened).</li>
 * <li>Smooth independent 360-degree rotating turret head tracking its prey.</li>
 * <li>Two-stage BotW laser system: live raycasted targeting laser with accelerating radar chirps, followed by a
 * high-speed plasma bolt that can be dodged behind cover or reflected back via Perfect Shield Parry (3 parries =
 * kill).</li>
 * <li>6 individually severable spider legs: hacking off legs drops bonus Ancient Parts, staggers the Guardian, hides
 * the severed leg bones leaving sparking stumps, and progressively immobilizes it.</li>
 * <li>Eye weak-spot: arrows and Master Sword beams cancel laser lock and stun it; an Ancient Arrow to the eye is a
 * true-to-BotW instant kill.</li>
 * </ul>
 */
public class GuardianStalker extends Monster {

    public static final int STATE_DORMANT = 0;

    public static final int STATE_AWAKENING = 1;

    public static final int STATE_ACTIVE = 2;

    public static final int STATE_TARGET_LOCK = 3;

    public static final int STATE_LASER_FIRE = 4;

    public static final int STATE_EYE_STUN = 5;

    public static final int STATE_DEAD = 6;

    public static final int ALL_LEGS_MASK = 0b111111;

    /** Radial angles (degrees relative to forward) of leg_1..leg_6 matching guardian_stalker.geo.json. */
    private static final float[] LEG_ANGLES_DEG = { 30.0F, 90.0F, 150.0F, -30.0F, -90.0F, -150.0F };

    /** Conversion from guardian_stalker.geo.json pixels (1/16 block * 1.85 render scale) to world blocks. */
    private static final double MODEL_TO_WORLD = 1.85D / 16.0D;

    /** Floor clamp (model pixels) so combined body drops never sink the hull underground. */
    public static final float GROUND_FLOOR_DROP = -14.2F;

    private static final EntityDimensions DORMANT_DIMENSIONS = EntityDimensions.scalable(4.2F, 4.4F);

    private static final EntityDimensions CRIPPLED_DIMENSIONS = EntityDimensions.scalable(4.2F, 5.2F);

    private static final EntityDimensions COLLAPSED_DIMENSIONS = EntityDimensions.scalable(4.2F, 4.3F);

    private static final ResourceLocation PERFECT_PARRY_ADV = HyruleTerrorsMod.modResource("perfect_parry");

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_ACTION_SEQ = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_LEG_MASK = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_TARGET_ID = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_LOCK_TICKS = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Float> DATA_TURRET_YAW = SynchedEntityData.defineId(
        GuardianStalker.class,
        EntityDataSerializers.FLOAT
    );

    private final ServerBossEvent bossEvent;

    public final GuardianAnimationDispatcher animationDispatcher;

    public final MoveAnalysis moveAnalysis;

    // Server-side state
    private final float[] legHealth = new float[6];

    private boolean legsInitialized;

    private boolean turretInitialized;

    private int actionTicks;

    private int actionDuration;

    private long actionStartTick = -1L;

    private int laserCooldown;

    private int eyeStunCooldown;

    private int lockBeepCooldown;

    private int scanPhaseTicks;

    private boolean firedInCurrentAction;

    @Nullable
    private Vec3 lockedAimPoint;

    @Nullable
    private BlockPos homeRuin;

    private boolean clearingSanitized;

    // Client-side interpolation & animation state
    private float clientTurretYaw;

    private float clientTurretYawO;

    private boolean clientYawInit;

    private float clientBodyDrop;

    private float clientBodyDropO;

    private float clientTiltX;

    private float clientTiltXO;

    private float clientTiltZ;

    private float clientTiltZO;

    private boolean clientCollapseInit;

    private int clientPrevLegMask = ALL_LEGS_MASK;

    private int clientLastSeveredLeg = -1;

    private final float[] collapseScratch = new float[5];

    private int lastAnimState = -1;

    private int lastActionSeq = -1;

    private boolean lastMoving = false;

    public GuardianStalker(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = getConfiguredXpReward();
        this.bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            getBossBarColor(),
            BossEvent.BossBarOverlay.PROGRESS
        );
        this.bossEvent.setVisible(false);
        this.animationDispatcher = new GuardianAnimationDispatcher(this);
        this.moveAnalysis = new MoveAnalysis(this);
        this.setMaxUpStep(2.2F);
        initLegHealth();
    }

    protected BossEvent.BossBarColor getBossBarColor() {
        return BossEvent.BossBarColor.PINK;
    }

    protected int getConfiguredXpReward() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.guardianXpReward : 120;
    }

    protected float getConfiguredLegHealth() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.guardianLegHealth : 36.0F;
    }

    protected double getConfiguredBaseSpeed() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.guardianMovementSpeed : 0.34D;
    }

    protected float getConfiguredLaserSpeed() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.guardianLaserSpeed : 2.70F;
    }

    protected int getConfiguredLaserCooldown() {
        return HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.guardianLaserCooldownTicks : 22;
    }

    protected boolean shouldShowBossBar() {
        return HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.guardianShowBossBar;
    }

    protected boolean shouldSpawnDormant() {
        return HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.guardianSpawnsDormant;
    }

    protected String getBossTitleKey() {
        return "title.hyrule_terrors.guardian_stalker";
    }

    protected String getBossSubtitleKey() {
        return "title.hyrule_terrors.guardian_stalker.subtitle";
    }

    protected int getBossTitleAccentRgb() {
        return 0x32D8FF;
    }

    public boolean isMaliceVariant() {
        return false;
    }

    protected float getAwakenSoundPitch() {
        return 0.95F;
    }

    protected float getLaserSoundPitch() {
        return 0.94F;
    }

    protected float getLockBeepPitchScale() {
        return 1.0F;
    }

    protected void sanitizeHomeClearing(ServerLevel sl, BlockPos center) {
        BossClearingSanitizer.sanitize(sl, center, 9, 11, 16, false);
    }

    private void initLegHealth() {
        float perLeg = getConfiguredLegHealth();
        for (int i = 0; i < 6; i++) {
            this.legHealth[i] = perLeg;
        }
        this.legsInitialized = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        double maxHp = cfg != null ? cfg.guardianHealth : 360.0D;
        double armor = cfg != null ? cfg.guardianArmor : 14.0D;
        double speed = cfg != null ? cfg.guardianMovementSpeed : 0.34D;
        return Monster.createMobAttributes()
            .add(Attributes.MAX_HEALTH, maxHp)
            .add(Attributes.ATTACK_DAMAGE, 14.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.96D)
            .add(Attributes.ARMOR, armor)
            .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
            .add(Attributes.FOLLOW_RANGE, 52.0D)
            .add(Attributes.MOVEMENT_SPEED, speed);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_ACTIVE);
        this.entityData.define(DATA_ACTION_SEQ, 0);
        this.entityData.define(DATA_LEG_MASK, ALL_LEGS_MASK);
        this.entityData.define(DATA_TARGET_ID, -1);
        this.entityData.define(DATA_LOCK_TICKS, 0);
        this.entityData.define(DATA_TURRET_YAW, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new GuardianCombatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.72D) {

            @Override
            public boolean canUse() {
                return GuardianStalker.this.canWalk() && GuardianStalker.this.getTarget() == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return GuardianStalker.this.canWalk() && GuardianStalker.this.getTarget() == null
                    && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {

            @Override
            public boolean canUse() {
                return GuardianStalker.this.getGuardianState() == STATE_ACTIVE
                    && GuardianStalker.this.getTarget() == null
                    && super.canUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(
            2,
            new NearestAttackableTargetGoal<>(
                this,
                Player.class,
                8,
                true,
                false,
                entity -> !this.isDormant() && isDetectableTarget(entity)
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
                entity -> !this.isDormant() && TerrorTargeting.isWhitelistedTarget(entity)
            )
        );
    }

    private boolean isDetectableTarget(LivingEntity entity) {
        if (entity instanceof Player player && StealthArmorItem.isSilenced(player)) {
            return this.distanceToSqr(player) <= 10.0D * 10.0D;
        }
        return true;
    }

    // ------------------------------------------------------------------ state & leg helpers

    public int getGuardianState() {
        return this.entityData.get(DATA_STATE);
    }

    public boolean isDormant() {
        return getGuardianState() == STATE_DORMANT;
    }

    public boolean canWalk() {
        int st = getGuardianState();
        return this.isAlive() && intactLegCount() > 0 && (st == STATE_ACTIVE || st == STATE_TARGET_LOCK);
    }

    public int getLegMask() {
        return this.entityData.get(DATA_LEG_MASK);
    }

    public boolean isLegIntact(int legIndex) {
        if (legIndex < 0 || legIndex >= 6) {
            return false;
        }
        return (getLegMask() & (1 << legIndex)) != 0;
    }

    public int intactLegCount() {
        return Integer.bitCount(getLegMask() & ALL_LEGS_MASK);
    }

    public static float getLegAngleDeg(int legIndex) {
        return LEG_ANGLES_DEG[legIndex];
    }

    /**
     * Computes target leg-loss body collapse &amp; side-list angles in AzureLib model space:
     * <ul>
     * <li>4-6 intact legs (0-2 severed): stands upright (drop = 0, tilt = 0).</li>
     * <li>1-3 intact legs (half or more severed): slumps and lists heavily toward the missing legs' side.</li>
     * <li>0 intact legs (all 6 severed): crashes flush onto the ground with a battered resting cant.</li>
     * </ul>
     * Writes {@code {dropY (model px), tiltX (rad), tiltZ (rad), dirX, dirZ}} into {@code out}.
     */
    public void computeTargetCollapsePose(float[] out, int lastSevered) {
        int mask = getLegMask() & ALL_LEGS_MASK;
        int intact = Integer.bitCount(mask);
        if (intact >= 4) {
            out[0] = 0.0F;
            out[1] = 0.0F;
            out[2] = 0.0F;
            out[3] = 0.0F;
            out[4] = 0.0F;
            return;
        }

        // Sum model-space unit vectors pointing toward each severed leg: (+sin(deg), -cos(deg))
        float mx = 0.0F;
        float mz = 0.0F;
        for (int i = 0; i < 6; i++) {
            if ((mask & (1 << i)) == 0) {
                float rad = LEG_ANGLES_DEG[i] * Mth.DEG_TO_RAD;
                mx += Mth.sin(rad);
                mz += -Mth.cos(rad);
            }
        }

        float mag = Mth.sqrt(mx * mx + mz * mz);
        boolean symmetric = mag < 0.15F;
        float dirX;
        float dirZ;
        if (!symmetric) {
            dirX = mx / mag;
            dirZ = mz / mag;
        } else if (lastSevered >= 0 && lastSevered < 6) {
            float rad = LEG_ANGLES_DEG[lastSevered] * Mth.DEG_TO_RAD;
            dirX = Mth.sin(rad);
            dirZ = -Mth.cos(rad);
        } else {
            dirX = 0.78F;
            dirZ = 0.62F;
        }

        float dropY;
        float tiltDeg;
        if (intact == 0) {
            // All 6 legs gone -> flush on the ground (hull bottom Y=14 -> 0.4px at center, zero floating)
            dropY = -13.6F;
            tiltDeg = 9.0F;
        } else if (intact == 1) {
            dropY = -8.4F;
            tiltDeg = 28.0F;
        } else if (intact == 2) {
            dropY = -8.8F;
            tiltDeg = symmetric ? 19.0F : 25.0F;
        } else {
            // 3 legs intact (half gone!) -> unmistakable side lean toward the missing legs
            dropY = symmetric ? -7.2F : -8.5F;
            tiltDeg = symmetric ? 14.0F : 20.0F;
        }

        float tiltRad = tiltDeg * Mth.DEG_TO_RAD;
        // AzBone rotation signs: R_x(+rotX) tilts +Y toward +Z; R_z(+rotZ) tilts +Y toward -X
        out[0] = dropY;
        out[1] = tiltRad * dirZ;
        out[2] = -tiltRad * dirX;
        out[3] = dirX;
        out[4] = dirZ;
    }

    public float getInterpolatedBodyDrop(float partialTick) {
        if (!this.level().isClientSide || !clientCollapseInit) {
            float[] pose = new float[5];
            computeTargetCollapsePose(pose, clientLastSeveredLeg);
            return pose[0];
        }
        return Mth.lerp(partialTick, clientBodyDropO, clientBodyDrop);
    }

    public float getInterpolatedTiltX(float partialTick) {
        if (!this.level().isClientSide || !clientCollapseInit) {
            float[] pose = new float[5];
            computeTargetCollapsePose(pose, clientLastSeveredLeg);
            return pose[1];
        }
        return Mth.lerp(partialTick, clientTiltXO, clientTiltX);
    }

    public float getInterpolatedTiltZ(float partialTick) {
        if (!this.level().isClientSide || !clientCollapseInit) {
            float[] pose = new float[5];
            computeTargetCollapsePose(pose, clientLastSeveredLeg);
            return pose[2];
        }
        return Mth.lerp(partialTick, clientTiltZO, clientTiltZ);
    }

    public int getTargetEntityId() {
        return this.entityData.get(DATA_TARGET_ID);
    }

    public int getLockTicks() {
        return this.entityData.get(DATA_LOCK_TICKS);
    }

    public int getMaxLockTicks() {
        return HyruleTerrorsMod.config != null ? Math.max(10, HyruleTerrorsMod.config.guardianLockOnTicks) : 22;
    }

    public float getLockProgress() {
        return Mth.clamp(getLockTicks() / (float) getMaxLockTicks(), 0.0F, 1.0F);
    }

    public float getTurretYaw() {
        return this.entityData.get(DATA_TURRET_YAW);
    }

    public float getInterpolatedTurretYaw(float partialTick) {
        if (!this.level().isClientSide) {
            return getTurretYaw();
        }
        if (!clientYawInit) {
            return getTurretYaw();
        }
        return Mth.rotLerp(partialTick, clientTurretYawO, clientTurretYaw);
    }

    @Nullable
    public BlockPos getHomeRuin() {
        return this.homeRuin;
    }

    public void setHomeRuin(@Nullable BlockPos pos) {
        this.homeRuin = pos != null ? pos.immutable() : null;
    }

    private void setGuardianState(int newState, int durationTicks) {
        this.entityData.set(DATA_STATE, newState);
        this.entityData.set(DATA_ACTION_SEQ, this.entityData.get(DATA_ACTION_SEQ) + 1);
        this.actionTicks = 0;
        this.actionDuration = durationTicks;
        this.actionStartTick = this.level().getGameTime();
        this.firedInCurrentAction = false;
        if (newState != STATE_TARGET_LOCK && newState != STATE_LASER_FIRE) {
            clearLockOn();
        }
        this.refreshDimensions();
    }

    private void clearLockOn() {
        this.entityData.set(DATA_LOCK_TICKS, 0);
        this.entityData.set(DATA_TARGET_ID, -1);
        this.lockedAimPoint = null;
        this.lockBeepCooldown = 0;
    }

    /** Exact world position of the Guardian's glowing cyclops eye lens for laser rendering & spawning. */
    public Vec3 getLaserEyePos(float partialTick) {
        double x = Mth.lerp(partialTick, this.xo, this.getX());
        double y = Mth.lerp(partialTick, this.yo, this.getY());
        double z = Mth.lerp(partialTick, this.zo, this.getZ());
        int st = getGuardianState();

        float dropY;
        float tiltX;
        float tiltZ;
        if (st == STATE_DORMANT) {
            dropY = -12.0F;
            tiltX = 0.0F;
            tiltZ = 0.0F;
        } else {
            float animDrop = switch (st) {
                case STATE_EYE_STUN -> -6.5F;
                case STATE_TARGET_LOCK -> -2.5F;
                default -> 0.0F;
            };
            float legDrop;
            if (this.level().isClientSide && clientCollapseInit) {
                legDrop = getInterpolatedBodyDrop(partialTick);
                tiltX = getInterpolatedTiltX(partialTick);
                tiltZ = getInterpolatedTiltZ(partialTick);
            } else {
                float[] pose = new float[5];
                computeTargetCollapsePose(pose, -1);
                legDrop = pose[0];
                tiltX = pose[1];
                tiltZ = pose[2];
            }
            dropY = Math.max(GROUND_FLOOR_DROP, animDrop + legDrop);
        }

        // Rotate the eye's vertical offset (+25 model px above body pivot Y=20) by R_z(tiltZ) * R_x(tiltX)
        float cx = Mth.cos(tiltX);
        float sx = Mth.sin(tiltX);
        float cz = Mth.cos(tiltZ);
        float sz = Mth.sin(tiltZ);
        double mx = -25.0D * cx * sz;
        double my = 20.0D + dropY + 25.0D * cx * cz;
        double mz = 25.0D * sx;

        // Transform model-space (mx, mz) into world space via R_y(180° - yBodyRot)
        float bodyYawRad = Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot) * Mth.DEG_TO_RAD;
        double cb = Mth.cos(bodyYawRad);
        double sb = Mth.sin(bodyYawRad);
        double tiltWorldX = (-mx * cb + mz * sb) * MODEL_TO_WORLD;
        double tiltWorldZ = (-mx * sb - mz * cb) * MODEL_TO_WORLD;
        double eyeHeight = my * MODEL_TO_WORLD;

        float yawRad = getInterpolatedTurretYaw(partialTick) * Mth.DEG_TO_RAD;
        double fwdX = -Mth.sin(yawRad) * 1.16D;
        double fwdZ = Mth.cos(yawRad) * 1.16D;
        return new Vec3(x + tiltWorldX + fwdX, y + eyeHeight, z + tiltWorldZ + fwdZ);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (this.isDormant()) {
            return DORMANT_DIMENSIONS;
        }
        int legs = intactLegCount();
        if (legs == 0) {
            return COLLAPSED_DIMENSIONS;
        }
        if (legs <= 3) {
            return CRIPPLED_DIMENSIONS;
        }
        return super.getDimensions(pose);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        if (this.isDormant()) {
            return 3.82F;
        }
        int legs = intactLegCount();
        if (legs == 0) {
            return 3.60F;
        }
        if (legs <= 3) {
            return 4.25F;
        }
        return 5.20F;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key) || DATA_LEG_MASK.equals(key)) {
            this.refreshDimensions();
        }
    }

    // ------------------------------------------------------------------ spawning & boss bar

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        MobSpawnType reason,
        @Nullable SpawnGroupData spawnData,
        @Nullable CompoundTag dataTag
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        initLegHealth();
        this.entityData.set(DATA_LEG_MASK, ALL_LEGS_MASK);
        this.entityData.set(DATA_TURRET_YAW, this.getYRot());
        this.turretInitialized = true;
        updateSpeedForLegs();

        boolean spawnDormant = shouldSpawnDormant();
        if (reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.CHUNK_GENERATION) {
            setGuardianState(spawnDormant ? STATE_DORMANT : STATE_ACTIVE, 0);
            this.setPersistenceRequired();
            if (this.homeRuin == null) {
                this.homeRuin = this.blockPosition().immutable();
            }
            this.clearingSanitized = false;
        } else if (spawnDormant && reason == MobSpawnType.NATURAL) {
            setGuardianState(STATE_DORMANT, 0);
            this.clearingSanitized = true;
        } else {
            setGuardianState(STATE_ACTIVE, 0);
            this.clearingSanitized = true;
        }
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

    // ------------------------------------------------------------------ awakening, severable legs & weak points

    public void awaken(@Nullable LivingEntity waker) {
        if (!this.isDormant() || !this.isAlive()) {
            return;
        }
        setGuardianState(STATE_AWAKENING, 26);
        boolean allowBar = shouldShowBossBar();
        this.bossEvent.setVisible(allowBar);
        if (allowBar && this.level() instanceof ServerLevel sl) {
            KohgaHudManager.sendBossTitleCard(
                sl,
                this.getBoundingBox().inflate(48.0D),
                getBossTitleKey(),
                getBossSubtitleKey(),
                76,
                getBossTitleAccentRgb()
            );
        }
        if (waker != null && !(waker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(waker);
        }
        this.playSound(SoundRegistry.GUARDIAN_AWAKEN.get(), 1.85F, getAwakenSoundPitch());
        if (this.level() instanceof ServerLevel serverLevel) {
            spawnAwakenParticles(serverLevel);
        }
    }

    protected void spawnAwakenParticles(ServerLevel serverLevel) {
        serverLevel.sendParticles(
            ParticleTypes.ELECTRIC_SPARK,
            this.getX(),
            this.getY() + 3.2D,
            this.getZ(),
            36,
            1.9D,
            1.4D,
            1.9D,
            0.18D
        );
        serverLevel.sendParticles(
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            this.getX(),
            this.getY() + 0.6D,
            this.getZ(),
            28,
            2.2D,
            0.5D,
            2.2D,
            0.05D
        );
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || !this.isAlive()) {
            return false;
        }

        // Prevent own unreflected plasma blasts from damaging itself
        if (
            source.getDirectEntity() instanceof GuardianLaserEntity laser && !laser.isReflected()
                && laser.getOwner() == this
        ) {
            return false;
        }

        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        if (this.isDormant()) {
            awaken(attacker);
        }

        int state = getGuardianState();

        // 1. REFLECTED PERFECT-PARRY LASER -> iconic 3-parries = kill + eye stun!
        if (source.getDirectEntity() instanceof GuardianLaserEntity laser && laser.isReflected()) {
            float parryDamage = Math.max(amount, this.getMaxHealth() / 3.0F + 2.0F);
            boolean hurtOk = super.hurt(source, parryDamage);
            if (hurtOk) {
                if (this.level() instanceof ServerLevel serverLevel) {
                    Vec3 eye = getLaserEyePos(1.0F);
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION, eye.x, eye.y, eye.z, 2, 0.3D, 0.3D, 0.3D, 0.0D);
                    serverLevel.sendParticles(
                        ParticleTypes.ELECTRIC_SPARK,
                        eye.x,
                        eye.y,
                        eye.z,
                        32,
                        0.6D,
                        0.5D,
                        0.6D,
                        0.25D
                    );
                }
                if (attacker instanceof ServerPlayer sp) {
                    grantAdvancement(sp, PERFECT_PARRY_ADV);
                }
                if (this.isAlive()) {
                    triggerEyeStun(attacker, 36);
                }
            }
            return hurtOk;
        }

        // 2. ANCIENT ARROW -> BotW-accurate eye instant-kill / massive body burst!
        if (source.getDirectEntity() instanceof AncientArrowEntity ancientArrow) {
            boolean eyeShot = isEyeHit(ancientArrow);
            float ancientDamage = eyeShot
                ? Math.max(9999.0F, this.getMaxHealth() * 10.0F)
                : Math.max(amount * 3.0F, this.getMaxHealth() / 3.0F);
            boolean hurtOk = super.hurt(source, ancientDamage);
            if (hurtOk && this.level() instanceof ServerLevel serverLevel) {
                Vec3 hitPos = eyeShot ? getLaserEyePos(1.0F) : this.position().add(0.0D, 3.2D, 0.0D);
                serverLevel.sendParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    hitPos.x,
                    hitPos.y,
                    hitPos.z,
                    36,
                    0.7D,
                    0.7D,
                    0.7D,
                    0.16D
                );
                serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    hitPos.x,
                    hitPos.y,
                    hitPos.z,
                    24,
                    0.6D,
                    0.6D,
                    0.6D,
                    0.14D
                );
                serverLevel.playSound(
                    null,
                    hitPos.x,
                    hitPos.y,
                    hitPos.z,
                    SoundRegistry.ANCIENT_ARROW_HIT.get(),
                    SoundSource.PLAYERS,
                    1.4F,
                    eyeShot ? 1.15F : 0.95F
                );
                if (eyeShot && attacker instanceof Player player) {
                    player.displayClientMessage(
                        Component.translatable("message.hyrule_terrors.guardian_eye_vaporized")
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                        true
                    );
                }
            }
            if (hurtOk && this.isAlive()) {
                triggerEyeStun(attacker, 34);
            }
            return hurtOk;
        }

        // 3. STANDARD PROJECTILE EYE CRIT (Arrow, Trident, Master Sword Beam)
        if (
            state != STATE_DORMANT
                && state != STATE_AWAKENING
                && state != STATE_EYE_STUN
                && state != STATE_DEAD
                && this.eyeStunCooldown <= 0
                && source.getDirectEntity() instanceof Projectile proj
                && isEyeHit(proj)
        ) {
            amount *= 2.0F;
            boolean hurtOk = super.hurt(source, amount);
            if (hurtOk && this.isAlive()) {
                triggerEyeStun(attacker, 34);
            }
            return hurtOk;
        }

        // 4. MELEE LEG-SEVERING SYSTEM!
        // Close-range melee strikes from grounded attackers damage the closest intact spider leg!
        int severedLegIdx = -1;
        if (
            attacker != null
                && !(source.getDirectEntity() instanceof Projectile)
                && intactLegCount() > 0
                && state != STATE_DEAD
        ) {
            int nearestLeg = findClosestIntactLeg(attacker);
            if (nearestLeg >= 0) {
                float legDmg = amount;
                ItemStack weapon = attacker.getMainHandItem();
                if (weapon.getItem() instanceof MasterSword) {
                    legDmg *= 1.65F;
                }
                this.legHealth[nearestLeg] -= legDmg;
                if (this.legHealth[nearestLeg] <= 0.0F) {
                    severedLegIdx = nearestLeg;
                }
            }
        }

        boolean hurtOk = super.hurt(source, amount);
        if (hurtOk && severedLegIdx >= 0 && this.isAlive()) {
            severLeg(severedLegIdx, attacker);
        }
        return hurtOk;
    }

    private boolean isEyeHit(Projectile proj) {
        Vec3 eyePos = getLaserEyePos(1.0F);
        if (proj.getY() < eyePos.y - 1.15D) {
            return false;
        }
        float yawRad = getTurretYaw() * Mth.DEG_TO_RAD;
        Vec3 turretDir = new Vec3(-Mth.sin(yawRad), 0.0D, Mth.cos(yawRad));
        Vec3 toProj = new Vec3(proj.getX() - this.getX(), 0.0D, proj.getZ() - this.getZ());
        if (toProj.lengthSqr() < 1.0E-4D) {
            return true;
        }
        return turretDir.dot(toProj.normalize()) > 0.20D;
    }

    private int findClosestIntactLeg(LivingEntity attacker) {
        int mask = getLegMask();
        if ((mask & ALL_LEGS_MASK) == 0) {
            return -1;
        }
        double dx = attacker.getX() - this.getX();
        double dz = attacker.getZ() - this.getZ();
        float worldAngleToAttacker = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
        float relAngle = Mth.wrapDegrees(worldAngleToAttacker - this.yBodyRot);

        int bestIdx = -1;
        float bestDiff = Float.MAX_VALUE;
        for (int i = 0; i < 6; i++) {
            if ((mask & (1 << i)) == 0) {
                continue;
            }
            // LEG_ANGLES_DEG is in Bedrock yaw (+30 = front-right), which maps symmetrically around body forward
            float diff = Math.abs(Mth.wrapDegrees(relAngle - LEG_ANGLES_DEG[i]));
            if (diff < bestDiff) {
                bestDiff = diff;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private void severLeg(int legIndex, @Nullable LivingEntity attacker) {
        int mask = getLegMask() & ~(1 << legIndex);
        this.entityData.set(DATA_LEG_MASK, mask);
        this.legHealth[legIndex] = 0.0F;
        updateSpeedForLegs();
        this.refreshDimensions();

        int left = intactLegCount();
        float[] targetPose = new float[5];
        computeTargetCollapsePose(targetPose, legIndex);
        double dropWorld = targetPose[0] * MODEL_TO_WORLD;

        // Compute world position of the severed hip socket for particles & bonus part drops
        float worldYawRad = (this.yBodyRot + LEG_ANGLES_DEG[legIndex]) * Mth.DEG_TO_RAD;
        double sx = this.getX() - Mth.sin(worldYawRad) * 1.90D;
        double sy = Math.max(this.getY() + 0.45D, this.getY() + 2.05D + dropWorld);
        double sz = this.getZ() + Mth.cos(worldYawRad) * 1.90D;

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(
                null,
                sx,
                sy,
                sz,
                SoundRegistry.GUARDIAN_LEG_BREAK.get(),
                SoundSource.HOSTILE,
                1.45F,
                0.92F + this.random.nextFloat() * 0.16F
            );
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, sx, sy, sz, 1, 0.15D, 0.15D, 0.15D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, sx, sy, sz, 24, 0.45D, 0.35D, 0.45D, 0.22D);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, sx, sy, sz, 10, 0.35D, 0.25D, 0.35D, 0.05D);

            // Heavy metallic slam & ground dust when losing half its legs or collapsing completely!
            if (left == 0 || left == 3) {
                BlockState ground = this.level().getBlockState(this.blockPosition().below());
                if (ground.isAir()) {
                    ground = Blocks.DIRT.defaultBlockState();
                }
                BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
                int count = left == 0 ? 44 : 20;
                double spread = left == 0 ? 2.4D : 1.5D;
                serverLevel.sendParticles(dust, this.getX(), this.getY() + 0.3D, this.getZ(), count, spread, 0.25D, spread, 0.18D);
                serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.getX(),
                    this.getY() + 0.25D,
                    this.getZ(),
                    left == 0 ? 22 : 10,
                    spread * 0.85D,
                    0.2D,
                    spread * 0.85D,
                    0.04D
                );
                if (left == 0) {
                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.IRON_GOLEM_DEATH,
                        SoundSource.HOSTILE,
                        1.45F,
                        0.62F
                    );
                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.GENERIC_EXPLODE,
                        SoundSource.HOSTILE,
                        0.7F,
                        0.55F
                    );
                } else {
                    serverLevel.playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.IRON_GOLEM_HURT,
                        SoundSource.HOSTILE,
                        1.35F,
                        0.55F
                    );
                }
            }

            // Drop 1-2 bonus Ancient Screws / Springs right from the severed leg (true to BotW!)
            int drops = 1 + (this.random.nextFloat() < 0.45F ? 1 : 0);
            for (int d = 0; d < drops; d++) {
                ItemStack part = new ItemStack(
                    this.random.nextFloat() < 0.62F
                        ? ItemRegistry.ANCIENT_SCREW.get()
                        : ItemRegistry.ANCIENT_SPRING.get()
                );
                ItemEntity itemEntity = new ItemEntity(serverLevel, sx, sy, sz, part);
                itemEntity.setDeltaMovement(
                    (this.random.nextDouble() - 0.5D) * 0.3D,
                    0.26D,
                    (this.random.nextDouble() - 0.5D) * 0.3D
                );
                serverLevel.addFreshEntity(itemEntity);
            }
        }

        // Severing a leg interrupts any active laser charge and staggers the Guardian!
        if (getGuardianState() != STATE_EYE_STUN && getGuardianState() != STATE_DEAD) {
            clearLockOn();
            setGuardianState(STATE_EYE_STUN, 22);
        }
        if (attacker instanceof Player player) {
            player.displayClientMessage(
                left > 0
                    ? Component.translatable("message.hyrule_terrors.guardian_leg_severed", left)
                        .withStyle(ChatFormatting.GOLD)
                    : Component.translatable("message.hyrule_terrors.guardian_immobilized")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                true
            );
        }
    }

    private void updateSpeedForLegs() {
        AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr == null) {
            return;
        }
        double base = getConfiguredBaseSpeed();
        int legs = intactLegCount();
        double mult = switch (legs) {
            case 6 -> 1.00D;
            case 5 -> 0.86D;
            case 4 -> 0.72D;
            case 3 -> 0.56D;
            case 2 -> 0.38D;
            case 1 -> 0.20D;
            default -> 0.00D;
        };
        speedAttr.setBaseValue(base * mult);
    }

    public void triggerEyeStun(@Nullable LivingEntity attacker, int durationTicks) {
        this.getNavigation().stop();
        clearLockOn();
        setGuardianState(STATE_EYE_STUN, durationTicks);
        this.eyeStunCooldown = 60;
        if (attacker != null && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(attacker);
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 eyePos = getLaserEyePos(1.0F);
            serverLevel.sendParticles(ParticleTypes.CRIT, eyePos.x, eyePos.y, eyePos.z, 22, 0.45D, 0.4D, 0.45D, 0.22D);
            serverLevel.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                eyePos.x,
                eyePos.y,
                eyePos.z,
                18,
                0.5D,
                0.4D,
                0.5D,
                0.18D
            );
            serverLevel.playSound(
                null,
                eyePos.x,
                eyePos.y,
                eyePos.z,
                SoundRegistry.HINOX_EYE_CRIT.get(),
                SoundSource.PLAYERS,
                1.2F,
                1.18F
            );
        }
    }

    private static void grantAdvancement(ServerPlayer player, ResourceLocation advId) {
        if (player.getServer() == null) {
            return;
        }
        Advancement adv = player.getServer().getAdvancements().getAdvancement(advId);
        if (adv != null) {
            for (String criterion : player.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                player.getAdvancements().award(adv, criterion);
            }
        }
    }

    // ------------------------------------------------------------------ tick & client animations

    @Override
    public void tick() {
        super.tick();
        this.moveAnalysis.update();

        if (this.level().isClientSide) {
            if (!clientYawInit) {
                clientTurretYaw = getTurretYaw();
                clientTurretYawO = clientTurretYaw;
                clientYawInit = true;
            } else {
                clientTurretYawO = clientTurretYaw;
                clientTurretYaw = Mth.rotLerp(0.45F, clientTurretYaw, getTurretYaw());
            }

            int curMask = getLegMask() & ALL_LEGS_MASK;
            int newlySevered = clientPrevLegMask & ~curMask;
            if (newlySevered != 0) {
                clientLastSeveredLeg = Integer.numberOfTrailingZeros(newlySevered);
            }
            clientPrevLegMask = curMask;

            computeTargetCollapsePose(collapseScratch, clientLastSeveredLeg);
            if (!clientCollapseInit) {
                clientBodyDrop = collapseScratch[0];
                clientBodyDropO = clientBodyDrop;
                clientTiltX = collapseScratch[1];
                clientTiltXO = clientTiltX;
                clientTiltZ = collapseScratch[2];
                clientTiltZO = clientTiltZ;
                clientCollapseInit = true;
            } else {
                clientBodyDropO = clientBodyDrop;
                clientTiltXO = clientTiltX;
                clientTiltZO = clientTiltZ;
                clientBodyDrop = Mth.lerp(0.28F, clientBodyDrop, collapseScratch[0]);
                clientTiltX = Mth.lerp(0.28F, clientTiltX, collapseScratch[1]);
                clientTiltZ = Mth.lerp(0.28F, clientTiltZ, collapseScratch[2]);
            }

            updateClientAnimation();
            spawnClientAmbientParticles();
        }
    }

    private void updateClientAnimation() {
        int state = getGuardianState();
        int seq = this.entityData.get(DATA_ACTION_SEQ);

        if (state == STATE_ACTIVE || (state == STATE_TARGET_LOCK && getLockProgress() < 0.72F)) {
            boolean moving = this.moveAnalysis.isMovingHorizontally() && this.onGround() && intactLegCount() > 0;
            if (state != lastAnimState || seq != lastActionSeq || moving != lastMoving) {
                if (moving) {
                    animationDispatcher.walk();
                } else if (state == STATE_TARGET_LOCK) {
                    animationDispatcher.targetLock();
                } else {
                    animationDispatcher.idle();
                }
                lastAnimState = state;
                lastActionSeq = seq;
                lastMoving = moving;
            }
            return;
        }

        if (state != lastAnimState || seq != lastActionSeq || (state == STATE_TARGET_LOCK && lastMoving)) {
            switch (state) {
                case STATE_DORMANT -> animationDispatcher.dormant();
                case STATE_AWAKENING -> animationDispatcher.awaken();
                case STATE_TARGET_LOCK -> animationDispatcher.targetLock();
                case STATE_LASER_FIRE -> animationDispatcher.laserFire();
                case STATE_EYE_STUN -> animationDispatcher.eyeStun();
                case STATE_DEAD -> animationDispatcher.death();
                default -> animationDispatcher.idle();
            }
            lastAnimState = state;
            lastActionSeq = seq;
            lastMoving = false;
        }
    }

    protected double getClientBodyDropWorld() {
        return this.clientBodyDrop * MODEL_TO_WORLD;
    }

    protected void spawnClientAmbientParticles() {
        // Sparking smoke on severed leg stumps!
        int missing = (~getLegMask()) & ALL_LEGS_MASK;
        if (missing != 0 && this.tickCount % 6 == 0) {
            for (int i = 0; i < 6; i++) {
                if ((missing & (1 << i)) != 0 && this.random.nextFloat() < 0.45F) {
                    float yawRad = (this.yBodyRot + LEG_ANGLES_DEG[i]) * Mth.DEG_TO_RAD;
                    double sx = this.getX() - Mth.sin(yawRad) * 1.80D;
                    double sy = Math.max(this.getY() + 0.35D, this.getY() + 2.05D + clientBodyDrop * MODEL_TO_WORLD);
                    double sz = this.getZ() + Mth.cos(yawRad) * 1.80D;
                    this.level().addParticle(ParticleTypes.SMOKE, sx, sy, sz, 0.0D, 0.04D, 0.0D);
                    if (this.random.nextFloat() < 0.35F) {
                        this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, sx, sy, sz, 0.0D, 0.08D, 0.0D);
                    }
                }
            }
        }
        // Charge sparks around the cyclops eye as lock approaches 100%!
        if (getGuardianState() == STATE_TARGET_LOCK && getLockProgress() > 0.35F && this.tickCount % 2 == 0) {
            Vec3 eye = getLaserEyePos(1.0F);
            this.level()
                .addParticle(
                    getLockProgress() > 0.78F ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ELECTRIC_SPARK,
                    eye.x + (this.random.nextDouble() - 0.5D) * 0.80D,
                    eye.y + (this.random.nextDouble() - 0.5D) * 0.80D,
                    eye.z + (this.random.nextDouble() - 0.5D) * 0.80D,
                    0.0D,
                    0.02D,
                    0.0D
                );
        }
    }

    // ------------------------------------------------------------------ server AI & laser firing

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (!legsInitialized) {
            initLegHealth();
        }
        if (!turretInitialized) {
            this.entityData.set(DATA_TURRET_YAW, this.yBodyRot);
            this.turretInitialized = true;
        }
        if (!this.clearingSanitized && this.isPersistenceRequired() && this.level() instanceof ServerLevel sl) {
            this.clearingSanitized = true;
            BlockPos center = this.homeRuin != null ? this.homeRuin : this.blockPosition();
            if (this.isDormant() || this.blockPosition().closerThan(center, 5.0D)) {
                sanitizeHomeClearing(sl, center);
            }
        }

        boolean allowBar = shouldShowBossBar();
        boolean showBar = allowBar && this.isAlive() && !this.isDormant();
        this.bossEvent.setVisible(showBar);
        this.bossEvent.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (laserCooldown > 0)
            laserCooldown--;
        if (eyeStunCooldown > 0)
            eyeStunCooldown--;
        if (lockBeepCooldown > 0)
            lockBeepCooldown--;

        int state = getGuardianState();
        if (state == STATE_DEAD || !this.isAlive()) {
            return;
        }
        if (state == STATE_DORMANT) {
            tickDormant();
            return;
        }
        if (state == STATE_AWAKENING || state == STATE_LASER_FIRE || state == STATE_EYE_STUN) {
            tickTimedState(state);
            return;
        }

        // Smooth turret radar scan when idle without a target
        if (this.getTarget() == null || !this.getTarget().isAlive()) {
            clearLockOn();
            if (state == STATE_TARGET_LOCK) {
                setGuardianState(STATE_ACTIVE, 0);
            }
            scanPhaseTicks++;
            float desiredYaw = this.yBodyRot + Mth.sin(scanPhaseTicks * 0.04F) * 42.0F;
            setTurretYawSmooth(desiredYaw, 5.0F);
        }
    }

    private void tickDormant() {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
        if (this.tickCount % 6 != 0) {
            return;
        }
        List<Player> players = this.level()
            .getEntitiesOfClass(
                Player.class,
                this.getBoundingBox().inflate(16.0D),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
        for (Player player : players) {
            double distSq = this.distanceToSqr(player);
            boolean silenced = StealthArmorItem.isSilenced(player);
            double triggerRange = silenced ? 5.5D : (player.isCrouching() ? 10.5D : 15.5D);
            if (distSq <= triggerRange * triggerRange && hasClearLaserLine(player)) {
                awaken(player);
                break;
            }
        }
    }

    private void tickTimedState(int state) {
        this.getNavigation().stop();
        if (this.level().getGameTime() <= this.actionStartTick) {
            return;
        }
        actionTicks++;

        switch (state) {
            case STATE_AWAKENING -> {
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive()) {
                    aimTurretAt(target, 12.0F);
                }
            }
            case STATE_LASER_FIRE -> {
                if (!firedInCurrentAction && actionTicks >= 1) {
                    firedInCurrentAction = true;
                    firePlasmaLaser();
                }
            }
            case STATE_EYE_STUN -> {
                if (actionTicks % 8 == 0 && this.level() instanceof ServerLevel sl) {
                    Vec3 eye = getLaserEyePos(1.0F);
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, eye.x, eye.y, eye.z, 6, 0.35D, 0.3D, 0.35D, 0.12D);
                }
            }
            default -> {}
        }

        if (actionTicks >= actionDuration) {
            setGuardianState(STATE_ACTIVE, 0);
        }
    }

    private void setTurretYawSmooth(float desiredYaw, float maxStepDeg) {
        float current = getTurretYaw();
        float next = Mth.approachDegrees(current, desiredYaw, maxStepDeg);
        this.entityData.set(DATA_TURRET_YAW, next);
        this.yHeadRot = next;
    }

    private void aimTurretAt(LivingEntity target, float maxStepDeg) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        if (dx * dx + dz * dz > 1.0E-4D) {
            float desiredYaw = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
            setTurretYawSmooth(desiredYaw, maxStepDeg);
        }
    }

    public boolean hasClearLaserLine(LivingEntity target) {
        Vec3 from = getLaserEyePos(1.0F);
        Vec3 to = target.getBoundingBox().getCenter();
        HitResult hit = this.level()
            .clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS;
    }

    private void firePlasmaLaser() {
        LivingEntity target = this.getTarget();
        Vec3 eye = getLaserEyePos(1.0F);
        Vec3 aimPoint;
        if (target != null && target.isAlive()) {
            aimPoint = target.getBoundingBox().getCenter();
        } else if (this.lockedAimPoint != null) {
            aimPoint = this.lockedAimPoint;
        } else {
            float yawRad = getTurretYaw() * Mth.DEG_TO_RAD;
            aimPoint = eye.add(-Mth.sin(yawRad) * 16.0D, -0.3D, Mth.cos(yawRad) * 16.0D);
        }

        Vec3 dir = aimPoint.subtract(eye);
        if (dir.lengthSqr() < 1.0E-4D) {
            dir = this.getLookAngle();
        }
        dir = dir.normalize();

        GuardianLaserEntity laser = new GuardianLaserEntity(this.level(), this, eye);
        laser.setMalice(isMaliceVariant());
        float speed = getConfiguredLaserSpeed();
        laser.shoot(dir.x, dir.y, dir.z, speed, 0.0F);
        this.level().addFreshEntity(laser);

        this.playSound(
            SoundRegistry.GUARDIAN_LASER.get(),
            2.2F,
            getLaserSoundPitch() + this.random.nextFloat() * 0.08F
        );
        if (this.level() instanceof ServerLevel serverLevel) {
            spawnLaserMuzzleParticles(serverLevel, eye);
        }

        clearLockOn();
        this.laserCooldown = getConfiguredLaserCooldown();
    }

    protected void spawnLaserMuzzleParticles(ServerLevel serverLevel, Vec3 eye) {
        serverLevel.sendParticles(
            ParticleTypes.SOUL_FIRE_FLAME,
            eye.x,
            eye.y,
            eye.z,
            28,
            0.45D,
            0.45D,
            0.45D,
            0.16D
        );
        serverLevel.sendParticles(ParticleTypes.FLASH, eye.x, eye.y, eye.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    // ------------------------------------------------------------------ death & persistence

    @Override
    public void die(DamageSource cause) {
        clearLockOn();
        setGuardianState(STATE_DEAD, 28);
        this.bossEvent.setVisible(false);
        this.playSound(SoundRegistry.GUARDIAN_LEG_BREAK.get(), 1.8F, 0.72F);
        super.die(cause);
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.level() instanceof ServerLevel sl && this.deathTime <= 24 && this.deathTime % 4 == 0) {
            sl.sendParticles(
                isMaliceVariant() ? ParticleTypes.FLAME : ParticleTypes.ELECTRIC_SPARK,
                this.getX(),
                this.getY() + 3.2D,
                this.getZ(),
                16,
                1.6D,
                1.4D,
                1.6D,
                0.24D
            );
            if (isMaliceVariant()) {
                sl.sendParticles(
                    ParticleTypes.LAVA,
                    this.getX(),
                    this.getY() + 2.8D,
                    this.getZ(),
                    8,
                    1.2D,
                    1.0D,
                    1.2D,
                    0.12D
                );
            }
            sl.sendParticles(
                ParticleTypes.LARGE_SMOKE,
                this.getX(),
                this.getY() + 2.7D,
                this.getZ(),
                10,
                1.5D,
                1.1D,
                1.5D,
                0.06D
            );
        }
        if (this.deathTime >= 28 && !this.level().isClientSide() && !this.isRemoved()) {
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(
                    ParticleTypes.EXPLOSION_EMITTER,
                    this.getX(),
                    this.getY() + 2.7D,
                    this.getZ(),
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
                );
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.GENERIC_EXPLODE,
                    SoundSource.HOSTILE,
                    1.6F,
                    0.85F
                );
            }
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GuardianState", getGuardianState());
        tag.putInt("LegMask", getLegMask());
        tag.putFloat("TurretYaw", getTurretYaw());
        tag.putBoolean("ClearingSanitized", this.clearingSanitized);
        for (int i = 0; i < 6; i++) {
            tag.putFloat("LegHp_" + i, this.legHealth[i]);
        }
        if (this.homeRuin != null) {
            tag.putInt("HomeX", this.homeRuin.getX());
            tag.putInt("HomeY", this.homeRuin.getY());
            tag.putInt("HomeZ", this.homeRuin.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("LegMask")) {
            this.entityData.set(DATA_LEG_MASK, tag.getInt("LegMask") & ALL_LEGS_MASK);
        }
        if (tag.contains("TurretYaw")) {
            this.entityData.set(DATA_TURRET_YAW, tag.getFloat("TurretYaw"));
            this.turretInitialized = true;
        }
        for (int i = 0; i < 6; i++) {
            if (tag.contains("LegHp_" + i)) {
                this.legHealth[i] = tag.getFloat("LegHp_" + i);
            }
        }
        this.legsInitialized = true;
        updateSpeedForLegs();

        if (tag.contains("GuardianState")) {
            int saved = tag.getInt("GuardianState");
            this.entityData.set(DATA_STATE, saved == STATE_DORMANT ? STATE_DORMANT : STATE_ACTIVE);
        }
        this.clearingSanitized = tag.getBoolean("ClearingSanitized");
        if (tag.contains("HomeX")) {
            this.homeRuin = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        } else if (this.isPersistenceRequired() && this.homeRuin == null) {
            this.homeRuin = this.blockPosition().immutable();
        }
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (intactLegCount() > 0) {
            this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.75F, 1.15F + this.random.nextFloat() * 0.12F);
        }
    }

    // ------------------------------------------------------------------ BotW Combat & Kiting AI Goal

    private static final class GuardianCombatGoal extends Goal {

        private final GuardianStalker guardian;

        private int repathTicks;

        private int strafeDir = 1;

        GuardianCombatGoal(GuardianStalker guardian) {
            this.guardian = guardian;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            int st = guardian.getGuardianState();
            if (st != STATE_ACTIVE && st != STATE_TARGET_LOCK) {
                return false;
            }
            LivingEntity target = guardian.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void stop() {
            guardian.getNavigation().stop();
            guardian.clearLockOn();
            if (guardian.getGuardianState() == STATE_TARGET_LOCK) {
                guardian.setGuardianState(STATE_ACTIVE, 0);
            }
        }

        @Override
        public void tick() {
            LivingEntity target = guardian.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }

            double dist = guardian.distanceTo(target);
            boolean hasLos = guardian.hasClearLaserLine(target) && dist <= 44.0D;

            // 1. Independent 360-degree turret tracking (snaps swiftly onto target!)
            guardian.aimTurretAt(target, 20.0F);
            guardian.getLookControl().setLookAt(target, 24.0F, 24.0F);

            // 2. Optimal BotW Stalker spacing (maintains 10..22 block firing range when legs remain!)
            if (guardian.intactLegCount() > 0) {
                boolean bracedFinalLock = guardian.getGuardianState() == STATE_TARGET_LOCK
                    && guardian.getLockProgress() >= 0.72F;

                if (bracedFinalLock) {
                    guardian.getNavigation().stop();
                } else if (!hasLos || dist > 22.0D) {
                    if (--repathTicks <= 0) {
                        repathTicks = 10;
                        guardian.getNavigation().moveTo(target, 1.12D);
                    }
                } else if (dist < 9.5D) {
                    // Back away from melee range like a BotW Guardian Stalker!
                    if (--repathTicks <= 0) {
                        repathTicks = 8;
                        Vec3 away = guardian.position().subtract(target.position());
                        away = new Vec3(away.x, 0.0D, away.z);
                        if (away.lengthSqr() > 1.0E-4D) {
                            away = away.normalize();
                            Vec3 perp = new Vec3(-away.z * strafeDir, 0.0D, away.x * strafeDir);
                            Vec3 retreat = guardian.position().add(away.scale(7.5D)).add(perp.scale(3.5D));
                            guardian.getNavigation().moveTo(retreat.x, retreat.y, retreat.z, 1.00D);
                        }
                        if (guardian.random.nextFloat() < 0.25F) {
                            strafeDir = -strafeDir;
                        }
                    }
                } else {
                    // Ideal firing ring: slow menacing stalk or stand firm
                    guardian.getNavigation().stop();
                }
            } else {
                guardian.getNavigation().stop();
            }

            // 3. Stage-1 Laser Lock-On State Machine
            if (guardian.laserCooldown > 0) {
                return;
            }

            int lockTicks = guardian.getLockTicks();
            int maxLock = guardian.getMaxLockTicks();

            if (hasLos) {
                if (guardian.getGuardianState() != STATE_TARGET_LOCK) {
                    guardian.setGuardianState(STATE_TARGET_LOCK, 0);
                }
                lockTicks++;
                guardian.entityData.set(DATA_LOCK_TICKS, lockTicks);
                guardian.entityData.set(DATA_TARGET_ID, target.getId());
                guardian.lockedAimPoint = target.getBoundingBox().getCenter();

                // Accelerating BotW-style radar lock chirps!
                float prog = lockTicks / (float) maxLock;
                if (guardian.lockBeepCooldown <= 0) {
                    float pitch;
                    int interval;
                    if (prog < 0.35F) {
                        interval = 5;
                        pitch = 0.96F + prog * 0.55F;
                    } else if (prog < 0.70F) {
                        interval = 3;
                        pitch = 1.22F + (prog - 0.35F) * 1.15F;
                    } else {
                        interval = 2;
                        pitch = 1.65F + (prog - 0.70F) * 1.10F;
                    }
                    guardian.playSound(
                        SoundRegistry.GUARDIAN_LOCK.get(),
                        1.45F,
                        pitch * guardian.getLockBeepPitchScale()
                    );
                    guardian.lockBeepCooldown = interval;
                }

                // Lock complete -> FIRE!
                if (lockTicks >= maxLock) {
                    guardian.setGuardianState(STATE_LASER_FIRE, 12);
                }
            } else if (lockTicks > 0) {
                // Target broke line of sight behind blocks -> lock decays swiftly!
                lockTicks = Math.max(0, lockTicks - 3);
                guardian.entityData.set(DATA_LOCK_TICKS, lockTicks);
                if (lockTicks == 0) {
                    guardian.clearLockOn();
                    if (guardian.getGuardianState() == STATE_TARGET_LOCK) {
                        guardian.setGuardianState(STATE_ACTIVE, 0);
                    }
                }
            }
        }
    }
}
