package com.wenxin2.marioverse.integration.jei_compat;

import com.wenxin2.marioverse.data.PlasticBucketDyeRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PlasticBucketDyeRecipeExtension implements ICraftingCategoryExtension<PlasticBucketDyeRecipe> {
    private final IDrawable inputSlot;

    public PlasticBucketDyeRecipeExtension(IGuiHelper guiHelper) {
        this.inputSlot = guiHelper.getSlotDrawable();
    }

    @Override
    public int getWidth(RecipeHolder<PlasticBucketDyeRecipe> recipeHolder) {
        return 2;
    }

    @Override
    public int getHeight(RecipeHolder<PlasticBucketDyeRecipe> recipeHolder) {
        return 1;
    }

    @Override
    public void setRecipe(RecipeHolder<PlasticBucketDyeRecipe> recipeHolder, IRecipeLayoutBuilder builder,
                          ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        PlasticBucketDyeRecipe.DisplayExamples examples = PlasticBucketDyeRecipe.getDisplayExamples();
        builder.setShapeless();

        IRecipeSlotBuilder bucketSlot = null;
        IRecipeSlotBuilder dyeSlot = null;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, x * 18 + 1, y * 18 + 1)
                        .setBackground(this.inputSlot, -1, -1);
                if (y == 0 && x == 0) {
                    slot.addItemStacks(examples.buckets());
                    bucketSlot = slot;
                } else if (y == 0 && x == 1) {
                    slot.addItemStacks(examples.dyes());
                    dyeSlot = slot;
                }
            }
        }

        IRecipeSlotBuilder outputSlot = craftingGridHelper
                .createAndSetOutputs(builder, VanillaTypes.ITEM_STACK, examples.results());
        builder.createFocusLink(bucketSlot, dyeSlot, outputSlot);
    }
}
