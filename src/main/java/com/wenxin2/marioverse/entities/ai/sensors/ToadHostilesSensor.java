package com.wenxin2.marioverse.entities.ai.sensors;

import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.monster.Enemy;

public class ToadHostilesSensor extends VillagerHostilesSensor {
    private static final double AVOID_DISTANCE = 8.0;

    @Override
    protected boolean isMatchingEntity(LivingEntity toad, LivingEntity target) {
        return super.isMatchingEntity(toad, target) || (toad.closerThan(target, AVOID_DISTANCE)
                && (target.getType().is(TagRegistry.TOAD_AVOIDS) || ToadHostilesSensor.isHostile(target)));
    }

    private static boolean isHostile(LivingEntity target) {
        if (target instanceof NeutralMob neutralMob)
            return target instanceof Enemy && neutralMob.isAngry();
        return target instanceof Enemy && !(target instanceof HoldableEntity);
    }
}