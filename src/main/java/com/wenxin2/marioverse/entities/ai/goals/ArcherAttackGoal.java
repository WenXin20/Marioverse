package com.wenxin2.marioverse.entities.ai.goals;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.BowItem;

public class ArcherAttackGoal<T extends PathfinderMob & RangedAttackMob> extends Goal {
    private static final int DRAW_TICKS = 20;
    private static final int SEE_TIME_TO_STOP = 20;
    private static final int LOST_SIGHT_TICKS = -60;
    private final T mob;
    private final double speedModifier;
    private final int attackInterval;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;

    public ArcherAttackGoal(T mob, double speedModifier, int attackInterval, float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackInterval = attackInterval;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.getBowHand() != null;
    }

    @Override
    public void start() {
        super.start();
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.setAggressive(false);
        this.seeTime = 0;
        this.attackTime = -1;
        this.getArcher().stopUsingItem();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();

        if (target == null)
            return;

        boolean canSee = this.mob.getSensing().hasLineOfSight(target);

        if (canSee != this.seeTime > 0)
            this.seeTime = 0;
        this.seeTime += canSee ? 1 : -1;

        if (this.mob.distanceToSqr(target) <= this.attackRadiusSqr && this.seeTime >= SEE_TIME_TO_STOP)
            this.mob.getNavigation().stop();
        else this.mob.getNavigation().moveTo(target, this.speedModifier);
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        LivingEntity archer = this.getArcher();

        if (archer.isUsingItem()) {
            if (!canSee && this.seeTime < LOST_SIGHT_TICKS)
                archer.stopUsingItem();
            else if (canSee && archer.getTicksUsingItem() >= DRAW_TICKS) {
                int drawTicks = archer.getTicksUsingItem();

                archer.stopUsingItem();
                this.mob.performRangedAttack(target, BowItem.getPowerForTime(drawTicks));
                this.attackTime = this.attackInterval;
            }
        } else if (--this.attackTime <= 0 && this.seeTime >= LOST_SIGHT_TICKS) {
            InteractionHand hand = this.getBowHand();

            if (hand != null)
                archer.startUsingItem(hand);
        }
    }

    protected LivingEntity getArcher() {
        return this.mob;
    }

    @Nullable
    protected InteractionHand getBowHand() {
        LivingEntity archer = this.getArcher();

        for (InteractionHand hand : InteractionHand.values())
            if (archer.getItemInHand(hand).getItem() instanceof BowItem)
                return hand;
        return null;
    }
}