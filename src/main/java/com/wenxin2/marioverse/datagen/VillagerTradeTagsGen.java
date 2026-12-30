package com.wenxin2.marioverse.datagen;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.data.VillagerTrade;
import com.wenxin2.marioverse.registries.TradeRegistry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class VillagerTradeTagsGen extends TagsProvider<VillagerTrade> {
    public VillagerTradeTagsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, TradeRegistry.VILLAGER_TRADE, lookupProvider, Marioverse.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {
        lookupProvider.lookupOrThrow(TradeRegistry.VILLAGER_TRADE).listElementIds()
                .filter(trade -> trade.location().getNamespace().equals(Marioverse.MOD_ID))
                .sorted().forEach(trade -> {
                    String[] path = trade.location().getPath().split("/");
                    tag(TagKey.create(TradeRegistry.VILLAGER_TRADE,
                            Marioverse.id(path[0] + "/" + path[1] + "/level_" + path[2]))).add(trade);
                });
    }
}