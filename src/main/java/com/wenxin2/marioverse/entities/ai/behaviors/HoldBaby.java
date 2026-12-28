package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

public class HoldBaby extends Behavior<Villager> {
    private static final double PICKUP_DISTANCE = 1.5;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final float RESCUE_SPEED = 0.8F;
    private static final float SPEED = 0.5F;
    private static final int DANGER_TICKS = 200;
    private static final int MAX_COOLDOWN = 4800;
    private static final int MAX_DURATION = 12000;
    private static final int MAX_HOLD_TICKS = 1200;
    private static final int MIN_COOLDOWN = 1200;
    private static final int MIN_HOLD_TICKS = 400;
    private static final int WALK_TICKS = 200;
    @Nullable private ToadEntity baby;
    private long endTime;
    private long nextStartTime;

    public HoldBaby() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.REGISTERED), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad))
            return false;
        if (toad.getHeldBaby() != null) {
            this.baby = toad.getHeldBaby();
            return true;
        }
        if (this.nextStartTime == 0L)
            this.nextStartTime = HoldBaby.getNextStartTime(toad, world.getGameTime());

        boolean isInDanger = HoldBaby.isInDanger(toad);
        if (!isInDanger && (world.getGameTime() < this.nextStartTime || !HoldBaby.isFree(toad)))
            return false;
        if (!HoldBaby.canPickUp(toad))
            return false;

        this.baby = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> entity instanceof ToadEntity child
                        && toad.closerThan(child, SEARCH_DISTANCE) && HoldBaby.canBePickedUp(toad, child)))
                .map(ToadEntity.class::cast).orElse(null);
        return this.baby != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.endTime = gameTime + (villager.isVehicle() ? HoldBaby.getHoldTicks(villager) : WALK_TICKS);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.baby == null)
            return false;

        boolean isInDanger = HoldBaby.isInDanger(toad);
        if (toad.getHeldBaby() != this.baby)
            return gameTime < this.endTime && HoldBaby.canPickUp(toad) && HoldBaby.canBePickedUp(toad, this.baby)
                    && (isInDanger || HoldBaby.isFree(toad));
        return this.baby.isBaby() && !toad.isSleeping() && !toad.isPassenger()
                && (isInDanger || (gameTime < this.endTime && !toad.getBrain().isActive(Activity.REST)));
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.baby == null)
            return;

        boolean isInDanger = HoldBaby.isInDanger(toad);
        if (toad.getHeldBaby() == this.baby) {
            this.baby.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            this.baby.getNavigation().stop();
            if (isInDanger)
                this.endTime = Math.max(this.endTime, gameTime + DANGER_TICKS);
            return;
        }

        if (!toad.closerThan(this.baby, PICKUP_DISTANCE)) {
            toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.baby, isInDanger ? RESCUE_SPEED : SPEED, 0));
            return;
        }

        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (!this.baby.startRiding(toad))
            return;

        this.endTime = gameTime + HoldBaby.getHoldTicks(toad);
        toad.showEmotion(ToadEmotion.HAPPY, 100);
        this.baby.showEmotion(ToadEmotion.GRIN, 60);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad && toad.getHeldBaby() != null)
            toad.getHeldBaby().stopRiding();
        this.nextStartTime = HoldBaby.getNextStartTime(villager, gameTime);
        this.baby = null;
    }

    private static boolean canPickUp(ToadEntity toad) {
        return !toad.isBaby() && !toad.isTrading() && !toad.isSleeping() && !toad.isPassenger() && !toad.isVehicle()
                && !toad.isUsingShell() && HoldableEntity.getHeldEntity(toad) == null;
    }

    private static boolean canBePickedUp(ToadEntity toad, ToadEntity child) {
        return child.isAlive() && child.isBaby() && child.isChildOf(toad) && !child.isPassenger() && !child.isSleeping();
    }

    private static boolean isFree(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();
        return (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET)) && !toad.isGrieving();
    }

    private static boolean isInDanger(ToadEntity toad) {
        return toad.getBrain().isActive(Activity.PANIC);
    }

    private static int getHoldTicks(Villager villager) {
        return villager.getRandom().nextIntBetweenInclusive(MIN_HOLD_TICKS, MAX_HOLD_TICKS);
    }

    private static long getNextStartTime(Villager villager, long gameTime) {
        return gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
    }
}