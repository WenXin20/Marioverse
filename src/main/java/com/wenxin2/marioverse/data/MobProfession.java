package com.wenxin2.marioverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.registries.TradeRegistry;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;

public record MobProfession(HolderSet<EntityType<?>> entityTypes, VillagerProfession profession, Optional<ResourceLocation> assetId,
                            Map<ResourceLocation, ResourceLocation> models, boolean showsLevel, Map<String, ResourceKey<TradeSet>> tradeSets) {
    private static final Codec<Map<ResourceLocation, ResourceLocation>> MODELS_CODEC = Codec
            .unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC);
    private static final Codec<Map<String, ResourceKey<TradeSet>>> TRADE_SETS_CODEC = Codec
            .unboundedMap(Codec.STRING, ResourceKey.codec(TradeRegistry.TRADE_SET));

    public static final Codec<MobProfession> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entity_types").forGetter(MobProfession::entityTypes),
                    BuiltInRegistries.VILLAGER_PROFESSION.byNameCodec().fieldOf("profession").forGetter(MobProfession::profession),
                    ResourceLocation.CODEC.optionalFieldOf("asset_id").forGetter(MobProfession::assetId),
                    MODELS_CODEC.optionalFieldOf("models", Map.of()).forGetter(MobProfession::models),
                    Codec.BOOL.optionalFieldOf("shows_level", true).forGetter(MobProfession::showsLevel),
                    TRADE_SETS_CODEC.optionalFieldOf("trade_sets", Map.of()).forGetter(MobProfession::tradeSets))
            .apply(instance, MobProfession::new));

    public boolean matches(EntityType<?> entityType, VillagerProfession profession) {
        return this.profession == profession && entityType.is(this.entityTypes);
    }

    public ResourceLocation getModel(ResourceLocation model) {
        return this.models.getOrDefault(model, model);
    }

    public Optional<ResourceKey<TradeSet>> getTradeSet(int level) {
        return Optional.ofNullable(this.tradeSets.get(String.valueOf(level)));
    }
}