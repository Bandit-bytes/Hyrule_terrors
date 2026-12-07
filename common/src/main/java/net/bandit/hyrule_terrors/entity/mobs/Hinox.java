package net.bandit.hyrule_terrors.entity.mobs;

import mod.azure.azurelib.util.MoveAnalysis;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.ai.TerrorTargeting;
import net.bandit.hyrule_terrors.entity.projectile.HinoxBoulder;
import net.bandit.hyrule_terrors.helper.HinoxAnimationDispatcher;
import net.bandit.hyrule_terrors.item.armor.sets.StealthArmorItem;
import net.bandit.hyrule_terrors.kohga.KohgaHudManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.bandit.hyrule_terrors.world.BossClearingSanitizer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * Breath of the Wild Red Hinox overworld field boss. Features: - Spawns asleep in mossy forest clearings (hidden red
 * boss bar until awakened). - Sneaking or Sneaky Elixir lets players approach and steal weapons hanging on its
 * necklace. - Projectiles (arrows, tridents, Master Sword beams) hitting its cyclops eye deal 2x crit damage and
 * trigger a 3.2s seated eye-stun vulnerability window. - Full 5-move BotW boss kit: Hand Slam, Clap Smash, Stomp,
 * Jumping Belly Flop, and Log/Boulder Throw.
 */
public class Hinox extends Monster {

    public static final int STATE_SLEEPING = 0;

    public static final int STATE_WAKING = 1;

    public static final int STATE_IDLE = 2;

    public static final int STATE_HAND_SLAM = 3;

    public static final int STATE_CLAP_SMASH = 4;

    public static final int STATE_STOMP = 5;

    public static final int STATE_BELLY_FLOP = 6;

    public static final int STATE_THROW = 7;

    public static final int STATE_EYE_STUN = 8;

    public static final int STATE_DEAD = 9;

