package net.bandit.hyrule_terrors.neoforge.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.cooking.CookingPotDisplayRecipe;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class HyruleTerrorsJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_ID = HyruleTerrorsMod.modResource("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CookingPotRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CookingPotRecipeCategory.RECIPE_TYPE, CookingPotDisplayRecipe.createAll());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(CookingPotRecipeCategory.RECIPE_TYPE, BlockRegistry.COOKING_POT.get());
    }
}
