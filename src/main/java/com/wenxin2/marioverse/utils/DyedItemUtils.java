package com.wenxin2.marioverse.utils;

import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public final class DyedItemUtils {
    public static final float DYED_HAT_CHANCE = 0.15F;
    public static final float DYED_SCARF_CHANCE = 0.75F;

    private DyedItemUtils() {}

    public static ItemStack createRandomlyDyed(Item item, DyeColor defaultColor, float chance, RandomSource random) {
        return random.nextFloat() < chance
                ? DyedItemUtils.createDyed(item, DyedItemUtils.getOtherColor(defaultColor, random)) : new ItemStack(item);
    }

    public static ItemStack createDyed(Item item, DyeColor color) {
        return DyedItemColor.applyDyes(new ItemStack(item), List.of(DyeItem.byColor(color)));
    }

    public static DyeColor getOtherColor(DyeColor excluded, RandomSource random) {
        int count = DyeColor.values().length;
        return DyeColor.byId((excluded.getId() + 1 + random.nextInt(count - 1)) % count);
    }
}
