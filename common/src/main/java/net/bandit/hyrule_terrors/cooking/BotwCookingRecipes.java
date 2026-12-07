package net.bandit.hyrule_terrors.cooking;

import net.bandit.hyrule_terrors.item.item.BottledFairyItem;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TieredItem;

import java.util.List;

/**
 * Breath of the Wild style dynamic cooking resolver. Combines 1–5 tossed ingredients into iconic 3D Hyrule dishes,
 * rewarding hearty/mighty/tough/fairy pairings, larger batches, and Blood Moon critical cooks.
 */
public final class BotwCookingRecipes {

    public record CookResult(
        ItemStack output,
        boolean dubious,
        boolean critical
    ) {}

    private BotwCookingRecipes() {}

    /**
     * Allows tossing any natural food, spice, bottled fairy, or monster part into the Cooking Pot while protecting
     * tools, weapons, armor, shields, and already-cooked BotW dishes from accidental loss.
     */
    public static boolean canAcceptIngredient(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item instanceof BottledFairyItem) {
            return true;
        }
        if (item instanceof TieredItem || item instanceof ArmorItem || item instanceof ShieldItem) {
            return false;
        }
        if (stack.has(DataComponents.MAX_DAMAGE)) {
            return false;
        }
        if (isAlreadyCookedMeal(item)) {
            return false;
        }
        if (
            isMeat(item) || isSeafood(item) || isMushroom(item) || isFruitOrVeggie(item)
                || isHeartyBooster(item) || isMightyBooster(item) || isToughBooster(item)
                || isDubiousJunk(item)
        ) {
            return true;
        }
        return stack.has(DataComponents.FOOD);
    }

    public static boolean returnsEmptyBottle(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof BottledFairyItem || item == Items.HONEY_BOTTLE;
    }

    public static CookResult resolve(List<ItemStack> ingredients, boolean bloodMoon, RandomSource random) {
        if (ingredients.isEmpty()) {
            return new CookResult(new ItemStack(ItemRegistry.DUBIOUS_FOOD.get()), true, false);
        }

        int fairies = 0;
        int meats = 0;
        int seafood = 0;
        int mushrooms = 0;
        int fruits = 0;
        int hearty = 0;
        int mighty = 0;
        int tough = 0;
        int junk = 0;
        int totalEdible = 0;

        for (ItemStack s : ingredients) {
            if (s.isEmpty()) {
                continue;
            }
            Item item = s.getItem();
            if (item instanceof BottledFairyItem) {
                fairies++;
                totalEdible++;
                continue;
            }
            if (isDubiousJunk(item)) {
                junk++;
                continue;
            }
            boolean matched = false;
            if (isHeartyBooster(item)) {
                hearty++;
                matched = true;
            }
            if (isMightyBooster(item)) {
                mighty++;
                matched = true;
            }
            if (isToughBooster(item)) {
                tough++;
                matched = true;
            }
            if (isMeat(item)) {
                meats++;
                totalEdible++;
                matched = true;
            } else if (isSeafood(item)) {
                seafood++;
                totalEdible++;
                matched = true;
            } else if (isMushroom(item)) {
                mushrooms++;
                totalEdible++;
                matched = true;
            } else if (isFruitOrVeggie(item)) {
                fruits++;
                totalEdible++;
                matched = true;
            } else if (s.has(DataComponents.FOOD)) {
                fruits++;
                totalEdible++;
                matched = true;
            }
            if (!matched) {
                junk++;
            }
        }

        int count = ingredients.size();
        int batchCount = count >= 5 ? 3 : (count >= 3 ? 2 : 1);

        // 1. Fairy Tonic: any Bottled Fairy in the pot creates shimmering Fairy Tonic!
        if (fairies > 0 && junk == 0) {
            boolean critical = bloodMoon || random.nextFloat() < 0.12F;
            int outCount = Math.min(4, fairies + (count >= 4 ? 1 : 0) + (critical ? 1 : 0));
            return new CookResult(new ItemStack(ItemRegistry.FAIRY_TONIC.get(), outCount), false, critical);
        }

        // 2. Dubious Food: inedible junk/monster parts without a real culinary pairing!
        if (junk > 0 || totalEdible == 0) {
            return new CookResult(new ItemStack(ItemRegistry.DUBIOUS_FOOD.get(), 1), true, false);
        }

        boolean critical = bloodMoon || random.nextFloat() < 0.10F;
        int outCount = Math.min(4, batchCount + (critical ? 1 : 0));

        // 3. Special buffed BotW dishes (Hearty > Mighty > Tough)
        if (hearty > 0) {
            return new CookResult(
                new ItemStack(ItemRegistry.HEARTY_SIMMERED_FRUIT.get(), outCount),
                false,
                critical
            );
        }
        if (mighty > 0 && (meats > 0 || seafood > 0 || fruits > 0 || mushrooms > 0)) {
            return new CookResult(new ItemStack(ItemRegistry.MIGHTY_MEAT_SKEWER.get(), outCount), false, critical);
        }
        if (tough > 0 && (meats > 0 || mushrooms > 0 || seafood > 0 || fruits > 0)) {
            return new CookResult(new ItemStack(ItemRegistry.TOUGH_MEAT_SKEWER.get(), outCount), false, critical);
        }

        // 4. Classic BotW dishes chosen by dominant ingredient category!
        if (meats >= seafood && meats >= mushrooms && meats >= fruits && meats > 0) {
            return new CookResult(new ItemStack(ItemRegistry.MEAT_SKEWER.get(), outCount), false, critical);
        }
        if (seafood >= mushrooms && seafood >= fruits && seafood > 0) {
            return new CookResult(new ItemStack(ItemRegistry.SEAFOOD_SKEWER.get(), outCount), false, critical);
        }
        if (mushrooms >= fruits && mushrooms > 0) {
            return new CookResult(new ItemStack(ItemRegistry.MUSHROOM_SKEWER.get(), outCount), false, critical);
        }
        return new CookResult(new ItemStack(ItemRegistry.SIMMERED_FRUIT.get(), outCount), false, critical);
    }

    private static boolean isAlreadyCookedMeal(Item item) {
        return item == ItemRegistry.SIMMERED_FRUIT.get()
            || item == ItemRegistry.MEAT_SKEWER.get()
            || item == ItemRegistry.SEAFOOD_SKEWER.get()
            || item == ItemRegistry.MUSHROOM_SKEWER.get()
            || item == ItemRegistry.HEARTY_SIMMERED_FRUIT.get()
            || item == ItemRegistry.MIGHTY_MEAT_SKEWER.get()
            || item == ItemRegistry.TOUGH_MEAT_SKEWER.get()
            || item == ItemRegistry.FAIRY_TONIC.get()
            || item == ItemRegistry.DUBIOUS_FOOD.get();
    }

    private static boolean isMeat(Item item) {
        return item == Items.BEEF || item == Items.COOKED_BEEF
            || item == Items.PORKCHOP || item == Items.COOKED_PORKCHOP
            || item == Items.MUTTON || item == Items.COOKED_MUTTON
            || item == Items.CHICKEN || item == Items.COOKED_CHICKEN
            || item == Items.RABBIT || item == Items.COOKED_RABBIT;
    }

    private static boolean isSeafood(Item item) {
        return item == Items.COD || item == Items.COOKED_COD
            || item == Items.SALMON || item == Items.COOKED_SALMON
            || item == Items.TROPICAL_FISH || item == Items.DRIED_KELP || item == Items.KELP;
    }

    private static boolean isMushroom(Item item) {
        return item == Items.RED_MUSHROOM || item == Items.BROWN_MUSHROOM
            || item == Items.CRIMSON_FUNGUS || item == Items.WARPED_FUNGUS;
    }

    private static boolean isFruitOrVeggie(Item item) {
        return item == Items.APPLE || item == Items.SWEET_BERRIES || item == Items.GLOW_BERRIES
            || item == Items.MELON_SLICE || item == Items.CHORUS_FRUIT || item == Items.CARROT
            || item == Items.POTATO || item == Items.BAKED_POTATO || item == Items.BEETROOT
            || item == Items.PUMPKIN || item == Items.HONEY_BOTTLE || item == Items.SUGAR
            || item == Items.WHEAT || item == Items.BREAD || item == Items.EGG
            || item == ItemRegistry.MIGHTY_BANANAS.get();
    }

    private static boolean isHeartyBooster(Item item) {
        return item == Items.GOLDEN_APPLE || item == Items.ENCHANTED_GOLDEN_APPLE
            || item == Items.GOLDEN_CARROT || item == Items.GLISTERING_MELON_SLICE
            || item == ItemRegistry.HINOX_GUTS.get();
    }

    private static boolean isMightyBooster(Item item) {
        return item == ItemRegistry.MIGHTY_BANANAS.get()
            || item == ItemRegistry.CHUCHU_JELLY_RED.get()
            || item == ItemRegistry.LIZALFOS_TAIL.get()
            || item == ItemRegistry.HINOX_TOOTH.get()
            || item == Items.BLAZE_POWDER;
    }

    private static boolean isToughBooster(Item item) {
        return item == ItemRegistry.CHUCHU_JELLY_WHITE.get()
            || item == ItemRegistry.HINOX_TOENAIL.get()
            || item == Items.IRON_NUGGET;
    }

    private static boolean isDubiousJunk(Item item) {
        return item == Items.ROTTEN_FLESH || item == Items.SPIDER_EYE || item == Items.POISONOUS_POTATO
            || item == Items.PUFFERFISH || item == Items.BONE || item == Items.COAL || item == Items.CHARCOAL
            || item == Items.SLIME_BALL || item == Items.GUNPOWDER || item == Items.COBBLESTONE
            || item == Items.STICK
            || item == ItemRegistry.BOKOBLIN_FANG.get() || item == ItemRegistry.BOKOBLIN_HORN.get()
            || item == ItemRegistry.LIZALFOS_HORN.get() || item == ItemRegistry.LIZALFOS_TALON.get()
            || item == ItemRegistry.KEESE_EYEBALL.get() || item == ItemRegistry.CHUCHU_JELLY.get()
            || item == ItemRegistry.CHUCHU_JELLY_YELLOW.get();
    }
}
