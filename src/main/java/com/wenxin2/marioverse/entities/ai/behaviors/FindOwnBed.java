package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FindOwnBed extends Behavior<Villager> {
    private static final int CHECK_INTERVAL = 40;
    private static final int CROWD_DISTANCE = 3;
    private static final int GIVE_UP_TICKS = 200;
    private static final double OWNER_DISTANCE = 48.0;
    private static final float SPEED = 0.5F;
    @Nullable private GlobalPos checkedHome;
    private long nextCheckTime;

    public FindOwnBed() {
        super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.REGISTERED, MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED));
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return true;
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        Brain<Villager> brain = villager.getBrain();
        GlobalPos home = brain.getMemory(MemoryModuleType.HOME).orElse(null);
        boolean isNewHome = home != null && !home.equals(this.checkedHome);
        boolean isResting = brain.isActive(Activity.REST) && !villager.isPassenger();

        this.checkedHome = home;
        if (villager.isSleeping())
            return;
        if (home == null && isResting)
            FindOwnBed.ignoreTakenBed(world, brain);
        if (!isNewHome && gameTime < this.nextCheckTime)
            return;

        this.nextCheckTime = gameTime + CHECK_INTERVAL;
        if (home == null) {
            if (isResting)
                FindOwnBed.leaveTakenBed(world, villager);
        } else if (home.dimension() == world.dimension()) {
            if (FindOwnBed.hasOtherOwner(world, villager, home))
                brain.eraseMemory(MemoryModuleType.HOME);
            else if (isResting && FindOwnBed.cannotReachBed(villager, home, gameTime)) {
                villager.releasePoi(MemoryModuleType.HOME);
                brain.eraseMemory(MemoryModuleType.HOME);
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            }
        }
    }

    private static void ignoreTakenBed(ServerLevel world, Brain<Villager> brain) {
        brain.getMemory(MemoryModuleType.WALK_TARGET).map(target -> target.getTarget().currentBlockPosition())
                .filter(pos -> FindOwnBed.isTaken(world.getPoiManager(), pos))
                .ifPresent(pos -> brain.eraseMemory(MemoryModuleType.WALK_TARGET));
    }

    private static void leaveTakenBed(ServerLevel world, Villager villager) {
        if (villager.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET))
            return;

        world.getPoiManager().findClosest(type -> type.is(PoiTypes.HOME), villager.blockPosition(), CROWD_DISTANCE,
                PoiManager.Occupancy.IS_OCCUPIED).ifPresent(bed -> {
                    Vec3 target = LandRandomPos.getPosAway(villager, 10, 4, Vec3.atBottomCenterOf(bed));
                    if (target != null)
                        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 1));
                });
    }

    private static boolean isTaken(PoiManager poiManager, BlockPos pos) {
        return poiManager.existsAtPosition(PoiTypes.HOME, pos) && poiManager.getFreeTickets(pos) == 0;
    }

    private static boolean cannotReachBed(Villager villager, GlobalPos home, long gameTime) {
        boolean isTakingTooLong = villager.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
                .filter(since -> gameTime - since > GIVE_UP_TICKS).isPresent();
        Path path = isTakingTooLong ? villager.getNavigation().createPath(home.pos(), 1) : null;
        return path != null && !path.canReach();
    }

    private static boolean hasOtherOwner(ServerLevel world, Villager villager, GlobalPos home) {
        return !world.getEntitiesOfClass(Villager.class, new AABB(home.pos()).inflate(OWNER_DISTANCE),
                other -> other != villager && other.isAlive() && FindOwnBed.ownsBed(other, home)
                        && FindOwnBed.hasPriority(other, villager, home.pos())).isEmpty();
    }

    private static boolean ownsBed(Villager villager, GlobalPos home) {
        return villager.getBrain().getMemory(MemoryModuleType.HOME).filter(home::equals).isPresent();
    }

    private static boolean hasPriority(Villager other, Villager villager, BlockPos bed) {
        if (other.isSleeping() || !(other instanceof ToadEntity))
            return true;

        int distance = Double.compare(other.distanceToSqr(bed.getCenter()), villager.distanceToSqr(bed.getCenter()));
        return distance < 0 || (distance == 0 && other.getId() < villager.getId());
    }
}
