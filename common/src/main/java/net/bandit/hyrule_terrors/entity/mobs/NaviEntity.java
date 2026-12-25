package net.bandit.hyrule_terrors.entity.mobs;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.GreatFairyFountainBlock;
import net.bandit.hyrule_terrors.block.KorokCampMarkerBlock;
import net.bandit.hyrule_terrors.block.KorokFlowerBudBlock;
import net.bandit.hyrule_terrors.block.KorokLeafPileBlock;
import net.bandit.hyrule_terrors.block.KorokPinwheelStumpBlock;
import net.bandit.hyrule_terrors.helper.FairyAnimationDispatcher;
import net.bandit.hyrule_terrors.item.item.MasterSword;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Navi — nostalgic floating blue Fairy companion inspired by classic Zelda fairies.
 * <ul>
 * <li>Orbits smoothly beside her bonded player's shoulder without blocking clicks, swings, or movement.</li>
 * <li>Shifts aura color dynamically: <b>Blue</b> (idle), <b>Green</b> (nearby hidden Korok puzzle or Great Fairy
 * Fountain), <b>Yellow</b> (hostile monsters nearby), and <b>Crimson-Rose</b> (Boss nearby).</li>
 * <li>Zips directly over inspected mobs, bosses, or blocks when the player presses the Ask Navi keybind!</li>
 * </ul>
 */
public class NaviEntity extends PathfinderMob {

    public static final int MOOD_IDLE = 0;

    public static final int MOOD_DISCOVERY = 1;

    public static final int MOOD_HOSTILE = 2;

    public static final int MOOD_BOSS = 3;

    private static final EntityDataAccessor<Integer> DATA_MOOD = SynchedEntityData.defineId(
        NaviEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID = SynchedEntityData.defineId(
        NaviEntity.class,
        EntityDataSerializers.OPTIONAL_UUID
    );

    public final FairyAnimationDispatcher animationDispatcher;

    @Nullable
    private Vec3 focusTargetPos;

    private int focusTicks;

    private int focusMood = MOOD_IDLE;

    private int missingOwnerTicks;

    private boolean startedClientAnim;

    public NaviEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.xpReward = 0;
        this.animationDispatcher = new FairyAnimationDispatcher(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.3D)
            .add(Attributes.FLYING_SPEED, 0.45D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_MOOD, MOOD_IDLE);
        this.entityData.define(DATA_OWNER_UUID, Optional.empty());
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 0.28F;
    }

    public int getMood() {
        return this.entityData.get(DATA_MOOD);
    }

    public void setMood(int mood) {
        this.entityData.set(DATA_MOOD, Mth.clamp(mood, MOOD_IDLE, MOOD_BOSS));
    }

