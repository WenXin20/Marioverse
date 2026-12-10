package com.wenxin2.marioverse.data;

import com.wenxin2.marioverse.items.FluidPlasticBucketItem;
import com.wenxin2.marioverse.items.PlasticMilkBucketItem;
import com.wenxin2.marioverse.items.SolidPlasticBucketItem;
import com.wenxin2.marioverse.registries.RecipeSerializerRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class PlasticBucketDyeRecipe extends CustomRecipe {
    public PlasticBucketDyeRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack bucket = ItemStack.EMPTY;
        boolean hasDye = false;

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty())
                continue;

            if (PlasticBucketDyeRecipe.isFilledPlasticBucket(stack)) {
                if (!bucket.isEmpty())
                    return false;
                bucket = stack;
            } else if (stack.getItem() instanceof DyeItem)
                hasDye = true;
            else return false;
        }
        return !bucket.isEmpty() && hasDye;
    }

    @NotNull
    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack bucket = ItemStack.EMPTY;
        List<DyeItem> dyes = new ArrayList<>();

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (PlasticBucketDyeRecipe.isFilledPlasticBucket(stack))
                bucket = stack;
            else if (stack.getItem() instanceof DyeItem dyeItem)
                dyes.add(dyeItem);
        }

        if (bucket.isEmpty() || dyes.isEmpty())
            return ItemStack.EMPTY;
        return PlasticBucketDyeRecipe.applyDyes(bucket.copyWithCount(1), dyes);
    }

    @NotNull
    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!PlasticBucketDyeRecipe.isFilledPlasticBucket(stack) && stack.hasCraftingRemainingItem())
                remaining.set(slot, stack.getCraftingRemainingItem());
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @NotNull
    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializerRegistry.PLASTIC_BUCKET_DYE.get();
    }

    public static boolean isFilledPlasticBucket(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof FluidPlasticBucketItem || item instanceof SolidPlasticBucketItem
                || item instanceof PlasticMilkBucketItem;
    }

    public static DisplayExamples getDisplayExamples() {
        List<ItemStack> buckets = new ArrayList<>();
        List<ItemStack> dyes = new ArrayList<>();
        List<ItemStack> results = new ArrayList<>();

        BuiltInRegistries.ITEM.stream().map(ItemStack::new)
                .filter(PlasticBucketDyeRecipe::isFilledPlasticBucket)
                .forEach(bucket -> {
                    for (DyeColor color : DyeColor.values()) {
                        DyeItem dye = DyeItem.byColor(color);
                        buckets.add(bucket);
                        dyes.add(new ItemStack(dye));
                        results.add(PlasticBucketDyeRecipe.applyDyes(bucket.copy(), List.of(dye)));
                    }
                });
        return new DisplayExamples(buckets, dyes, results);
    }

    private static ItemStack applyDyes(ItemStack stack, List<DyeItem> dyes) {
        int red = 0;
        int green = 0;
        int blue = 0;
        int brightness = 0;
        int count = 0;

        DyedItemColor current = stack.get(DataComponents.DYED_COLOR);
        if (current != null) {
            int currentRed = FastColor.ARGB32.red(current.rgb());
            int currentGreen = FastColor.ARGB32.green(current.rgb());
            int currentBlue = FastColor.ARGB32.blue(current.rgb());
            brightness += Math.max(currentRed, Math.max(currentGreen, currentBlue));
            red += currentRed;
            green += currentGreen;
            blue += currentBlue;
            count++;
        }

        for (DyeItem dye : dyes) {
            int dyeColor = dye.getDyeColor().getTextureDiffuseColor();
            int dyeRed = FastColor.ARGB32.red(dyeColor);
            int dyeGreen = FastColor.ARGB32.green(dyeColor);
            int dyeBlue = FastColor.ARGB32.blue(dyeColor);
            brightness += Math.max(dyeRed, Math.max(dyeGreen, dyeBlue));
            red += dyeRed;
            green += dyeGreen;
            blue += dyeBlue;
            count++;
        }

        int averageRed = red / count;
        int averageGreen = green / count;
        int averageBlue = blue / count;
        float averageBrightness = (float) brightness / (float) count;
        float maxChannel = (float) Math.max(averageRed, Math.max(averageGreen, averageBlue));

        int mixed = FastColor.ARGB32.color(0, (int) (averageRed * averageBrightness / maxChannel),
                (int) (averageGreen * averageBrightness / maxChannel), (int) (averageBlue * averageBrightness / maxChannel));
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(mixed, current == null || current.showInTooltip()));
        return stack;
    }

    public record DisplayExamples(List<ItemStack> buckets, List<ItemStack> dyes, List<ItemStack> results) {
    }
}
