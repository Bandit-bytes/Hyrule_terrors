package net.bandit.hyrule_terrors.item.item;

import net.bandit.hyrule_terrors.navi.NaviManager;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.bandit.hyrule_terrors.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/**
 * Breath of the Wild 3D cooked meal or tonic prepared in a Cooking Pot. Restores hunger, optionally heals bonus hearts
 * immediately, applies meal status buffs, and (for bottled tonics like Fairy Tonic) returns an empty Glass Bottle.
 */
public class HyruleFoodItem extends Item {

    private final float instantHealHp;

    private final boolean drinkable;

    private final boolean returnGlassBottle;

    private final Supplier<List<MobEffectInstance>> effects;

    public HyruleFoodItem(
        Properties properties,
        int nutrition,
        float saturationModifier,
        boolean alwaysEdible,
        float instantHealHp,
        boolean drinkable,
        boolean returnGlassBottle,
        Supplier<List<MobEffectInstance>> effects
    ) {
        super(properties.stacksTo(16).food(buildFood(nutrition, saturationModifier, alwaysEdible)));
        this.instantHealHp = instantHealHp;
        this.drinkable = drinkable;
        this.returnGlassBottle = returnGlassBottle;
        this.effects = effects;
    }

    private static FoodProperties buildFood(int nutrition, float saturation, boolean alwaysEdible) {
        FoodProperties.Builder b = new FoodProperties.Builder()
            .nutrition(nutrition)
            .saturationMod(saturation);
        if (alwaysEdible) {
            b.alwaysEat();
        }
        return b.build();
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return drinkable ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return drinkable ? 28 : 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);

        if (!level.isClientSide) {
            if (instantHealHp > 0.0F) {
                entity.heal(instantHealHp);
            }
            for (MobEffectInstance effect : effects.get()) {
                if (effect.getEffect().isInstantenous()) {
                    effect.getEffect().applyInstantenousEffect(null, null, entity, effect.getAmplifier(), 1.0D);
                } else {
                    entity.addEffect(new MobEffectInstance(effect));
                }
            }
        }

        if (entity instanceof ServerPlayer sp) {
            CriteriaTriggers.CONSUME_ITEM.trigger(sp, stack);
            sp.awardStat(Stats.ITEM_USED.get(this));
            if (!level.isClientSide && this == ItemRegistry.DUBIOUS_FOOD.get()) {
                NaviManager.onPlayerAteDubiousFood(sp);
            }
        }

        if (returnGlassBottle && !(entity instanceof Player p && p.getAbilities().instabuild)) {
            if (result.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }
            if (entity instanceof Player p && !p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) {
                p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    ) {
        tooltip.add(
            Component.translatable(getDescriptionId() + ".tooltip")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
        List<MobEffectInstance> fx = effects.get();
        if (instantHealHp > 0.0F || !fx.isEmpty()) {
            if (TooltipHelper.hasShiftDown()) {
                if (instantHealHp > 0.0F) {
                    String hearts = (instantHealHp % 2.0F == 0.0F)
                        ? String.valueOf((int) (instantHealHp / 2.0F))
                        : String.format("%.1f", instantHealHp / 2.0F);
                    tooltip.add(
                        Component.translatable("tooltip.hyrule_terrors.food_heal", hearts)
                            .withStyle(ChatFormatting.RED)
                    );
                }
                for (MobEffectInstance effect : fx) {
                    Component name = Component.translatable(effect.getDescriptionId());
                    if (effect.getAmplifier() > 0) {
                        name = Component.translatable(
                            "potion.withAmplifier",
                            name,
                            Component.translatable("potion.potency." + effect.getAmplifier())
                        );
                    }
                    if (!effect.getEffect().isInstantenous()) {
                        name = Component.translatable(
                            "potion.withDuration",
                            name,
                            formatDuration(effect.getDuration())
                        );
                    }
                    tooltip.add(Component.literal(" ").append(name).withStyle(ChatFormatting.BLUE));
                }
            } else {
                tooltip.add(Component.translatable("item.hyrule_terrors.hold_shift"));
            }
        }
    }

    private static String formatDuration(int ticks) {
        int seconds = ticks / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
