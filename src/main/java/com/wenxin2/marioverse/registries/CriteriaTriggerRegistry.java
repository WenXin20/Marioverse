package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import java.util.function.Supplier;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CriteriaTriggerRegistry {
    public static final DeferredHolder<CriterionTrigger<?>, ConsumeItemTrigger> SNOWMAN_NOSE_ADDED = register("snowman_nose_added", ConsumeItemTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, ConsumeItemTrigger> SNOWMAN_NOSE_STOLEN = register("snowman_nose_stolen", ConsumeItemTrigger::new);

    private static <T extends CriterionTrigger<?>> DeferredHolder<CriterionTrigger<?>, T> register(String name, Supplier<T> trigger) {
        return Marioverse.CRITERIA_TRIGGERS.register(name, trigger);
    }

    public static void init() {}
}
