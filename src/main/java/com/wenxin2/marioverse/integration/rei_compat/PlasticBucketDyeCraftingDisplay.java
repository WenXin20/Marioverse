package com.wenxin2.marioverse.integration.rei_compat;

import com.wenxin2.marioverse.data.PlasticBucketDyeRecipe;
import java.util.List;
import java.util.Optional;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCraftingDisplay;
import net.minecraft.world.item.crafting.RecipeHolder;

public class PlasticBucketDyeCraftingDisplay extends DefaultCraftingDisplay<PlasticBucketDyeRecipe> {
    public PlasticBucketDyeCraftingDisplay(RecipeHolder<PlasticBucketDyeRecipe> recipeHolder) {
        this(recipeHolder, PlasticBucketDyeRecipe.getDisplayExamples());
    }

    private PlasticBucketDyeCraftingDisplay(RecipeHolder<PlasticBucketDyeRecipe> recipeHolder,
                                            PlasticBucketDyeRecipe.DisplayExamples examples) {
        super(List.of(EntryIngredients.ofItemStacks(examples.buckets()), EntryIngredients.ofItemStacks(examples.dyes())),
                List.of(EntryIngredients.ofItemStacks(examples.results())),
                Optional.of(recipeHolder));
    }

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public boolean isShapeless() {
        return true;
    }
}
