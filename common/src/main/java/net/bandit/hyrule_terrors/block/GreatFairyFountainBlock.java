package net.bandit.hyrule_terrors.block;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.entity.GreatFairyFountainBlockEntity;
import net.bandit.hyrule_terrors.fairy.FairyUpgradeHelper;
import net.bandit.hyrule_terrors.item.armor.sets.ZeldaSetArmorItem;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The glowing enchanted lotus bud at the heart of a Great Fairy Fountain. Right-clicking with any Hyrule Terrors armor
 * piece enhances it up to 4 stars ({@code ★★★★}) using Rupees and Hyrule monster parts.
 */
public class GreatFairyFountainBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
        box(1.0D, 0.0D, 1.0D, 15.0D, 6.0D, 15.0D),
        box(3.0D, 6.0D, 3.0D, 13.0D, 14.0D, 13.0D),
        box(5.0D, 14.0D, 5.0D, 11.0D, 16.0D, 11.0D)
    );

    public GreatFairyFountainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GreatFairyFountainBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
        Level level,
        BlockState state,
        BlockEntityType<T> type
    ) {
        return createTickerHelper(
            type,
            BlockRegistry.GREAT_FAIRY_FOUNTAIN_BE.get(),
            level.isClientSide ? GreatFairyFountainBlockEntity::clientTick : GreatFairyFountainBlockEntity::serverTick
        );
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
        if (HyruleTerrorsMod.config != null && !HyruleTerrorsMod.config.greatFairyArmorUpgrades) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof ZeldaSetArmorItem) {
            if (!level.isClientSide && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
                FairyUpgradeHelper.tryUpgradeArmor(serverLevel, pos, sp, stack);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.great_fairy_hint")
                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
