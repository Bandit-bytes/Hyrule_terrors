package net.bandit.hyrule_terrors.world;

import com.mojang.serialization.MapCodec;
import net.bandit.hyrule_terrors.registry.StructureTypeRegistry;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Optional;

/**
 * Dry-land Jigsaw structure wrapper that rejects lakes, rivers, ponds, coastal water, and sheer cliff edges across the
 * structure's footprint before delegating to vanilla {@link JigsawStructure}.
 */
public class DrySurfaceJigsawStructure extends Structure {

    public static final MapCodec<DrySurfaceJigsawStructure> CODEC = JigsawStructure.CODEC.xmap(
        DrySurfaceJigsawStructure::new,
        s -> s.delegate
    );

    private static final int FOOTPRINT_HALF = 5;

    private static final int MAX_SLOPE_DELTA = 5;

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
        int cx = ctx.chunkPos().getMiddleBlockX();
        int cz = ctx.chunkPos().getMiddleBlockZ();
        ChunkGenerator gen = ctx.chunkGenerator();
        int seaLevel = gen.getSeaLevel();

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int ox = -FOOTPRINT_HALF; ox <= FOOTPRINT_HALF; ox += FOOTPRINT_HALF) {
            for (int oz = -FOOTPRINT_HALF; oz <= FOOTPRINT_HALF; oz += FOOTPRINT_HALF) {
                int x = cx + ox;
                int z = cz + oz;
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

                // Reject if water/liquid sits above the terrain floor or at/below sea level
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

        if (maxY - minY > MAX_SLOPE_DELTA) {
            return Optional.empty();
        }

        return this.delegate.findGenerationPoint(ctx);
    }

    @Override
    public StructureType<?> type() {
        return StructureTypeRegistry.DRY_JIGSAW.get();
    }
}
