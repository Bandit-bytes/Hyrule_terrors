package net.bandit.hyrule_terrors.block;

import com.mojang.serialization.MapCodec;
import net.bandit.hyrule_terrors.block.entity.KorokCampMarkerBlockEntity;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Carved Korok Stump placed inside Korok Backpack Camps (grove=false) and Hestu's Korok Groves (grove=true). Safely
 * spawns the camp's waving friend + nearby Lost Backpack Korok (or Hestu + dancing Koroks) once a player nears!
 */
public class KorokCampMarkerBlock extends BaseEntityBlock {

    public static final MapCodec<KorokCampMarkerBlock> CODEC = simpleCodec(KorokCampMarkerBlock::new);

    public static final BooleanProperty GROVE = BooleanProperty.create("grove");

    private static final VoxelShape SHAPE = box(2.0D, 0.0D, 2.0D, 14.0D, 9.0D, 14.0D);

    public KorokCampMarkerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(GROVE, Boolean.FALSE));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GROVE);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KorokCampMarkerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    ) {
        return level.isClientSide
            ? null
            : createTickerHelper(
                type,
                BlockRegistry.KOROK_CAMP_MARKER_BE.get(),
                KorokCampMarkerBlockEntity::serverTick
            );
    }
}
