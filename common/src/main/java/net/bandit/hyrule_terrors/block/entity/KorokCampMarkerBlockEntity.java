package net.bandit.hyrule_terrors.block.entity;

import net.bandit.hyrule_terrors.block.KorokCampMarkerBlock;
import net.bandit.hyrule_terrors.entity.mobs.HestuEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Coordinates one-time safe surface spawning for:
 * <ul>
 * <li><b>grove=false (Lost Backpack Camp):</b> Spawns a waving Korok friend beside the campfire and a lost Backpack
 * Korok flopped in struggle pose 22–34 blocks away on safe dry ground.</li>
 * <li><b>grove=true (Hestu's Korok Grove):</b> Spawns persistent Hestu on the woodland glade stage along with two
 * cheerful Korok friends.</li>
 * </ul>
 */
public class KorokCampMarkerBlockEntity extends BlockEntity {

    private boolean spawned;

    private int checkCooldown = 15;

    public KorokCampMarkerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockRegistry.KOROK_CAMP_MARKER_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, KorokCampMarkerBlockEntity be) {
        if (be.spawned || !(level instanceof ServerLevel sl)) {
            return;
        }
        if (be.checkCooldown > 0) {
            be.checkCooldown--;
            return;
        }
        be.checkCooldown = 20;

        Player nearby = sl.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 56.0D, false);
        if (nearby == null) {
            return;
        }

        be.spawned = true;
        be.setChanged();

        if (state.getValue(KorokCampMarkerBlock.GROVE)) {
            spawnHestuGrove(sl, pos);
        } else {
            spawnBackpackQuest(sl, pos);
        }
    }

    private static void spawnHestuGrove(ServerLevel sl, BlockPos pos) {
        HestuEntity hestu = EntityRegistry.HESTU.get().create(sl);
        if (hestu != null) {
            hestu.moveTo(pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, sl.random.nextFloat() * 360.0F, 0.0F);
            hestu.setPersistenceRequired();
            sl.addFreshEntity(hestu);
        }
        KorokVariant[] grovePair = { KorokVariant.MAPLE, KorokVariant.HEART };
        for (int i = 0; i < grovePair.length; i++) {
            double ang = i * Math.PI + sl.random.nextDouble() * 0.8D;
            int kx = pos.getX() + (int) Math.round(Math.cos(ang) * 3.0D);
            int kz = pos.getZ() + (int) Math.round(Math.sin(ang) * 3.0D);
            int ky = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, kx, kz);
            KorokEntity friend = grovePair[i].entityType().create(sl);
            if (friend != null) {
                friend.moveTo(kx + 0.5D, ky, kz + 0.5D, sl.random.nextFloat() * 360.0F, 0.0F);
                friend.setPersistenceRequired();
                sl.addFreshEntity(friend);
            }
        }
    }

    private static void spawnBackpackQuest(ServerLevel sl, BlockPos campPos) {
        RandomSource rng = sl.random;

        // 1. Spawn the waving camp friend right beside the camp marker
        KorokVariant friendVariant = KorokVariant.randomWild(rng);
        KorokEntity campFriend = friendVariant.entityType().create(sl);
        if (campFriend != null) {
            campFriend.moveTo(
                campPos.getX() + 0.5D,
                campPos.getY() + 0.65D,
                campPos.getZ() + 0.5D,
                rng.nextFloat() * 360.0F,
                0.0F
            );
            campFriend.setCampFriend(campPos);
            sl.addFreshEntity(campFriend);
        }

        // 2. Find safe dry ground 22–34 blocks away for the Lost Backpack Korok!
        BlockPos lostPos = findSafeLostSpot(sl, campPos, rng);
        KorokEntity backpack = EntityRegistry.KOROK_BACKPACK.get().create(sl);
        if (backpack != null) {
            double dx = campPos.getX() - lostPos.getX();
            double dz = campPos.getZ() - lostPos.getZ();
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            backpack.moveTo(lostPos.getX() + 0.5D, lostPos.getY(), lostPos.getZ() + 0.5D, yaw, 0.0F);
            backpack.setLostBackpack(campPos);
            sl.addFreshEntity(backpack);
        }
    }

    private static BlockPos findSafeLostSpot(ServerLevel sl, BlockPos campPos, RandomSource rng) {
        for (int attempt = 0; attempt < 28; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = 22.0D + rng.nextDouble() * 12.0D;
            int tx = campPos.getX() + (int) Math.round(Math.cos(ang) * dist);
            int tz = campPos.getZ() + (int) Math.round(Math.sin(ang) * dist);
            int ty = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
            if (Math.abs(ty - campPos.getY()) > 12) {
                continue;
            }
            BlockPos candidate = new BlockPos(tx, ty, tz);
            BlockState below = sl.getBlockState(candidate.below());
            BlockState at = sl.getBlockState(candidate);
            if (
                below.isSolid() && below.getFluidState().isEmpty() && at.isAir() && sl.getBlockState(candidate.above())
                    .isAir()
            ) {
                return candidate;
            }
        }
        // Fallback 16 blocks east on surface
        int fx = campPos.getX() + 16;
        int fz = campPos.getZ();
        int fy = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fx, fz);
        return new BlockPos(fx, fy, fz);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Spawned", this.spawned);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.spawned = tag.getBoolean("Spawned");
    }
}
