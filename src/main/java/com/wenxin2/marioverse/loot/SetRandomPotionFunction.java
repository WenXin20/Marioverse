package com.wenxin2.marioverse.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.registries.LootFunctionRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetRandomPotionFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetRandomPotionFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            LootItemConditionalFunction.commonFields(instance).and(RegistryCodecs.homogeneousList(Registries.POTION).optionalFieldOf("options")
                    .forGetter(function -> function.options)).apply(instance, SetRandomPotionFunction::new));
    private final Optional<HolderSet<Potion>> options;

    private SetRandomPotionFunction(List<LootItemCondition> conditions, Optional<HolderSet<Potion>> options) {
        super(conditions);
        this.options = options;
    }

    @Override
    public LootItemFunctionType<SetRandomPotionFunction> getType() {
        return LootFunctionRegistry.SET_RANDOM_POTION.get();
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        List<Holder<Potion>> potions = this.options.map(set -> set.stream().toList())
                .orElseGet(() -> SetRandomPotionFunction.getBrewablePotions(context.getLevel().potionBrewing()));

        Util.getRandomSafe(potions, context.getRandom()).ifPresent(potion ->
                stack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion)));
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setRandomPotion() {
        return LootItemConditionalFunction.simpleBuilder(conditions -> new SetRandomPotionFunction(conditions, Optional.empty()));
    }

    private static List<Holder<Potion>> getBrewablePotions(PotionBrewing brewing) {
        return BuiltInRegistries.POTION.holders().filter(potion -> !potion.value().getEffects().isEmpty() && brewing.isBrewablePotion(potion))
                .<Holder<Potion>>map(potion -> potion).toList();
    }
}