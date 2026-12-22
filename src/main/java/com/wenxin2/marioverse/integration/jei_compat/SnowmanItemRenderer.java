package com.wenxin2.marioverse.integration.jei_compat;

import com.wenxin2.marioverse.client.renderers.SnowmanPreviewRenderer;
import com.wenxin2.marioverse.integration.SnowmanBuildingRecipe;
import java.util.List;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public record SnowmanItemRenderer(SnowmanBuildingRecipe recipe, List<ItemStack> items) implements IIngredientRenderer<ItemStack> {
    @Override
    public void render(GuiGraphics graphics, ItemStack ingredient) {
        ItemStack stack = SnowmanPreviewRenderer.getDisplayedItem(this.recipe, this.items);

        graphics.renderFakeItem(stack, 0, 0);
        graphics.renderItemDecorations(Minecraft.getInstance().font, stack, 0, 0);
    }

    @Override
    public List<Component> getTooltip(ItemStack ingredient, TooltipFlag flag) {
        Minecraft minecraft = Minecraft.getInstance();

        return SnowmanPreviewRenderer.getDisplayedItem(this.recipe, this.items).getTooltipLines(Item.TooltipContext.of(minecraft.level),
                minecraft.player, flag);
    }
}
