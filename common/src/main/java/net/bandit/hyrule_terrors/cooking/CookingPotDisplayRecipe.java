package net.bandit.hyrule_terrors.cooking;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared recipe display definitions for the BotW Cooking Pot, consumed by both the NeoForge JEI plugin and the Fabric
 * EMI plugin so recipe viewers always stay in sync with {@link BotwCookingRecipes}.
 */
public record CookingPotDisplayRecipe(
    ResourceLocation id,
    List<List<ItemStack>> inputs,
    ItemStack output,
    String noteTranslationKey
) {

    public static final ResourceLocation CATEGORY_ID = HyruleTerrorsMod.modResource("cooking_pot");

    private static List<ItemStack> stacksOf(Item... items) {
        List<ItemStack> list = new ArrayList<>(items.length);
        for (Item item : items) {
            list.add(new ItemStack(item));
        }
        return List.copyOf(list);
    }

    public static List<CookingPotDisplayRecipe> createAll() {
        List<ItemStack> fruits = stacksOf(
            ItemRegistry.MIGHTY_BANANAS.get(),
            Items.APPLE,
            Items.SWEET_BERRIES,
            Items.GLOW_BERRIES,
            Items.MELON_SLICE,
            Items.CARROT,
            Items.POTATO,
            Items.BAKED_POTATO,
            Items.BEETROOT,
            Items.PUMPKIN,
            Items.CHORUS_FRUIT,
            Items.HONEY_BOTTLE,
            Items.WHEAT,
            Items.BREAD,
            Items.EGG,
            Items.SUGAR
        );
        List<ItemStack> meats = stacksOf(
            Items.BEEF,
            Items.COOKED_BEEF,
            Items.PORKCHOP,
            Items.COOKED_PORKCHOP,
            Items.MUTTON,
            Items.COOKED_MUTTON,
            Items.CHICKEN,
            Items.COOKED_CHICKEN,
            Items.RABBIT,
            Items.COOKED_RABBIT
        );
        List<ItemStack> seafood = stacksOf(
            Items.SALMON,
            Items.COOKED_SALMON,
            Items.COD,
            Items.COOKED_COD,
            Items.TROPICAL_FISH,
            Items.KELP,
            Items.DRIED_KELP
        );
        List<ItemStack> mushrooms = stacksOf(
            Items.RED_MUSHROOM,
            Items.BROWN_MUSHROOM,
            Items.CRIMSON_FUNGUS,
            Items.WARPED_FUNGUS
        );
        List<ItemStack> anyEdible = new ArrayList<>();
        anyEdible.addAll(meats);
        anyEdible.addAll(fruits);
        anyEdible.addAll(mushrooms);
        anyEdible.addAll(seafood);
        List<ItemStack> edibleList = List.copyOf(anyEdible);

        List<ItemStack> heartyBoosters = stacksOf(
            Items.GOLDEN_APPLE,
            Items.ENCHANTED_GOLDEN_APPLE,
            Items.GOLDEN_CARROT,
            Items.GLISTERING_MELON_SLICE,
            ItemRegistry.HINOX_GUTS.get()
        );
        List<ItemStack> mightyBoosters = stacksOf(
            ItemRegistry.MIGHTY_BANANAS.get(),
            ItemRegistry.CHUCHU_JELLY_RED.get(),
            ItemRegistry.LIZALFOS_TAIL.get(),
            ItemRegistry.HINOX_TOOTH.get(),
            Items.BLAZE_POWDER
        );
        List<ItemStack> toughBoosters = stacksOf(
            ItemRegistry.CHUCHU_JELLY_WHITE.get(),
            ItemRegistry.HINOX_TOENAIL.get(),
            Items.IRON_NUGGET
        );
        List<ItemStack> fairies = stacksOf(
            ItemRegistry.BOTTLED_FAIRY.get(),
            ItemRegistry.BOTTLED_BLUE_FAIRY.get(),
            ItemRegistry.BOTTLED_YELLOW_FAIRY.get(),
            ItemRegistry.BOTTLED_GREEN_FAIRY.get(),
            ItemRegistry.BOTTLED_PURPLE_FAIRY.get()
        );
        List<ItemStack> dubiousJunk = stacksOf(
            ItemRegistry.BOKOBLIN_FANG.get(),
            ItemRegistry.BOKOBLIN_HORN.get(),
            ItemRegistry.LIZALFOS_HORN.get(),
            ItemRegistry.LIZALFOS_TALON.get(),
            ItemRegistry.KEESE_EYEBALL.get(),
            ItemRegistry.CHUCHU_JELLY.get(),
            ItemRegistry.CHUCHU_JELLY_YELLOW.get(),
            Items.ROTTEN_FLESH,
            Items.SPIDER_EYE,
            Items.POISONOUS_POTATO,
            Items.PUFFERFISH,
            Items.BONE,
            Items.COAL
        );

        String standardTip = "gui.hyrule_terrors.cooking_pot.tip_standard";
        String boostTip = "gui.hyrule_terrors.cooking_pot.tip_boost";
        String fairyTip = "gui.hyrule_terrors.cooking_pot.tip_fairy";
        String dubiousTip = "gui.hyrule_terrors.cooking_pot.tip_dubious";

        return List.of(
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/simmered_fruit"),
                List.of(fruits),
                new ItemStack(ItemRegistry.SIMMERED_FRUIT.get()),
                standardTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/meat_skewer"),
                List.of(meats),
                new ItemStack(ItemRegistry.MEAT_SKEWER.get()),
                standardTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/seafood_skewer"),
                List.of(seafood),
                new ItemStack(ItemRegistry.SEAFOOD_SKEWER.get()),
                standardTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/mushroom_skewer"),
                List.of(mushrooms),
                new ItemStack(ItemRegistry.MUSHROOM_SKEWER.get()),
                standardTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/hearty_simmered_fruit"),
                List.of(heartyBoosters, edibleList),
                new ItemStack(ItemRegistry.HEARTY_SIMMERED_FRUIT.get()),
                boostTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/mighty_meat_skewer"),
                List.of(mightyBoosters, edibleList),
                new ItemStack(ItemRegistry.MIGHTY_MEAT_SKEWER.get()),
                boostTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/tough_meat_skewer"),
                List.of(toughBoosters, edibleList),
                new ItemStack(ItemRegistry.TOUGH_MEAT_SKEWER.get()),
                boostTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/fairy_tonic"),
                List.of(fairies),
                new ItemStack(ItemRegistry.FAIRY_TONIC.get()),
                fairyTip
            ),
            new CookingPotDisplayRecipe(
                HyruleTerrorsMod.modResource("cooking_pot/dubious_food"),
                List.of(dubiousJunk),
                new ItemStack(ItemRegistry.DUBIOUS_FOOD.get()),
                dubiousTip
            )
        );
    }
}
