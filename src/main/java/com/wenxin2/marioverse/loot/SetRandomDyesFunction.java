package com.wenxin2.marioverse.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.registries.LootFunctionRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetRandomDyesFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetRandomDyesFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            LootItemConditionalFunction.commonFields(instance).and(NumberProviders.CODEC.fieldOf("number_of_dyes")
                    .forGetter(function -> function.numberOfDyes)).apply(instance, SetRandomDyesFunction::new));
    private final NumberProvider numberOfDyes;

    private SetRandomDyesFunction(List<LootItemCondition> conditions, NumberProvider numberOfDyes) {
        super(conditions);
        this.numberOfDyes = numberOfDyes;
    }

    @Override
    public LootItemFunctionType<SetRandomDyesFunction> getType() {
        return LootFunctionRegistry.SET_RANDOM_DYES.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.numberOfDyes.getReferencedContextParams();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!stack.is(ItemTags.DYEABLE))
            return stack;

        List<DyeItem> dyes = new ArrayList<>();
        for (int dye = this.numberOfDyes.getInt(context); dye > 0; dye--)
            dyes.add(DyeItem.byColor(Util.getRandom(DyeColor.values(), context.getRandom())));
        return dyes.isEmpty() ? stack : DyedItemColor.applyDyes(stack, dyes);
    }

    public static LootItemConditionalFunction.Builder<?> setRandomDyes(NumberProvider numberOfDyes) {
        return LootItemConditionalFunction.simpleBuilder(conditions -> new SetRandomDyesFunction(conditions, numberOfDyes));
    }
}