package com.wenxin2.marioverse.entities.ai.goals;

import com.wenxin2.marioverse.entities.GoombaEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

public class GoombaSleepGoal extends Goal {
    private static final int CHECK_INTERVAL = 200;
    private static final float AWAKE_SLEEP_CHANCE_SCALE = 0.25F;
    private final GoombaEntity goomba;
    private final float chanceToSleep;
    private final int ticksSleeping;
    private final int ticksBeforeSleepingAgain;
    private int nextCheckTick;
    private int sleepDuration;
    private int sleepingTime;

    public GoombaSleepGoal(GoombaEntity goomba, float chanceToSleep, int ticksSleeping, int ticksBeforeSleepingAgain) {
        this.goomba = goomba;
        this.chanceToSleep = chanceToSleep;
        this.ticksSleeping = ticksSleeping;
        this.ticksBeforeSleepingAgain = ticksBeforeSleepingAgain;
        this.nextCheckTick = CHECK_INTERVAL + goomba.getRandom().nextInt(CHECK_INTERVAL);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.goomba.isSleeping())
            return true;

        if (this.goomba.tickCount < this.nextCheckTick || !this.goomba.canRest())
            return false;

        this.nextCheckTick = this.goomba.tickCount + CHECK_INTERVAL + this.goomba.getRandom().nextInt(CHECK_INTERVAL);
        float chance = this.goomba.isDrowsy() ? this.chanceToSleep : this.chanceToSleep * AWAKE_SLEEP_CHANCE_SCALE;
        return this.goomba.getRandom().nextFloat() < chance;
    }

    @Override
    public boolean canContinueToUse() {
        return this.goomba.isSleeping() && this.sleepingTime < this.sleepDuration
                && this.goomba.getTarget() == null && !this.goomba.isInWaterOrBubble();
    }

    @Override
    public void start() {
        int baseDuration = this.goomba.isDrowsy() ? this.ticksSleeping : this.ticksSleeping / 2;
        this.sleepDuration = baseDuration + this.goomba.getRandom().nextInt(Math.max(1, baseDuration));
        this.sleepingTime = 0;
        this.goomba.tryToSleep();
    }

    @Override
    public void stop() {
        this.nextCheckTick = this.goomba.tickCount + this.ticksBeforeSleepingAgain;
        if (this.goomba.isSleeping())
            this.goomba.sleep(false);
    }

    @Override
    public void tick() {
        this.goomba.getNavigation().stop();
        this.sleepingTime++;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }
}
