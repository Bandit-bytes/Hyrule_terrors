package net.bandit.hyrule_terrors.entity.mobs;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.helper.FairyAnimationDispatcher;
import net.bandit.hyrule_terrors.item.armor.sets.StealthArmorItem;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.advancements.Advancement;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Breath of the Wild glowing pink Fairy fluttering around Great Fairy Fountains and blooming groves.
 * <ul>
 * <li>Shy around noisy players: sprints or uncrouched footsteps startle it upward and away.</li>
 * <li>Sneaking (or drinking a Sneaky Elixir) lets players approach and bottle it with a Glass Bottle.</li>
 * <li>Bottled Fairies automatically revive their bearer from fatal damage, or heal / release on right-click.</li>
 * </ul>
 */
public class FairyEntity extends PathfinderMob {

    private static final ResourceLocation FAIRY_CATCHER_ADVANCEMENT = HyruleTerrorsMod.modResource("fairy_catcher");

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(
        FairyEntity.class,
        EntityDataSerializers.INT
    );

    public final FairyAnimationDispatcher animationDispatcher;

    @Nullable
    private BlockPos homePos;

    private boolean variantExplicitlySet;

    private double orbitAngle;

    private double orbitSpeed;

    private double orbitRadius;

    private double hoverHeight;

    private int fleeTicks;

    private Vec3 fleeDir = Vec3.ZERO;

    private boolean startedClientAnim;

