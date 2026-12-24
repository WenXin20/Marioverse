package com.wenxin2.marioverse.entities.ai.behaviors;

import com.wenxin2.marioverse.registries.EntityRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.TradeWithVillager;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;

public class TradeWithToad extends TradeWithVillager {
    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        return BehaviorUtils.targetIsValid(villager.getBrain(), MemoryModuleType.INTERACTION_TARGET, EntityRegistry.TOAD.get());
    }
}