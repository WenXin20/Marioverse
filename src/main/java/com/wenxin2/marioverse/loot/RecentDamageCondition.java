package com.wenxin2.marioverse.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wenxin2.marioverse.registries.LootConditionRegistry;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record RecentDamageCondition(TagKey<DamageType> tag) implements LootItemCondition {
    public static final MapCodec<RecentDamageCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TagKey.codec(Registries.DAMAGE_TYPE).fieldOf("tag").forGetter(RecentDamageCondition::tag)).apply(instance, RecentDamageCondition::new));

    @Override
    public LootItemConditionType getType() {
        return LootConditionRegistry.RECENT_DAMAGE.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.THIS_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        if (!(context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity entity))
            return false;

        DamageSource source = entity.getLastDamageSource();
        return source != null && source.is(this.tag);
    }
}
