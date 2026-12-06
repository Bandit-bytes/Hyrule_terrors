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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Coordinates one-time safe surface spawning &amp; overhead canopy sanitization for:
 * <ul>
 * <li><b>grove=false (Lost Backpack Camp):</b> Clears overhanging forest canopy above the signal campfire, spawns a
 * waving Korok friend beside the campfire, and places a Lost Backpack Korok flopped in struggle pose 18–28 blocks away
 * on verified dry solid ground.</li>
 * <li><b>grove=true (Hestu's Korok Grove):</b> Clears natural forest canopy hanging above the glade (preserving the
 * grove's corner posts and persistent leaves), spawns persistent home-tethered Hestu on the center stump, and spawns
 * two persistent cheerful Korok friends on verified open floor tiles inside the glade.</li>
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

        Player nearby = sl.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 48.0D, false);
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
        // Trim any tall natural forest canopy hovering above the grove's 5-block corner canopies
        sanitizeOverheadCanopy(sl, pos, 6, 5, 15);

        HestuEntity hestu = EntityRegistry.HESTU.get().create(sl);
        if (hestu != null) {
            hestu.moveTo(pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, sl.random.nextFloat() * 360.0F, 0.0F);
            hestu.setHomePos(pos);
            hestu.setPersistenceRequired();
            sl.addFreshEntity(hestu);
        }

        // Spawn two grove Koroks on verified open inner-glade floor tiles (away from the (±3, ±3) corner oak posts)
        int[][] offsets = { { 2, 0 }, { -2, 0 }, { 0, 2 }, { 0, -2 } };
        KorokVariant[] grovePair = { KorokVariant.MAPLE, KorokVariant.HEART };
        int startIdx = sl.random.nextInt(offsets.length);
        for (int i = 0; i < grovePair.length; i++) {
            BlockPos spot = findOpenGladeSpot(sl, pos, offsets[(startIdx + i * 2) % offsets.length]);
            KorokEntity friend = grovePair[i].entityType().create(sl);
            if (friend != null) {
                friend.moveTo(
                    spot.getX() + 0.5D,
                    spot.getY() + 0.05D,
                    spot.getZ() + 0.5D,
                    sl.random.nextFloat() * 360.0F,
                    0.0F
                );
                friend.setHomePos(pos);
                friend.setPersistenceRequired();
                sl.addFreshEntity(friend);
            }
        }
    }

    private static BlockPos findOpenGladeSpot(ServerLevel sl, BlockPos center, int[] preferredOffset) {
        int[][] candidates = {
            preferredOffset,
            { -preferredOffset[0], -preferredOffset[1] },
            { preferredOffset[1], preferredOffset[0] },
            { -preferredOffset[1], -preferredOffset[0] },
            { 1, 0 },
            { -1, 0 }
        };
        for (int[] off : candidates) {
            BlockPos base = center.offset(off[0], 0, off[1]);
            for (int dy = 0; dy <= 1; dy++) {
                BlockPos test = base.above(dy);
                BlockState below = sl.getBlockState(test.below());
                BlockState at = sl.getBlockState(test);
                BlockState above = sl.getBlockState(test.above());
                if (
                    below.isSolid() && below.getFluidState().isEmpty()
                        && at.getCollisionShape(sl, test).isEmpty() && at.getFluidState().isEmpty()
                        && above.getCollisionShape(sl, test.above()).isEmpty()
                ) {
                    return test;
                }
            }
        }
        return center.above();
    }

    private static void spawnBackpackQuest(ServerLevel sl, BlockPos campPos) {
        // Trim overhanging natural forest canopy above the signal campfire so its smoke pillar rises unobstructed
        sanitizeOverheadCanopy(sl, campPos, 4, 3, 15);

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

        // 2. Find verified dry, solid, loaded ground 18–28 blocks away for the Lost Backpack Korok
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
        // Pass 1: ideal quest distance (18–28 blocks) on loaded dry terrain
        BlockPos found = searchDryRing(sl, campPos, rng, 18.0D, 28.0D, 36, 10);
        if (found != null) {
            return found;
        }
        // Pass 2: closer dry ring (10–18 blocks) in case rivers or steep cliffs border the outer ring
        found = searchDryRing(sl, campPos, rng, 10.0D, 18.0D, 32, 12);
        if (found != null) {
            return found;
        }
        // Pass 3: deterministic dry spot right near the camp perimeter (never in water!)
        for (int r = 6; r <= 12; r += 2) {
            for (int deg = 0; deg < 360; deg += 45) {
                double rad = Math.toRadians(deg);
                int tx = campPos.getX() + (int) Math.round(Math.cos(rad) * r);
                int tz = campPos.getZ() + (int) Math.round(Math.sin(rad) * r);
                BlockPos ok = validateDrySurface(sl, campPos, tx, tz, 14);
                if (ok != null) {
                    return ok;
                }
            }
        }
        return campPos.above();
    }

    private static BlockPos searchDryRing(
        ServerLevel sl,
        BlockPos campPos,
        RandomSource rng,
        double minDist,
        double maxDist,
        int attempts,
        int maxDeltaY
    ) {
        for (int attempt = 0; attempt < attempts; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0D;
            double dist = minDist + rng.nextDouble() * (maxDist - minDist);
            int tx = campPos.getX() + (int) Math.round(Math.cos(ang) * dist);
            int tz = campPos.getZ() + (int) Math.round(Math.sin(ang) * dist);
            BlockPos ok = validateDrySurface(sl, campPos, tx, tz, maxDeltaY);
            if (ok != null) {
                return ok;
            }
        }
        return null;
    }

    private static BlockPos validateDrySurface(ServerLevel sl, BlockPos campPos, int tx, int tz, int maxDeltaY) {
        BlockPos probe = new BlockPos(tx, campPos.getY(), tz);
        if (!sl.isLoaded(probe)) {
            return null;
        }
        int ty = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        if (ty <= sl.getSeaLevel() || Math.abs(ty - campPos.getY()) > maxDeltaY) {
            return null;
        }
        BlockPos candidate = new BlockPos(tx, ty, tz);
        BlockState below = sl.getBlockState(candidate.below());
        BlockState at = sl.getBlockState(candidate);
        BlockState above = sl.getBlockState(candidate.above());
        if (
            below.isSolid() && below.getFluidState().isEmpty() && !below.is(BlockTags.LEAVES)
                && at.getCollisionShape(sl, candidate).isEmpty() && at.getFluidState().isEmpty()
                && above.getCollisionShape(sl, candidate.above()).isEmpty() && above.getFluidState().isEmpty()
        ) {
            return candidate;
        }
        return null;
    }

    /**
     * Gently trims natural overhanging forest canopy &amp; floating tree-tops above a Korok Grove or Camp while
     * preserving persistent structure leaves and low decorative logs/posts.
     */
    private static void sanitizeOverheadCanopy(
        ServerLevel sl,
        BlockPos center,
        int radius,
        int logMinDy,
        int maxDy
    ) {
        int baseY = center.getY();
        int topY = Math.min(sl.getMaxBuildHeight() - 1, baseY + maxDy);
        double radSq = (radius + 0.5D) * (radius + 0.5D);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radSq) {
                    continue;
                }
                int wx = center.getX() + dx;
                int wz = center.getZ() + dz;
                for (int y = topY; y >= baseY; y--) {
                    int dy = y - baseY;
                    cursor.set(wx, y, wz);
                    BlockState state = sl.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }
                    boolean clear = false;
                    if (state.is(BlockTags.LEAVES)) {
                        clear = !state.hasProperty(LeavesBlock.PERSISTENT) || !state.getValue(LeavesBlock.PERSISTENT);
                    } else if (
                        state.is(Blocks.VINE) || state.is(Blocks.BEE_NEST) || state.is(Blocks.COCOA)
                            || state.is(Blocks.BROWN_MUSHROOM_BLOCK) || state.is(Blocks.RED_MUSHROOM_BLOCK)
                            || state.is(Blocks.MUSHROOM_STEM) || (dy >= 1 && state.is(Blocks.SNOW))
                    ) {
                        clear = true;
                    } else if (dy >= logMinDy && state.is(BlockTags.LOGS)) {
                        clear = true;
                    }
                    if (clear) {
                        sl.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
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
