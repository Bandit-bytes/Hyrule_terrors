package net.bandit.hyrule_terrors.entity.mobs;

import mod.azure.azurelib.common.util.MoveAnalysis;
import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.helper.KorokAnimationDispatcher;
import net.bandit.hyrule_terrors.helper.KorokAudioHelper;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Playful woodland Korok forest spirit (Maple, Heart, Tall, and Backpack variants).
 * <ul>
 * <li>Pops out cheering with leaf sparkles when discovered from hidden woodland puzzles.</li>
 * <li>Lost Backpack Koroks flop in a struggle pose until carried or guided back to their waving camp friend for 2x
 * Korok Seeds + Rupee loot.</li>
 * <li>Feed an Apple, Golden Apple, or Simmered Fruit to befriend a Korok as a cozy base companion that tends nearby
 * crops, celebrates sunrise, and hovers on its leaf propeller!</li>
 * </ul>
 */
public class KorokEntity extends PathfinderMob {

    public static final int STATE_IDLE = 0;

    public static final int STATE_CHEER = 1;

    public static final int STATE_HIDE = 2;

    public static final int STATE_FLY = 3;

    public static final int STATE_STRUGGLE = 4;

    private static final ResourceLocation REUNITED_ADVANCEMENT = HyruleTerrorsMod.modResource("reunited_friends");

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_ACTION_SEQ = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Boolean> DATA_BEFRIENDED = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Boolean> DATA_STAYING = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Boolean> DATA_LOST_BACKPACK = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private static final EntityDataAccessor<Boolean> DATA_CARRIED = SynchedEntityData.defineId(
        KorokEntity.class,
        EntityDataSerializers.BOOLEAN
    );

    private final KorokVariant variant;

    public final KorokAnimationDispatcher animationDispatcher;

    private final MoveAnalysis moveAnalysis;

    @Nullable
    private UUID ownerUuid;

    @Nullable
    private BlockPos homePos;

    @Nullable
    private BlockPos friendCampPos;

    private boolean campFriend;

    @Nullable
    private UUID carrierUuid;

    private int cheerTicks;

    private int hideTicks;

    private int flyTicks;

    private int flyCooldown = 140;

    private double flyTargetY;

    private int cropBoostCooldown = 200;

    private long lastSunriseDay = -1L;

    // Client-side animation transition trackers
    private int lastAnimState = -1;

    private int lastActionSeq = -1;

    private boolean lastMoving = false;

    public KorokEntity(EntityType<? extends PathfinderMob> type, Level level, KorokVariant variant) {
        super(type, level);
        this.variant = variant;
        this.xpReward = 0;
        this.animationDispatcher = new KorokAnimationDispatcher(this);
        this.moveAnalysis = new MoveAnalysis(this);
    }

    public static KorokEntity maple(EntityType<KorokEntity> type, Level level) {
        return new KorokEntity(type, level, KorokVariant.MAPLE);
    }

    public static KorokEntity heart(EntityType<KorokEntity> type, Level level) {
        return new KorokEntity(type, level, KorokVariant.HEART);
    }

    public static KorokEntity tall(EntityType<KorokEntity> type, Level level) {
        return new KorokEntity(type, level, KorokVariant.TALL);
    }

