package net.bandit.hyrule_terrors.entity.mobs;

import mod.azure.azurelib.common.util.MoveAnalysis;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.helper.HestuAnimationDispatcher;
import net.bandit.hyrule_terrors.helper.KorokAudioHelper;
import net.bandit.hyrule_terrors.item.item.KorokSatchelItem;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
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
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Hestu, the joyful maraca-shaking Korok musician!
 * <ul>
 * <li>Right-click while holding a Korok Satchel to expand its inventory capacity (9 -> 18 -> 27 -> 36 -> 54 slots) in
 * exchange for Korok Seeds, complete with his signature "Shaka-laka!" dance!</li>
 * <li>Right-click otherwise to open Hestu's Korok Shop and trade Korok Seeds for a Korok Satchel, Forest Dweller's
 * Sword, triple-shot Forest Dweller's Bow, Hestu's Gift, and woodland treasures.</li>
 * </ul>
 */
public class HestuEntity extends PathfinderMob implements Merchant {

    public static final int STATE_IDLE = 0;

    public static final int STATE_DANCE = 1;

    public static final int STATE_WAVE = 2;

    private static final ResourceLocation SHAKA_LAKA_ADV = HyruleTerrorsMod.modResource("shaka_laka");

    private static final ResourceLocation HESTUS_GIFT_ADV = HyruleTerrorsMod.modResource("hestus_gift");

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(
        HestuEntity.class,
        EntityDataSerializers.INT
    );

    private static final EntityDataAccessor<Integer> DATA_ACTION_SEQ = SynchedEntityData.defineId(
        HestuEntity.class,
        EntityDataSerializers.INT
    );

    public final HestuAnimationDispatcher animationDispatcher;

    private final MoveAnalysis moveAnalysis;

    @Nullable
    private Player tradingPlayer;

    @Nullable
    private MerchantOffers offers;

    @Nullable
    private BlockPos homePos;

    private int danceTicks;

    private int danceElapsed;

    private int waveTicks;

    private int waveCooldown = 40;

    private int lastAnimState = -1;

    private int lastActionSeq = -1;

    private boolean lastMoving = false;

