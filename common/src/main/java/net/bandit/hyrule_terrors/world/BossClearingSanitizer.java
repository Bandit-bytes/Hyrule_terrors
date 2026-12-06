package net.bandit.hyrule_terrors.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One-time vegetation &amp; canopy sanitizer for structure-spawned Hinox Clearings and Ancient Guardian Ruins. Removes
 * encroaching natural trees, overhanging canopies, vines, and huge mushrooms around the boss spawn without dropping
 * messy items or disturbing intentional structure blocks (such as Hinox Clearing fallen logs, rim stumps, and ruin
 * stonework).
 */
public final class BossClearingSanitizer {

    private BossClearingSanitizer() {}

    /**
     * Sweeps a cylindrical dome around {@code center} and removes natural foliage/trunks obstructing the boss arena.
     *
     * @param level              server level
     * @param center             boss feet position (floor level + 1)
     * @param clearRadius        inner clearing radius where trunks and foliage are removed
     * @param canopyRadius       wider upper-canopy radius (dy &gt;= 2) for overhanging branches and leaves
     * @param height             vertical sweep height above {@code center.getY()}
     * @param preserveFallenLogs if true, preserves Hinox Clearing's decorative rim horizontal logs and 1-2 block stumps
     */
    public static void sanitize(
        ServerLevel level,
        BlockPos center,
        int clearRadius,
        int canopyRadius,
        int height,
        boolean preserveFallenLogs
    ) {
        int maxR = Math.max(clearRadius, canopyRadius);
        double clearRadSq = (clearRadius + 0.5D) * (clearRadius + 0.5D);
        double canopyRadSq = (canopyRadius + 0.5D) * (canopyRadius + 0.5D);
        int baseY = center.getY();
        int maxY = Math.min(level.getMaxBuildHeight() - 1, baseY + height);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -maxR; dx <= maxR; dx++) {
            for (int dz = -maxR; dz <= maxR; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > canopyRadSq) {
                    continue;
                }
                boolean inCore = distSq <= clearRadSq;
                int wx = center.getX() + dx;
                int wz = center.getZ() + dz;

                // Evaluate once per column whether a standing tree trunk occupies this column
                boolean upperTreeInColumn = false;
                if (preserveFallenLogs && inCore && distSq >= 24) {
                    upperTreeInColumn = hasUpperTrunkInColumn(level, wx, baseY, wz, maxY);
                }

                for (int y = maxY; y >= baseY; y--) {
                    int dy = y - baseY;
                    if (!inCore && dy < 2) {
                        continue;
                    }
                    cursor.set(wx, y, wz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) {
                        continue;
                    }

                    boolean remove = shouldClearBlock(
                        state,
                        dy,
                        distSq,
                        inCore,
                        preserveFallenLogs,
                        upperTreeInColumn
                    );
                    if (remove) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private static boolean shouldClearBlock(
        BlockState state,
        int dy,
        int distSq,
        boolean inCore,
        boolean preserveFallenLogs,
        boolean upperTreeInColumn
    ) {
        // Natural (non-persistent) tree leaves
        if (state.is(BlockTags.LEAVES)) {
            return !state.hasProperty(LeavesBlock.PERSISTENT) || !state.getValue(LeavesBlock.PERSISTENT);
        }

        // Natural vines, saplings, bee nests, cocoa, bamboo, mangrove roots, huge mushrooms
        if (
            state.is(BlockTags.SAPLINGS)
                || state.is(Blocks.VINE)
                || state.is(Blocks.BEE_NEST)
                || state.is(Blocks.COCOA)
                || state.is(Blocks.BAMBOO)
                || state.is(Blocks.BAMBOO_SAPLING)
                || state.is(Blocks.MANGROVE_ROOTS)
                || state.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(Blocks.BROWN_MUSHROOM_BLOCK)
                || state.is(Blocks.RED_MUSHROOM_BLOCK)
                || state.is(Blocks.MUSHROOM_STEM)
        ) {
            return true;
        }

        // Tall obstructing flora inside the inner clearing
        if (
            inCore && (state.is(Blocks.CACTUS) || state.is(Blocks.SUGAR_CANE) || state.is(Blocks.BIG_DRIPLEAF)
                || state.is(Blocks.BIG_DRIPLEAF_STEM))
        ) {
            return true;
        }

        // Floating snow layers that were resting on removed canopy leaves (keep ground snow at dy == 0)
        if (dy >= 1 && state.is(Blocks.SNOW)) {
            return true;
        }

        // Standing tree trunks & overhanging branches
        if (state.is(BlockTags.LOGS)) {
            if (!inCore) {
                // Outside core clearing, only trim upper overhanging branches/trunks at dy >= 3
                return dy >= 3;
            }
            if (!preserveFallenLogs) {
                return true;
            }
            boolean vertical = isVerticalPillar(state);
            // Preserve Hinox Clearing's decorative horizontal fallen logs along the outer rim
            if (dy == 0 && !vertical && distSq >= 20) {
                return false;
            }
            // Preserve Hinox Clearing's 1-2 block decorative rim stumps (no trunk at dy>=2 above them)
            if (dy <= 1 && vertical && distSq >= 24 && !upperTreeInColumn) {
                return false;
            }
            return true;
        }

        return false;
    }

    private static boolean isVerticalPillar(BlockState state) {
        return !state.hasProperty(RotatedPillarBlock.AXIS)
            || state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
    }

    private static boolean hasUpperTrunkInColumn(ServerLevel level, int x, int baseY, int z, int maxY) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int top = Math.min(maxY, baseY + 5);
        for (int y = baseY + 2; y <= top; y++) {
            p.set(x, y, z);
            if (level.getBlockState(p).is(BlockTags.LOGS)) {
                return true;
            }
        }
        return false;
    }
}
