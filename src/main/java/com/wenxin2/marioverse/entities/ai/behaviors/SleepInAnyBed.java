package com.wenxin2.marioverse.entities.ai.behaviors;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;

public class SleepInAnyBed extends SleepInBed {
    private static final double BED_DISTANCE = 2.0;

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, LivingEntity entity) {
        Brain<?> brain = entity.getBrain();
        GlobalPos home = brain.getMemory(MemoryModuleType.HOME).orElse(null);
        long lastWoken = brain.getMemory(MemoryModuleType.LAST_WOKEN).orElse(0L);

        if (home == null || entity.isPassenger() || entity.isSleeping() || world.dimension() != home.dimension()
                || !home.pos().closerToCenterThan(entity.position(), BED_DISTANCE)
                || (lastWoken > 0L && world.getGameTime() - lastWoken < COOLDOWN_AFTER_BEING_WOKEN))
            return false;

        BlockState state = world.getBlockState(home.pos());
        return state.isBed(world, home.pos(), entity) && state.hasProperty(BedBlock.OCCUPIED) && !state.getValue(BedBlock.OCCUPIED);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, LivingEntity entity, long gameTime) {
        return entity.isSleeping() && super.canStillUse(world, entity, gameTime);
    }
}
