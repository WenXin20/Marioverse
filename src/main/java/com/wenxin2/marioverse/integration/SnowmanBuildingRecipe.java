package com.wenxin2.marioverse.integration;

import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.SnowmanDecoratable;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

public record SnowmanBuildingRecipe(List<List<ItemStack>> inputs, ItemStack output, int startSegments, int endSegments,
                                    @Nullable SnowmanPart decoratedPart, int decorations, String instruction) {
    public static List<SnowmanBuildingRecipe> getRecipes() {
        List<ItemStack> snowball = List.of(new ItemStack(ItemRegistry.LARGE_SNOWBALL.get()));
        List<ItemStack> snowman = List.of(new ItemStack(ItemRegistry.SNOWMAN.get()));
        List<ItemStack> tallSnowman = List.of(new ItemStack(ItemRegistry.TALL_SNOWMAN.get()));
        List<ItemStack> pumpkins = SnowmanBuildingRecipe.items(SnowmanDecorations::isAnimatingItem);
        List<ItemStack> coal = SnowmanBuildingRecipe.getCoal();

        return List.of(
                SnowmanBuildingRecipe.build(Collections.nCopies(2, snowball), ItemRegistry.SNOWMAN.get().getDefaultInstance(), 2),
                SnowmanBuildingRecipe.build(Collections.nCopies(SnowmanBlock.MAX_SEGMENTS, snowball),
                        ItemRegistry.TALL_SNOWMAN.get().getDefaultInstance(), SnowmanBlock.MAX_SEGMENTS),
                SnowmanBuildingRecipe.animate(List.of(snowman, pumpkins), ItemRegistry.SNOWMAN_SPAWN_EGG.get().getDefaultInstance(), 2),
                SnowmanBuildingRecipe.animate(List.of(tallSnowman, pumpkins), ItemRegistry.TALL_SNOWMAN_SPAWN_EGG.get().getDefaultInstance(),
                        SnowmanBlock.MAX_SEGMENTS),
                SnowmanBuildingRecipe.decorate(snowman, coal, SnowmanPart.HEAD, SnowmanDecoratable.MAX_FACE_COAL, "face"),
                SnowmanBuildingRecipe.decorate(snowman, SnowmanBuildingRecipe.getNoses(), SnowmanPart.HEAD, 1, "nose"),
                SnowmanBuildingRecipe.decorate(snowman, SnowmanBuildingRecipe.getHats(), SnowmanPart.HEAD, 1, "hat"),
                SnowmanBuildingRecipe.decorate(snowman, coal, SnowmanPart.BODY, SnowmanBlockEntity.MAX_BUTTONS, "buttons"),
                SnowmanBuildingRecipe.decorate(snowman, SnowmanBuildingRecipe.getArms(), SnowmanPart.BODY, 2, "arms"),
                SnowmanBuildingRecipe.decorate(snowman, List.of(new ItemStack(ItemRegistry.SCARF.get())), SnowmanPart.BODY, 1, "scarf"));
    }

    public static List<ItemStack> getArms() {
        return SnowmanBuildingRecipe.items(stack -> stack.is(TagRegistry.SNOWMAN_ARMS));
    }

    public static List<ItemStack> getCoal() {
        return SnowmanBuildingRecipe.items(stack -> stack.is(ItemTags.COALS));
    }

    public static List<ItemStack> getHats() {
        return SnowmanBuildingRecipe.items(stack -> SnowmanDecorations.isHeadItem(stack) && !SnowmanDecorations.isAnimatingItem(stack));
    }

    public static List<ItemStack> getNoses() {
        return SnowmanBuildingRecipe.items(stack -> SnowmanNose.byItem(stack) != SnowmanNose.NONE);
    }

    public boolean bringsToLife() {
        return this.decoratedPart == null && this.startSegments == this.endSegments;
    }

    public int getFrameCount() {
        return this.decoratedPart != null ? this.decorations + 1 : Math.max(2, this.endSegments - this.startSegments + 1);
    }

    public int getSegments(int frame) {
        return Math.min(this.startSegments + frame, this.endSegments);
    }

    public int getDecorations(int frame) {
        return this.decoratedPart == null ? 0 : Math.min(frame, this.decorations);
    }

    private static SnowmanBuildingRecipe build(List<List<ItemStack>> inputs, ItemStack output, int segments) {
        return new SnowmanBuildingRecipe(inputs, output, 1, segments, null, 0, "gui.marioverse.snowman_building.stack");
    }

    private static SnowmanBuildingRecipe animate(List<List<ItemStack>> inputs, ItemStack output, int segments) {
        return new SnowmanBuildingRecipe(inputs, output, segments, segments, null, 0, "gui.marioverse.snowman_building.animate");
    }

    private static SnowmanBuildingRecipe decorate(List<ItemStack> snowman, List<ItemStack> decoration, SnowmanPart part, int decorations,
                                                  String name) {
        return new SnowmanBuildingRecipe(List.of(snowman, decoration), ItemStack.EMPTY, 2, 2, part, decorations,
                "gui.marioverse.snowman_building." + name);
    }

    private static List<ItemStack> items(Predicate<ItemStack> filter) {
        return BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(filter).toList();
    }
}