    private static final EntityDimensions SLEEPING_DIMENSIONS = EntityDimensions.scalable(3.4F, 3.0F);

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(
        Hinox.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_ACTION_SEQ = SynchedEntityData.defineId(
        Hinox.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<ItemStack> DATA_NECKLACE_0 = SynchedEntityData.defineId(
        Hinox.class,
        EntityDataSerializers.ITEM_STACK
    );

    private static final EntityDataAccessor<ItemStack> DATA_NECKLACE_1 = SynchedEntityData.defineId(
        Hinox.class,
        EntityDataSerializers.ITEM_STACK
    );

    private static final EntityDataAccessor<ItemStack> DATA_NECKLACE_2 = SynchedEntityData.defineId(
        Hinox.class,
        EntityDataSerializers.ITEM_STACK
    );

    private final ServerBossEvent bossEvent;

    public final HinoxAnimationDispatcher animationDispatcher;

    public final MoveAnalysis moveAnalysis;

    // Server-side boss action & cooldown state
    private int actionTicks;

    private int actionDuration;

    private long actionStartTick = -1L;

    /** Server-to-client sync (1 tick) + AzureLib base_controller transitionLength (2 ticks). */
    private static final int ANIM_START_OFFSET_TICKS = 3;

    private int globalAttackCooldown;

    private int bellyFlopCooldown;

    private int throwCooldown;

    private int eyeStunCooldown;

    private int snoreTicker;

    private boolean necklacePopulated;

    private boolean threwBoulderInAction;

    private ItemStack pendingThrowStack = ItemStack.EMPTY;

    @Nullable
    private BlockPos homeGlade;

    private boolean clearingSanitized;

    // Client-side animation tracking
    private int lastAnimState = -1;

    private int lastActionSeq = -1;

    private boolean lastMoving = false;

    public Hinox(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxXpReward : 75;
        this.bossEvent = new ServerBossEvent(
            this.getDisplayName(),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.PROGRESS
        );
        this.bossEvent.setVisible(false);
        this.animationDispatcher = new HinoxAnimationDispatcher(this);
        this.moveAnalysis = new MoveAnalysis(this);
        this.setMaxUpStep(2.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        double maxHp = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxHealth : 260.0;
        double dmg = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxAttackDamage : 14.0;
        double armor = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxArmor : 6.0;
        double spd = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxMovementSpeed : 0.24;
        return Monster.createMobAttributes()
            .add(Attributes.MAX_HEALTH, maxHp)
            .add(Attributes.ATTACK_DAMAGE, dmg)
            .add(Attributes.ATTACK_KNOCKBACK, 2.2)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
            .add(Attributes.ARMOR, armor)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.MOVEMENT_SPEED, spd);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, STATE_IDLE);
        this.entityData.define(DATA_ACTION_SEQ, 0);
        this.entityData.define(DATA_NECKLACE_0, ItemStack.EMPTY);
        this.entityData.define(DATA_NECKLACE_1, ItemStack.EMPTY);
        this.entityData.define(DATA_NECKLACE_2, ItemStack.EMPTY);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new HinoxBossCombatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.75D) {

            @Override
            public boolean canUse() {
                return Hinox.this.isAwakeAndFree() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return Hinox.this.isAwakeAndFree() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F) {

            @Override
            public boolean canUse() {
                return Hinox.this.isAwakeAndFree() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this) {

            @Override
            public boolean canUse() {
                return Hinox.this.isAwakeAndFree() && super.canUse();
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
                entity -> !this.isHinoxSleeping()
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
                entity -> !this.isHinoxSleeping() && TerrorTargeting.isWhitelistedTarget(entity)
            )
        );
    }

    // ------------------------------------------------------------------ state & necklace accessors

    public int getBossState() {
        return this.entityData.get(DATA_STATE);
    }

    public boolean isHinoxSleeping() {
        return getBossState() == STATE_SLEEPING;
    }

    public boolean isAwakeAndFree() {
        return getBossState() == STATE_IDLE && this.isAlive();
    }

    @Nullable
    public BlockPos getHomeGlade() {
        return this.homeGlade;
    }

    public void setHomeGlade(@Nullable BlockPos pos) {
        this.homeGlade = pos != null ? pos.immutable() : null;
    }

    private void setBossState(int newState, int durationTicks) {
        this.entityData.set(DATA_STATE, newState);
        this.entityData.set(DATA_ACTION_SEQ, this.entityData.get(DATA_ACTION_SEQ) + 1);
        this.actionTicks = 0;
        this.actionDuration = durationTicks;
        this.actionStartTick = this.level().getGameTime();
        this.threwBoulderInAction = false;
        this.refreshDimensions();
    }

    public ItemStack getNecklaceItem(int slot) {
        return switch (slot) {
            case 0 -> this.entityData.get(DATA_NECKLACE_0);
            case 1 -> this.entityData.get(DATA_NECKLACE_1);
            case 2 -> this.entityData.get(DATA_NECKLACE_2);
            default -> ItemStack.EMPTY;
        };
    }

    public void setNecklaceItem(int slot, ItemStack stack) {
        ItemStack copy = stack == null ? ItemStack.EMPTY : stack.copy();
        switch (slot) {
            case 0 -> this.entityData.set(DATA_NECKLACE_0, copy);
            case 1 -> this.entityData.set(DATA_NECKLACE_1, copy);
            case 2 -> this.entityData.set(DATA_NECKLACE_2, copy);
            default -> {}
        }
    }

    private void populateNecklaceLoot() {
        if (this.necklacePopulated) {
            return;
        }
        this.necklacePopulated = true;
        // Classic BotW Red Hinox necklace: 2 Hyrule Terrors weapons on the sides + optional center trophy!
        setNecklaceItem(0, rollNecklaceWeapon());
        setNecklaceItem(2, rollNecklaceWeapon());
        if (this.random.nextFloat() < 0.45F) {
            setNecklaceItem(
                1,
                this.random.nextFloat() < 0.35F ? rollNecklaceWeapon() : new ItemStack(ItemRegistry.RUPEE_RED.get())
            );
        }
    }

    private ItemStack rollNecklaceWeapon() {
        int roll = this.random.nextInt(100);
        if (roll < 30) {
            return new ItemStack(ItemRegistry.SPIKED_MOBLIN_CLUB.get());
        } else if (roll < 55) {
            return new ItemStack(ItemRegistry.LIZAL_SPEAR.get());
        } else if (roll < 77) {
            return new ItemStack(ItemRegistry.KNIGHTS_CLAYMORE.get());
        } else if (roll < 92) {
            return new ItemStack(ItemRegistry.SILVER_LONGSWORD.get());
        } else {
            return new ItemStack(ItemRegistry.BOULDER_BREAKER.get());
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (this.isHinoxSleeping()) {
            return SLEEPING_DIMENSIONS;
        }
        return super.getDimensions(pose);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return this.isHinoxSleeping() ? 2.2F : 4.8F;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STATE.equals(key)) {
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
        @Nullable CompoundTag spawnTag
    ) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, spawnTag);
        populateNecklaceLoot();

        boolean shouldSleep = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.hinoxSpawnsSleeping;
        if (shouldSleep || reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.CHUNK_GENERATION) {
            setBossState(STATE_SLEEPING, 0);
        } else {
            setBossState(STATE_IDLE, 0);
        }
        if (reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.CHUNK_GENERATION) {
            this.setPersistenceRequired();
            if (this.homeGlade == null) {
                this.homeGlade = this.blockPosition().immutable();
            }
            this.clearingSanitized = false;
        } else {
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

    // ------------------------------------------------------------------ stealth stealing interaction

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (HyruleTerrorsMod.config != null && !HyruleTerrorsMod.config.hinoxAllowNecklaceStealing) {
            return super.mobInteract(player, hand);
        }
        if (hand != InteractionHand.MAIN_HAND || !this.isHinoxSleeping() || !this.isAlive()) {
            return super.mobInteract(player, hand);
        }
        boolean sneaky = player.isCrouching() || StealthArmorItem.isSilenced(player);
        if (!sneaky || !player.getItemInHand(hand).isEmpty()) {
            return super.mobInteract(player, hand);
        }

        if (!this.level().isClientSide) {
            for (int i = 0; i < 3; i++) {
                ItemStack hanging = getNecklaceItem(i);
                if (!hanging.isEmpty()) {
                    setNecklaceItem(i, ItemStack.EMPTY);
                    if (!player.addItem(hanging.copy())) {
                        player.drop(hanging.copy(), false);
                    }
                    this.level()
                        .playSound(
                            null,
                            this.getX(),
                            this.getY() + 1.2D,
                            this.getZ(),
                            SoundEvents.ARMOR_EQUIP_LEATHER,
                            SoundSource.PLAYERS,
                            0.9F,
                            1.15F
                        );
                    player.displayClientMessage(
                        Component.translatable("message.hyrule_terrors.hinox_stole_item", hanging.getHoverName())
                            .withStyle(ChatFormatting.YELLOW),
                        true
                    );
                    // Small chance to stir him awake unless concealed by a Sneaky Elixir or full Sheikah Stealth armor!
                    if (!StealthArmorItem.isSilenced(player) && this.random.nextFloat() < 0.30F) {
                        wakeUp(player);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // ------------------------------------------------------------------ waking up, eye weak-spot & hurt

    public void wakeUp(@Nullable LivingEntity waker) {
        if (!this.isHinoxSleeping() || !this.isAlive()) {
            return;
        }
        setBossState(STATE_WAKING, 48 + ANIM_START_OFFSET_TICKS);
        boolean allowBar = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.hinoxShowBossBar;
        this.bossEvent.setVisible(allowBar);
        if (allowBar && this.level() instanceof ServerLevel sl) {
            KohgaHudManager.sendBossTitleCard(
                sl,
                this.getBoundingBox().inflate(44.0D),
                "title.hyrule_terrors.hinox",
                "title.hyrule_terrors.hinox.subtitle",
                76,
                0xD96B27
            );
        }
        if (waker != null && !(waker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(waker);
        }
        this.playSound(SoundEvents.HOGLIN_ANGRY, 1.35F, 0.48F + this.random.nextFloat() * 0.08F);
        this.playSound(SoundEvents.RAVAGER_STUNNED, 1.15F, 0.58F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || !this.isAlive()) {
            return false;
        }

        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        if (this.isHinoxSleeping()) {
            wakeUp(attacker);
        }

        int state = getBossState();
        // Eye weak-spot check: arrows, tridents, crossbows & Master Sword beams hitting the upper front face!
        if (
            state != STATE_SLEEPING
                && state != STATE_WAKING
                && state != STATE_EYE_STUN
                && state != STATE_DEAD
                && this.eyeStunCooldown <= 0
                && source.getDirectEntity() instanceof Projectile proj
                && isEyeHit(proj)
        ) {
            float critMult = HyruleTerrorsMod.config != null
                ? Math.max(1.0F, HyruleTerrorsMod.config.hinoxEyeCritMultiplier)
                : 2.0F;
            amount *= critMult;
            boolean hurtOk = super.hurt(source, amount);
            int stunDuration = HyruleTerrorsMod.config != null ? HyruleTerrorsMod.config.hinoxEyeStunDurationTicks : 64;
            if (hurtOk && this.isAlive() && stunDuration > 0) {
                triggerEyeStun(attacker, stunDuration);
            }
            return hurtOk;
        }

        // Punish bonus while Hinox is sitting stunned clutching its eye!
        if (state == STATE_EYE_STUN && !(source.getDirectEntity() instanceof Projectile)) {
            amount *= 1.25F;
        }

        return super.hurt(source, amount);
    }

    private boolean isEyeHit(Projectile proj) {
        double relY = proj.getY() - this.getY();
        if (relY < this.getBbHeight() * 0.54D) {
            return false;
        }
        Vec3 look = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 toProj = new Vec3(proj.getX() - this.getX(), 0.0D, proj.getZ() - this.getZ());
        if (toProj.lengthSqr() < 1.0E-4D) {
            return true;
        }
        return look.dot(toProj.normalize()) > 0.12D;
    }

    private void triggerEyeStun(@Nullable LivingEntity attacker, int stunDuration) {
        this.getNavigation().stop();
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.pendingThrowStack = ItemStack.EMPTY;
        setBossState(STATE_EYE_STUN, stunDuration + ANIM_START_OFFSET_TICKS);
        this.eyeStunCooldown = HyruleTerrorsMod.config != null
            ? HyruleTerrorsMod.config.hinoxEyeStunCooldownTicks
            : 180;
        if (attacker != null && !(attacker instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(attacker);
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 eyePos = getEyePosition();
            serverLevel.sendParticles(ParticleTypes.CRIT, eyePos.x, eyePos.y, eyePos.z, 22, 0.55D, 0.45D, 0.55D, 0.2D);
            serverLevel.sendParticles(
                ParticleTypes.ENCHANTED_HIT,
                eyePos.x,
                eyePos.y,
                eyePos.z,
                12,
                0.4D,
                0.35D,
                0.4D,
                0.15D
            );
            serverLevel.playSound(
                null,
                eyePos.x,
                eyePos.y,
                eyePos.z,
                SoundRegistry.HINOX_EYE_CRIT.get(),
                SoundSource.PLAYERS,
                1.25F,
                1.0F
            );
            serverLevel.playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.RAVAGER_STUNNED,
                SoundSource.HOSTILE,
                1.4F,
                0.65F
            );
        }
    }

    // ------------------------------------------------------------------ main tick & client animation sync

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
                case STATE_SLEEPING -> animationDispatcher.sleep();
                case STATE_WAKING -> animationDispatcher.wakeUp();
                case STATE_HAND_SLAM -> animationDispatcher.handSlam();
                case STATE_CLAP_SMASH -> animationDispatcher.clapSmash();
                case STATE_STOMP -> animationDispatcher.stomp();
                case STATE_BELLY_FLOP -> animationDispatcher.bellyFlop();
                case STATE_THROW -> animationDispatcher.throwBoulder();
                case STATE_EYE_STUN -> animationDispatcher.eyeStun();
                case STATE_DEAD -> animationDispatcher.death();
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

        if (!this.necklacePopulated) {
            populateNecklaceLoot();
        }
        if (!this.clearingSanitized && this.isPersistenceRequired() && this.level() instanceof ServerLevel sl) {
            this.clearingSanitized = true;
            BlockPos center = this.homeGlade != null ? this.homeGlade : this.blockPosition();
            if (this.isHinoxSleeping() || this.blockPosition().closerThan(center, 5.0D)) {
                BossClearingSanitizer.sanitize(sl, center, 8, 10, 16, true);
            }
        }

        // Boss bar visibility & progress
        boolean allowBar = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.hinoxShowBossBar;
        boolean showBar = allowBar && this.isAlive() && !this.isHinoxSleeping();
        this.bossEvent.setVisible(showBar);
        this.bossEvent.setProgress(Mth.clamp(this.getHealth() / this.getMaxHealth(), 0.0F, 1.0F));

        if (globalAttackCooldown > 0)
            globalAttackCooldown--;
        if (bellyFlopCooldown > 0)
            bellyFlopCooldown--;
        if (throwCooldown > 0)
            throwCooldown--;
        if (eyeStunCooldown > 0)
            eyeStunCooldown--;

        int state = getBossState();
        if (state == STATE_SLEEPING) {
            tickSleeping();
            return;
        }
        if (state == STATE_DEAD || !this.isAlive()) {
            return;
        }
        if (state != STATE_IDLE) {
            tickActiveAction(state);
        }
    }

    private void tickSleeping() {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);

        snoreTicker++;
        if (snoreTicker == 20) {
            // Deep giant nasal inhale
            this.playSound(SoundEvents.SNIFFER_SNIFFING, 1.15F, 0.42F + this.random.nextFloat() * 0.06F);
        } else if (snoreTicker == 48) {
            // Heavy pig-ogre snore exhale + smoke puff
            this.playSound(SoundEvents.HOGLIN_AMBIENT, 0.75F, 0.38F + this.random.nextFloat() * 0.06F);
            this.playSound(SoundEvents.SNIFFER_IDLE, 0.65F, 0.46F);
            if (this.level() instanceof ServerLevel serverLevel) {
                Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
                serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    this.getX() + fwd.x * 0.55D,
                    this.getY() + 2.5D,
                    this.getZ() + fwd.z * 0.55D,
                    2,
                    0.2D,
                    0.15D,
                    0.2D,
                    0.015D
                );
            }
        } else if (snoreTicker >= 76) {
            snoreTicker = 0;
        }

        // Check nearby players who are noisy (not crouching / not invisible) or bumping right into him!
        if (this.tickCount % 5 == 0) {
            List<Player> players = this.level()
                .getEntitiesOfClass(
                    Player.class,
                    this.getBoundingBox().inflate(7.5D),
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                );
            for (Player player : players) {
                double distSq = this.distanceToSqr(player);
                boolean silent = StealthArmorItem.isSilenced(player);
                if (!silent && ((!player.isCrouching() && distSq <= 7.5D * 7.5D) || distSq <= 2.3D * 2.3D)) {
                    wakeUp(player);
                    break;
                }
            }
        }
    }

    private void tickActiveAction(int state) {
        this.getNavigation().stop();
        // Skip the same server tick setBossState() ran on so actionTicks counts true elapsed ticks
        // consistently regardless of whether the state started in Goal.tick() or hurt().
        if (this.level().getGameTime() <= this.actionStartTick) {
            return;
        }
        actionTicks++;

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && state != STATE_EYE_STUN && state != STATE_WAKING) {
            // Smoothly face target during wind-up, then lock aim right before the strike so attacks can be dodged
            int trackUntil = state == STATE_THROW ? 20 : 12;
            if (actionTicks <= trackUntil) {
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
                double dx = target.getX() - this.getX();
                double dz = target.getZ() - this.getZ();
                if (dx * dx + dz * dz > 1.0E-4D) {
                    float desiredYaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                    float stepped = Mth.approachDegrees(this.yBodyRot, desiredYaw, 14.0F);
                    this.yBodyRot = stepped;
                    this.setYRot(stepped);
                }
            }
        }

        // Visual client animation reaches animation time K ticks at server elapsed tick ~K + ANIM_START_OFFSET_TICKS
        // (1 tick entityData sync + 2 ticks AzureLib controller transition; server->client damage packet adds ~1 tick).
        switch (state) {
            case STATE_WAKING -> {
                if (actionTicks == 38) {
                    this.playSound(SoundEvents.RAVAGER_ROAR, 1.6F, 0.52F);
                    this.playSound(SoundEvents.WARDEN_ROAR, 1.25F, 0.72F);
                    spawnGroundRing(3.2D, 14);
                }
            }
            case STATE_HAND_SLAM -> {
                // Animation hits ground at 0.70s..0.82s (14..16.4t) -> client renders impact right as hit arrives
                if (actionTicks == 17) {
                    performHandSlam();
                }
            }
            case STATE_CLAP_SMASH -> {
                // Animation claps palms shut at 0.68s..0.88s (13.6..17.6t)
                if (actionTicks == 17) {
                    performClapSmash();
                }
            }
            case STATE_STOMP -> {
                // Animation foot stomps down at 0.68s..0.84s (13.6..16.8t)
                if (actionTicks == 17) {
                    performStomp();
                }
            }
            case STATE_BELLY_FLOP -> {
                // Animation crouches at 0.36s (7.2t), peaks at 0.76s (15.2t), crashes at 0.94s (18.8t)
                if (actionTicks == 11) {
                    Vec3 dir = target != null
                        ? new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ())
                        : Vec3.directionFromRotation(0.0F, this.yBodyRot);
                    if (dir.lengthSqr() > 1.0E-4D) {
                        dir = dir.normalize();
                    }
                    // Tuned arc (~9 ticks airtime) so physics landing syncs with the 0.94s animation crash
                    this.setDeltaMovement(dir.x * 0.42D, 0.36D, dir.z * 0.42D);
                    this.playSound(SoundEvents.RAVAGER_ATTACK, 1.3F, 0.55F);
                } else if (actionTicks == 22) {
                    performBellyFlopImpact();
                }
            }
            case STATE_THROW -> {
                // Animation grabs ground at 0.42s (8.4t), coils at 0.90s (18t), hurls forward at 1.10s (22t)
                if (actionTicks == 11) {
                    boolean useLog = this.random.nextBoolean();
                    this.pendingThrowStack = new ItemStack(useLog ? Items.OAK_LOG : Items.MOSSY_COBBLESTONE);
                    this.setItemSlot(EquipmentSlot.MAINHAND, this.pendingThrowStack.copy());
                    this.playSound(useLog ? SoundEvents.WOOD_BREAK : SoundEvents.STONE_BREAK, 1.4F, 0.65F);
                } else if (actionTicks == 24 && !threwBoulderInAction) {
                    performBoulderThrow();
                }
            }
            case STATE_EYE_STUN -> {
                if (actionTicks == 15) {
                    this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.6F, 0.48F);
                    spawnGroundRing(2.8D, 14);
                } else if (actionTicks == 26 || actionTicks == 46) {
                    this.playSound(SoundEvents.RAVAGER_HURT, 1.1F, 0.6F);
                }
            }
            default -> {}
        }

        if (actionTicks >= actionDuration) {
            if (!this.getMainHandItem().isEmpty()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            this.pendingThrowStack = ItemStack.EMPTY;
            setBossState(STATE_IDLE, 0);
        }
    }

    // ------------------------------------------------------------------ BotW attack impacts

    private float baseAttackDamage() {
        return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private void performHandSlam() {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 impact = this.position().add(fwd.scale(3.8D));
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.6F, 0.55F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.7F, 0.75F);
        spawnImpactBurst(impact, 3.1D, 28);

        AABB hitBox = new AABB(
            impact.x - 3.1D,
            this.getY() - 0.5D,
            impact.z - 3.1D,
            impact.x + 3.1D,
            this.getY() + 4.2D,
            impact.z + 3.1D
        );
        float dmg = baseAttackDamage() * 1.05F;
        for (
            LivingEntity e : this.level()
                .getEntitiesOfClass(LivingEntity.class, hitBox, ent -> ent != this && ent.isAlive())
        ) {
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                e.push(fwd.x * 1.0D, 0.35D, fwd.z * 1.0D);
            }
        }
    }

    private void performClapSmash() {
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        Vec3 impact = this.position().add(fwd.scale(3.5D));
        this.playSound(SoundEvents.RAVAGER_ATTACK, 1.8F, 0.55F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.85F, 0.9F);
        spawnImpactBurst(impact.add(0.0D, 1.9D, 0.0D), 3.4D, 26);

        AABB hitBox = new AABB(
            impact.x - 3.6D,
            this.getY() - 0.5D,
            impact.z - 3.6D,
            impact.x + 3.6D,
            this.getY() + 4.8D,
            impact.z + 3.6D
        );
        float dmg = baseAttackDamage() * 1.15F;
        for (
            LivingEntity e : this.level()
                .getEntitiesOfClass(LivingEntity.class, hitBox, ent -> ent != this && ent.isAlive())
        ) {
            if (e.hurt(this.damageSources().mobAttack(this), dmg)) {
                Vec3 push = e.position().subtract(this.position());
                double h = Math.max(0.1D, Math.hypot(push.x, push.z));
                e.push((push.x / h) * 1.45D, 0.45D, (push.z / h) * 1.45D);
            }
        }
    }

    private void performStomp() {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 2.0F, 0.45F);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 0.9F, 0.7F);
        spawnGroundRing(5.6D, 36);

        AABB hitBox = this.getBoundingBox().inflate(4.2D, 1.4D, 4.2D);
        float dmg = baseAttackDamage() * 0.9F;
        for (
            LivingEntity e : this.level()
                .getEntitiesOfClass(LivingEntity.class, hitBox, ent -> ent != this && ent.isAlive())
        ) {
            if (this.distanceToSqr(e) <= 5.8D * 5.8D && e.hurt(this.damageSources().mobAttack(this), dmg)) {
                Vec3 away = e.position().subtract(this.position());
                double h = Math.max(0.1D, Math.hypot(away.x, away.z));
                e.push((away.x / h) * 1.1D, 0.55D, (away.z / h) * 1.1D);
            }
        }
    }

