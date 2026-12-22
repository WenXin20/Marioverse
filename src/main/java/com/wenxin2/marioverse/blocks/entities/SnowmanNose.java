package com.wenxin2.marioverse.blocks.entities;

import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public enum SnowmanNose implements StringRepresentable {
    NONE("none", Items.AIR, ""),
    CARROT("carrot", Items.CARROT, "carrot_nose"),
    GOLDEN_CARROT("golden_carrot", Items.GOLDEN_CARROT, "golden_carrot_nose"),
    APPLE("apple", Items.APPLE, "apple_nose"),
    GOLDEN_APPLE("golden_apple", Items.GOLDEN_APPLE, "golden_apple_nose"),
    ENCHANTED_GOLDEN_APPLE("enchanted_golden_apple", Items.ENCHANTED_GOLDEN_APPLE, "golden_apple_nose");

    public static final StringRepresentable.EnumCodec<SnowmanNose> CODEC = StringRepresentable.fromEnum(SnowmanNose::values);
    private final String name;
    private final Item item;
    private final String bone;

    SnowmanNose(String name, Item item, String bone) {
        this.name = name;
        this.item = item;
        this.bone = bone;
    }

    public Item getItem() {
        return this.item;
    }

    public String getBone() {
        return this.bone;
    }

    public String toString() {
        return this.getSerializedName();
    }

    @NotNull
    public String getSerializedName() {
        return this.name;
    }

    public static SnowmanNose byName(String name) {
        return SnowmanNose.CODEC.byName(name, NONE);
    }

    public static SnowmanNose byItem(ItemStack stack) {
        for (SnowmanNose nose : SnowmanNose.values())
            if (nose != NONE && stack.is(nose.item))
                return nose;
        return NONE;
    }

    public static boolean isNose(ItemStack stack) {
        return stack.is(TagRegistry.SNOWMAN_CARROT_NOSES) || stack.is(TagRegistry.SNOWMAN_APPLE_NOSES);
    }

    public static boolean isAppleNose(ItemStack stack) {
        return stack.is(TagRegistry.SNOWMAN_APPLE_NOSES);
    }

    public static ItemStack load(CompoundTag tag, String key, HolderLookup.Provider provider) {
        if (tag.contains(key, Tag.TAG_STRING))
            return new ItemStack(SnowmanNose.byName(tag.getString(key)).getItem());
        return ItemStack.parseOptional(provider, tag.getCompound(key));
    }
}