package net.bandit.hyrule_terrors.world;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.MapCodec;
import net.bandit.hyrule_terrors.registry.StructureTypeRegistry;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Optional;

/**
 * Dry-land Jigsaw structure wrapper that inspects the exact rotated structure bounding box (+ 1-block dry border) and
 * rejects lakes, rivers, ponds, coastal shorelines, and steep cliff slopes before accepting placement.
 */
public class DrySurfaceJigsawStructure extends Structure {

    public static final MapCodec<DrySurfaceJigsawStructure> CODEC = JigsawStructure.CODEC.xmap(
        DrySurfaceJigsawStructure::new,
        s -> s.delegate
    );

    private static final int MARGIN = 1;

    private final JigsawStructure delegate;

    public DrySurfaceJigsawStructure(JigsawStructure delegate) {
        super(
            new StructureSettings(
                delegate.biomes(),
                delegate.spawnOverrides(),
                delegate.step(),
                delegate.terrainAdaptation()
            )
        );
        this.delegate = delegate;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        Optional<GenerationStub> maybeStub = this.delegate.findGenerationPoint(ctx);
        if (maybeStub.isEmpty()) {
            return Optional.empty();
        }
        GenerationStub stub = maybeStub.get();
        StructurePiecesBuilder builder = stub.getPiecesBuilder();
        if (builder.isEmpty()) {
            return Optional.empty();
        }

        BoundingBox box = builder.getBoundingBox();
        ChunkGenerator gen = ctx.chunkGenerator();
        int seaLevel = gen.getSeaLevel();

        int minX = box.minX() - MARGIN;
        int maxX = box.maxX() + MARGIN;
        int minZ = box.minZ() - MARGIN;
        int maxZ = box.maxZ() + MARGIN;

        int[] xs = sampleAxis(minX, maxX);
        int[] zs = sampleAxis(minZ, maxZ);

        int maxSpan = Math.max(box.getXSpan(), box.getZSpan());
        int maxSlope = maxSpan >= 28 ? 11 : (maxSpan >= 16 ? 7 : (maxSpan >= 10 ? 4 : 3));
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int x : xs) {
            for (int z : zs) {
                int surfaceY = gen.getFirstOccupiedHeight(
                    x,
                    z,
                    Heightmap.Types.WORLD_SURFACE_WG,
                    ctx.heightAccessor(),
                    ctx.randomState()
                );
                int floorY = gen.getFirstOccupiedHeight(
                    x,
                    z,
                    Heightmap.Types.OCEAN_FLOOR_WG,
                    ctx.heightAccessor(),
                    ctx.randomState()
                );

                // Reject if water/liquid sits above terrain floor or terrain sits at/below sea level
                if (surfaceY != floorY || surfaceY <= seaLevel) {
                    return Optional.empty();
                }

                NoiseColumn col = gen.getBaseColumn(x, z, ctx.heightAccessor(), ctx.randomState());
                BlockState ground = col.getBlock(surfaceY);
                BlockState above = col.getBlock(surfaceY + 1);
                if (!ground.getFluidState().isEmpty() || !above.getFluidState().isEmpty() || ground.isAir()) {
                    return Optional.empty();
                }

                if (surfaceY < minY) {
                    minY = surfaceY;
                }
                if (surfaceY > maxY) {
                    maxY = surfaceY;
                }
            }
        }

        if (maxY - minY > maxSlope) {
            return Optional.empty();
        }

        return Optional.of(new GenerationStub(stub.position(), Either.right(builder)));
    }

    /** Samples an axis at ~3-block intervals, always covering both endpoints and the midpoint. */
    private static int[] sampleAxis(int min, int max) {
        int span = Math.max(1, max - min);
        int steps = Math.max(2, (span + 2) / 3);
        int[] out = new int[steps + 1];
        for (int i = 0; i <= steps; i++) {
            out[i] = min + (span * i) / steps;
        }
        return out;
    }

    @Override
    public StructureType<?> type() {
        return StructureTypeRegistry.DRY_JIGSAW.get();
    }
}
