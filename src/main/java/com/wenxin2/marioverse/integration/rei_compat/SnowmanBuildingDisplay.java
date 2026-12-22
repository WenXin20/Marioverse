package com.wenxin2.marioverse.integration.rei_compat;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.integration.SnowmanBuildingRecipe;
import java.util.List;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.util.EntryIngredients;

public class SnowmanBuildingDisplay extends BasicDisplay {
    public static final CategoryIdentifier<SnowmanBuildingDisplay> CATEGORY = CategoryIdentifier.of(Marioverse.MOD_ID, "snowman_building");
    private final SnowmanBuildingRecipe recipe;

    public SnowmanBuildingDisplay(SnowmanBuildingRecipe recipe) {
        super(recipe.inputs().stream().map(EntryIngredients::ofItemStacks).toList(),
                recipe.output().isEmpty() ? List.of() : List.of(EntryIngredients.of(recipe.output())));
        this.recipe = recipe;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return CATEGORY;
    }

    public SnowmanBuildingRecipe getRecipe() {
        return this.recipe;
    }
}