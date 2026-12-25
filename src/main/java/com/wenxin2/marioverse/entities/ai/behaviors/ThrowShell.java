package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ShellEntity;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import org.jetbrains.annotations.Nullable;

public class ThrowShell extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int THROW_COOLDOWN = 40;
    private static final int GIVE_UP_COOLDOWN = 100;
    private static final double SHELL_DISTANCE = 8.0;
    private static final double ENEMY_DISTANCE = 14.0;
    private static final double GIVE_UP_DISTANCE = 18.0;
    private static final double THROW_DISTANCE = 10.0;
    private static final double PICKUP_DISTANCE = 1.6;
    private static final float SPEED = 0.7F;
    @Nullable private LivingEntity target;
    @Nullable private ShellEntity shell;
    private boolean hasThrown;
    private long nextStartTime;

    public ThrowShell() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime
                || !toad.onGround() || !ThrowShell.canFight(toad))
            return false;

        this.target = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> toad.closerThan(entity, ENEMY_DISTANCE) && toad.canThrowShellAt(entity)))
                .orElse(null);
        this.shell = this.target != null ? ThrowShell.findShell(world, toad, this.target) : null;
        return this.shell != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.hasThrown = false;

        if (villager instanceof ToadEntity toad) {
            toad.setUsingShell(true);
            toad.showEmotion(ToadEmotion.ANGRY, DURATION);
            toad.getBrain().eraseMemory(MemoryModuleType.NEAREST_HOSTILE);
        }
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return !this.hasThrown && villager instanceof ToadEntity toad && ThrowShell.canFight(toad)
                && this.target != null && toad.canThrowShellAt(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE)
                && this.shell != null && (this.shell.getHolder() == toad || ThrowShell.canPickUp(toad, this.shell));
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        if (this.shell.getHolder() != toad) {
            this.fetchShell(toad);
            return;
        }

        BehaviorUtils.lookAtEntity(toad, this.target);

        if (!toad.hasLineOfSight(this.target) || !toad.closerThan(this.target, THROW_DISTANCE)) {
            toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, SPEED, 6));
            return;
        }

        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (this.shell.getHoldTicks() >= HoldableEntity.THROW_DELAY_TICKS && toad.hasClearShot(this.target))
            this.throwShell(toad);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (this.shell != null && this.shell.getHolder() == villager)
            this.shell.releaseHold();

        if (villager instanceof ToadEntity toad) {
            toad.setUsingShell(false);
            toad.showEmotion(this.hasThrown ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, this.hasThrown ? 40 : 0);
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.nextStartTime = gameTime + (this.hasThrown ? THROW_COOLDOWN : GIVE_UP_COOLDOWN);
        this.target = null;
        this.shell = null;
    }

    private static boolean canFight(ToadEntity toad) {
        return toad.getType().is(TagRegistry.CAN_PICKUP_AND_THROW_SHELLS) && !toad.hasFlower() && !toad.hasSuperStar()
                && !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger();
    }

    private static boolean canPickUp(ToadEntity toad, ShellEntity shell) {
        return shell.isAlive() && !shell.isHeld() && !shell.isMovingShell() && shell.canStayHeld() && shell.canBeHeldBy(toad)
                && shell.getDeltaMovement().horizontalDistanceSqr() < 0.01;
    }

    @Nullable
    private static ShellEntity findShell(ServerLevel world, ToadEntity toad, LivingEntity target) {
        return world.getEntitiesOfClass(ShellEntity.class, toad.getBoundingBox().inflate(SHELL_DISTANCE),
                        shell -> ThrowShell.canPickUp(toad, shell) && toad.distanceToSqr(shell) < target.distanceToSqr(shell)
                                && toad.hasLineOfSight(shell))
                .stream().min(Comparator.comparingDouble(toad::distanceToSqr)).orElse(null);
    }

    private void fetchShell(ToadEntity toad) {
        BehaviorUtils.lookAtEntity(toad, this.shell);

        if (toad.closerThan(this.shell, PICKUP_DISTANCE)) {
            toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            toad.getNavigation().stop();
            this.shell.startHolding(toad);
            toad.swing(InteractionHand.MAIN_HAND);
        } else toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.shell, SPEED, 0));
    }

    private void throwShell(ToadEntity toad) {
        toad.aimAt(this.target);
        this.shell.throwFrom(toad);
        toad.swing(InteractionHand.MAIN_HAND);
        this.hasThrown = true;
    }
}