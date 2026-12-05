package net.bandit.hyrule_terrors.neoforge.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.block.entity.CookingPotBlockEntity;
import net.bandit.hyrule_terrors.cooking.CookingPotDisplayRecipe;
import net.bandit.hyrule_terrors.registry.BlockRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CookingPotRecipeCategory implements IRecipeCategory<CookingPotDisplayRecipe> {

    public static final RecipeType<CookingPotDisplayRecipe> RECIPE_TYPE = RecipeType.create(
        HyruleTerrorsMod.MOD_ID,
        "cooking_pot",
        CookingPotDisplayRecipe.class
    );

    private static final int WIDTH = 156;

    private static final int HEIGHT = 58;

    private final IDrawable icon;

    private final IDrawableStatic arrowEmpty;

    private final IDrawableAnimated arrowFilled;

    private final IDrawableStatic flameEmpty;

    private final IDrawableAnimated flameFilled;

    private final IDrawableStatic plusSign;

    public CookingPotRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemLike(BlockRegistry.COOKING_POT.get());
        this.arrowEmpty = guiHelper.getRecipeArrow();
        this.arrowFilled = guiHelper.createAnimatedRecipeArrow(CookingPotBlockEntity.COOK_DURATION_TICKS);
        this.flameEmpty = guiHelper.getRecipeFlameEmpty();
        this.flameFilled = guiHelper.createAnimatedRecipeFlame(80);
        this.plusSign = guiHelper.getRecipePlusSign();
    }

    @Override
    public RecipeType<CookingPotDisplayRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gui.hyrule_terrors.cooking_pot.title");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CookingPotDisplayRecipe recipe, IFocusGroup focuses) {
        List<List<ItemStack>> inputs = recipe.inputs();
        if (inputs.size() == 1) {
            builder.addInputSlot(26, 12).setStandardSlotBackground().addItemStacks(inputs.get(0));
        } else if (inputs.size() >= 2) {
            builder.addInputSlot(8, 12).setStandardSlotBackground().addItemStacks(inputs.get(0));
            builder.addInputSlot(45, 12).setStandardSlotBackground().addItemStacks(inputs.get(1));
        }
        builder.addOutputSlot(122, 12).setOutputSlotBackground().addItemStack(recipe.output());
    }

    @Override
    public void draw(
        CookingPotDisplayRecipe recipe,
        IRecipeSlotsView recipeSlotsView,
        GuiGraphics guiGraphics,
        double mouseX,
        double mouseY
    ) {
        if (recipe.inputs().size() >= 2) {
            plusSign.draw(guiGraphics, 28, 13);
        }

        arrowEmpty.draw(guiGraphics, 74, 12);
        arrowFilled.draw(guiGraphics, 74, 12);

        flameEmpty.draw(guiGraphics, 78, 29);
        flameFilled.draw(guiGraphics, 78, 29);

        Font font = Minecraft.getInstance().font;
        String timeText = "3.2s";
        guiGraphics.drawString(font, timeText, 85 - font.width(timeText) / 2, 2, 0xFF707070, false);

        Component tip = Component.translatable(recipe.noteTranslationKey());
        int tipX = Math.max(2, (WIDTH - font.width(tip)) / 2);
        guiGraphics.drawString(font, tip, tipX, 47, 0xFF555555, false);
    }
}
