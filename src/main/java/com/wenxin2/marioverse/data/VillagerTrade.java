package com.wenxin2.marioverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record VillagerTrade(TradeCost wants, Optional<TradeCost> additionalWants, ItemStack gives, List<LootItemFunction> givenItemModifiers,
                            NumberProvider maxUses, NumberProvider reputationDiscount, NumberProvider xp,
                            Optional<LootItemCondition> merchantPredicate) {
    public static final Codec<VillagerTrade> CODEC = RecordCodecBuilder.<VillagerTrade>create(instance -> instance.group(
                    TradeCost.CODEC.fieldOf("wants").forGetter(VillagerTrade::wants),
                    TradeCost.CODEC.optionalFieldOf("additional_wants").forGetter(VillagerTrade::additionalWants),
                    ItemStack.CODEC.fieldOf("gives").forGetter(VillagerTrade::gives),
                    LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("given_item_modifiers", List.of()).forGetter(VillagerTrade::givenItemModifiers),
                    NumberProviders.CODEC.optionalFieldOf("max_uses", ConstantValue.exactly(4.0F)).forGetter(VillagerTrade::maxUses),
                    NumberProviders.CODEC.optionalFieldOf("reputation_discount", ConstantValue.exactly(0.0F)).forGetter(VillagerTrade::reputationDiscount),
                    NumberProviders.CODEC.optionalFieldOf("xp", ConstantValue.exactly(1.0F)).forGetter(VillagerTrade::xp),
                    LootItemCondition.DIRECT_CODEC.optionalFieldOf("merchant_predicate").forGetter(VillagerTrade::merchantPredicate))
            .apply(instance, VillagerTrade::new)).validate(VillagerTrade::validate);

    public Optional<MerchantOffer> getOffer(LootContext context) {
        if (this.merchantPredicate.isPresent() && !this.merchantPredicate.get().test(context))
            return Optional.empty();

        ItemStack result = this.gives.copy();
        for (LootItemFunction modifier : this.givenItemModifiers) {
            result = modifier.apply(result, context);
            if (result.isEmpty())
                return Optional.empty();
        }

        return Optional.of(new MerchantOffer(this.wants.getCost(context), this.additionalWants.map(cost -> cost.getCost(context)), result,
                Math.max(1, this.maxUses.getInt(context)), Math.max(0, this.xp.getInt(context)),
                Math.max(0.0F, this.reputationDiscount.getFloat(context))));
    }

    private DataResult<VillagerTrade> validate() {
        ProblemReporter.Collector problems = new ProblemReporter.Collector();
        ValidationContext context = new ValidationContext(problems, LootContextParamSets.GIFT);

        this.merchantPredicate.ifPresent(predicate -> predicate.validate(context.forChild(".merchant_predicate")));
        for (int index = 0; index < this.givenItemModifiers.size(); index++)
            this.givenItemModifiers.get(index).validate(context.forChild(".given_item_modifiers[" + index + "]"));
        return problems.getReport().map(report -> DataResult.<VillagerTrade>error(() -> "Invalid trade" + report))
                .orElseGet(() -> DataResult.success(this));
    }

    public record TradeCost(Holder<Item> item, NumberProvider count, DataComponentPredicate components) {
        public static final Codec<TradeCost> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(TradeCost::item),
                        NumberProviders.CODEC.optionalFieldOf("count", ConstantValue.exactly(1.0F)).forGetter(TradeCost::count),
                        DataComponentPredicate.CODEC.optionalFieldOf("components", DataComponentPredicate.EMPTY).forGetter(TradeCost::components))
                .apply(instance, TradeCost::new));

        public ItemCost getCost(LootContext context) {
            int amount = Mth.clamp(this.count.getInt(context), 1, new ItemStack(this.item).getMaxStackSize());
            return new ItemCost(this.item, amount, this.components);
        }
    }
}