    public FairyEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 0;
        this.animationDispatcher = new FairyAnimationDispatcher(this);
        this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0D;
        this.orbitSpeed = (this.random.nextBoolean() ? 1.0D : -1.0D) * (0.028D + this.random.nextDouble() * 0.018D);
        this.orbitRadius = 1.6D + this.random.nextDouble() * 2.8D;
        this.hoverHeight = 1.3D + this.random.nextDouble() * 1.9D;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 6.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.FLYING_SPEED, 0.35D);
    }

    public static boolean checkFairySpawnRules(
        EntityType<FairyEntity> type,
        LevelAccessor level,
        MobSpawnType reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (reason == MobSpawnType.SPAWNER || reason == MobSpawnType.COMMAND || reason == MobSpawnType.EVENT) {
            return true;
        }
        return level.getRawBrightness(pos, 0) > 7 && level.getBlockState(pos).isAir();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT, FairyVariant.PINK.id());
    }

    public FairyVariant getVariant() {
        return FairyVariant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(FairyVariant variant) {
        this.entityData.set(DATA_VARIANT, (variant != null ? variant : FairyVariant.PINK).id());
        this.variantExplicitlySet = true;
    }

    public void setHomePos(@Nullable BlockPos pos) {
        this.homePos = pos != null ? pos.immutable() : null;
    }

    @Nullable
    public BlockPos getHomePos() {
        return this.homePos;
    }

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
        if (!this.variantExplicitlySet) {
            this.setVariant(FairyVariant.randomWeighted(level.getRandom()));
        }
        if (this.homePos == null) {
            this.homePos = this.blockPosition().immutable();
        }
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (!startedClientAnim) {
                startedClientAnim = true;
                animationDispatcher.flutter();
            }
            if (this.tickCount % 3 == 0) {
                FairyVariant variant = this.getVariant();
                this.level()
                    .addParticle(
                        variant.dustParticle(0.75F),
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.3D,
                        this.getY() + 0.3D + (this.random.nextDouble() - 0.5D) * 0.2D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.3D,
                        0.0D,
                        0.01D,
                        0.0D
                    );
            }
            if (this.tickCount % 8 == 0) {
                this.level()
                    .addParticle(
                        ParticleTypes.END_ROD,
                        this.getX() + (this.random.nextDouble() - 0.5D) * 0.24D,
                        this.getY() + 0.28D + (this.random.nextDouble() - 0.5D) * 0.18D,
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 0.24D,
                        0.0D,
                        0.01D,
                        0.0D
                    );
            }
            return;
        }

        if (this.homePos == null) {
            this.homePos = this.blockPosition().immutable();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean shy = cfg == null || cfg.fairyFleesUnlessSneaking;

        // BotW stealth check: startled by noisy (non-crouching, non-invisible) players getting close!
        if (shy && this.fleeTicks <= 0 && this.tickCount % 5 == 0) {
            Player noisy = this.level()
                .getNearestPlayer(this.getX(), this.getY(), this.getZ(), 4.6D, e -> {
                    if (!(e instanceof Player p) || !p.isAlive() || p.isCreative() || p.isSpectator()) {
                        return false;
                    }
                    return !p.isCrouching() && !StealthArmorItem.isSilenced(p);
                });
            if (noisy != null) {
                Vec3 away = this.position().subtract(noisy.position());
                double horiz = Math.max(0.2D, Math.hypot(away.x, away.z));
                this.fleeDir = new Vec3((away.x / horiz) * 0.19D, 0.14D, (away.z / horiz) * 0.19D);
                this.fleeTicks = 32;
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(
                        ParticleTypes.END_ROD,
                        this.getX(),
                        this.getY() + 0.3D,
                        this.getZ(),
                        6,
                        0.2D,
                        0.2D,
                        0.2D,
                        0.04D
                    );
                }
            }
        }

        Vec3 desiredVel;
        if (this.fleeTicks > 0) {
            this.fleeTicks--;
            desiredVel = this.fleeDir;
        } else {
            this.orbitAngle += this.orbitSpeed;
            BlockPos anchor = this.homePos != null ? this.homePos : this.blockPosition();
            double tx = anchor.getX() + 0.5D + Math.cos(this.orbitAngle) * this.orbitRadius;
            double tz = anchor.getZ() + 0.5D + Math.sin(this.orbitAngle * 1.15D) * this.orbitRadius;
            double ty = anchor.getY() + this.hoverHeight + Math.sin(this.orbitAngle * 2.0D) * 0.45D;

            // Keep comfortably above ground or water surface
            BlockPos below = BlockPos.containing(tx, ty - 0.8D, tz);
            if (!this.level().getBlockState(below).isAir()) {
                ty = Math.max(ty, below.getY() + 1.4D);
            }

            Vec3 toTarget = new Vec3(tx - this.getX(), ty - this.getY(), tz - this.getZ());
            double len = toTarget.length();
            double speed = Math.min(0.11D, len * 0.09D);
            desiredVel = len > 0.05D ? toTarget.scale(speed / len) : Vec3.ZERO;
        }

        Vec3 smoothVel = this.getDeltaMovement().lerp(desiredVel, 0.18D);
        this.setDeltaMovement(smoothVel);

        if (smoothVel.horizontalDistanceSqr() > 1.0E-4D) {
            float targetYaw = (float) (Mth.atan2(smoothVel.z, smoothVel.x) * (180.0D / Math.PI)) - 90.0F;
            this.setYRot(Mth.rotLerp(0.15F, this.getYRot(), targetYaw));
            this.yBodyRot = this.getYRot();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        boolean requireBottle = cfg == null || cfg.fairyRequireGlassBottle;

        FairyVariant variant = this.getVariant();
        boolean hasBottle = held.is(Items.GLASS_BOTTLE);
        if (requireBottle && !hasBottle) {
            if (!this.level().isClientSide) {
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.fairy_need_bottle")
                        .withStyle(variant.chatColor()),
                    true
                );
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (!this.level().isClientSide) {
            if (hasBottle && !player.getAbilities().instabuild) {
                held.shrink(1);
            }
            ItemStack bottled = new ItemStack(variant.bottledItem().get());
            if (!player.addItem(bottled)) {
                player.drop(bottled, false);
            }

            if (this.level() instanceof ServerLevel sl) {
                sl.playSound(
                    null,
                    this.getX(),
                    this.getY() + 0.3D,
                    this.getZ(),
                    SoundRegistry.FAIRY_CATCH.get(),
                    SoundSource.NEUTRAL,
                    1.0F,
                    1.0F
                );
                sl.sendParticles(
                    variant.dustParticle(1.1F),
                    this.getX(),
                    this.getY() + 0.3D,
                    this.getZ(),
                    18,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.04D
                );
                sl.sendParticles(
                    ParticleTypes.END_ROD,
                    this.getX(),
                    this.getY() + 0.3D,
                    this.getZ(),
                    14,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.06D
                );
                sl.sendParticles(
                    ParticleTypes.HEART,
                    this.getX(),
                    this.getY() + 0.45D,
                    this.getZ(),
                    5,
                    0.25D,
                    0.25D,
                    0.25D,
                    0.03D
                );
                if (player instanceof ServerPlayer sp) {
                    Advancement adv = sl.getServer().getAdvancements().getAdvancement(FAIRY_CATCHER_ADVANCEMENT);
                    if (adv != null) {
                        for (String criterion : sp.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                            sp.getAdvancements().award(adv, criterion);
                        }
                    }
                }
            }

            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.fairy_caught").withStyle(variant.chatColor()),
                true
            );
            this.discard();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isPersistenceRequired() && distanceToClosestPlayer > 48.0D * 48.0D;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected float getSoundVolume() {
        return 0.35F;
    }

    @Override
    public float getVoicePitch() {
        return 1.55F + this.random.nextFloat() * 0.25F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getVariant().id());
        if (this.homePos != null) {
            tag.putInt("HomeX", this.homePos.getX());
            tag.putInt("HomeY", this.homePos.getY());
            tag.putInt("HomeZ", this.homePos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("VariantName")) {
            this.setVariant(FairyVariant.byName(tag.getString("VariantName")));
        } else if (tag.contains("Variant")) {
            this.setVariant(FairyVariant.byId(tag.getInt("Variant")));
        }
        if (tag.contains("HomeX")) {
            this.homePos = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
    }
}
