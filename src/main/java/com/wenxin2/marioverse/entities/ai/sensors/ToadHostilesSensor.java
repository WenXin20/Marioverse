package com.wenxin2.marioverse.entities.ai.sensors;

import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ShellEntity;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.schedule.Activity;

public class ToadHostilesSensor extends VillagerHostilesSensor {
    private static final double AVOID_DISTANCE = 8.0;
    private static final double CALM_DISTANCE = 14.0;

    @Override
    protected boolean isMatchingEntity(LivingEntity entity, LivingEntity target) {
        if (!(entity instanceof ToadEntity toad))
            return super.isMatchingEntity(entity, target);

        double distance = toad.getBrain().isActive(Activity.PANIC) ? CALM_DISTANCE : AVOID_DISTANCE;
        return !toad.canAttack(target) && (super.isMatchingEntity(toad, target)
                || (toad.closerThan(target, distance) && toad.isEnemy(target)));
    }

    public static boolean isThreat(LivingEntity target) {
        return !(target instanceof ShellEntity)
                && (target.getType().is(TagRegistry.TOAD_AVOIDS) || ToadHostilesSensor.isHostile(target));
    }

    private static boolean isHostile(LivingEntity target) {
        if (target instanceof NeutralMob neutralMob)
            return target instanceof Enemy && neutralMob.isAngry();
        return target instanceof Enemy && !(target instanceof HoldableEntity);
    }
}