package net.bandit.hyrule_terrors.block.entity;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.CookingPotBlock;
import net.bandit.hyrule_terrors.bloodmoon.BloodMoonManager;
import net.bandit.hyrule_terrors.cooking.BotwCookingRecipes;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Holds up to 5 tossed-in BotW ingredients, drives the lively 3.2-second bouncing-pot cooking sequence with particles
 * and chimes, and pops out hot 3D cooked meals (including Blood Moon Critical Cooks!).
 */
public class CookingPotBlockEntity extends BlockEntity {

    public static final int MAX_INGREDIENTS = 5;

    /** Matches the ~3.15s cooking_jingle.ogg rhythm! */
    public static final int COOK_DURATION_TICKS = 64;

    /** Auto-starts simmering after 3 seconds of no new ingredients tossed in. */
    public static final int AUTO_START_DELAY_TICKS = 60;

    private static final ResourceLocation WILDERNESS_CHEF_ADVANCEMENT = HyruleTerrorsMod.modResource("wilderness_chef");

    private final NonNullList<ItemStack> ingredients = NonNullList.withSize(MAX_INGREDIENTS, ItemStack.EMPTY);

    private int cookingTicks = 0;

    private int idleAutoStartTimer = 0;

    @Nullable
    private UUID lastCookId;

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(BlockRegistry.COOKING_POT_BE.get(), pos, state);
    }

    public NonNullList<ItemStack> getIngredients() {
        return ingredients;
    }

    public int getIngredientCount() {
        int n = 0;
        for (ItemStack s : ingredients) {
            if (!s.isEmpty()) {
                n++;
            }
        }
        return n;
    }

    public boolean isCooking() {
        return cookingTicks > 0;
    }

    public int getCookingTicks() {
        return cookingTicks;
    }

    public boolean addIngredient(ItemStack singleCopy, @Nullable Player player) {
        if (isCooking()) {
            return false;
        }
        for (int i = 0; i < MAX_INGREDIENTS; i++) {
            if (ingredients.get(i).isEmpty()) {
                ingredients.set(i, singleCopy);
                if (player != null) {
                    lastCookId = player.getUUID();
                }
                idleAutoStartTimer = AUTO_START_DELAY_TICKS;
                syncToClients();

                if (getIngredientCount() >= MAX_INGREDIENTS) {
                    startCooking(player);
                }
                return true;
            }
        }
        return false;
    }

    public ItemStack popLastIngredient() {
        if (isCooking()) {
            return ItemStack.EMPTY;
        }
        for (int i = MAX_INGREDIENTS - 1; i >= 0; i--) {
            ItemStack s = ingredients.get(i);
            if (!s.isEmpty()) {
                ingredients.set(i, ItemStack.EMPTY);
                idleAutoStartTimer = getIngredientCount() > 0 ? AUTO_START_DELAY_TICKS : 0;
                syncToClients();
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean startCooking(@Nullable Player player) {
        if (isCooking() || getIngredientCount() <= 0 || this.level == null) {
            return false;
        }
        if (player != null) {
            lastCookId = player.getUUID();
        }
        cookingTicks = 1;
        idleAutoStartTimer = 0;
        syncToClients();

        if (!this.level.isClientSide) {
            this.level.playSound(
                null,
                this.worldPosition,
                SoundRegistry.COOKING_JINGLE.get(),
                SoundSource.BLOCKS,
                1.0F,
                1.0F
            );
        }
        return true;
    }

    public void dropContents() {
        if (this.level != null && !this.level.isClientSide) {
            for (int i = 0; i < MAX_INGREDIENTS; i++) {
                ItemStack s = ingredients.get(i);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(
                        this.level,
                        this.worldPosition.getX() + 0.5D,
                        this.worldPosition.getY() + 0.6D,
                        this.worldPosition.getZ() + 0.5D,
                        s
                    );
                    ingredients.set(i, ItemStack.EMPTY);
                }
            }
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity be) {
        boolean lit = state.hasProperty(CookingPotBlock.LIT) && state.getValue(CookingPotBlock.LIT);
        RandomSource rng = level.random;
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY();
        double cz = pos.getZ() + 0.5D;

        if (lit) {
            // Cozy campfire flame & ember flicker underneath the pot
            if (rng.nextInt(5) == 0) {
                level.addParticle(
                    ParticleTypes.FLAME,
                    cx + (rng.nextDouble() - 0.5D) * 0.28D,
                    cy + 0.22D,
                    cz + (rng.nextDouble() - 0.5D) * 0.28D,
                    0.0D,
                    0.015D,
                    0.0D
                );
            }
            if (rng.nextInt(14) == 0) {
                level.addParticle(
                    ParticleTypes.SMOKE,
                    cx + (rng.nextDouble() - 0.5D) * 0.32D,
                    cy + 0.85D,
                    cz + (rng.nextDouble() - 0.5D) * 0.32D,
                    0.0D,
                    0.025D,
                    0.0D
                );
            }
        }

        if (be.cookingTicks > 0) {
            be.cookingTicks = Math.min(COOK_DURATION_TICKS, be.cookingTicks + 1);
            // Lively boiling steam & bouncing campfire sparks while the pot sings!
            if (be.cookingTicks % 2 == 0) {
                level.addParticle(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    cx + (rng.nextDouble() - 0.5D) * 0.35D,
                    cy + 0.92D,
                    cz + (rng.nextDouble() - 0.5D) * 0.35D,
                    (rng.nextDouble() - 0.5D) * 0.01D,
                    0.045D,
                    (rng.nextDouble() - 0.5D) * 0.01D
                );
            }
            if (be.cookingTicks % 6 == 0) {
                level.addParticle(
                    ParticleTypes.LAVA,
                    cx + (rng.nextDouble() - 0.5D) * 0.25D,
                    cy + 0.25D,
                    cz + (rng.nextDouble() - 0.5D) * 0.25D,
                    0.0D,
                    0.04D,
                    0.0D
                );
            }
            if (be.cookingTicks % 8 == 0) {
                level.addParticle(
                    ParticleTypes.NOTE,
                    cx + (rng.nextDouble() - 0.5D) * 0.45D,
                    cy + 1.05D,
                    cz + (rng.nextDouble() - 0.5D) * 0.45D,
                    rng.nextInt(12) / 24.0D,
                    0.0D,
                    0.0D
                );
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity be) {
        boolean lit = state.hasProperty(CookingPotBlock.LIT) && state.getValue(CookingPotBlock.LIT);
        if (!lit) {
            if (be.cookingTicks > 0) {
                be.cookingTicks = 0;
                be.syncToClients();
            }
            return;
        }

        if (be.cookingTicks > 0) {
            be.cookingTicks++;
            if (be.cookingTicks >= COOK_DURATION_TICKS) {
                be.finishCooking((ServerLevel) level);
            }
            return;
        }

        if (be.idleAutoStartTimer > 0 && be.getIngredientCount() > 0) {
            be.idleAutoStartTimer--;
            if (be.idleAutoStartTimer == 0) {
                be.startCooking(null);
            }
        }
    }

    private void finishCooking(ServerLevel level) {
        List<ItemStack> batch = new ArrayList<>();
        for (int i = 0; i < MAX_INGREDIENTS; i++) {
            ItemStack s = ingredients.get(i);
            if (!s.isEmpty()) {
                batch.add(s.copy());
                ingredients.set(i, ItemStack.EMPTY);
            }
        }
        cookingTicks = 0;
        idleAutoStartTimer = 0;
        syncToClients();

        boolean bloodMoon = BloodMoonManager.isBloodMoonActive(level)
            && (HyruleTerrorsMod.config == null || HyruleTerrorsMod.config.cookingBloodMoonCritical);
        BotwCookingRecipes.CookResult res = BotwCookingRecipes.resolve(batch, bloodMoon, level.random);

        double cx = this.worldPosition.getX() + 0.5D;
        double cy = this.worldPosition.getY() + 0.95D;
        double cz = this.worldPosition.getZ() + 0.5D;

        ItemEntity popped = new ItemEntity(level, cx, cy, cz, res.output());
        popped.setDeltaMovement(
            (level.random.nextDouble() - 0.5D) * 0.08D,
            0.28D,
            (level.random.nextDouble() - 0.5D) * 0.08D
        );
        popped.setPickUpDelay(8);
        level.addFreshEntity(popped);

        if (res.dubious()) {
            level.playSound(
                null,
                this.worldPosition,
                SoundRegistry.COOKING_DUBIOUS.get(),
                SoundSource.BLOCKS,
                1.0F,
                1.0F
            );
            level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy, cz, 14, 0.25D, 0.2D, 0.25D, 0.03D);
            level.sendParticles(ParticleTypes.WITCH, cx, cy, cz, 12, 0.3D, 0.25D, 0.3D, 0.04D);
        } else {
            level.playSound(
                null,
                this.worldPosition,
                SoundRegistry.COOKING_SUCCESS.get(),
                SoundSource.BLOCKS,
                1.0F,
                res.critical() ? 1.12F : 1.0F
            );
            level.sendParticles(
                ParticleTypes.HEART,
                cx,
                cy + 0.15D,
                cz,
                res.critical() ? 10 : 5,
                0.35D,
                0.25D,
                0.35D,
                0.04D
            );
            level.sendParticles(
                ParticleTypes.END_ROD,
                cx,
                cy + 0.1D,
                cz,
                res.critical() ? 18 : 10,
                0.35D,
                0.3D,
                0.35D,
                0.06D
            );
        }

        if (lastCookId != null && level.getPlayerByUUID(lastCookId) instanceof ServerPlayer sp) {
            if (res.dubious()) {
                sp.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.cooking_dubious")
                        .withStyle(ChatFormatting.DARK_PURPLE),
                    true
                );
            } else if (res.critical() && bloodMoon) {
                sp.displayClientMessage(
                    Component.translatable(
                        "message.hyrule_terrors.cooking_blood_moon_crit",
                        res.output().getHoverName()
                    )
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                    true
                );
            } else if (res.critical()) {
                sp.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.cooking_critical", res.output().getHoverName())
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                    true
                );
            } else {
                sp.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.cooking_done", res.output().getHoverName())
                        .withStyle(ChatFormatting.GREEN),
                    true
                );
            }
            if (!res.dubious()) {
                AdvancementHolder adv = level.getServer().getAdvancements().get(WILDERNESS_CHEF_ADVANCEMENT);
                if (adv != null) {
                    for (String criterion : sp.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                        sp.getAdvancements().award(adv, criterion);
                    }
                }
            }
        }
    }

    public void syncToClients() {
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState st = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, st, st, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, ingredients, true, registries);
        tag.putInt("CookingTicks", cookingTicks);
        tag.putInt("AutoStartTimer", idleAutoStartTimer);
        if (lastCookId != null) {
            tag.putUUID("LastCook", lastCookId);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ingredients.clear();
        ContainerHelper.loadAllItems(tag, ingredients, registries);
        cookingTicks = tag.getInt("CookingTicks");
        idleAutoStartTimer = tag.getInt("AutoStartTimer");
        lastCookId = tag.hasUUID("LastCook") ? tag.getUUID("LastCook") : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
