package net.bandit.hyrule_terrors.block;

import com.mojang.serialization.MapCodec;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.entity.HestusGiftBlockEntity;
import net.bandit.hyrule_terrors.helper.KorokAudioHelper;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Hestu's Gift — gleaming golden swirled trophy resting on a veined emerald Korok leaf platter! Placeable as a proud
 * golden centerpiece; right-click to admire its shimmer and maraca chime.
 */
public class HestusGiftBlock extends BaseEntityBlock {

    public static final MapCodec<HestusGiftBlock> CODEC = simpleCodec(HestusGiftBlock::new);

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape SHAPE = box(2.0D, 0.0D, 2.0D, 14.0D, 11.0D, 14.0D);

    public HestusGiftBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HestusGiftBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    ) {
        return level.isClientSide
            ? createTickerHelper(type, BlockRegistry.HESTUS_GIFT_BE.get(), HestusGiftBlockEntity::clientTick)
            : null;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            KorokAudioHelper.playMaracaShake(sl, pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D, 1.3F);
            sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.45F);
            sl.sendParticles(
                ParticleTypes.END_ROD,
                pos.getX() + 0.5D,
                pos.getY() + 0.55D,
                pos.getZ() + 0.5D,
                12,
                0.35D,
                0.3D,
                0.35D,
                0.04D
            );
            sl.sendParticles(
                ParticleTypes.NOTE,
                pos.getX() + 0.5D,
                pos.getY() + 0.85D,
                pos.getZ() + 0.5D,
                3,
                0.25D,
                0.2D,
                0.25D,
                0.18D
            );
            player.displayClientMessage(
                Component.translatable("message." + HyruleTerrorsMod.MOD_ID + ".hestus_gift_admire")
                    .withStyle(ChatFormatting.GOLD),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        Item.TooltipContext context,
        List<Component> tooltipComponents,
        TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(
            Component.translatable("block." + HyruleTerrorsMod.MOD_ID + ".hestus_gift.tooltip")
                .withStyle(ChatFormatting.GOLD)
        );
        tooltipComponents.add(
            Component.translatable("block." + HyruleTerrorsMod.MOD_ID + ".hestus_gift.tooltip_1")
                .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
        );
    }
}