    public HestuEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.animationDispatcher = new HestuAnimationDispatcher(this);
        this.moveAnalysis = new MoveAnalysis(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 60.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.21D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    public static boolean checkHestuSpawnRules(
        EntityType<HestuEntity> type,
        LevelAccessor level,
        MobSpawnType reason,
        BlockPos pos,
        RandomSource random
    ) {
        if (
            reason == MobSpawnType.SPAWNER || reason == MobSpawnType.COMMAND || reason == MobSpawnType.EVENT
                || reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.SPAWN_EGG
        ) {
            return true;
        }
        // Keep wandering Hestu genuinely rare even in low-animal-weight biomes (Meadows, Cherry Groves)
        if (random.nextInt(12) != 0) {
            return false;
        }
        BlockState below = level.getBlockState(pos.below());
        if (
            level.getRawBrightness(pos, 0) <= 8 || !below.isSolid() || !below.getFluidState().isEmpty()
                || below.is(BlockTags.LEAVES)
        ) {
            return false;
        }
        if (level instanceof ServerLevel sl) {
            return sl.getEntitiesOfClass(HestuEntity.class, new AABB(pos).inflate(128.0D)).isEmpty();
        }
        return true;
    }

    public void setHomePos(BlockPos pos) {
        this.homePos = pos.immutable();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, STATE_IDLE);
        builder.define(DATA_ACTION_SEQ, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.72D) {

            @Override
            public boolean canUse() {
                return HestuEntity.this.tradingPlayer == null
                    && HestuEntity.this.getHestuState() == STATE_IDLE
                    && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    public int getHestuState() {
        return this.entityData.get(DATA_STATE);
    }

    public void setHestuState(int state) {
        this.entityData.set(DATA_STATE, state);
        this.entityData.set(DATA_ACTION_SEQ, this.entityData.get(DATA_ACTION_SEQ) + 1);
    }

    public void triggerDance(int durationTicks) {
        this.danceTicks = Math.max(this.danceTicks, durationTicks);
        this.danceElapsed = 0;
        this.waveTicks = 0;
        this.setHestuState(STATE_DANCE);
    }

    public void triggerWave() {
        if (this.danceTicks > 0) {
            return;
        }
        this.waveTicks = 28;
        this.setHestuState(STATE_WAVE);
        if (this.level() instanceof ServerLevel sl) {
            KorokAudioHelper.playMaracaShake(sl, this.getX(), this.getY() + 1.6D, this.getZ(), 1.15F);
            sl.sendParticles(
                ParticleTypes.NOTE,
                this.getX(),
                this.getY() + 2.4D,
                this.getZ(),
                3,
                0.5D,
                0.3D,
                0.5D,
                0.15D
            );
        }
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
        this.homePos = this.blockPosition().immutable();
        if (reason == MobSpawnType.STRUCTURE || reason == MobSpawnType.SPAWN_EGG) {
            this.setPersistenceRequired();
        }
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        this.moveAnalysis.update();
        if (this.level().isClientSide) {
            updateClientAnimation();
        }
    }

    private void updateClientAnimation() {
        int state = getHestuState();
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
                case STATE_DANCE -> animationDispatcher.dance();
                case STATE_WAVE -> animationDispatcher.wave();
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
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }

        if (
            this.tradingPlayer != null && (!this.tradingPlayer.isAlive() || this.distanceToSqr(
                this.tradingPlayer
            ) > 64.0D)
        ) {
            this.setTradingPlayer(null);
        }

        if (this.danceTicks > 0) {
            this.getNavigation().stop();
            KorokAudioHelper.tickHestuDanceAudio(sl, this.getX(), this.getY(), this.getZ(), this.danceElapsed);
            this.danceElapsed++;
            this.danceTicks--;
            if (this.danceTicks == 0) {
                this.setHestuState(STATE_IDLE);
            }
            return;
        }

        if (this.waveTicks > 0) {
            this.getNavigation().stop();
            this.waveTicks--;
            if (this.waveTicks == 0) {
                this.setHestuState(STATE_IDLE);
            }
            return;
        }

        if (this.waveCooldown > 0) {
            this.waveCooldown--;
        } else if (this.tradingPlayer == null && this.tickCount % 20 == 0) {
            Player near = sl.getNearestPlayer(this, 9.0D);
            if (near != null && !near.isSpectator() && hasKorokSeeds(near)) {
                this.getLookControl().setLookAt(near, 30.0F, 30.0F);
                this.triggerWave();
                this.waveCooldown = 300;
            }
        }

        // Keep Hestu from wandering too far from his Korok Grove clearing
        if (this.homePos != null && this.tickCount % 80 == 0 && this.blockPosition().distSqr(this.homePos) > 196.0D) {
            this.getNavigation()
                .moveTo(this.homePos.getX() + 0.5D, this.homePos.getY(), this.homePos.getZ() + 0.5D, 0.85D);
        }
    }

    // ------------------------------------------------------------------ interaction: satchel upgrade & shop

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);

        // 1. Holding a Korok Satchel -> direct Hestu expansion ritual!
        if (held.getItem() instanceof KorokSatchelItem) {
            if (!this.level().isClientSide) {
                handleSatchelUpgrade(player, held);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // 2. Otherwise -> open Hestu's Korok Seed Shop!
        if (!this.level().isClientSide) {
            if (this.tradingPlayer != null && this.tradingPlayer != player) {
                return InteractionResult.CONSUME;
            }
            this.setTradingPlayer(player);
            this.openTradingScreen(
                player,
                Component.translatable("entity.hyrule_terrors.hestu.shop"),
                1
            );
            this.triggerWave();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    private void handleSatchelUpgrade(Player player, ItemStack satchel) {
        int currentTier = KorokSatchelItem.getTier(satchel);
        if (currentTier >= KorokSatchelItem.MAX_TIER) {
            this.triggerDance(32);
            player.displayClientMessage(
                Component.translatable(
                    "message.hyrule_terrors.hestu_satchel_max",
                    KorokSatchelItem.getSlotCount(currentTier)
                )
                    .withStyle(ChatFormatting.GOLD),
                true
            );
            return;
        }

        int cost = KorokSatchelItem.getUpgradeSeedCost(currentTier);
        int owned = countItem(player, ItemRegistry.KOROK_SEED.get());
        if (owned < cost && !player.getAbilities().instabuild) {
            this.triggerWave();
            player.displayClientMessage(
                Component.translatable(
                    "message.hyrule_terrors.hestu_need_seeds",
                    cost,
                    KorokSatchelItem.getSlotCount(currentTier + 1),
                    owned
                ).withStyle(ChatFormatting.YELLOW),
                true
            );
            return;
        }

        if (!player.getAbilities().instabuild) {
            consumeItem(player, ItemRegistry.KOROK_SEED.get(), cost);
        }
        int newTier = currentTier + 1;
        KorokSatchelItem.setTier(satchel, newTier);
        this.triggerDance(64);
        player.displayClientMessage(
            Component.translatable(
                "message.hyrule_terrors.hestu_upgraded",
                KorokSatchelItem.getSlotCount(newTier)
            ).withStyle(ChatFormatting.GREEN),
            true
        );

        if (this.level() instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            grantAdvancement(sl, sp, SHAKA_LAKA_ADV);
        }
    }

    private static boolean hasKorokSeeds(Player player) {
        return countItem(player, ItemRegistry.KOROK_SEED.get()) > 0;
    }

    private static int countItem(Player player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(item)) {
                total += s.getCount();
            }
        }
        return total;
    }

    private static void consumeItem(Player player, Item item, int count) {
        int remaining = count;
        for (int i = 0; i < player.getInventory().getContainerSize() && remaining > 0; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(item)) {
                int take = Math.min(remaining, s.getCount());
                s.shrink(take);
                remaining -= take;
            }
        }
    }

    private static void grantAdvancement(ServerLevel sl, ServerPlayer sp, ResourceLocation id) {
        AdvancementHolder adv = sl.getServer().getAdvancements().get(id);
        if (adv != null) {
            for (String c : sp.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                sp.getAdvancements().award(adv, c);
            }
        }
    }

    // ------------------------------------------------------------------ Merchant implementation

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.tradingPlayer = player;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        if (this.offers == null) {
            this.offers = buildOffers();
        }
        return this.offers;
    }

