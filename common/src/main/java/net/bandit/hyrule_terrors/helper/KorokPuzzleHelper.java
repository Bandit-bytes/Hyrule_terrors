package net.bandit.hyrule_terrors.helper;

import net.bandit.hyrule_terrors.HyruleTerrorsConfig;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;
import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Shared discovery burst for hidden Korok woodland puzzles: spawns a cheering Korok, awards a Korok Seed, plays the
 * rising woodland chime, and grants the Yahaha advancement.
 */
public final class KorokPuzzleHelper {

    private static final ResourceLocation YAHAHA_ADV = HyruleTerrorsMod.modResource("yahaha");

    private KorokPuzzleHelper() {}

    public static void solvePuzzle(ServerLevel level, BlockPos pos, @Nullable Player solver) {
        KorokVariant variant = KorokVariant.randomWild(level.random);
        KorokEntity korok = variant.entityType().create(level);
        if (korok != null) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 0.15D;
            double z = pos.getZ() + 0.5D;
            float yaw = solver != null ? (solver.getYRot() + 180.0F) : level.random.nextFloat() * 360.0F;
            korok.moveTo(x, y, z, yaw, 0.0F);
            korok.setDeltaMovement(0.0D, 0.28D, 0.0D);
            level.addFreshEntity(korok);
            korok.triggerDiscoveryCheer();
        } else {
            KorokAudioHelper.playYahahaChime(level, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D);
            KorokAudioHelper.spawnKorokConfetti(level, pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D, 2);
        }

        ItemStack seed = new ItemStack(ItemRegistry.KOROK_SEED.get(), 1);
        giveOrDrop(level, pos, solver, seed);

        // Occasional cozy woodland bonus (Apple or Green Rupee!)
        HyruleTerrorsConfig cfg = HyruleTerrorsMod.config;
        if ((cfg == null || cfg.korokSeedPuzzleBonusLoot) && level.random.nextFloat() < 0.35F) {
            ItemStack bonus = level.random.nextBoolean()
                ? new ItemStack(Items.APPLE, 1)
                : new ItemStack(ItemRegistry.RUPEE.get(), 1);
            giveOrDrop(level, pos, solver, bonus);
        }

        if (solver != null) {
            solver.displayClientMessage(
                Component.translatable("message." + HyruleTerrorsMod.MOD_ID + ".korok_yahaha")
                    .withStyle(ChatFormatting.GREEN),
                true
            );
            if (solver instanceof ServerPlayer sp) {
                AdvancementHolder adv = level.getServer().getAdvancements().get(YAHAHA_ADV);
                if (adv != null) {
                    for (String c : sp.getAdvancements().getOrStartProgress(adv).getRemainingCriteria()) {
                        sp.getAdvancements().award(adv, c);
                    }
                }
                NaviManager.onKorokDiscovered(sp);
            }
        }
    }

    private static void giveOrDrop(ServerLevel level, BlockPos pos, @Nullable Player solver, ItemStack stack) {
        if (solver != null && solver.addItem(stack)) {
            return;
        }
        ItemEntity drop = new ItemEntity(
            level,
            pos.getX() + 0.5D,
            pos.getY() + 0.55D,
            pos.getZ() + 0.5D,
            stack
        );
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
    }
}
