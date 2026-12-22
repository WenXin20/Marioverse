package com.wenxin2.marioverse.integration.rei_compat;

import com.wenxin2.marioverse.client.renderers.SnowmanPreviewRenderer;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.ArrayList;
import java.util.List;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Slot;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SnowmanBuildingCategory implements DisplayCategory<SnowmanBuildingDisplay> {
    private static final int WIDTH = 150;
    private static final int HEIGHT = 90;
    private static final int PADDING = 5;
    private static final int SIDE_PADDING = 10;
    private static final int ARROW_HEIGHT = 17;
    private static final int ARROW_WIDTH = 24;
    private static final int RESULT_SIZE = 26;
    private static final int OUTPUT_LEFT = WIDTH - RESULT_SIZE;
    private static final int PREVIEW_RADIUS = 12;
    private static final int PREVIEW_WIDTH = 52;
    private static final int PREVIEW_X = WIDTH / 2;
    private static final int PREVIEW_LEFT = PREVIEW_X - PREVIEW_WIDTH / 2;
    private static final int PREVIEW_Y = HEIGHT / 2;
    private static final float PREVIEW_SCALE = 14.0F;
    private static final int SLOT_SIZE = 18;
    private static final int INPUT_ARROW_X = (SLOT_SIZE + PREVIEW_X - PREVIEW_RADIUS - ARROW_WIDTH) / 2;
    private static final int OUTPUT_ARROW_X = (PREVIEW_X + PREVIEW_RADIUS + OUTPUT_LEFT - ARROW_WIDTH) / 2;

    @Override
    public CategoryIdentifier<? extends SnowmanBuildingDisplay> getCategoryIdentifier() {
        return SnowmanBuildingDisplay.CATEGORY;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gui.marioverse.snowman_building");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ItemRegistry.SNOWMAN.get());
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT + PADDING * 2;
    }

    @Override
    public int getDisplayWidth(SnowmanBuildingDisplay display) {
        return WIDTH + SIDE_PADDING * 2;
    }

    @Override
    public List<Widget> setupDisplay(SnowmanBuildingDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        List<Slot> slots = new ArrayList<>();
        List<ItemStack> addedItems = display.getRecipe().inputs().getLast();
        List<EntryIngredient> inputs = display.getInputEntries();
        int left = bounds.x + SIDE_PADDING;
        int top = bounds.y + PADDING;
        int inputTop = top + (HEIGHT - inputs.size() * SLOT_SIZE) / 2;
        int arrowY = top + (HEIGHT - ARROW_HEIGHT) / 2;
        Point output = new Point(left + OUTPUT_LEFT + 5, top + (HEIGHT - SLOT_SIZE) / 2 + 1);

        widgets.add(Widgets.createRecipeBase(bounds));

        for (int i = 0; i < inputs.size(); i++)
            slots.add(Widgets.createSlot(new Point(left + 1, inputTop + i * SLOT_SIZE + 1)).entries(inputs.get(i)).markInput());

        Slot addedSlot = slots.getLast();

        widgets.addAll(slots);
        widgets.add(Widgets.createArrow(new Point(left + INPUT_ARROW_X, arrowY)));
        widgets.add(Widgets.createDrawableWidget((graphics, mouseX, mouseY, delta) -> {
            ItemStack addedItem = SnowmanPreviewRenderer.getDisplayedItem(display.getRecipe(), addedItems);

            if (!(addedSlot.getCurrentEntry().getValue() instanceof ItemStack stack && ItemStack.matches(stack, addedItem)))
                addedSlot.clearEntries().entry(EntryStacks.of(addedItem));
            SnowmanPreviewRenderer.render(graphics, display.getRecipe(), addedItem, left + PREVIEW_X, top + PREVIEW_Y, PREVIEW_SCALE);
        }));
        widgets.add(Widgets.createTooltip(new Rectangle(left + PREVIEW_LEFT, top, PREVIEW_WIDTH, HEIGHT),
                Component.translatable(display.getRecipe().instruction())));

        if (!display.getOutputEntries().isEmpty()) {
            widgets.add(Widgets.createArrow(new Point(left + OUTPUT_ARROW_X, arrowY)));
            widgets.add(Widgets.createResultSlotBackground(output));
            widgets.add(Widgets.createSlot(output).entries(display.getOutputEntries().getFirst()).disableBackground().markOutput());
        }
        return widgets;
    }
}