    private void performBellyFlopImpact() {
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.55F);
        this.playSound(SoundEvents.RAVAGER_STUNNED, 1.4F, 0.5F);
        spawnGroundRing(7.2D, 58);

        AABB hitBox = this.getBoundingBox().inflate(6.0D, 1.8D, 6.0D);
        float dmg = baseAttackDamage() * 1.35F;
        for (
            LivingEntity e : this.level()
                .getEntitiesOfClass(LivingEntity.class, hitBox, ent -> ent != this && ent.isAlive())
        ) {
            if (this.distanceToSqr(e) <= 7.4D * 7.4D && e.hurt(this.damageSources().mobAttack(this), dmg)) {
                Vec3 away = e.position().subtract(this.position());
                double h = Math.max(0.1D, Math.hypot(away.x, away.z));
                e.push((away.x / h) * 1.65D, 0.65D, (away.z / h) * 1.65D);
            }
        }
    }

    private void performBoulderThrow() {
        threwBoulderInAction = true;
        ItemStack stack = this.pendingThrowStack.isEmpty()
            ? new ItemStack(Items.MOSSY_COBBLESTONE)
            : this.pendingThrowStack;
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.pendingThrowStack = ItemStack.EMPTY;

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.level().isClientSide) {
            return;
        }

        HinoxBoulder boulder = new HinoxBoulder(this.level(), this, stack, baseAttackDamage());
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        boulder.setPos(
            this.getX() + fwd.x * 2.2D,
            this.getY() + 4.7D,
            this.getZ() + fwd.z * 2.2D
        );
        double dx = target.getX() - boulder.getX();
        double dy = (target.getY() + target.getBbHeight() * 0.5D) - boulder.getY();
        double dz = target.getZ() - boulder.getZ();
        double horiz = Math.hypot(dx, dz);
        boulder.shoot(dx, dy + horiz * 0.24D, dz, 1.45F, 2.5F);
        this.level().addFreshEntity(boulder);
        this.playSound(SoundEvents.RAVAGER_ATTACK, 1.5F, 0.6F);
    }

    private void spawnImpactBurst(Vec3 center, double radius, int count) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState ground = this.level().getBlockState(BlockPos.containing(center.x, this.getY() - 0.5D, center.z));
        if (ground.isAir()) {
            ground = Blocks.DIRT.defaultBlockState();
        }
        serverLevel.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, ground),
            center.x,
            center.y + 0.25D,
            center.z,
            count,
            radius * 0.4D,
            0.35D,
            radius * 0.4D,
            0.18D
        );
        serverLevel.sendParticles(
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            center.x,
            center.y + 0.3D,
            center.z,
            8,
            radius * 0.3D,
            0.2D,
            radius * 0.3D,
            0.03D
        );
    }

    private void spawnGroundRing(double radius, int count) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState ground = this.level().getBlockState(this.blockPosition().below());
        if (ground.isAir()) {
            ground = Blocks.DIRT.defaultBlockState();
        }
        BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        for (int i = 0; i < count; i++) {
            double ang = (Math.PI * 2.0D * i) / count;
            double r = radius * (0.45D + 0.55D * this.random.nextDouble());
            double px = this.getX() + Math.cos(ang) * r;
            double pz = this.getZ() + Math.sin(ang) * r;
            serverLevel.sendParticles(option, px, this.getY() + 0.25D, pz, 2, 0.15D, 0.2D, 0.15D, 0.15D);
            if (i % 3 == 0) {
                serverLevel.sendParticles(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    px,
                    this.getY() + 0.2D,
                    pz,
                    1,
                    0.1D,
                    0.1D,
                    0.1D,
                    0.02D
                );
            }
        }
    }

    // ------------------------------------------------------------------ death & necklace drops

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide) {
            this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.pendingThrowStack = ItemStack.EMPTY;
            setBossState(STATE_DEAD, 45);
            this.bossEvent.setVisible(false);
            // Drop any remaining weapons hanging off the Hinox's necklace!
            for (int i = 0; i < 3; i++) {
                ItemStack stack = getNecklaceItem(i);
                if (!stack.isEmpty()) {
                    this.spawnAtLocation(stack.copy());
                    setNecklaceItem(i, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.deathTime >= 45 && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    // ------------------------------------------------------------------ NBT persistence

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Sleeping", this.isHinoxSleeping());
        tag.putBoolean("NecklacePopulated", this.necklacePopulated);
        tag.putBoolean("ClearingSanitized", this.clearingSanitized);
        if (this.homeGlade != null) {
            tag.putInt("HomeGladeX", this.homeGlade.getX());
            tag.putInt("HomeGladeY", this.homeGlade.getY());
            tag.putInt("HomeGladeZ", this.homeGlade.getZ());
        }
        for (int i = 0; i < 3; i++) {
            ItemStack stack = getNecklaceItem(i);
            if (!stack.isEmpty()) {
                tag.put("NecklaceItem" + i, stack.save(new CompoundTag()));
            }
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (this.hasCustomName()) {
            this.bossEvent.setName(this.getDisplayName());
        }
        this.necklacePopulated = tag.getBoolean("NecklacePopulated");
        this.clearingSanitized = tag.getBoolean("ClearingSanitized");
        if (tag.contains("HomeGladeX")) {
            this.homeGlade = new BlockPos(tag.getInt("HomeGladeX"), tag.getInt("HomeGladeY"), tag.getInt("HomeGladeZ"));
        } else if (this.isPersistenceRequired() && this.homeGlade == null) {
            this.homeGlade = this.blockPosition().immutable();
        }
        for (int i = 0; i < 3; i++) {
            String key = "NecklaceItem" + i;
            if (tag.contains(key)) {
                setNecklaceItem(i, ItemStack.of(tag.getCompound(key)));
            } else {
                setNecklaceItem(i, ItemStack.EMPTY);
            }
        }
        if (tag.getBoolean("Sleeping")) {
            this.entityData.set(DATA_STATE, STATE_SLEEPING);
            this.bossEvent.setVisible(false);
        } else if (this.isAlive()) {
            this.entityData.set(DATA_STATE, STATE_IDLE);
        }
    }

    // ------------------------------------------------------------------ sounds & boss properties

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isPersistenceRequired();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.55F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isHinoxSleeping() ? null : SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.15F, 0.5F);
    }

    // ------------------------------------------------------------------ boss combat AI goal

    private static final class HinoxBossCombatGoal extends Goal {

        private final Hinox hinox;

        private int repathTicks;

        HinoxBossCombatGoal(Hinox hinox) {
            this.hinox = hinox;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = hinox.getTarget();
            return target != null && target.isAlive() && !hinox.isHinoxSleeping() && hinox.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = hinox.getTarget();
            return target != null && target.isAlive() && !hinox.isHinoxSleeping() && hinox.isAlive();
        }

        @Override
        public void stop() {
            hinox.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = hinox.getTarget();
            if (target == null || !target.isAlive()) {
                return;
            }
            if (!hinox.isAwakeAndFree()) {
                return;
            }

            hinox.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = hinox.distanceToSqr(target);

            if (--repathTicks <= 0) {
                repathTicks = 8;
                hinox.getNavigation().moveTo(target, 1.05D);
            }

            if (hinox.globalAttackCooldown > 0) {
                return;
            }

            // 1. Ranged anti-kiting boulder/log throw (9..26 blocks away with line of sight)
            boolean canThrow = HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.hinoxThrowBoulders;
            if (
                canThrow && distSq >= 9.0D * 9.0D && distSq <= 26.0D * 26.0D && hinox.throwCooldown <= 0
                    && hinox.hasLineOfSight(
                        target
                    )
            ) {
                hinox.setBossState(STATE_THROW, 36 + ANIM_START_OFFSET_TICKS);
                hinox.throwCooldown = 130;
                hinox.globalAttackCooldown = 50;
                return;
            }

            // 2. Close-range combat kit
            if (distSq <= 6.6D * 6.6D) {
                int roll = hinox.random.nextInt(100);
                if (hinox.bellyFlopCooldown <= 0 && roll < 26) {
                    hinox.setBossState(STATE_BELLY_FLOP, 44 + ANIM_START_OFFSET_TICKS);
                    hinox.bellyFlopCooldown = 180;
                    hinox.globalAttackCooldown = 60;
                } else if (distSq <= 4.6D * 4.6D && roll < 58) {
                    hinox.setBossState(STATE_STOMP, 28 + ANIM_START_OFFSET_TICKS);
                    hinox.globalAttackCooldown = 42;
                } else if (roll < 78) {
                    hinox.setBossState(STATE_HAND_SLAM, 32 + ANIM_START_OFFSET_TICKS);
                    hinox.globalAttackCooldown = 44;
                } else {
                    hinox.setBossState(STATE_CLAP_SMASH, 30 + ANIM_START_OFFSET_TICKS);
                    hinox.globalAttackCooldown = 44;
                }
            }
        }
    }
}
