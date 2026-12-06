package net.bandit.hyrule_terrors.block.entity;

import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HestusGiftBlockEntity extends BlockEntity {

    public HestusGiftBlockEntity(BlockPos pos, BlockState state) {
        super(BlockRegistry.HESTUS_GIFT_BE.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, HestusGiftBlockEntity be) {
        if (level.getGameTime() % 18L == 0L) {
            RandomSource rng = level.random;
            level.addParticle(
                ParticleTypes.END_ROD,
                pos.getX() + 0.5D + (rng.nextDouble() - 0.5D) * 0.45D,
                pos.getY() + 0.35D + rng.nextDouble() * 0.45D,
                pos.getZ() + 0.5D + (rng.nextDouble() - 0.5D) * 0.45D,
                0.0D,
                0.015D,
                0.0D
            );
        }
    }
}
