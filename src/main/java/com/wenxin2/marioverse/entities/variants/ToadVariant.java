package com.wenxin2.marioverse.entities.variants;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.data.BreedingRole;
import com.wenxin2.marioverse.data.SpawnCondition;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ServerLevelAccessor;

public record ToadVariant(ResourceLocation assetId, ResourceLocation model, Optional<ResourceLocation> babyAssetId,
                          Optional<ResourceLocation> babyModel, Optional<Component> name, BreedingRole breedingRole,
                          boolean hasRandomBabyColor, List<SpawnRule> spawnRules) {
    public static final ResourceLocation DEFAULT_MODEL = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/toad");
    public static final ToadVariant DEFAULT = new ToadVariant(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/red_toad"),
            DEFAULT_MODEL, Optional.empty(), Optional.empty(), Optional.empty(), BreedingRole.FATHER, false, List.of());

    public static final Codec<ToadVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("asset_id").forGetter(ToadVariant::assetId),
            ResourceLocation.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(ToadVariant::model),
            ResourceLocation.CODEC.optionalFieldOf("baby_asset_id").forGetter(ToadVariant::babyAssetId),
            ResourceLocation.CODEC.optionalFieldOf("baby_model").forGetter(ToadVariant::babyModel),
            ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(ToadVariant::name),
            BreedingRole.CODEC.optionalFieldOf("breeding_role", BreedingRole.FATHER).forGetter(ToadVariant::breedingRole),
            Codec.BOOL.optionalFieldOf("random_baby_color", false).forGetter(ToadVariant::hasRandomBabyColor),
            SpawnRule.CODEC.listOf().optionalFieldOf("spawn_conditions", List.of()).forGetter(ToadVariant::spawnRules))
            .apply(instance, ToadVariant::new));
    public static final Codec<ToadVariant> NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("asset_id").forGetter(ToadVariant::assetId),
            ResourceLocation.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(ToadVariant::model),
            ResourceLocation.CODEC.optionalFieldOf("baby_asset_id").forGetter(ToadVariant::babyAssetId),
            ResourceLocation.CODEC.optionalFieldOf("baby_model").forGetter(ToadVariant::babyModel),
            ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(ToadVariant::name))
            .apply(instance, (assetId, model, babyAssetId, babyModel, name) ->
                    new ToadVariant(assetId, model, babyAssetId, babyModel, name, BreedingRole.FATHER, false, List.of())));

    public ResourceLocation getAssetId(boolean isBaby) {
        return isBaby ? this.babyAssetId.orElse(this.assetId) : this.assetId;
    }

    public ResourceLocation getModel(boolean isBaby) {
        return isBaby ? this.babyModel.orElse(this.model) : this.model;
    }

    public OptionalInt getSpawnPriority(ServerLevelAccessor world, BlockPos pos) {
        return this.spawnRules.stream().filter(rule -> rule.matches(world, pos)).mapToInt(SpawnRule::priority).max();
    }

    public record SpawnRule(Optional<SpawnCondition> condition, int priority) {
        public static final Codec<SpawnRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                SpawnCondition.CODEC.optionalFieldOf("condition").forGetter(SpawnRule::condition),
                Codec.INT.fieldOf("priority").forGetter(SpawnRule::priority)
        ).apply(instance, SpawnRule::new));

        public boolean matches(ServerLevelAccessor world, BlockPos pos) {
            return this.condition.isEmpty() || this.condition.get().matches(world, pos);
        }
    }
}