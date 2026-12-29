package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.data.TradeSet;
import com.wenxin2.marioverse.data.VillagerTrade;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

public class TradeRegistry {
    public static final ResourceKey<Registry<VillagerTrade>> VILLAGER_TRADE = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "villager_trade"));
    public static final ResourceKey<Registry<TradeSet>> TRADE_SET = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "trade_set"));

    public static void registerRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(VILLAGER_TRADE, VillagerTrade.CODEC);
        event.dataPackRegistry(TRADE_SET, TradeSet.CODEC);
    }

    public static boolean addOffers(ServerLevel world, Entity trader, ResourceKey<TradeSet> key, MerchantOffers offers) {
        Optional<TradeSet> tradeSet = world.registryAccess().registryOrThrow(TRADE_SET).getOptional(key);

        tradeSet.ifPresent(set -> set.addOffers(world, trader, offers));
        return tradeSet.isPresent();
    }
}