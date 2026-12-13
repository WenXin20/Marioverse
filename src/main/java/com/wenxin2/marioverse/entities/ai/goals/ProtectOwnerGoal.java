package com.wenxin2.marioverse.entities.ai.goals;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class ProtectOwnerGoal<T extends Mob & OwnableEntity> extends TargetGoal {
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