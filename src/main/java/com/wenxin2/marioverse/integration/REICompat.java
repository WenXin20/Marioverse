package com.wenxin2.marioverse.integration;

import com.wenxin2.marioverse.blocks.client.WarpPipeScreen;
import com.wenxin2.marioverse.data.ArrowColorShapedRecipe;
import com.wenxin2.marioverse.data.ArrowColorShapelessRecipe;
import com.wenxin2.marioverse.data.ArrowSignUpgradeRecipe;
import com.wenxin2.marioverse.data.HexColorShapedRecipe;
import com.wenxin2.marioverse.data.HexColorShapelessRecipe;
import com.wenxin2.marioverse.data.PlasticBucketDyeRecipe;
import com.wenxin2.marioverse.data.WarpDoorRecipe;
import com.wenxin2.marioverse.integration.rei_compat.ArrowColorCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.ArrowColorRecipeTransferHandler;
import com.wenxin2.marioverse.integration.rei_compat.ArrowColorShapelessCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.ArrowColorShapelessRecipeTransferHandler;
import com.wenxin2.marioverse.integration.rei_compat.ArrowSignUpgradeCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.HexColorCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.HexColorRecipeTransferHandler;
import com.wenxin2.marioverse.integration.rei_compat.HexColorShapelessCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.HexColorShapelessRecipeTransferHandler;
import com.wenxin2.marioverse.integration.rei_compat.PlasticBucketDyeCraftingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.SnowmanBuildingCategory;
import com.wenxin2.marioverse.integration.rei_compat.SnowmanBuildingDisplay;
import com.wenxin2.marioverse.integration.rei_compat.WarpDoorCraftingDisplay;
import com.wenxin2.marioverse.registries.ItemRegistry;
import dev.architectury.event.EventResult;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import me.shedaniel.rei.api.client.registry.transfer.TransferHandlerRegistry;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import me.shedaniel.rei.plugin.common.BuiltinPlugin;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCraftingDisplay;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

@REIPluginClient
public class REICompat implements REIClientPlugin {
    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new SnowmanBuildingCategory());
        registry.addWorkstations(SnowmanBuildingDisplay.CATEGORY, EntryStacks.of(ItemRegistry.LARGE_SNOWBALL.get()),
                EntryStacks.of(ItemRegistry.SNOWMAN.get()), EntryStacks.of(ItemRegistry.TALL_SNOWMAN.get()));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registry.registerRecipeFiller(HexColorShapedRecipe.class,
                RecipeType.CRAFTING, HexColorCraftingDisplay::new);
        registry.registerRecipeFiller(HexColorShapelessRecipe.class,
                RecipeType.CRAFTING, HexColorShapelessCraftingDisplay::new);
        registry.registerRecipeFiller(ArrowColorShapedRecipe.class,
                RecipeType.CRAFTING, ArrowColorCraftingDisplay::new);
        registry.registerRecipeFiller(ArrowColorShapelessRecipe.class,
                RecipeType.CRAFTING, ArrowColorShapelessCraftingDisplay::new);
        registry.registerRecipeFiller(ArrowSignUpgradeRecipe.class,
                RecipeType.CRAFTING, ArrowSignUpgradeCraftingDisplay::new);
        registry.registerRecipeFiller(WarpDoorRecipe.class,
                RecipeType.CRAFTING, WarpDoorCraftingDisplay::new);
        registry.registerRecipeFiller(PlasticBucketDyeRecipe.class,
                RecipeType.CRAFTING, PlasticBucketDyeCraftingDisplay::new);
        for (SnowmanBuildingRecipe recipe : SnowmanBuildingRecipe.getRecipes())
            registry.add(new SnowmanBuildingDisplay(recipe));

        registry.registerVisibilityPredicate((category, display) -> {
            if (!(display instanceof DefaultCraftingDisplay<?> craftingDisplay))
                return EventResult.pass();
            if (craftingDisplay instanceof ArrowColorCraftingDisplay || craftingDisplay instanceof ArrowColorShapelessCraftingDisplay
                    || craftingDisplay instanceof HexColorCraftingDisplay || craftingDisplay instanceof HexColorShapelessCraftingDisplay
                    || craftingDisplay instanceof ArrowSignUpgradeCraftingDisplay || craftingDisplay instanceof WarpDoorCraftingDisplay
                    || craftingDisplay instanceof PlasticBucketDyeCraftingDisplay)
                return EventResult.pass();

            Object recipeValue = craftingDisplay.getOptionalRecipe().map(RecipeHolder::value).orElse(null);
            boolean isOurRecipe = recipeValue instanceof ArrowColorShapedRecipe || recipeValue instanceof ArrowColorShapelessRecipe
                    || recipeValue instanceof HexColorShapedRecipe || recipeValue instanceof HexColorShapelessRecipe
                    || recipeValue instanceof ArrowSignUpgradeRecipe || recipeValue instanceof WarpDoorRecipe
                    || recipeValue instanceof PlasticBucketDyeRecipe;

            return isOurRecipe ? EventResult.interruptFalse() : EventResult.pass();
        });
    }

    @Override
    public void registerTransferHandlers(TransferHandlerRegistry registry) {
        registry.register(new HexColorRecipeTransferHandler(BuiltinPlugin.CRAFTING));
        registry.register(new HexColorShapelessRecipeTransferHandler(BuiltinPlugin.CRAFTING));
        registry.register(new ArrowColorRecipeTransferHandler(BuiltinPlugin.CRAFTING));
        registry.register(new ArrowColorShapelessRecipeTransferHandler(BuiltinPlugin.CRAFTING));
    }

    @Override
    public void registerExclusionZones(ExclusionZones zones) {
        zones.register(WarpPipeScreen.class, screen -> screen.getExtraAreas().stream()
                .map(area -> new Rectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight())).toList());
    }
}
