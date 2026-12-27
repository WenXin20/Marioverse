package com.wenxin2.marioverse.entities.variants;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.Marioverse;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ServerLevelAccessor;

public record ToadVariant(ResourceLocation assetId, ResourceLocation model, Optional<Component> name, List<SpawnRule> spawnRules) {
    public static final ResourceLocation DEFAULT_MODEL = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/toad");
    public static final ToadVariant DEFAULT = new ToadVariant(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/red_toad"),
            DEFAULT_MODEL, Optional.empty(), List.of());

    public static final Codec<ToadVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("asset_id").forGetter(ToadVariant::assetId),
            ResourceLocation.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(ToadVariant::model),
            ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(ToadVariant::name),
            SpawnRule.CODEC.listOf().optionalFieldOf("spawn_conditions", List.of()).forGetter(ToadVariant::spawnRules)
    ).apply(instance, ToadVariant::new));
    public static final Codec<ToadVariant> NETWORK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("asset_id").forGetter(ToadVariant::assetId),
            ResourceLocation.CODEC.optionalFieldOf("model", DEFAULT_MODEL).forGetter(ToadVariant::model),
            ComponentSerialization.CODEC.optionalFieldOf("name").forGetter(ToadVariant::name)
    ).apply(instance, (assetId, model, name) -> new ToadVariant(assetId, model, name, List.of())));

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