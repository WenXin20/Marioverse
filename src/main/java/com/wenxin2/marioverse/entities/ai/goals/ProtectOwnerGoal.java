package com.wenxin2.marioverse.entities.ai.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class ProtectOwnerGoal<T extends Mob & OwnableEntity> extends TargetGoal {
    private static final int ALLY_CHECK_CHANCE = 5;
    private static final int ALLY_MEMORY_TICKS = 40;
    private final T ownable;
    private int lastHurtByTimestamp;
    private int lastHurtTimestamp;

    public ProtectOwnerGoal(T ownable) {
        super(ownable, false);
        this.ownable = ownable;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity owner = this.ownable.getOwner();

        if (owner == null)
            return false;

        if (owner.getLastHurtByMobTimestamp() != this.lastHurtByTimestamp
                && this.canAttack(owner.getLastHurtByMob(), TargetingConditions.DEFAULT)) {
            this.targetMob = owner.getLastHurtByMob();
            return true;
        }

        if (owner.getLastHurtMobTimestamp() != this.lastHurtTimestamp
                && this.canAttack(owner.getLastHurtMob(), TargetingConditions.DEFAULT)) {
            this.targetMob = owner.getLastHurtMob();
            return true;
        }

        if (this.mob.getRandom().nextInt(ALLY_CHECK_CHANCE) != 0)
            return false;

        for (LivingEntity ally : this.mob.level().getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate(this.getFollowDistance()),
                entity -> entity != owner && entity != this.mob && owner.isAlliedTo(entity))) {
            LivingEntity attacker = ally.getLastHurtByMob();

            if (attacker != null && ally.tickCount - ally.getLastHurtByMobTimestamp() < ALLY_MEMORY_TICKS
                    && this.canAttack(attacker, TargetingConditions.DEFAULT)) {
                this.targetMob = attacker;
                return true;
            }
        }
        return false;
    }

    @Override
    public void start() {
        LivingEntity owner = this.ownable.getOwner();

        this.mob.setTarget(this.targetMob);

        if (owner != null) {
            this.lastHurtByTimestamp = owner.getLastHurtByMobTimestamp();
            this.lastHurtTimestamp = owner.getLastHurtMobTimestamp();
        }
        super.start();
    }
}