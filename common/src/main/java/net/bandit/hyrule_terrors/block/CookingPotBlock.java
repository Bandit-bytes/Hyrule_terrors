package net.bandit.hyrule_terrors.block;

import com.mojang.serialization.MapCodec;
import net.bandit.hyrule_terrors.block.entity.CookingPotBlockEntity;
import net.bandit.hyrule_terrors.cooking.BotwCookingRecipes;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Breath of the Wild Cast-Iron Cooking Pot over a cozy campfire cradle. Right-click to toss in 1–5 ingredients (fruits,
 * meats, fish, mushrooms, monster parts, or Bottled Fairies); the pot bounces, sings, and pops out hot 3D BotW meals!
 */
public class CookingPotBlock extends BaseEntityBlock {

    public static final MapCodec<CookingPotBlock> CODEC = simpleCodec(CookingPotBlock::new);

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final VoxelShape SHAPE = Shapes.or(
        box(1.0D, 0.0D, 1.0D, 15.0D, 5.5D, 15.0D),
        box(1.5D, 5.5D, 1.5D, 14.5D, 13.5D, 14.5D)
    );

    public CookingPotBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(
            this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, Boolean.TRUE)
        );
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
            .setValue(FACING, context.getHorizontalDirection().getOpposite())
            .setValue(LIT, Boolean.TRUE);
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
        return new CookingPotBlockEntity(pos, state);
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
            BlockRegistry.COOKING_POT_BE.get(),
            level.isClientSide ? CookingPotBlockEntity::clientTick : CookingPotBlockEntity::serverTick
        );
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
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean lit = state.getValue(LIT);

        // Light an extinguished pot with Flint & Steel or Fire Charge
        if (!lit && (stack.getItem() instanceof FlintAndSteelItem || stack.getItem() instanceof FireChargeItem)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, Boolean.TRUE), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                if (stack.getItem() instanceof FlintAndSteelItem) {
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                } else if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Extinguish with a Shovel
        if (lit && stack.getItem() instanceof ShovelItem) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LIT, Boolean.FALSE), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 1.1F);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!lit) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.cooking_pot_unlit").withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        // Sneak + Right-click triggers cooking immediately when ingredients are already in the pot!
        if (player.isShiftKeyDown() && pot.getIngredientCount() > 0 && !pot.isCooking()) {
            if (!level.isClientSide) {
                pot.startCooking(player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (pot.isCooking()) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!BotwCookingRecipes.canAcceptIngredient(stack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!level.isClientSide) {
            ItemStack single = stack.copyWithCount(1);
            boolean returnBottle = BotwCookingRecipes.returnsEmptyBottle(stack);
            if (pot.addIngredient(single, player)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    if (returnBottle && !player.addItem(new ItemStack(Items.GLASS_BOTTLE))) {
                        player.drop(new ItemStack(Items.GLASS_BOTTLE), false);
                    }
                }
                level.playSound(
                    null,
                    pos,
                    SoundEvents.ITEM_PICKUP,
                    SoundSource.BLOCKS,
                    0.75F,
                    0.95F + pot.getIngredientCount() * 0.12F
                );
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(
                        ParticleTypes.POOF,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.88D,
                        pos.getZ() + 0.5D,
                        4,
                        0.15D,
                        0.08D,
                        0.15D,
                        0.02D
                    );
                }
                if (!pot.isCooking()) {
                    player.displayClientMessage(
                        Component.translatable(
                            "message.hyrule_terrors.cooking_added",
                            single.getHoverName(),
                            pot.getIngredientCount(),
                            CookingPotBlockEntity.MAX_INGREDIENTS
                        ).withStyle(ChatFormatting.YELLOW),
                        true
                    );
                }
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        BlockHitResult hitResult
    ) {
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return InteractionResult.PASS;
        }
        if (!state.getValue(LIT)) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                    Component.translatable("message.hyrule_terrors.cooking_pot_unlit").withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (pot.isCooking()) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (pot.getIngredientCount() > 0) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    pot.startCooking(player);
                } else {
                    ItemStack returned = pot.popLastIngredient();
                    if (!returned.isEmpty()) {
                        if (!player.addItem(returned)) {
                            player.drop(returned, false);
                        }
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7F, 0.8F);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.cooking_pot_hint").withStyle(ChatFormatting.GOLD),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot) {
                pot.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