    public static KorokEntity backpack(EntityType<KorokEntity> type, Level level) {
        return new KorokEntity(type, level, KorokVariant.BACKPACK);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.27D);
    }

    public static boolean checkKorokSpawnRules(
        EntityType<KorokEntity> type,
        LevelAccessor level,
        MobSpawnType reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (
            reason == MobSpawnType.SPAWNER || reason == MobSpawnType.COMMAND || reason == MobSpawnType.EVENT
                || reason == MobSpawnType.STRUCTURE
        ) {
            return true;
        }
        return level.getRawBrightness(pos, 0) > 8 && level.getBlockState(pos.below()).isSolid();
    }

    public KorokVariant getVariant() {
        return variant;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, STATE_IDLE);
        builder.define(DATA_ACTION_SEQ, 0);
        builder.define(DATA_BEFRIENDED, false);
        builder.define(DATA_STAYING, false);
        builder.define(DATA_LOST_BACKPACK, false);
        builder.define(DATA_CARRIED, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowOwnerKorokGoal(this, 1.15D, 3.0F, 18.0F));
        this.goalSelector.addGoal(
            2,
            new TemptGoal(
                this,
                1.05D,
                Ingredient.of(Items.APPLE, Items.GOLDEN_APPLE, ItemRegistry.SIMMERED_FRUIT.get()),
                false
            ) {

                @Override
                public boolean canUse() {
                    return !KorokEntity.this.isLostBackpack() && !KorokEntity.this.isCarried() && super.canUse();
                }
            }
        );
        this.goalSelector.addGoal(3, new StayNearHomeGoal(this, 0.95D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D) {

            @Override
            public boolean canUse() {
                return !KorokEntity.this.isLostBackpack()
                    && !KorokEntity.this.isCarried()
                    && !KorokEntity.this.isCampFriend()
                    && KorokEntity.this.getKorokState() == STATE_IDLE
                    && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ state getters & setters

    public int getKorokState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setKorokState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.entityData.set(DATA_ACTION_SEQ, this.entityData.get(DATA_ACTION_SEQ) + 1);
    }

    public boolean isBefriended() {
        return this.entityData.get(DATA_BEFRIENDED);
    }

    public boolean isStaying() {
        return this.entityData.get(DATA_STAYING);
    }

    public boolean isLostBackpack() {
        return this.entityData.get(DATA_LOST_BACKPACK);
    }

    public boolean isCarried() {
        return this.entityData.get(DATA_CARRIED);
    }

    public boolean isCampFriend() {
        return this.campFriend;
    }

    public void setCampFriend(BlockPos campPos) {
        this.campFriend = true;
        this.homePos = campPos.immutable();
        this.setPersistenceRequired();
        this.triggerCheer(60);
    }

    public void setLostBackpack(BlockPos campPos) {
        this.friendCampPos = campPos.immutable();
        this.entityData.set(DATA_LOST_BACKPACK, true);
        this.setKorokState(STATE_STRUGGLE);
        this.setPersistenceRequired();
    }

    public void triggerCheer(int durationTicks) {
        this.cheerTicks = Math.max(this.cheerTicks, durationTicks);
        this.setKorokState(STATE_CHEER);
    }

    /** Called when a Korok pops out of a solved puzzle. */
    public void triggerDiscoveryCheer() {
        this.setPersistenceRequired();
        this.triggerCheer(70);
        if (this.level() instanceof ServerLevel sl) {
            KorokAudioHelper.playYahahaChime(sl, this.getX(), this.getY() + 0.5D, this.getZ());
            KorokAudioHelper.spawnKorokConfetti(sl, this.getX(), this.getY(), this.getZ(), 2);
        }
    }

    @Nullable
    public BlockPos getHomePos() {
        return this.homePos;
    }

    public void setHomePos(BlockPos pos) {
        this.homePos = pos.immutable();
    }

    @Nullable
    public Player getOwnerPlayer() {
        if (this.ownerUuid == null || !(this.level() instanceof ServerLevel sl)) {
            return null;
        }
        return sl.getPlayerByUUID(this.ownerUuid);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
        ServerLevelAccessor level,
        DifficultyInstance difficulty,
        MobSpawnType reason,
        @Nullable SpawnGroupData spawnData
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData);
        if (this.homePos == null) {
            this.homePos = this.blockPosition().immutable();
        }
        if (reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.SPAWN_EGG) {
            this.setPersistenceRequired();
        }
        return data;
    }

    // ------------------------------------------------------------------ tick & client animations

    @Override
    public void tick() {
        super.tick();
        this.moveAnalysis.update();

        if (this.level().isClientSide) {
            updateClientAnimation();
            if (this.isLostBackpack() && this.tickCount % 18 == 0) {
                this.level()
                    .addParticle(
                        ParticleTypes.HAPPY_VILLAGER,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.5D,
                        this.getY() + 0.7D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.5D,
                        0.0D,
                        0.04D,
                        0.0D
                    );
            }
        }
    }

    private void updateClientAnimation() {
        int state = getKorokState();
        int seq = this.entityData.get(DATA_ACTION_SEQ);

        if (state == STATE_IDLE) {
            boolean moving = this.moveAnalysis.isMovingHorizontally() && this.onGround();
            if (state != lastAnimState || seq != lastActionSeq || moving != lastMoving) {
                if (moving) {
                    animationDispatcher.walk();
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
                case STATE_CHEER -> animationDispatcher.cheer();
                case STATE_HIDE -> animationDispatcher.hide();
                case STATE_FLY -> animationDispatcher.fly();
                case STATE_STRUGGLE -> animationDispatcher.struggle();
                default -> animationDispatcher.idle();
            }
            lastAnimState = state;
            lastActionSeq = seq;
            lastMoving = false;
        }
    }

    // ------------------------------------------------------------------ server AI & special behaviors

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }

        // 1. Piggyback carry handling for Lost Backpack Korok!
        if (this.carrierUuid != null) {
            Player carrier = sl.getPlayerByUUID(this.carrierUuid);
            if (carrier == null || !carrier.isAlive() || carrier.isSpectator() || carrier.level() != this.level()) {
                releaseCarry(false);
            } else {
                // Position cleanly tucked behind the player's back so first-person camera is never obstructed
                double yawRad = Math.toRadians(carrier.yBodyRot);
                double bx = carrier.getX() + Math.sin(yawRad) * 0.78D;
                double bz = carrier.getZ() - Math.cos(yawRad) * 0.78D;
                double by = carrier.getY() + (carrier.isCrouching() ? 0.42D : 0.62D);
                this.setNoGravity(true);
                this.noPhysics = true;
                this.setPos(bx, by, bz);
                this.setDeltaMovement(Vec3.ZERO);
                this.setYRot(carrier.yBodyRot);
                this.yBodyRot = carrier.yBodyRot;
                this.yHeadRot = carrier.yBodyRot;
                this.fallDistance = 0.0F;
                if (this.getKorokState() != STATE_STRUGGLE) {
                    this.setKorokState(STATE_STRUGGLE);
                }
                if (this.tickCount % 20 == 0) {
                    KorokAudioHelper.playMaracaShake(sl, this.getX(), this.getY() + 0.5D, this.getZ(), 0.9F);
                }
                checkLostBackpackReunion(sl, carrier);
                return;
            }
        }

        // 2. Lost Backpack Korok waiting / struggling on the ground
        if (this.isLostBackpack()) {
            this.getNavigation().stop();
            if (this.getKorokState() != STATE_STRUGGLE) {
                this.setKorokState(STATE_STRUGGLE);
            }
            if (this.tickCount % 25 == 0 && this.friendCampPos != null) {
                emitDirectionTrail(sl, this.friendCampPos);
            }
            if (this.tickCount % 10 == 0) {
                Player nearest = sl.getNearestPlayer(this, 10.0D);
                checkLostBackpackReunion(sl, nearest);
            }
            return;
        }

        // 3. Waiting camp-friend Korok waves/cheers joyfully near the campfire
        if (this.campFriend) {
            if (this.tickCount % 50 == 0 && this.cheerTicks <= 0) {
                Player nearby = sl.getNearestPlayer(this, 24.0D);
                if (nearby != null) {
                    this.getLookControl().setLookAt(nearby, 30.0F, 30.0F);
                    this.triggerCheer(36);
                    sl.sendParticles(
                        ParticleTypes.NOTE,
                        this.getX(),
                        this.getY() + 1.1D,
                        this.getZ(),
                        1,
                        0.2D,
                        0.1D,
                        0.2D,
                        0.1D
                    );
                }
            }
        }

        // 4. Cheer timer & rhythmic maraca clicks
        if (this.cheerTicks > 0) {
            this.cheerTicks--;
            if (this.cheerTicks % 9 == 0) {
                KorokAudioHelper.playMaracaShake(sl, this.getX(), this.getY() + 0.5D, this.getZ(), 1.15F);
            }
            if (this.cheerTicks == 0 && this.getKorokState() == STATE_CHEER) {
                this.setKorokState(STATE_IDLE);
            }
            return;
        }

        // 5. Shy Hide timer
        if (this.hideTicks > 0) {
            this.hideTicks--;
            this.getNavigation().stop();
            if (this.hideTicks == 0 && this.getKorokState() == STATE_HIDE) {
                this.setKorokState(STATE_IDLE);
            }
            return;
        }

        // 6. Maple Korok leaf-propeller hover!
        if (this.flyTicks > 0) {
            tickMapleHover(sl);
            return;
        }
        if (this.variant.hasFlyAnim() && !this.campFriend && this.onGround()) {
            if (this.flyCooldown > 0) {
                this.flyCooldown--;
            } else if (this.random.nextInt(40) == 0) {
                startMapleHover();
                return;
            }
        }

        // 7. Wild Koroks shyly hide if a monster approaches
        if (!this.isBefriended() && !this.campFriend && this.tickCount % 15 == 0) {
            List<Monster> threats = sl.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(5.5D));
            if (!threats.isEmpty()) {
                this.hideTicks = 50;
                this.setKorokState(STATE_HIDE);
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.AZALEA_LEAVES_PLACE,
                    SoundSource.NEUTRAL,
                    0.6F,
                    1.3F
                );
                return;
            }
        }

        // 8. Cozy Base Companion perks (befriended Koroks!)
        if (this.isBefriended()) {
            // Natural gentle healing
            if (this.tickCount % 60 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(1.0F);
            }
            // Sunrise maraca celebration!
            HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
            if (cfg == null || cfg.korokSunriseCelebration) {
                long dayTime = sl.getDayTime() % 24000L;
                long dayIndex = sl.getDayTime() / 24000L;
                if (
                    dayTime >= 0L && dayTime <= 140L && dayIndex != this.lastSunriseDay && sl
                        .dimension() == Level.OVERWORLD
                ) {
                    this.lastSunriseDay = dayIndex;
                    this.triggerCheer(65);
                    KorokAudioHelper.playYahahaChime(sl, this.getX(), this.getY() + 0.6D, this.getZ());
                    KorokAudioHelper.spawnKorokConfetti(sl, this.getX(), this.getY(), this.getZ(), 1);
                    return;
                }
            }
            // Gentle crop & sapling tending when staying cozy at home!
            if (this.isStaying() && (cfg == null || cfg.korokCompanionCropBoost)) {
                if (this.cropBoostCooldown > 0) {
                    this.cropBoostCooldown--;
                } else {
                    this.cropBoostCooldown = 180 + this.random.nextInt(100);
                    tryBoostNearbyCrop(sl);
                }
            }
        }
    }

    private void startMapleHover() {
        this.flyTicks = 55 + this.random.nextInt(35);
        this.flyCooldown = 180 + this.random.nextInt(160);
        this.flyTargetY = this.getY() + 1.4D + this.random.nextDouble() * 0.8D;
        this.setNoGravity(true);
        this.setKorokState(STATE_FLY);
        this.level()
            .playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.AZALEA_LEAVES_BREAK,
                SoundSource.NEUTRAL,
                0.55F,
                1.55F
            );
    }

    private void tickMapleHover(ServerLevel sl) {
        this.flyTicks--;
        double bob = Math.sin(this.tickCount * 0.25D) * 0.16D;
        double desiredVy = Mth.clamp((this.flyTargetY + bob - this.getY()) * 0.18D, -0.10D, 0.14D);
        double driftX = Math.cos(this.tickCount * 0.08D) * 0.055D;
        double driftZ = Math.sin(this.tickCount * 0.08D) * 0.055D;
        this.setDeltaMovement(driftX, desiredVy, driftZ);
        this.fallDistance = 0.0F;
        if (this.tickCount % 6 == 0) {
            sl.sendParticles(
                ParticleTypes.CHERRY_LEAVES,
                this.getX(),
                this.getY() + 0.8D,
                this.getZ(),
                1,
                0.2D,
                0.1D,
                0.2D,
                0.01D
            );
        }
        if (this.flyTicks <= 0) {
            this.setNoGravity(false);
            this.setKorokState(STATE_IDLE);
        }
    }

    private void tryBoostNearbyCrop(ServerLevel sl) {
        BlockPos origin = this.homePos != null ? this.homePos : this.blockPosition();
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = this.random.nextInt(13) - 6;
            int dy = this.random.nextInt(3) - 1;
            int dz = this.random.nextInt(13) - 6;
            BlockPos target = origin.offset(dx, dy, dz);
            BlockState state = sl.getBlockState(target);
            Block block = state.getBlock();
            if (
                !(block instanceof CropBlock)
                    && !(block instanceof SaplingBlock)
                    && !(block instanceof StemBlock)
                    && !(block instanceof SweetBerryBushBlock)
                    && !(block instanceof CocoaBlock)
            ) {
                continue;
            }
            if (block instanceof BonemealableBlock growable && growable.isValidBonemealTarget(sl, target, state)) {
                growable.performBonemeal(sl, sl.random, target, state);
                this.getLookControl().setLookAt(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
                this.triggerCheer(24);
                sl.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX() + 0.5D,
                    target.getY() + 0.6D,
                    target.getZ() + 0.5D,
                    8,
                    0.35D,
                    0.3D,
                    0.35D,
                    0.05D
                );
                sl.playSound(null, target, SoundEvents.BONE_MEAL_USE, SoundSource.NEUTRAL, 0.55F, 1.35F);
                return;
            }
        }
    }

    private void emitDirectionTrail(ServerLevel sl, BlockPos campPos) {
        Vec3 from = this.position().add(0.0D, 0.75D, 0.0D);
        Vec3 to = Vec3.atCenterOf(campPos).add(0.0D, 1.0D, 0.0D);
        Vec3 dir = to.subtract(from);
        double dist = dir.length();
        if (dist < 1.0D) {
            return;
        }
        Vec3 norm = dir.scale(1.0D / dist);
        for (int i = 1; i <= 4; i++) {
            double step = i * 0.85D;
            sl.sendParticles(
                ParticleTypes.END_ROD,
                from.x + norm.x * step,
                from.y + 0.2D + i * 0.12D,
                from.z + norm.z * step,
                1,
                0.08D,
                0.08D,
                0.08D,
                0.01D
            );
        }
    }

    private void checkLostBackpackReunion(ServerLevel sl, @Nullable Player rescuer) {
        boolean reachedCamp = this.friendCampPos != null && this.blockPosition().closerThan(this.friendCampPos, 6.0D);
        KorokEntity nearbyFriend = null;
        List<KorokEntity> friends = sl.getEntitiesOfClass(
            KorokEntity.class,
            this.getBoundingBox().inflate(6.5D),
            k -> k != this && k.isAlive() && k.isCampFriend()
        );
        if (!friends.isEmpty()) {
            nearbyFriend = friends.get(0);
            reachedCamp = true;
        }
        if (!reachedCamp) {
            return;
        }

        // Reunited!!
        releaseCarry(true);
        this.entityData.set(DATA_LOST_BACKPACK, false);
        this.friendCampPos = null;
        this.homePos = this.blockPosition().immutable();
        this.triggerCheer(90);

        if (nearbyFriend != null) {
            nearbyFriend.campFriend = false;
            nearbyFriend.triggerCheer(90);
            KorokAudioHelper.spawnKorokConfetti(sl, nearbyFriend.getX(), nearbyFriend.getY(), nearbyFriend.getZ(), 2);
        }

        KorokAudioHelper.playYahahaChime(sl, this.getX(), this.getY() + 0.6D, this.getZ());
        sl.playSound(
            null,
            this.getX(),
            this.getY(),
            this.getZ(),
            SoundEvents.PLAYER_LEVELUP,
            SoundSource.NEUTRAL,
            0.7F,
            1.35F
        );
        KorokAudioHelper.spawnKorokConfetti(sl, this.getX(), this.getY(), this.getZ(), 3);

        // Reward: 2x Korok Seeds + Blue Rupee (or rare Red Rupee!)
        ItemStack seeds = new ItemStack(ItemRegistry.KOROK_SEED.get(), 2);
        ItemStack rupee = this.random.nextFloat() < 0.25F
            ? new ItemStack(ItemRegistry.RUPEE_RED.get(), 1)
            : new ItemStack(ItemRegistry.RUPEE_BLUE.get(), 1);

        Player winner = rescuer != null ? rescuer : sl.getNearestPlayer(this, 16.0D);
        if (winner != null) {
            if (!winner.addItem(seeds)) {
                winner.drop(seeds, false);
            }
            if (!winner.addItem(rupee)) {
                winner.drop(rupee, false);
            }
            winner.displayClientMessage(
                Component.translatable("message.hyrule_terrors.korok_reunited").withStyle(ChatFormatting.GREEN),
                true
            );
            if (winner instanceof ServerPlayer sp) {
                AdvancementHolder adv = sl.getServer().getAdvancements().get(REUNITED_ADVANCEMENT);
                if (adv != null) {
                    for (String c : sp.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                        sp.getAdvancements().award(adv, c);
                    }
                }
            }
        } else {
            this.spawnAtLocation(seeds);
            this.spawnAtLocation(rupee);
        }
    }

    public void releaseCarry(boolean gently) {
        this.carrierUuid = null;
        this.entityData.set(DATA_CARRIED, false);
        this.setNoGravity(false);
        this.noPhysics = false;
        this.fallDistance = 0.0F;
        if (gently) {
            this.setDeltaMovement(0.0D, 0.15D, 0.0D);
        }
    }

    /** Lets a player carrying a Lost Backpack Korok gently set him down by Sneak + Right-clicking any block. */
    public static boolean tryPlaceCarriedKorok(Player player, BlockPos clickedPos, net.minecraft.core.Direction face) {
        if (player.level().isClientSide || !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) {
            return false;
        }
        List<KorokEntity> carried = player.level()
            .getEntitiesOfClass(
                KorokEntity.class,
                player.getBoundingBox().inflate(3.0D),
                k -> k.isAlive() && k.isCarried() && player.getUUID().equals(k.carrierUuid)
            );
        if (carried.isEmpty()) {
            return false;
        }
        KorokEntity korok = carried.get(0);
        BlockPos dest = clickedPos.relative(face);
        korok.releaseCarry(false);
        korok.moveTo(dest.getX() + 0.5D, dest.getY() + 0.05D, dest.getZ() + 0.5D, player.getYRot(), 0.0F);
        player.level().playSound(null, dest, SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 0.85F, 1.15F);
        player.displayClientMessage(
            Component.translatable("message.hyrule_terrors.korok_put_down").withStyle(ChatFormatting.YELLOW),
            true
        );
        return true;
    }

    // ------------------------------------------------------------------ player interaction

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);

        // Let vanilla handle Leads cleanly!
        if (held.is(Items.LEAD)) {
            return super.mobInteract(player, hand);
        }

        // Lost Backpack Korok: right-click to hoist piggyback or set down!
        if (this.isLostBackpack()) {
            if (!this.level().isClientSide) {
                if (this.carrierUuid != null && this.carrierUuid.equals(player.getUUID())) {
                    releaseCarry(true);
                    this.level()
                        .playSound(
                            null,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            SoundEvents.WOOL_PLACE,
                            SoundSource.NEUTRAL,
                            0.8F,
                            1.15F
                        );
                    player.displayClientMessage(
                        Component.translatable("message.hyrule_terrors.korok_put_down")
                            .withStyle(ChatFormatting.YELLOW),
                        true
                    );
                } else {
                    // Check player isn't already carrying another Korok
                    List<KorokEntity> already = this.level()
                        .getEntitiesOfClass(
                            KorokEntity.class,
                            player.getBoundingBox().inflate(4.0D),
                            k -> k != this && player.getUUID().equals(k.carrierUuid)
                        );
                    if (!already.isEmpty()) {
                        player.displayClientMessage(
                            Component.translatable("message.hyrule_terrors.korok_already_carrying")
                                .withStyle(ChatFormatting.GOLD),
                            true
                        );
                        return InteractionResult.CONSUME;
                    }
                    this.carrierUuid = player.getUUID();
                    this.entityData.set(DATA_CARRIED, true);
                    this.level()
                        .playSound(
                            null,
                            this.getX(),
                            this.getY(),
                            this.getZ(),
                            SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                            SoundSource.NEUTRAL,
                            0.85F,
                            1.25F
                        );
                    KorokAudioHelper.playMaracaShake(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), 1.1F);
                    if (this.friendCampPos != null) {
                        int dist = (int) Math.round(Math.sqrt(this.blockPosition().distSqr(this.friendCampPos)));
                        player.displayClientMessage(
                            Component.translatable("message.hyrule_terrors.korok_picked_up_dist", dist)
                                .withStyle(ChatFormatting.GREEN),
                            true
                        );
                    } else {
                        player.displayClientMessage(
                            Component.translatable("message.hyrule_terrors.korok_picked_up")
                                .withStyle(ChatFormatting.GREEN),
                            true
                        );
                    }
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Befriend with Apple, Golden Apple, or Simmered Fruit!
        boolean isTreat = held.is(Items.APPLE) || held.is(Items.GOLDEN_APPLE) || held.is(
            ItemRegistry.SIMMERED_FRUIT.get()
        );
        if (isTreat && !this.campFriend) {
            if (!this.level().isClientSide) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                this.ownerUuid = player.getUUID();
                this.entityData.set(DATA_BEFRIENDED, true);
                this.entityData.set(DATA_STAYING, false);
                this.homePos = this.blockPosition().immutable();
                this.setPersistenceRequired();
                this.heal(this.getMaxHealth());
                this.triggerCheer(50);
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(
                        ParticleTypes.HEART,
                        this.getX(),
                        this.getY() + 0.7D,
                        this.getZ(),
                        7,
                        0.35D,
                        0.3D,
                        0.35D,
                        0.04D
                    );
                    KorokAudioHelper.playYahahaChime(sl, this.getX(), this.getY() + 0.5D, this.getZ());
                    KorokAudioHelper.spawnKorokConfetti(sl, this.getX(), this.getY(), this.getZ(), 1);
                }
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.korok_befriended").withStyle(ChatFormatting.GREEN),
                    true
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Toggle Follow / Stay for befriended Korok companions
        if (this.isBefriended() && (this.ownerUuid == null || this.ownerUuid.equals(player.getUUID()))) {
            if (!this.level().isClientSide) {
                boolean nowStaying = !this.isStaying();
                this.entityData.set(DATA_STAYING, nowStaying);
                if (nowStaying) {
                    this.homePos = this.blockPosition().immutable();
                    this.getNavigation().stop();
                }
                this.triggerCheer(26);
                KorokAudioHelper.playMaracaShake(
                    this.level(),
                    this.getX(),
                    this.getY() + 0.5D,
                    this.getZ(),
                    nowStaying ? 1.0F : 1.25F
                );
                player.displayClientMessage(
                    Component.translatable(
                        nowStaying ? "message.hyrule_terrors.korok_stay" : "message.hyrule_terrors.korok_follow"
                    ).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Camp friend waiting for its lost Backpack friend gives a playful hint!
        if (this.campFriend) {
            if (!this.level().isClientSide) {
                this.triggerCheer(32);
                KorokAudioHelper.playMaracaShake(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), 1.2F);
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.korok_camp_friend_hint")
                        .withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Friendly wild Korok greeting!
        if (!this.level().isClientSide) {
            this.triggerCheer(30);
            KorokAudioHelper.playMaracaShake(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), 1.15F);
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.korok_greet").withStyle(ChatFormatting.GREEN),
                true
            );
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // ------------------------------------------------------------------ gentle woodland spirit protection

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return super.hurt(source, amount);
        }
        if (source.getEntity() instanceof Player p && p.isCreative()) {
            return super.hurt(source, amount);
        }
        // Friendly forest spirits shyly pop into leaves & hide instead of being slain by stray mobs/falls!
        if (!this.level().isClientSide) {
            if (this.carrierUuid != null) {
                return false;
            }
            if (!this.isLostBackpack()) {
                this.hideTicks = 45;
                this.setKorokState(STATE_HIDE);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(
                    ParticleTypes.CHERRY_LEAVES,
                    this.getX(),
                    this.getY() + 0.5D,
                    this.getZ(),
                    8,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.05D
                );
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.AZALEA_LEAVES_BREAK,
                    SoundSource.NEUTRAL,
                    0.7F,
                    1.4F
                );
            }
        }
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return !this.isCarried();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isPersistenceRequired() && !this.isBefriended() && !this.isLostBackpack() && !this.campFriend;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAMBOO_WOOD_STEP;
    }

    @Override
    protected float getSoundVolume() {
        return 0.3F;
    }

    @Override
    public float getVoicePitch() {
        return 1.55F + this.random.nextFloat() * 0.25F;
    }

    // ------------------------------------------------------------------ NBT persistence

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Befriended", this.isBefriended());
        tag.putBoolean("Staying", this.isStaying());
        tag.putBoolean("LostBackpack", this.isLostBackpack());
        tag.putBoolean("CampFriend", this.campFriend);
        tag.putLong("LastSunriseDay", this.lastSunriseDay);
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
        if (this.homePos != null) {
            tag.putInt("HomeX", this.homePos.getX());
            tag.putInt("HomeY", this.homePos.getY());
            tag.putInt("HomeZ", this.homePos.getZ());
        }
        if (this.friendCampPos != null) {
            tag.putInt("CampX", this.friendCampPos.getX());
            tag.putInt("CampY", this.friendCampPos.getY());
            tag.putInt("CampZ", this.friendCampPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_BEFRIENDED, tag.getBoolean("Befriended"));
        this.entityData.set(DATA_STAYING, tag.getBoolean("Staying"));
        boolean lost = tag.getBoolean("LostBackpack");
        this.entityData.set(DATA_LOST_BACKPACK, lost);
        if (lost) {
            this.setKorokState(STATE_STRUGGLE);
        }
        this.campFriend = tag.getBoolean("CampFriend");
        this.lastSunriseDay = tag.getLong("LastSunriseDay");
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
        if (tag.contains("HomeX")) {
            this.homePos = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
        if (tag.contains("CampX")) {
            this.friendCampPos = new BlockPos(tag.getInt("CampX"), tag.getInt("CampY"), tag.getInt("CampZ"));
        }
    }

    // ------------------------------------------------------------------ Companion AI Goals

    private static class FollowOwnerKorokGoal extends Goal {

        private final KorokEntity korok;

        private final double speed;

        private final float stopDist;

        private final float teleportDist;

        @Nullable
        private Player owner;

        private int recalcTicks;

        FollowOwnerKorokGoal(KorokEntity korok, double speed, float stopDist, float teleportDist) {
            this.korok = korok;
            this.speed = speed;
            this.stopDist = stopDist;
            this.teleportDist = teleportDist;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!korok.isBefriended() || korok.isStaying() || korok.isLostBackpack() || korok.isCarried()) {
                return false;
            }
            Player p = korok.getOwnerPlayer();
            if (p == null || p.isSpectator() || korok.distanceToSqr(p) < stopDist * stopDist) {
                return false;
            }
            this.owner = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return owner != null
                && owner.isAlive()
                && !korok.isStaying()
                && !korok.isLostBackpack()
                && !korok.isCarried()
                && korok.distanceToSqr(owner) > (stopDist * 0.75F) * (stopDist * 0.75F);
        }

        @Override
        public void stop() {
            this.owner = null;
            korok.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (owner == null) {
                return;
            }
            korok.getLookControl().setLookAt(owner, 20.0F, 30.0F);
            if (--recalcTicks <= 0) {
                recalcTicks = 10;
                double distSq = korok.distanceToSqr(owner);
                if (distSq > teleportDist * teleportDist) {
                    BlockPos near = owner.blockPosition()
                        .offset(
                            korok.random.nextInt(3) - 1,
                            0,
                            korok.random.nextInt(3) - 1
                        );
                    if (
                        korok.level().getBlockState(near).isAir() && korok.level().getBlockState(near.below()).isSolid()
                    ) {
                        korok.moveTo(
                            near.getX() + 0.5D,
                            near.getY(),
                            near.getZ() + 0.5D,
                            korok.getYRot(),
                            korok.getXRot()
                        );
                        korok.getNavigation().stop();
                        return;
                    }
                }
                korok.getNavigation().moveTo(owner, speed);
            }
        }
    }

    private static class StayNearHomeGoal extends Goal {

        private final KorokEntity korok;

        private final double speed;

        StayNearHomeGoal(KorokEntity korok, double speed) {
            this.korok = korok;
            this.speed = speed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (
                !korok.isBefriended() || !korok.isStaying() || korok.homePos == null || korok
                    .getKorokState() != STATE_IDLE
            ) {
                return false;
            }
            return korok.blockPosition().distSqr(korok.homePos) > 64.0D;
        }

        @Override
        public void start() {
            if (korok.homePos != null) {
                korok.getNavigation()
                    .moveTo(
                        korok.homePos.getX() + 0.5D,
                        korok.homePos.getY(),
                        korok.homePos.getZ() + 0.5D,
                        speed
                    );
            }
        }

        @Override
        public boolean canContinueToUse() {
            return !korok.getNavigation().isDone() && korok.isStaying();
        }
    }
}
