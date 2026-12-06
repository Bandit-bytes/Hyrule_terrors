package net.bandit.hyrule_terrors.block;

import net.bandit.hyrule_terrors.helper.KorokPuzzleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Korok Pinwheel Stump — a mossy carved oak stump topped with a spinning Korok pinwheel! Right-click to spin it up OR
 * shoot it with any arrow/projectile from afar to pop out a Korok and claim a Korok Seed!
 */
public class KorokPinwheelStumpBlock extends Block {

    public static final BooleanProperty SOLVED = BooleanProperty.create("solved");

    private static final VoxelShape UNSOLVED_SHAPE = box(2.0D, 0.0D, 2.0D, 14.0D, 15.0D, 14.0D);

    private static final VoxelShape SOLVED_SHAPE = box(2.0D, 0.0D, 2.0D, 14.0D, 9.0D, 14.0D);

    public KorokPinwheelStumpBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SOLVED, Boolean.FALSE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SOLVED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(SOLVED) ? SOLVED_SHAPE : UNSOLVED_SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (state.getValue(SOLVED)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            triggerPinwheel(sl, pos, state, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        super.onProjectileHit(level, state, hit, projectile);
        if (!level.isClientSide && !state.getValue(SOLVED) && level instanceof ServerLevel sl) {
            Player shooter = projectile.getOwner() instanceof Player p
                ? p
                : sl.getNearestPlayer(
                    hit.getBlockPos().getX() + 0.5D,
                    hit.getBlockPos().getY() + 0.5D,
                    hit.getBlockPos().getZ() + 0.5D,
                    48.0D,
                    false
                );
            triggerPinwheel(sl, hit.getBlockPos(), state, shooter);
        }
    }

    private void triggerPinwheel(ServerLevel sl, BlockPos pos, BlockState state, @Nullable Player solver) {
        sl.setBlock(pos, state.setValue(SOLVED, Boolean.TRUE), Block.UPDATE_ALL);
        sl.playSound(null, pos, SoundEvents.BREEZE_IDLE_AIR, SoundSource.BLOCKS, 0.85F, 1.55F);
        sl.sendParticles(
            ParticleTypes.CLOUD,
            pos.getX() + 0.5D,
            pos.getY() + 1.0D,
            pos.getZ() + 0.5D,
            10,
            0.35D,
            0.25D,
            0.35D,
            0.05D
        );
        KorokPuzzleHelper.solvePuzzle(sl, pos.above(), solver);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(SOLVED)) {
            return;
        }
        if (random.nextInt(6) == 0) {
            level.addParticle(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.65D,
                pos.getY() + 0.95D + random.nextDouble() * 0.3D,
                pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.65D,
                0.0D,
                0.03D,
                0.0D
            );
        }
    }
}
