package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEntity;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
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
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FindOwnBed extends Behavior<Villager> {
    private static final int BABY_WAIT_TICKS = 100;
    private static final int CHECK_INTERVAL = 40;
    private static final int CROWD_DISTANCE = 3;
    private static final int GIVE_UP_TICKS = 200;
    private static final int MAX_BEDS = 5;
    private static final int WANDER_CHANCE = 3;
    private static final int WANDER_DISTANCE = 10;
    private static final double OWNER_DISTANCE = 48.0;
    private static final float SPEED = 0.5F;
    @Nullable private GlobalPos checkedHome;
    private long lastHomeTime;
    private long nextCheckTime;

    public FindOwnBed() {
        super(ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.REGISTERED, MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED));
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.lastHomeTime = gameTime;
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
        if (home != null)
            this.lastHomeTime = gameTime;
        if (villager.isSleeping())
            return;
        if (home == null && isResting)
            FindOwnBed.ignoreTakenBed(world, brain);
        if (!isNewHome && gameTime < this.nextCheckTime)
            return;

        this.nextCheckTime = gameTime + CHECK_INTERVAL;
        if (home == null) {
            boolean needsAdultBed = isResting && villager.isBaby() && gameTime - this.lastHomeTime > BABY_WAIT_TICKS;
            if (isResting && !(needsAdultBed && FindOwnBed.takeAdultBed(world, villager)))
                FindOwnBed.wander(world, villager);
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

    private static boolean takeAdultBed(ServerLevel world, Villager baby) {
        Map<BlockPos, ToadEntity> owners = new HashMap<>();

        world.getEntitiesOfClass(ToadEntity.class, baby.getBoundingBox().inflate(OWNER_DISTANCE),
                        toad -> toad.isAlive() && !toad.isBaby() && !toad.isSleeping())
                .forEach(toad -> toad.getBrain().getMemory(MemoryModuleType.HOME)
                        .filter(home -> FindOwnBed.isEmptyBed(world, home))
                        .ifPresent(home -> owners.put(home.pos(), toad)));

        Set<BlockPos> beds = owners.keySet().stream()
                .sorted(Comparator.comparingDouble(bed -> bed.distToCenterSqr(baby.position())))
                .limit(MAX_BEDS).collect(Collectors.toSet());
        Path path = beds.isEmpty() ? null : FindOwnBed.findPath(baby, beds);
        if (path == null || !path.canReach())
            return false;

        owners.get(path.getTarget()).getBrain().eraseMemory(MemoryModuleType.HOME);
        baby.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(world.dimension(), path.getTarget()));
        return true;
    }

    private static boolean isEmptyBed(ServerLevel world, GlobalPos home) {
        if (home.dimension() != world.dimension() || !world.getPoiManager().existsAtPosition(PoiTypes.HOME, home.pos()))
            return false;

        BlockState state = world.getBlockState(home.pos());
        return state.hasProperty(BedBlock.OCCUPIED) && !state.getValue(BedBlock.OCCUPIED);
    }

    private static void ignoreTakenBed(ServerLevel world, Brain<Villager> brain) {
        brain.getMemory(MemoryModuleType.WALK_TARGET).map(target -> target.getTarget().currentBlockPosition())
                .filter(pos -> FindOwnBed.isTaken(world.getPoiManager(), pos))
                .ifPresent(pos -> brain.eraseMemory(MemoryModuleType.WALK_TARGET));
    }

    private static void wander(ServerLevel world, Villager villager) {
        if (villager.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET))
            return;

        Optional<BlockPos> takenBed = world.getPoiManager().findClosest(type -> type.is(PoiTypes.HOME), villager.blockPosition(),
                CROWD_DISTANCE, PoiManager.Occupancy.IS_OCCUPIED);
        if (takenBed.isEmpty() && villager.getRandom().nextInt(WANDER_CHANCE) != 0)
            return;

        Vec3 target = takenBed.map(bed -> LandRandomPos.getPosAway(villager, WANDER_DISTANCE, 4, Vec3.atBottomCenterOf(bed)))
                .orElseGet(() -> LandRandomPos.getPos(villager, WANDER_DISTANCE, 4));
        if (target != null)
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 1));
    }

    private static boolean isTaken(PoiManager poiManager, BlockPos pos) {
        return poiManager.existsAtPosition(PoiTypes.HOME, pos) && poiManager.getFreeTickets(pos) == 0;
    }

    private static boolean cannotReachBed(Villager villager, GlobalPos home, long gameTime) {
        boolean isTakingTooLong = villager.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
                .filter(since -> gameTime - since > GIVE_UP_TICKS).isPresent();
        Path path = isTakingTooLong ? FindOwnBed.findPath(villager, Set.of(home.pos())) : null;
        return path != null && !path.canReach();
    }

    @Nullable
    private static Path findPath(Villager villager, Set<BlockPos> beds) {
        Path path = villager.getNavigation().createPath(beds, 1);
        if (path == null || beds.contains(path.getTarget()))
            return path;

        villager.getNavigation().stop();
        return villager.getNavigation().createPath(beds, 1);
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
