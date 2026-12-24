package com.wenxin2.marioverse.entities.ai.sensors;

import com.google.common.collect.ImmutableList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.VillagerBabiesSensor;
import net.minecraft.world.entity.npc.Villager;

public class ToadBabiesSensor extends VillagerBabiesSensor {
    @Override
    protected void doTick(ServerLevel world, LivingEntity toad) {
        NearestVisibleLivingEntities visibleEntities = toad.getBrain()
                .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());

        toad.getBrain().setMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES, ImmutableList
                .copyOf(visibleEntities.findAll(entity -> entity instanceof Villager && entity.isBaby())));
    }
}