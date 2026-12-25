package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AvoidFriendlies extends Behavior<Villager> {
    private static final int DURATION = 60;
    private static final int RETREAT_TIME = 15;
    private static final double AVOID_DISTANCE = 3.5;
    private static final double SAFE_DISTANCE = 5.0;
    private static final float SPEED = 0.8F;
    @Nullable private LivingEntity friendly;
    @Nullable private Vec3 retreat;
    private int retreatTicks;

    public AvoidFriendlies() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || !AvoidFriendlies.canAvoid(toad))
            return false;

        this.friendly = AvoidFriendlies.findFriendly(toad, AVOID_DISTANCE);
        return this.friendly != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.retreatTicks = 0;
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || !AvoidFriendlies.canAvoid(toad))
            return false;

        this.friendly = AvoidFriendlies.findFriendly(toad, SAFE_DISTANCE);
        return this.friendly != null;
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (--this.retreatTicks <= 0) {
            this.retreat = DefaultRandomPos.getPosAway(villager, 8, 4, this.friendly.position());
            this.retreatTicks = RETREAT_TIME;
        }

        if (this.retreat != null)
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.retreat, SPEED, 0));
        else villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.friendly = null;
        this.retreat = null;
    }

    private static boolean canAvoid(ToadEntity toad) {
        return toad.hasSuperStar() && !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger();
    }

    @Nullable
    private static LivingEntity findFriendly(ToadEntity toad, double distance) {
        return toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> toad.closerThan(entity, distance) && ToadEntity.isFriendly(entity)))
                .orElse(null);
    }
}