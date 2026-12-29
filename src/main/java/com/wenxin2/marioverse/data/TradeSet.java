package com.wenxin2.marioverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.registries.TradeRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record TradeSet(HolderSet<VillagerTrade> trades, NumberProvider amount, boolean allowsDuplicates, Optional<ResourceLocation> randomSequence) {
    public static final Codec<TradeSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    RegistryCodecs.homogeneousList(TradeRegistry.VILLAGER_TRADE).fieldOf("trades").forGetter(TradeSet::trades),
                    NumberProviders.CODEC.fieldOf("amount").forGetter(TradeSet::amount),
                    Codec.BOOL.optionalFieldOf("allow_duplicates", false).forGetter(TradeSet::allowsDuplicates),
                    ResourceLocation.CODEC.optionalFieldOf("random_sequence").forGetter(TradeSet::randomSequence))
            .apply(instance, TradeSet::new));

    public void addOffers(ServerLevel world, Entity trader, MerchantOffers offers) {
        LootParams params = new LootParams.Builder(world).withParameter(LootContextParams.THIS_ENTITY, trader)
                .withParameter(LootContextParams.ORIGIN, trader.position()).create(LootContextParamSets.GIFT);
        LootContext context = new LootContext.Builder(params).create(this.randomSequence);
        List<Holder<VillagerTrade>> choices = new ArrayList<>(this.trades.stream().toList());
        int remaining = this.amount.getInt(context);

        while (remaining > 0 && !choices.isEmpty()) {
            int index = context.getRandom().nextInt(choices.size());
            Optional<MerchantOffer> offer = choices.get(index).value().getOffer(context);

            if (offer.isEmpty() || !this.allowsDuplicates)
                choices.remove(index);
            if (offer.isPresent()) {
                offers.add(offer.get());
                remaining--;
            }
        }
    }
}