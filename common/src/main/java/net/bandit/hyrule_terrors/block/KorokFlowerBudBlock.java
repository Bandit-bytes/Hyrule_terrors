package net.bandit.hyrule_terrors.block;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.helper.KorokPuzzleHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Center blossom bud of a Korok Flower Ring puzzle! Offer any flower directly to the sparkling bud — or complete the
 * 8-flower ring around it and interact — to pop out a cheering Korok and claim a Korok Seed!
 */
public class KorokFlowerBudBlock extends Block {

    private static final VoxelShape SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    public KorokFlowerBudBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hitResult
    ) {
        if (stack.is(ItemTags.FLOWERS)) {
            if (!level.isClientSide && level instanceof ServerLevel sl) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                sl.setBlock(pos, Blocks.DANDELION.defaultBlockState(), Block.UPDATE_ALL);
                KorokPuzzleHelper.solvePuzzle(sl, pos, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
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
            if (countSurroundingFlowers(sl, pos) >= 8) {
                sl.setBlock(pos, Blocks.OXEYE_DAISY.defaultBlockState(), Block.UPDATE_ALL);
                KorokPuzzleHelper.solvePuzzle(sl, pos, player);
            } else {
                player.displayClientMessage(
                    Component.translatable("message." + HyruleTerrorsMod.MOD_ID + ".korok_flower_ring_hint")
                        .withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static int countSurroundingFlowers(Level level, BlockPos center) {
        int flowers = 0;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    BlockState s = level.getBlockState(center.offset(dx, dy, dz));
                    if (s.is(BlockTags.FLOWERS)) {
                        flowers++;
                        break;
                    }
                }
            }
        }
        return flowers;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4) == 0) {
            level.addParticle(
                ParticleTypes.END_ROD,
                pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.45D,
                pos.getY() + 0.4D + random.nextDouble() * 0.4D,
                pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.45D,
                0.0D,
                0.02D,
                0.0D
            );
        }
        if (random.nextInt(8) == 0) {
            level.addParticle(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D,
                pos.getY() + 0.6D,
                pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.6D,
                0.0D,
                0.03D,
                0.0D
            );
        }
    }
}
