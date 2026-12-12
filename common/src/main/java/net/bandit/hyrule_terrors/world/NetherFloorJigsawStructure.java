package net.bandit.hyrule_terrors.world;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.bandit.hyrule_terrors.registry.StructureTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.Optional;

public class NetherFloorJigsawStructure extends Structure {

    public static final MapCodec<NetherFloorJigsawStructure> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            Codec.intRange(1, 128)
                .optionalFieldOf("max_distance_from_center", 64)
                .forGetter(s -> s.maxDistanceFromCenter),
            Codec.INT.optionalFieldOf("y_offset", -3).forGetter(s -> s.yOffset),
            Codec.intRange(6, 32)
                .optionalFieldOf("min_ceiling_clearance", 13)
                .forGetter(s -> s.minCeilingClearance)
        ).apply(instance, NetherFloorJigsawStructure::new)
    );

    private static final int MIN_FLOOR_Y = 33;

    private static final int MAX_FLOOR_Y = 88;

    private static final int ROOF_LIMIT_Y = 120;

    private static final int[][] ANCHOR_OFFSETS = {
        { 0, 0 },
        { 6, 0 },
        { -6, 0 },
        { 0, 6 },
        { 0, -6 }
    };

    private final Holder<StructureTemplatePool> startPool;

    private final int maxDistanceFromCenter;

    private final int yOffset;

    private final int minCeilingClearance;

    public NetherFloorJigsawStructure(
        StructureSettings settings,
        Holder<StructureTemplatePool> startPool,
        int maxDistanceFromCenter,
        int yOffset,
        int minCeilingClearance
    ) {
        super(settings);
        this.startPool = startPool;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.yOffset = yOffset;
        this.minCeilingClearance = minCeilingClearance;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        ChunkGenerator gen = ctx.chunkGenerator();
        int chunkCenterX = ctx.chunkPos().getMiddleBlockX();
        int chunkCenterZ = ctx.chunkPos().getMiddleBlockZ();

        int anchorX = chunkCenterX;
        int anchorZ = chunkCenterZ;
        int floorY = -1;
        for (int[] off : ANCHOR_OFFSETS) {
            int tx = chunkCenterX + off[0];
            int tz = chunkCenterZ + off[1];
            int found = findCavernFloorY(gen, tx, tz, ctx, this.minCeilingClearance);
            if (found >= MIN_FLOOR_Y) {
                anchorX = tx;
                anchorZ = tz;
                floorY = found;
                break;
            }
        }
        if (floorY < MIN_FLOOR_Y) {
            return Optional.empty();
        }

        BlockPos startPos = new BlockPos(anchorX, floorY + this.yOffset, anchorZ);
        Optional<GenerationStub> maybeStub = JigsawPlacement.addPieces(
            ctx,
            this.startPool,
            Optional.empty(),
            1,
            startPos,
            false,
            Optional.empty(),
            this.maxDistanceFromCenter,
            PoolAliasLookup.EMPTY,
            JigsawStructure.DEFAULT_DIMENSION_PADDING,
            LiquidSettings.IGNORE_WATERLOGGING
        );
        if (maybeStub.isEmpty()) {
            return Optional.empty();
        }

        GenerationStub stub = maybeStub.get();
        StructurePiecesBuilder builder = stub.getPiecesBuilder();
        if (builder.isEmpty()) {
            return Optional.empty();
        }

        BoundingBox box = builder.getBoundingBox();
        if (box.minY() <= 26 || box.maxY() >= ROOF_LIMIT_Y) {
            return Optional.empty();
        }

        int boxCenterX = (box.minX() + box.maxX()) / 2;
        int boxCenterZ = (box.minZ() + box.maxZ()) / 2;
        int centerFloor = findNearestDryFloor(gen, boxCenterX, boxCenterZ, ctx, floorY, 4);
        if (centerFloor < MIN_FLOOR_Y) {
            return Optional.empty();
        }

        if (!validateFootprint(gen, ctx, box, floorY)) {
            return Optional.empty();
        }

        return Optional.of(new GenerationStub(stub.position(), Either.right(builder)));
    }

    private static int findCavernFloorY(
        ChunkGenerator gen,
        int x,
        int z,
        GenerationContext ctx,
        int clearance
    ) {
        NoiseColumn col = gen.getBaseColumn(x, z, ctx.heightAccessor(), ctx.randomState());
        int maxY = Math.min(MAX_FLOOR_Y, ROOF_LIMIT_Y - clearance - 4);
        for (int y = MIN_FLOOR_Y; y <= maxY; y++) {
            BlockState ground = col.getBlock(y);
            if (!isSolidDryGround(ground)) {
                continue;
            }
            boolean clear = true;
            for (int dy = 1; dy <= clearance; dy++) {
                BlockState above = col.getBlock(y + dy);
                if (!above.isAir() || !above.getFluidState().isEmpty()) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                return y;
            }
        }
        return -1;
    }

    private static int findNearestDryFloor(
        ChunkGenerator gen,
        int x,
        int z,
        GenerationContext ctx,
        int targetY,
        int maxDelta
    ) {
        NoiseColumn col = gen.getBaseColumn(x, z, ctx.heightAccessor(), ctx.randomState());
        for (int d = 0; d <= maxDelta; d++) {
            for (int sign : d == 0 ? new int[] { 0 } : new int[] { 1, -1 }) {
                int y = targetY + d * sign;
                if (y < MIN_FLOOR_Y || y > MAX_FLOOR_Y) {
                    continue;
                }
                if (isSolidDryGround(col.getBlock(y)) && col.getBlock(y + 1).isAir()) {
                    return y;
                }
            }
        }
        return -1;
    }

    private static boolean validateFootprint(
        ChunkGenerator gen,
        GenerationContext ctx,
        BoundingBox box,
        int floorY
    ) {
        int[] xs = sampleFive(box.minX() + 1, box.maxX() - 1);
        int[] zs = sampleFive(box.minZ() + 1, box.maxZ() - 1);

        int supported = 0;
        int openAir = 0;

        for (int xi = 0; xi < xs.length; xi++) {
            for (int zi = 0; zi < zs.length; zi++) {
                int x = xs[xi];
                int z = zs[zi];
                boolean innerCore = xi >= 1 && xi <= 3 && zi >= 1 && zi <= 3;

                NoiseColumn col = gen.getBaseColumn(x, z, ctx.heightAccessor(), ctx.randomState());

                if (innerCore) {
                    for (int dy = -1; dy <= 2; dy++) {
                        if (!col.getBlock(floorY + dy).getFluidState().isEmpty()) {
                            return false;
                        }
                    }
                }

                boolean hasGround = false;
                for (int dy = -5; dy <= 4; dy++) {
                    if (isSolidDryGround(col.getBlock(floorY + dy))) {
                        hasGround = true;
                        break;
                    }
                }
                if (hasGround) {
                    supported++;
                }

                if (
                    col.getBlock(floorY + 5).isAir()
                        && col.getBlock(floorY + 9).isAir()
                        && col.getBlock(floorY + 12).getFluidState().isEmpty()
                ) {
                    openAir++;
                }
            }
        }

        return supported >= 16 && openAir >= 14;
    }

    private static boolean isSolidDryGround(BlockState state) {
        return !state.isAir()
            && state.getFluidState().isEmpty()
            && !state.is(Blocks.BEDROCK);
    }

    private static int[] sampleFive(int min, int max) {
        int span = Math.max(4, max - min);
        return new int[] {
            min,
            min + span / 4,
            min + span / 2,
            min + (span * 3) / 4,
            max
        };
    }

    @Override
    public StructureType<?> type() {
        return StructureTypeRegistry.NETHER_FLOOR_JIGSAW.get();
    }
}
