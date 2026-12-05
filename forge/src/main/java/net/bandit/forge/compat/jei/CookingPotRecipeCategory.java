package net.bandit.forge.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Forge 1.20.1 JEI category using only universal JEI 15.x API methods so it works across all JEI 15.2–15.20+ builds.
 */
public class CookingPotRecipeCategory implements IRecipeCategory<CookingPotDisplayRecipe> {

    public static final RecipeType<CookingPotDisplayRecipe> RECIPE_TYPE = RecipeType.create(
        HyruleTerrorsMod.MOD_ID,
        "cooking_pot",
        CookingPotDisplayRecipe.class
    );

    private static final ResourceLocation FURNACE_GUI = new ResourceLocation("minecraft", "textures/gui/container/furnace.png");

    private static final int WIDTH = 156;

    private static final int HEIGHT = 58;

    private final IDrawable background;

    private final IDrawable icon;

    private final IDrawableStatic slotBg;

    private final IDrawableStatic arrowEmpty;

    private final IDrawableAnimated arrowFilled;

    private final IDrawableStatic flameEmpty;

    private final IDrawableAnimated flameFilled;

    public CookingPotRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(BlockRegistry.COOKING_POT.get()));
        this.slotBg = guiHelper.getSlotDrawable();
        this.arrowEmpty = guiHelper.createDrawable(FURNACE_GUI, 79, 34, 24, 17);
        IDrawableStatic arrowFull = guiHelper.createDrawable(FURNACE_GUI, 176, 14, 24, 17);
        this.arrowFilled = guiHelper.createAnimatedDrawable(
            arrowFull,
            CookingPotBlockEntity.COOK_DURATION_TICKS,
            IDrawableAnimated.StartDirection.LEFT,
            false
        );
        this.flameEmpty = guiHelper.createDrawable(FURNACE_GUI, 56, 36, 14, 14);
        IDrawableStatic flameFull = guiHelper.createDrawable(FURNACE_GUI, 176, 0, 14, 14);
        this.flameFilled = guiHelper.createAnimatedDrawable(
            flameFull,
            80,
            IDrawableAnimated.StartDirection.TOP,
            true
        );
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
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CookingPotDisplayRecipe recipe, IFocusGroup focuses) {
        List<List<ItemStack>> inputs = recipe.inputs();
        if (inputs.size() == 1) {
            builder.addSlot(RecipeIngredientRole.INPUT, 26, 12)
                .setBackground(slotBg, -1, -1)
                .addItemStacks(inputs.get(0));
        } else if (inputs.size() >= 2) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 12)
                .setBackground(slotBg, -1, -1)
                .addItemStacks(inputs.get(0));
            builder.addSlot(RecipeIngredientRole.INPUT, 45, 12)
                .setBackground(slotBg, -1, -1)
                .addItemStacks(inputs.get(1));
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 122, 12)
            .setBackground(slotBg, -1, -1)
            .addItemStack(recipe.output());
    }

    @Override
    public void draw(
        CookingPotDisplayRecipe recipe,
        IRecipeSlotsView recipeSlotsView,
        GuiGraphics guiGraphics,
        double mouseX,
        double mouseY
    ) {
        Font font = Minecraft.getInstance().font;
        if (recipe.inputs().size() >= 2) {
            guiGraphics.drawString(font, "+", 32, 16, 0xFF606060, false);
        }

        arrowEmpty.draw(guiGraphics, 73, 12);
        arrowFilled.draw(guiGraphics, 73, 12);

        flameEmpty.draw(guiGraphics, 78, 30);
        flameFilled.draw(guiGraphics, 78, 30);

        String timeText = "3.2s";
        guiGraphics.drawString(font, timeText, 85 - font.width(timeText) / 2, 2, 0xFF707070, false);

        Component tip = Component.translatable(recipe.noteTranslationKey());
        int tipX = Math.max(2, (WIDTH - font.width(tip)) / 2);
        guiGraphics.drawString(font, tip, tipX, 47, 0xFF555555, false);
    }
}