    @Nullable
    public UUID getOwnerUuid() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(uuid));
    }

    public FairyVariant getMoodVariant() {
        return switch (getMood()) {
            case MOOD_DISCOVERY -> FairyVariant.GREEN;
            case MOOD_HOSTILE -> FairyVariant.YELLOW;
            case MOOD_BOSS -> FairyVariant.PINK;
            default -> FairyVariant.BLUE;
        };
    }

    public int getMoodAccentRgb() {
        return moodAccentRgb(getMood());
    }

    public static int moodAccentRgb(int mood) {
        return switch (mood) {
            case MOOD_DISCOVERY -> 0x4DF07A;
            case MOOD_HOSTILE -> 0xFFD84A;
            case MOOD_BOSS -> 0xFF4262;
            default -> 0x4DE1FF;
        };
    }

    /** Temporarily sends Navi zipping over an inspected entity or nearby discovery! */
    public void focusOn(Vec3 worldPos, int mood, int durationTicks) {
        this.focusTargetPos = worldPos;
        this.focusMood = mood;
        this.focusTicks = Math.max(20, durationTicks);
        setMood(mood);
    }

    @Nullable
    public Player getOwnerPlayer() {
        UUID id = getOwnerUuid();
        if (id == null) {
            return null;
        }
        return this.level().getPlayerByUUID(id);
    }

    @Override
    protected void registerGoals() {
        // Pure custom shoulder-orbit & focus flight AI in aiStep(); no vanilla pathing needed!
    }

    @Override
    public boolean isPickable() {
        // Never block crosshair clicks, chest opening, or sword swings while floating by the player!
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {}

    @Override
    protected void pushEntities() {}

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void tick() {
        this.noPhysics = true;
        super.tick();
        if (this.level().isClientSide) {
            if (!this.startedClientAnim) {
                this.startedClientAnim = true;
                this.animationDispatcher.flutter();
            }
            spawnClientSparkles();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }

        UUID ownerId = getOwnerUuid();
        if (ownerId == null) {
            Player nearest = sl.getNearestPlayer(this, 8.0D);
            if (nearest instanceof ServerPlayer sp && NaviManager.findActiveNavi(sp) == null) {
                NaviManager.adoptOrphanNavi(sp, this);
                ownerId = getOwnerUuid();
            }
            if (ownerId == null) {
                // Hover gently in place when spawned via command without a nearby player
                this.setDeltaMovement(0.0D, Math.sin(this.tickCount * 0.14D) * 0.015D, 0.0D);
                return;
            }
        }
        ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(ownerId);
        if (owner == null || owner.isRemoved() || !owner.isAlive() || owner.level() != sl) {
            this.missingOwnerTicks++;
            if (this.missingOwnerTicks > 40) {
                this.discard();
            }
            return;
        }
        this.missingOwnerTicks = 0;

        // Keep strictly one active Navi per owner!
        if (!NaviManager.isPrimaryNavi(ownerId, this.getUUID())) {
            this.discard();
            return;
        }

        // Update focus timer & periodic environmental mood radar
        if (this.focusTicks > 0) {
            this.focusTicks--;
            setMood(this.focusMood);
            if (this.focusTicks == 0) {
                this.focusTargetPos = null;
            }
        } else if (this.tickCount % 10 == 0) {
            updateRadarMood(sl, owner);
        }

        // Compute smooth target hover position (darting to focus target OR cozy right-shoulder orbit!)
        Vec3 desired = computeDesiredPosition(owner);
        double distSq = this.position().distanceToSqr(desired);
        if (distSq > 26.0D * 26.0D) {
            this.setPos(desired.x, desired.y, desired.z);
            this.setDeltaMovement(Vec3.ZERO);
            sl.sendParticles(
                ParticleTypes.END_ROD,
                desired.x,
                desired.y + 0.15D,
                desired.z,
                8,
                0.2D,
                0.2D,
                0.2D,
                0.03D
            );
        } else {
            double lerpFactor = this.focusTicks > 0 ? 0.28D : 0.18D;
            Vec3 next = this.position().lerp(desired, lerpFactor);
            Vec3 delta = next.subtract(this.position());
            this.setDeltaMovement(delta);
            this.setPos(next.x, next.y, next.z);

            // Smoothly face movement direction or owner's gaze
            double horizSq = delta.x * delta.x + delta.z * delta.z;
            float targetYaw = horizSq > 0.0025D
                ? (float) (Mth.atan2(delta.z, delta.x) * (180.0D / Math.PI)) - 90.0F
                : owner.getYRot();
            float yaw = Mth.approachDegrees(this.getYRot(), targetYaw, 18.0F);
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
        }
    }

    private Vec3 computeDesiredPosition(ServerPlayer owner) {
        double time = this.tickCount * 0.12D;
        if (this.focusTicks > 0 && this.focusTargetPos != null) {
            double swirlX = Math.cos(time * 2.1D) * 0.42D;
            double swirlZ = Math.sin(time * 2.1D) * 0.42D;
            double bobY = Math.sin(time * 2.6D) * 0.14D;
            return this.focusTargetPos.add(swirlX, bobY, swirlZ);
        }
        float yawRad = owner.getYRot() * Mth.DEG_TO_RAD;
        double forwardX = -Mth.sin(yawRad);
        double forwardZ = Mth.cos(yawRad);
        // Right vector relative to player facing
        double rightX = -forwardZ;
        double rightZ = forwardX;
        double bobY = Math.sin(time) * 0.13D;
        double swaySide = Math.cos(time * 0.7D) * 0.12D;
        // Hover slightly behind and over the right shoulder so she never crowds the center crosshair!
        double tx = owner.getX() + rightX * (0.78D + swaySide) - forwardX * 0.35D;
        double ty = owner.getY() + owner.getEyeHeight() + 0.28D + bobY;
        double tz = owner.getZ() + rightZ * (0.78D + swaySide) - forwardZ * 0.35D;
        return new Vec3(tx, ty, tz);
    }

    private void updateRadarMood(ServerLevel sl, ServerPlayer owner) {
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;

        // 1. Boss radar (highest priority: crimson-rose aura!)
        AABB bossBox = owner.getBoundingBox().inflate(28.0D);
        List<LivingEntity> bosses = sl.getEntitiesOfClass(
            LivingEntity.class,
            bossBox,
            e -> e.isAlive()
                && (e instanceof MasterKohga || e instanceof Hinox || e instanceof GuardianStalker
                    || e instanceof WitherBoss || e instanceof EnderDragon || e instanceof Warden)
        );
        if (!bosses.isEmpty()) {
            setMood(MOOD_BOSS);
            LivingEntity nearestBoss = bosses.get(0);
            if (nearestBoss instanceof Hinox hinox && hinox.isHinoxSleeping()) {
                NaviManager.tryAutoAlert(
                    owner,
                    this,
                    "boss_hinox_sleep:" + hinox.getUUID(),
                    "message.hyrule_terrors.navi_auto_hinox_sleep",
                    MOOD_BOSS,
                    true,
                    true
                );
            } else if (nearestBoss instanceof MaliceGuardian malice && malice.isDormant()) {
                NaviManager.tryAutoAlert(
                    owner,
                    this,
                    "boss_malice_guardian_dormant:" + malice.getUUID(),
                    "message.hyrule_terrors.navi_auto_malice_guardian_dormant",
                    MOOD_BOSS,
                    true,
                    true
                );
            } else if (nearestBoss instanceof GuardianStalker guardian && guardian.isDormant()) {
                NaviManager.tryAutoAlert(
                    owner,
                    this,
                    "boss_guardian_dormant:" + guardian.getUUID(),
                    "message.hyrule_terrors.navi_auto_guardian_dormant",
                    MOOD_BOSS,
                    true,
                    true
                );
            }
            return;
        }

        // 2. Hidden Korok Puzzle & Great Fairy Fountain Radar (classic emerald green!)
        boolean korokRadar = cfg == null || cfg.naviKorokRadar;
        if (korokRadar && this.tickCount % 20 == 0) {
            BlockPos discovery = findNearbyDiscoveryBlock(sl, owner.blockPosition(), 12);
            if (discovery != null) {
                setMood(MOOD_DISCOVERY);
                Block blk = sl.getBlockState(discovery).getBlock();
                String key = blk instanceof GreatFairyFountainBlock
                    ? "message.hyrule_terrors.navi_auto_fountain"
                    : "message.hyrule_terrors.navi_auto_korok_puzzle";
                if (
                    NaviManager.tryAutoAlert(
                        owner,
                        this,
                        "spot:" + discovery.asLong(),
                        key,
                        MOOD_DISCOVERY,
                        true,
                        false
                    )
                ) {
                    focusOn(Vec3.atCenterOf(discovery).add(0.0D, 1.35D, 0.0D), MOOD_DISCOVERY, 56);
                }
                return;
            }
        }

        // 3. Hostile monster / awakened Master Sword radar (warm gold-yellow!)
        boolean swordAwake = owner.getMainHandItem().getItem() instanceof MasterSword
            && MasterSword.isAwakened(owner.getMainHandItem());
        if (swordAwake) {
            setMood(MOOD_HOSTILE);
            NaviManager.tryAutoAlert(
                owner,
                this,
                "master_sword_awake",
                "message.hyrule_terrors.navi_auto_master_sword",
                MOOD_HOSTILE,
                true,
                true
            );
            return;
        }

        List<Monster> threats = sl.getEntitiesOfClass(
            Monster.class,
            owner.getBoundingBox().inflate(13.0D),
            e -> e.isAlive() && e.getTarget() == owner
        );
        if (!threats.isEmpty()) {
            setMood(MOOD_HOSTILE);
            return;
        }

        setMood(MOOD_IDLE);
    }

    @Nullable
    public static BlockPos findNearbyDiscoveryBlock(ServerLevel level, BlockPos center, int radius) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -4; dy <= 5; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    Block b = level.getBlockState(cursor).getBlock();
                    if (isDiscoveryBlock(b)) {
                        double d = cursor.distSqr(center);
                        if (d < bestDistSq) {
                            bestDistSq = d;
                            best = cursor.immutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    public static boolean isDiscoveryBlock(Block block) {
        return block instanceof KorokLeafPileBlock
            || block instanceof KorokFlowerBudBlock
            || block instanceof KorokPinwheelStumpBlock
            || block instanceof KorokCampMarkerBlock
            || block instanceof GreatFairyFountainBlock;
    }

    private void spawnClientSparkles() {
        int mood = getMood();
        DustParticleOptions dust = switch (mood) {
            case MOOD_DISCOVERY -> new DustParticleOptions(new Vector3f(0.32F, 0.96F, 0.48F), 0.72F);
            case MOOD_HOSTILE -> new DustParticleOptions(new Vector3f(1.0F, 0.85F, 0.28F), 0.72F);
            case MOOD_BOSS -> new DustParticleOptions(new Vector3f(1.0F, 0.28F, 0.42F), 0.80F);
            default -> new DustParticleOptions(new Vector3f(0.32F, 0.88F, 1.0F), 0.72F);
        };
        if (this.tickCount % 3 == 0) {
            double ox = (this.random.nextDouble() - 0.5D) * 0.24D;
            double oy = (this.random.nextDouble() - 0.5D) * 0.20D;
            double oz = (this.random.nextDouble() - 0.5D) * 0.24D;
            this.level()
                .addParticle(dust, this.getX() + ox, this.getY() + 0.18D + oy, this.getZ() + oz, 0.0D, 0.01D, 0.0D);
        }
        // Extra cozy stardust glints in dark caves or while actively focusing!
        boolean darkCave = this.level().getMaxLocalRawBrightness(this.blockPosition()) <= 5;
        if (this.tickCount % (darkCave ? 5 : 10) == 0) {
            this.level()
                .addParticle(
                    ParticleTypes.END_ROD,
                    this.getX() + (this.random.nextDouble() - 0.5D) * 0.22D,
                    this.getY() + 0.18D + (this.random.nextDouble() - 0.5D) * 0.16D,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 0.22D,
                    0.0D,
                    -0.01D,
                    0.0D
                );
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID ownerId = getOwnerUuid();
        if (ownerId != null) {
            tag.putUUID("Owner", ownerId);
        }
        tag.putInt("Mood", getMood());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwnerUuid(tag.getUUID("Owner"));
        }
        if (tag.contains("Mood")) {
            setMood(tag.getInt("Mood"));
        }
    }
}
