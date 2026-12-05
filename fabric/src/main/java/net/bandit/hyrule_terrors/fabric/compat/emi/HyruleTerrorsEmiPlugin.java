package net.bandit.hyrule_terrors.fabric.compat.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.bandit.hyrule_terrors.cooking.CookingPotDisplayRecipe;
import net.bandit.hyrule_terrors.registry.BlockRegistry;

public class HyruleTerrorsEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        EmiStack workstation = EmiStack.of(BlockRegistry.COOKING_POT.get());
        EmiRecipeCategory category = new EmiRecipeCategory(CookingPotDisplayRecipe.CATEGORY_ID, workstation);
        registry.addCategory(category);
        registry.addWorkstation(category, workstation);
        for (CookingPotDisplayRecipe recipe : CookingPotDisplayRecipe.createAll()) {
            registry.addRecipe(new CookingPotEmiRecipe(category, recipe));
        }
    }
}
