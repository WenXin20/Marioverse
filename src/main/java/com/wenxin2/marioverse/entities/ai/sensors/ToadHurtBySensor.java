package com.wenxin2.marioverse.entities.ai.sensors;

import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.HurtBySensor;

public class ToadHurtBySensor extends HurtBySensor {
    @Override
    protected void doTick(ServerLevel world, LivingEntity entity) {
        if (entity instanceof ToadEntity toad && toad.getLastDamageSource() != null
                && toad.getLastDamageSource().getEntity() instanceof LivingEntity attacker && toad.canAttack(attacker)) {
            toad.getBrain().eraseMemory(MemoryModuleType.HURT_BY);
            toad.getBrain().eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
        } else super.doTick(world, entity);
    }
}