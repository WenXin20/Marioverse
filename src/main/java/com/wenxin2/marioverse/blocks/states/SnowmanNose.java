package com.wenxin2.marioverse.blocks.states;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public enum SnowmanNose implements StringRepresentable {
    NONE("none", Items.AIR),
    CARROT("carrot", Items.CARROT),
    GOLDEN_CARROT("golden_carrot", Items.GOLDEN_CARROT);

    public static final StringRepresentable.EnumCodec<SnowmanNose> CODEC = StringRepresentable.fromEnum(SnowmanNose::values);
    private final String name;
    private final Item item;

    SnowmanNose(String name, Item item) {
        this.name = name;
        this.item = item;
    }

    public Item getItem() {
        return this.item;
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
}