package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.loot.RecentDamageCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class LootConditionRegistry {
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> RECENT_DAMAGE;

    static {
        RECENT_DAMAGE = Marioverse.LOOT_CONDITIONS.register("recent_damage", () -> new LootItemConditionType(RecentDamageCondition.CODEC));
    }

    public static void init() {}
}
