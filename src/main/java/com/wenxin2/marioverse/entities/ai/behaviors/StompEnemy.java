package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.ai.StompHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

public class StompEnemy extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int COOLDOWN = 40;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final double GIVE_UP_DISTANCE = 14.0;
    private static final float CHASE_SPEED = 0.7F;
    private final StompHandler stomp = new StompHandler(CHASE_SPEED, Integer.MAX_VALUE);
    @Nullable private LivingEntity target;
    private long nextStartTime;

    public StompEnemy() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime || !StompEnemy.canFight(toad))
            return false;

        this.target = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities
                        .findClosest(entity -> toad.closerThan(entity, SEARCH_DISTANCE)
                        && toad.canStomp(entity) && !toad.canUseWeaponOn(entity) && StompHandler.canClaim(toad, entity)))
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        this.stomp.start(toad, this.target);
        toad.showEmotion(ToadEmotion.ANGRY, DURATION);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && this.target != null && StompEnemy.canFight(toad)
                && toad.canStomp(this.target) && !toad.canUseWeaponOn(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad)
            this.stomp.tick(world, toad);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            this.stomp.stop(toad);
            boolean hasWon = this.target != null && !this.target.isAlive();
            toad.showEmotion(hasWon ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, hasWon ? 60 : 0);
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.target = null;
        this.nextStartTime = gameTime + COOLDOWN;
    }

    private static boolean canFight(ToadEntity toad) {
        return !toad.isUsingShell() && !toad.hasFlower() && !toad.hasSuperStar() && !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger()
                && !toad.isInWaterOrBubble() && !toad.getBrain().isActive(Activity.PANIC);
    }
}