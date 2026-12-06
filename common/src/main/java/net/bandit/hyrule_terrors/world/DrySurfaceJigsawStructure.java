package net.bandit.hyrule_terrors.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.bandit.hyrule_terrors.registry.StructureTypeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

import java.util.Optional;

public class DrySurfaceJigsawStructure extends Structure {

    public static final Codec<DrySurfaceJigsawStructure> CODEC = RecordCodecBuilder.<DrySurfaceJigsawStructure>mapCodec(
        instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            ResourceLocation.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(s -> s.startJigsawName),
            Codec.intRange(0, 7).fieldOf("size").forGetter(s -> s.maxDepth),
            HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight),
            Codec.BOOL.fieldOf("use_expansion_hack").forGetter(s -> s.useExpansionHack),
            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap")
                .forGetter(s -> s.projectStartToHeightmap),
            Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(s -> s.maxDistanceFromCenter)
        ).apply(instance, DrySurfaceJigsawStructure::new)
    ).codec();

    private static final int FOOTPRINT_HALF = 5;
    private static final int MAX_SLOPE_DELTA = 5;

    private final Holder<StructureTemplatePool> startPool;
    private final Optional<ResourceLocation> startJigsawName;
    private final int maxDepth;
    private final HeightProvider startHeight;
    private final boolean useExpansionHack;
    private final Optional<Heightmap.Types> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final JigsawStructure delegate;

    public DrySurfaceJigsawStructure(
        StructureSettings settings,
        Holder<StructureTemplatePool> startPool,
        Optional<ResourceLocation> startJigsawName,
        int maxDepth,
        HeightProvider startHeight,
        boolean useExpansionHack,
        Optional<Heightmap.Types> projectStartToHeightmap,
        int maxDistanceFromCenter
    ) {
        super(settings);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.maxDepth = maxDepth;
        this.startHeight = startHeight;
        this.useExpansionHack = useExpansionHack;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.delegate = new JigsawStructure(
            settings,
            startPool,
            startJigsawName,
            maxDepth,
            startHeight,
            useExpansionHack,
            projectStartToHeightmap,
            maxDistanceFromCenter
        );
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
