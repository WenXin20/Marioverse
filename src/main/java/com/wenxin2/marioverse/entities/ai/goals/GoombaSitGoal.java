package com.wenxin2.marioverse.entities.ai.goals;

import com.wenxin2.marioverse.entities.GoombaEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

public class GoombaSitGoal extends Goal {
    private static final int CHECK_INTERVAL = 200;
    private static final int DROWSY_DOZE_CHANCE = 200;
    private static final int AWAKE_DOZE_CHANCE = 1200;
    private final GoombaEntity goomba;
    private final float chanceToSit;
    private final int ticksSitting;
    private final int ticksBeforeSittingAgain;
    private final int ticksBeforeSleeping;
    private int nextCheckTick;
    private int sittingTime;

    public GoombaSitGoal(GoombaEntity goomba, float chanceToSit, int ticksSitting, int ticksBeforeSittingAgain, int ticksBeforeSleeping) {
        this.goomba = goomba;
        this.chanceToSit = chanceToSit;
        this.ticksSitting = ticksSitting;
        this.ticksBeforeSittingAgain = ticksBeforeSittingAgain;
        this.ticksBeforeSleeping = ticksBeforeSleeping;
        this.nextCheckTick = CHECK_INTERVAL + goomba.getRandom().nextInt(CHECK_INTERVAL);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.goomba.isSitting())
            return true;

        if (this.goomba.tickCount < this.nextCheckTick || !this.goomba.canRest())
            return false;

        this.nextCheckTick = this.goomba.tickCount + CHECK_INTERVAL + this.goomba.getRandom().nextInt(CHECK_INTERVAL);
        return this.goomba.getRandom().nextFloat() < this.chanceToSit;
    }

    @Override
    public boolean canContinueToUse() {
        return this.goomba.isSitting() && this.sittingTime < this.ticksSitting
                && this.goomba.getTarget() == null && !this.goomba.isInWaterOrBubble();
    }

    @Override
    public void start() {
        this.sittingTime = 0;
        this.goomba.tryToSit();
    }

    @Override
    public void stop() {
        this.nextCheckTick = this.goomba.tickCount + this.ticksBeforeSittingAgain;
        if (this.goomba.isSitting())
            this.goomba.sit(false);
    }

    @Override
    public void tick() {
        this.goomba.getNavigation().stop();
        this.sittingTime++;

        int dozeChance = this.goomba.isDrowsy() ? DROWSY_DOZE_CHANCE : AWAKE_DOZE_CHANCE;
        if (this.sittingTime >= this.ticksBeforeSleeping && this.goomba.getRandom().nextInt(dozeChance) == 0)
            this.goomba.tryToSleep();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