    private MerchantOffers buildOffers() {
        MerchantOffers list = new MerchantOffers();
        Item seed = ItemRegistry.KOROK_SEED.get();
        // 1. Korok Satchel (Tier 1, 9 slots) — expand it right in your hand by right-clicking Hestu!
        list.add(
            new MerchantOffer(new ItemCost(seed, 2), new ItemStack(ItemRegistry.KOROK_SATCHEL.get()), 999, 2, 0.0F)
        );
        // 2. Forest Dweller's Sword
        list.add(
            new MerchantOffer(
                new ItemCost(seed, 6),
                new ItemStack(ItemRegistry.FOREST_DWELLERS_SWORD.get()),
                999,
                5,
                0.0F
            )
        );
        // 3. Forest Dweller's Bow (Triple-Shot!)
        list.add(
            new MerchantOffer(
                new ItemCost(seed, 8),
                new ItemStack(ItemRegistry.FOREST_DWELLERS_BOW.get()),
                999,
                6,
                0.0F
            )
        );
        // 4. Hestu's Gift (Gleaming Golden Trophy Block!)
        list.add(
            new MerchantOffer(
                new ItemCost(seed, 16),
                new ItemStack(BlockRegistry.HESTUS_GIFT_ITEM.get()),
                999,
                15,
                0.0F
            )
        );
        // 5. Golden Apples (for befriending Koroks!)
        list.add(new MerchantOffer(new ItemCost(seed, 2), new ItemStack(Items.GOLDEN_APPLE, 2), 999, 2, 0.0F));
        // 6. Green & Red Rupees
        list.add(new MerchantOffer(new ItemCost(seed, 1), new ItemStack(ItemRegistry.RUPEE.get(), 3), 999, 1, 0.0F));
        list.add(
            new MerchantOffer(new ItemCost(seed, 5), new ItemStack(ItemRegistry.RUPEE_RED.get(), 1), 999, 4, 0.0F)
        );
        return list;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.triggerDance(64);
        if (this.level() instanceof ServerLevel sl && this.tradingPlayer instanceof ServerPlayer sp) {
            if (offer.getResult().is(BlockRegistry.HESTUS_GIFT_ITEM.get())) {
                grantAdvancement(sl, sp, HESTUS_GIFT_ADV);
            }
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        if (!this.level().isClientSide && !stack.isEmpty()) {
            KorokAudioHelper.playMaracaShake(this.level(), this.getX(), this.getY() + 1.6D, this.getZ(), 1.2F);
        }
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {}

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.NOTE_BLOCK_CHIME.value();
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide;
    }

    // ------------------------------------------------------------------ gentle protection & persistence

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return super.hurt(source, amount);
        }
        if (source.getEntity() instanceof Player p && p.isCreative()) {
            return super.hurt(source, amount);
        }
        if (!this.level().isClientSide) {
            KorokAudioHelper.playMaracaShake(this.level(), this.getX(), this.getY() + 1.6D, this.getZ(), 0.85F);
            this.level()
                .playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.AZALEA_LEAVES_BREAK,
                    SoundSource.NEUTRAL,
                    0.8F,
                    1.1F
                );
        }
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.isPersistenceRequired();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAMBOO_WOOD_STEP;
    }

    @Override
    protected float getSoundVolume() {
        return 0.45F;
    }

    @Override
    public float getVoicePitch() {
        return 0.9F + this.random.nextFloat() * 0.2F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.homePos != null) {
            tag.putInt("HomeX", this.homePos.getX());
            tag.putInt("HomeY", this.homePos.getY());
            tag.putInt("HomeZ", this.homePos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            this.homePos = new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ"));
        }
    }
}
