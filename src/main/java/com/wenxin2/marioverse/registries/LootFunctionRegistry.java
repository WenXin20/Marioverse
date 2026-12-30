package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.loot.SetRandomDyesFunction;
import com.wenxin2.marioverse.loot.SetRandomPotionFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class LootFunctionRegistry {
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetRandomDyesFunction>> SET_RANDOM_DYES;
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<SetRandomPotionFunction>> SET_RANDOM_POTION;

    static {
        SET_RANDOM_DYES = Marioverse.LOOT_FUNCTIONS.register("set_random_dyes", () -> new LootItemFunctionType<>(SetRandomDyesFunction.CODEC));
        SET_RANDOM_POTION = Marioverse.LOOT_FUNCTIONS.register("set_random_potion", () -> new LootItemFunctionType<>(SetRandomPotionFunction.CODEC));
    }

    public static void init() {}
}