package net.bandit.hyrule_terrors.entity.mobs;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.ai.TerrorTargeting;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Skeletal Moblin that rises at night. Undead (MobType.UNDEAD), so Smite hurts it, healing potions
 * harm it, and it crumbles (burns) in daylight like the Stal monsters of Breath of the Wild.
 */
public class Stalmoblin extends AbstractTerrorMob {

    public Stalmoblin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 8;
        this.setMaxUpStep(1.0F);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return 1.95F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
            .add(Attributes.MAX_HEALTH, HyruleTerrorsMod.config.stalmoblinHealth)
            .add(Attributes.ATTACK_DAMAGE, HyruleTerrorsMod.config.stalmoblinAttackDamage)
            .add(Attributes.ATTACK_SPEED, 1.0)
            .add(Attributes.ATTACK_KNOCKBACK, 1.2)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
            .add(Attributes.FOLLOW_RANGE, 28.0)
            .add(Attributes.MOVEMENT_SPEED, HyruleTerrorsMod.config.stalmoblinMovementSpeed);
    }

    /**
     * Stalmoblins rise naturally across Hyrule after dark (without being rejected by vanilla's cave-biased sky-light
     * coin flips) and can also spawn in genuinely dark underground areas.
     */
    public static boolean checkStalmoblinSpawnRules(
        EntityType<Stalmoblin> type,
        ServerLevelAccessor level,
        MobSpawnType spawnType,
        BlockPos pos,
        RandomSource random
    ) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) {
            return false;
        }
        if (!level.getLevel().isDay() && level.getBrightness(LightLayer.BLOCK, pos) <= 4) {
            return true;
        }
        return Monster.isDarkEnoughToSpawn(level, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new StalmoblinMeleeAttackGoal(this, 1.25D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0F));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(
            3,
            new NearestAttackableTargetGoal<>(
                this,
                LivingEntity.class,
                10,
                true,
                false,
                TerrorTargeting::isWhitelistedTarget
            )
        );
    }

    @Override
    public void aiStep() {
        if (this.isAlive() && HyruleTerrorsMod.config.stalmoblinBurnsInDaylight && this.isSunBurnTick()) {
            this.setSecondsOnFire(8);
        }
        super.aiStep();
    }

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
        // Always hold weapons in the right hand so the club matches the right-arm overhead smash animation.
        this.setLeftHanded(false);

        // Usually a Spiked Moblin Club; otherwise whatever is lying around, often a monster's own arm.
        int roll = this.random.nextInt(10);
        ItemStack weapon = switch (roll) {
            case 0, 1, 2, 3, 4 -> new ItemStack(ItemRegistry.SPIKED_MOBLIN_CLUB.get());
            case 5, 6 -> new ItemStack(ItemRegistry.BOKOBLIN_ARM.get());
            case 7 -> new ItemStack(Items.STONE_AXE);
            default -> ItemStack.EMPTY;
        };
        if (!weapon.isEmpty()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            this.setDropChance(EquipmentSlot.MAINHAND, roll <= 4 ? 0.15F : 0.08F);
        }
        return data;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SKELETON_STEP, 0.2F, 0.8F);
    }

    /**
     * Custom windup-synced melee combat AI for the Stalmoblin matching its 0.50s overhead club slam and generous
     * hunched-forward + underfoot reach.
     */
    private static final class StalmoblinMeleeAttackGoal extends Goal {

        private static final int SWING_DURATION_TICKS = 24;

        private static final int IMPACT_TICK = 10;

        private static final int POST_SWING_COOLDOWN = 6;

        private static final double START_HORIZ_REACH = 2.95D;

        private static final double IMPACT_HORIZ_REACH = 3.35D;

        private static final double UNDERFOOT_RADIUS = 1.65D;

        private final Stalmoblin mob;

        private final double chaseSpeed;

        private int swingTicks;

        private int cooldownTicks;

        private int repathDelay;

        private boolean hitApplied;

        StalmoblinMeleeAttackGoal(Stalmoblin mob, double chaseSpeed) {
            this.mob = mob;
            this.chaseSpeed = chaseSpeed;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return isValidTarget(this.mob.getTarget());
        }

        @Override
        public boolean canContinueToUse() {
            return isValidTarget(this.mob.getTarget()) || this.swingTicks > 0;
        }

        @Override
        public void start() {
            this.mob.setAggressive(true);
            this.repathDelay = 0;
        }

        @Override
        public void stop() {
            this.mob.setAggressive(false);
            this.mob.getNavigation().stop();
            this.swingTicks = 0;
            this.hitApplied = false;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
            }

            LivingEntity target = this.mob.getTarget();
            if (target != null && target.isAlive()) {
                this.mob.getLookControl().setLookAt(target, 35.0F, 35.0F);
                faceTargetSmoothly(target, this.swingTicks > 0 ? 18.0F : 30.0F);
            }

            if (this.swingTicks > 0) {
                tickActiveSwing(target);
                return;
            }

            if (!isValidTarget(target)) {
                return;
            }

            double horizDist = horizontalDistance(target);

            if (this.cooldownTicks <= 0 && isInStartRange(target, horizDist)) {
                beginSwing(horizDist);
                return;
            }

            if (--this.repathDelay <= 0) {
                this.repathDelay = horizDist > 8.0D ? 8 : 4;
                if (horizDist > 1.35D) {
                    this.mob.getNavigation().moveTo(target, this.chaseSpeed);
                } else {
                    this.mob.getNavigation().stop();
                }
            }
        }

        private void beginSwing(double horizDist) {
            this.swingTicks = 1;
            this.hitApplied = false;
            this.mob.animationDispatcher.attack();
            if (horizDist <= 2.1D) {
                this.mob.getNavigation().stop();
            }
        }

        private void tickActiveSwing(@Nullable LivingEntity target) {
            this.swingTicks++;

            if (target != null && target.isAlive() && this.swingTicks < IMPACT_TICK) {
                double horizDist = horizontalDistance(target);
                if (horizDist > 2.2D && horizDist < 4.5D) {
                    this.mob.getNavigation().moveTo(target, this.chaseSpeed * 0.72D);
                } else {
                    this.mob.getNavigation().stop();
                }
            } else {
                this.mob.getNavigation().stop();
            }

            if (this.swingTicks == IMPACT_TICK && !this.hitApplied) {
                this.hitApplied = true;
                this.mob.swing(InteractionHand.MAIN_HAND);
                if (isValidTarget(target) && isInImpactRange(target)) {
                    this.mob.doHurtTarget(target);
                } else {
                    this.mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 0.65F);
                }
            }

            if (this.swingTicks >= SWING_DURATION_TICKS) {
                this.swingTicks = 0;
                this.hitApplied = false;
                this.cooldownTicks = POST_SWING_COOLDOWN;
            }
        }

        private boolean isInStartRange(LivingEntity target, double horizDist) {
            if (!hasVerticalOverlap(target)) {
                return false;
            }
            if (horizDist > START_HORIZ_REACH + target.getBbWidth() * 0.5D) {
                return false;
            }
            return horizDist <= 2.8D || this.mob.getSensing().hasLineOfSight(target);
        }

        private boolean isInImpactRange(LivingEntity target) {
            if (!hasVerticalOverlap(target)) {
                return false;
            }
            double dx = target.getX() - this.mob.getX();
            double dz = target.getZ() - this.mob.getZ();
            double horizDist = Math.hypot(dx, dz);
            double maxReach = IMPACT_HORIZ_REACH + target.getBbWidth() * 0.5D;
            if (horizDist > maxReach) {
                return false;
            }
            if (horizDist <= UNDERFOOT_RADIUS + target.getBbWidth() * 0.5D) {
                return true;
            }
            float yawRad = this.mob.getYRot() * Mth.DEG_TO_RAD;
            double lookX = -Mth.sin(yawRad);
            double lookZ = Mth.cos(yawRad);
            double dot = (dx * lookX + dz * lookZ) / Math.max(horizDist, 1.0E-4D);
            return dot >= 0.15D;
        }

        private boolean hasVerticalOverlap(LivingEntity target) {
            double mobMinY = this.mob.getY();
            double mobMaxY = mobMinY + this.mob.getBbHeight();
            double targetMinY = target.getY();
            double targetMaxY = targetMinY + target.getBbHeight();
            return targetMaxY >= mobMinY - 1.5D && targetMinY <= mobMaxY + 0.65D;
        }

        private double horizontalDistance(LivingEntity target) {
            return Math.hypot(target.getX() - this.mob.getX(), target.getZ() - this.mob.getZ());
        }

        private void faceTargetSmoothly(LivingEntity target, float maxTurn) {
            double dx = target.getX() - this.mob.getX();
            double dz = target.getZ() - this.mob.getZ();
            if (dx * dx + dz * dz < 1.0E-4D) {
                return;
            }
            float desiredYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float newYaw = Mth.approachDegrees(this.mob.getYRot(), desiredYaw, maxTurn);
            this.mob.setYRot(newYaw);
            this.mob.yBodyRot = newYaw;
        }

        private boolean isValidTarget(@Nullable LivingEntity target) {
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
                return false;
            }
            return true;
        }
    }
}
