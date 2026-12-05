package net.bandit.hyrule_terrors.fabric.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.TextWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.bandit.hyrule_terrors.cooking.CookingPotDisplayRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CookingPotEmiRecipe implements EmiRecipe {

    private static final int WIDTH = 156;

    private static final int HEIGHT = 58;

    private final EmiRecipeCategory category;

    private final CookingPotDisplayRecipe recipe;

    private final List<EmiIngredient> inputs;

    private final List<EmiStack> outputs;

    public CookingPotEmiRecipe(EmiRecipeCategory category, CookingPotDisplayRecipe recipe) {
        this.category = category;
        this.recipe = recipe;
        List<EmiIngredient> in = new ArrayList<>();
        for (List<ItemStack> group : recipe.inputs()) {
            List<EmiStack> emiStacks = new ArrayList<>(group.size());
            for (ItemStack stack : group) {
                emiStacks.add(EmiStack.of(stack));
            }
            in.add(EmiIngredient.of(emiStacks));
        }
        this.inputs = List.copyOf(in);
        this.outputs = List.of(EmiStack.of(recipe.output()));
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return recipe.id();
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        if (inputs.size() == 1) {
            widgets.addSlot(inputs.get(0), 25, 11);
        } else if (inputs.size() >= 2) {
            widgets.addSlot(inputs.get(0), 7, 11);
            widgets.addTexture(EmiTexture.PLUS, 28, 13);
            widgets.addSlot(inputs.get(1), 44, 11);
        }

        widgets.addFillingArrow(73, 12, 3200);
        widgets.addTexture(EmiTexture.EMPTY_FLAME, 78, 30);
        widgets.addAnimatedTexture(EmiTexture.FULL_FLAME, 78, 30, 4000, false, true, true);

        widgets.addSlot(outputs.get(0), 117, 7).large(true).recipeContext(this);

        widgets.addText(Component.literal("3.2s"), 85, 2, 0x707070, false)
            .horizontalAlign(TextWidget.Alignment.CENTER);
        widgets.addText(Component.translatable(recipe.noteTranslationKey()), WIDTH / 2, 47, 0x555555, false)
            .horizontalAlign(TextWidget.Alignment.CENTER);
    }
}
