package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MemoryRegistry {
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<LivingEntity>> CHEER_TARGET;

    static {
        CHEER_TARGET = Marioverse.MEMORIES.register("cheer_target", () -> new MemoryModuleType<>(Optional.empty()));
    }

    public static void init() {}
}