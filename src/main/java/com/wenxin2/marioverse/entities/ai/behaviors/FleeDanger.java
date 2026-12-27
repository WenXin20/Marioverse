package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEntity;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FleeDanger extends Behavior<Villager> {
    private static final int DURATION = 1;
    private static final int TURN_COOLDOWN = 40;
    private static final int TRIES = 8;
    private static final int FLEE_DISTANCE = 16;
    private static final int FLEE_HEIGHT = 7;
    private static final double DANGER_DISTANCE = 16.0;
    private static final double REACHED_DISTANCE = 5.0;
    private static final double HEADING_WEIGHT = 1.0;
    private static final float SPEED = 0.75F;
    @Nullable private WalkTarget walkTarget;
    @Nullable private Vec3 heading;
    private long nextTurnTime;

    public FleeDanger() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        return villager instanceof ToadEntity toad && !toad.isSleeping() && (!toad.isPassenger() || toad.isRidingMount());
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        Brain<Villager> brain = toad.getBrain();
        WalkTarget current = brain.getMemory(MemoryModuleType.WALK_TARGET).orElse(null);
        if (current != null && current != this.walkTarget)
            return;

        Vec3 away = FleeDanger.getDirectionAway(toad);
        if (away == null)
            return;

        if (this.walkTarget != null) {
            Vec3 offset = this.walkTarget.getTarget().currentPosition().subtract(toad.position()).multiply(1.0, 0.0, 1.0);
            boolean isReached = offset.length() < REACHED_DISTANCE;

            if (current != null && !isReached && (gameTime < this.nextTurnTime || offset.dot(away) >= 0.0))
                return;
            if (!isReached)
                this.heading = null;
        }

        Vec3 target = this.findTarget(toad, away);
        if (target == null) {
            this.walkTarget = null;
            this.heading = null;
            return;
        }

        this.heading = target.subtract(toad.position()).multiply(1.0, 0.0, 1.0).normalize();
        this.nextTurnTime = gameTime + TURN_COOLDOWN;
        this.walkTarget = new WalkTarget(target, SPEED, 1);
        brain.setMemory(MemoryModuleType.WALK_TARGET, this.walkTarget);
        brain.setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(target.add(0.0, toad.getEyeHeight(), 0.0)));
    }

    @Nullable
    private Vec3 findTarget(ToadEntity toad, Vec3 away) {
        Vec3 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int i = 0; i < TRIES; i++) {
            Vec3 target = LandRandomPos.getPosAway(toad, FLEE_DISTANCE, FLEE_HEIGHT, toad.position().subtract(away));
            if (target == null)
                continue;

            Vec3 offset = target.subtract(toad.position()).multiply(1.0, 0.0, 1.0);
            Vec3 direction = offset.normalize();
            double score = direction.dot(away) + Math.min(1.0, offset.length() / FLEE_DISTANCE);
            if (this.heading != null)
                score += direction.dot(this.heading) * HEADING_WEIGHT;

            if (score > bestScore) {
                best = target;
                bestScore = score;
            }
        }
        return best;
    }

    @Nullable
    private static Vec3 getDirectionAway(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();
        Set<LivingEntity> dangers = new HashSet<>();
        brain.getMemory(MemoryModuleType.NEAREST_HOSTILE).ifPresent(dangers::add);
        brain.getMemory(MemoryModuleType.HURT_BY_ENTITY).ifPresent(dangers::add);
        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .ifPresent(entities -> entities.findAll(toad::isEnemy).forEach(dangers::add));

        Vec3 away = Vec3.ZERO;
        for (LivingEntity danger : dangers) {
            Vec3 offset = toad.position().subtract(danger.position()).multiply(1.0, 0.0, 1.0);
            if (danger.isAlive() && danger.level() == toad.level() && offset.length() < DANGER_DISTANCE)
                away = away.add(offset.scale(1.0 / Math.max(1.0, offset.lengthSqr())));
        }
        return away.lengthSqr() < 1.0E-4 ? null : away.normalize();
    }
}