package net.bandit.hyrule_terrors.block;

import net.bandit.hyrule_terrors.helper.KorokPuzzleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KorokLeafPileBlock extends Block {

    private static final VoxelShape SHAPE = box(1.0D, 0.0D, 1.0D, 15.0D, 7.0D, 15.0D);

    public KorokLeafPileBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            sl.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            KorokPuzzleHelper.solvePuzzle(sl, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && level instanceof ServerLevel sl && !player.isCreative()) {
            KorokPuzzleHelper.solvePuzzle(sl, pos, player);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) {
            level.addParticle(
                ParticleTypes.CHERRY_LEAVES,
                pos.getX() + 0.15D + random.nextDouble() * 0.7D,
                pos.getY() + 0.45D,
                pos.getZ() + 0.15D + random.nextDouble() * 0.7D,
                (random.nextDouble() - 0.5D) * 0.03D,
                0.02D,
                (random.nextDouble() - 0.5D) * 0.03D
            );
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D,
                pos.getY() + 0.45D,
                pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D,
                0.0D,
                0.03D,
                0.0D
            );
        }
    }
}
