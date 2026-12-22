package com.wenxin2.marioverse.integration;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.client.WarpPipeScreen;
import com.wenxin2.marioverse.data.ArrowColorShapedRecipe;
import com.wenxin2.marioverse.data.ArrowColorShapelessRecipe;
import com.wenxin2.marioverse.data.ArrowSignUpgradeRecipe;
import com.wenxin2.marioverse.data.HexColorShapedRecipe;
import com.wenxin2.marioverse.data.HexColorShapelessRecipe;
import com.wenxin2.marioverse.data.PlasticBucketDyeRecipe;
import com.wenxin2.marioverse.data.WarpDoorRecipe;
import com.wenxin2.marioverse.integration.jei_compat.ArrowColorShapedRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.ArrowColorShapelessRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.ArrowSignUpgradeRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.HexColorShapedRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.HexColorShapelessRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.PlasticBucketDyeRecipeExtension;
import com.wenxin2.marioverse.integration.jei_compat.SnowmanBuildingCategory;
import com.wenxin2.marioverse.integration.jei_compat.WarpDoorCraftingExtension;
import com.wenxin2.marioverse.registries.ItemRegistry;
import mezz.jei.api.IModPlugin;
import java.util.List;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class JEICompat implements IModPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "jei_plugin");

    @NotNull
    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(WarpDoorRecipe.class,
                new WarpDoorCraftingExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(HexColorShapedRecipe.class,
                new HexColorShapedRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(HexColorShapelessRecipe.class,
                new HexColorShapelessRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(ArrowColorShapedRecipe.class,
                new ArrowColorShapedRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(ArrowColorShapelessRecipe.class,
                new ArrowColorShapelessRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(ArrowSignUpgradeRecipe.class,
                new ArrowSignUpgradeRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
        registration.getCraftingCategory().addExtension(PlasticBucketDyeRecipe.class,
                new PlasticBucketDyeRecipeExtension(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SnowmanBuildingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(WarpPipeScreen.class, new IGuiContainerHandler<>() {
            @NotNull
            @Override
            public List<Rect2i> getGuiExtraAreas(@NotNull WarpPipeScreen screen) {
                return screen.getExtraAreas();
            }
        });
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SnowmanBuildingCategory.RECIPE_TYPE, SnowmanBuildingRecipe.getRecipes());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(SnowmanBuildingCategory.RECIPE_TYPE, ItemRegistry.LARGE_SNOWBALL.get(),
                ItemRegistry.SNOWMAN.get(), ItemRegistry.TALL_SNOWMAN.get());
    }

}
