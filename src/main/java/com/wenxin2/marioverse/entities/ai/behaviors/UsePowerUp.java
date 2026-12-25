package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.ai.goals.ShootBouncingFireballGoal;
import com.wenxin2.marioverse.entities.ai.goals.ShootBouncingIceBallGoal;
import com.wenxin2.marioverse.event_handlers.TickEventHandlers;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class UsePowerUp extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final double SEARCH_DISTANCE = 14.0;
    private static final double GIVE_UP_DISTANCE = 18.0;
    private static final double SHOOT_DISTANCE = 10.0;
    private static final double BACK_AWAY_DISTANCE = 4.0;
    private static final float STAR_SPEED = 0.8F;
    private static final float SPEED = 0.6F;
    @Nullable private LivingEntity target;

    public UsePowerUp() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || !UsePowerUp.canFight(toad))
            return false;

        this.target = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> toad.closerThan(entity, SEARCH_DISTANCE) && toad.canUsePowerUpOn(entity)))
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad)
            toad.showEmotion(toad.hasSuperStar() ? ToadEmotion.GRIN : ToadEmotion.ANGRY, DURATION);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && this.target != null && UsePowerUp.canFight(toad)
                && toad.canUsePowerUpOn(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        BehaviorUtils.lookAtEntity(villager, this.target);

        if (villager instanceof ToadEntity toad && toad.hasSuperStar()) {
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, STAR_SPEED, 0));
            return;
        }

        boolean canSee = villager.hasLineOfSight(this.target);
        this.keepDistance(villager, canSee);

        if (canSee && villager instanceof ToadEntity toad && toad.closerThan(this.target, SHOOT_DISTANCE) && toad.hasClearShot(this.target))
            this.shoot(toad);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            boolean hasWon = this.target != null && !this.target.isAlive();
            toad.showEmotion(hasWon ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, hasWon ? 60 : 0);
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.target = null;
    }

    private static boolean canFight(ToadEntity toad) {
        return !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger();
    }

    private void keepDistance(Villager villager, boolean canSee) {
        if (villager.closerThan(this.target, BACK_AWAY_DISTANCE)) {
            if (villager.getNavigation().isDone()) {
                Vec3 retreat = DefaultRandomPos.getPosAway(villager, 8, 4, this.target.position());
                if (retreat != null)
                    villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(retreat, SPEED, 0));
            }
        } else if (!canSee || !villager.closerThan(this.target, SHOOT_DISTANCE))
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, SPEED, 6));
        else villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private void shoot(ToadEntity toad) {
        toad.aimAt(this.target);

        if (TickEventHandlers.hasFlag(toad, DataAttachmentRegistry.HAS_FIRE_FLOWER))
            new ShootBouncingFireballGoal(toad, ConfigRegistry.MAX_MOB_FIREBALLS.get(), 0, true).handleFireballShooting();
        else new ShootBouncingIceBallGoal(toad, ConfigRegistry.MAX_MOB_ICE_BALLS.get(), 0, true).handleIceBallShooting();
    }
}