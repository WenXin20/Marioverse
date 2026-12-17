package com.wenxin2.marioverse.integration.jei_compat;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.client.renderers.SnowmanPreviewRenderer;
import com.wenxin2.marioverse.integration.SnowmanBuildingRecipe;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.List;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class SnowmanBuildingCategory implements IRecipeCategory<SnowmanBuildingRecipe> {
    public static final RecipeType<SnowmanBuildingRecipe> RECIPE_TYPE = RecipeType.create(Marioverse.MOD_ID, "snowman_building", SnowmanBuildingRecipe.class);
    private static final String ADDED_SLOT = "added";
    private static final int WIDTH = 150;
    private static final int HEIGHT = 90;
    private static final int RESULT_SIZE = 26;
    private static final int OUTPUT_LEFT = WIDTH - RESULT_SIZE;
    private static final int PREVIEW_RADIUS = 12;
    private static final int PREVIEW_WIDTH = 52;
    private static final int PREVIEW_X = WIDTH / 2;
    private static final int PREVIEW_LEFT = PREVIEW_X - PREVIEW_WIDTH / 2;
    private static final int PREVIEW_Y = HEIGHT / 2;
    private static final float PREVIEW_SCALE = 14.0F;
    private static final int SLOT_SIZE = 18;
    private final IDrawable arrow;
    private final IDrawable icon;

    public SnowmanBuildingCategory(IGuiHelper guiHelper) {
        this.arrow = guiHelper.getRecipeArrow();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ItemRegistry.SNOWMAN.get()));
    }

    @NotNull
    @Override
    public RecipeType<SnowmanBuildingRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @NotNull
    @Override
    public Component getTitle() {
        return Component.translatable("gui.marioverse.snowman_building");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @NotNull
    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SnowmanBuildingRecipe recipe, IFocusGroup focuses) {
        List<List<ItemStack>> inputs = recipe.inputs();
        List<ItemStack> addedItems = SnowmanBuildingCategory.getFocused(inputs.getLast(), focuses);
        int top = (HEIGHT - inputs.size() * SLOT_SIZE) / 2;

        for (int i = 0; i < inputs.size() - 1; i++)
            builder.addSlot(RecipeIngredientRole.INPUT, 1, top + i * SLOT_SIZE + 1).addItemStacks(inputs.get(i)).setStandardSlotBackground();

        builder.addSlot(RecipeIngredientRole.INPUT, 1, top + (inputs.size() - 1) * SLOT_SIZE + 1).addItemStacks(addedItems)
                .setCustomRenderer(VanillaTypes.ITEM_STACK, new SnowmanItemRenderer(recipe, addedItems)).setStandardSlotBackground()
                .setSlotName(ADDED_SLOT);

        if (!recipe.output().isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_LEFT + 5, (HEIGHT - SLOT_SIZE) / 2 + 1).addItemStack(recipe.output())
                    .setOutputSlotBackground();
    }

    @Override
    public void draw(SnowmanBuildingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        int arrowY = (HEIGHT - this.arrow.getHeight()) / 2;
        int inputArrowX = (SLOT_SIZE + PREVIEW_X - PREVIEW_RADIUS - this.arrow.getWidth()) / 2;
        int outputArrowX = (PREVIEW_X + PREVIEW_RADIUS + OUTPUT_LEFT - this.arrow.getWidth()) / 2;
        List<ItemStack> addedItems = recipeSlotsView.findSlotByName(ADDED_SLOT).map(slot -> slot.getItemStacks().toList()).orElse(List.of());

        this.arrow.draw(graphics, inputArrowX, arrowY);

        if (!recipe.output().isEmpty())
            this.arrow.draw(graphics, outputArrowX, arrowY);
        SnowmanPreviewRenderer.render(graphics, recipe, SnowmanPreviewRenderer.getDisplayedItem(recipe, addedItems), PREVIEW_X, PREVIEW_Y,
                PREVIEW_SCALE);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, SnowmanBuildingRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= PREVIEW_LEFT && mouseX < PREVIEW_LEFT + PREVIEW_WIDTH && mouseY >= 0 && mouseY < HEIGHT)
            tooltip.add(Component.translatable(recipe.instruction()));
    }

    private static List<ItemStack> getFocused(List<ItemStack> items, IFocusGroup focuses) {
        List<ItemStack> focused = focuses.getItemStackFocuses(RecipeIngredientRole.INPUT).map(focus -> focus.getTypedValue().getIngredient())
                .flatMap(stack -> items.stream().filter(item -> ItemStack.isSameItemSameComponents(item, stack))).toList();

        return focused.isEmpty() ? items : focused;
    }
}
