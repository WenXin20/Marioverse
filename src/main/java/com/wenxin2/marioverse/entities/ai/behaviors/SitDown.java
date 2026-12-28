package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.SeatEntity;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.integration.create_compat.CreateCompat;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SitDown extends Behavior<Villager> {
    private static final String SITTING = "marioverse:sitting";
    private static final int WALK_TICKS = 300;
    private static final int MIN_SIT_TICKS = 400;
    private static final int MAX_SIT_TICKS = 1200;
    private static final int MIN_BABY_SIT_TICKS = 100;
    private static final int MAX_BABY_SIT_TICKS = 300;
    private static final int MIN_COOLDOWN = 600;
    private static final int MAX_COOLDOWN = 2400;
    private static final int SEARCH_RANGE = 8;
    private static final int SEARCH_HEIGHT = 2;
    private static final double SIT_DISTANCE = 1.75;
    private static final double ENEMY_DISTANCE = 10.0;
    private static final float SPEED = 0.5F;
    @Nullable private BlockPos seatPos;
    private long endTime;
    private long nextStartTime;

    public SitDown() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), WALK_TICKS + MAX_SIT_TICKS);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad))
            return false;
        if (SitDown.isSeated(toad))
            return SitDown.canStandUp(toad);
        if (this.nextStartTime == 0L)
            this.nextStartTime = SitDown.getNextStartTime(toad, world.getGameTime());
        if (world.getGameTime() < this.nextStartTime || toad.isPassenger() || toad.isTrading() || !toad.onGround()
                || toad.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) || !SitDown.canRelax(toad))
            return false;

        this.nextStartTime = SitDown.getNextStartTime(toad, world.getGameTime());
        this.seatPos = SitDown.findSeat(world, toad);
        return this.seatPos != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.endTime = gameTime + (villager.isPassenger() ? SitDown.getSitTicks(villager) : WALK_TICKS);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && gameTime < this.endTime
                && (SitDown.isSeated(toad) ? SitDown.canStaySeated(toad)
                : !toad.isPassenger() && this.seatPos != null && SitDown.canRelax(toad));
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (SitDown.isSeated(villager)) {
            this.seatPos = null;
            villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            villager.getNavigation().stop();
            return;
        }

        if (this.seatPos == null)
            return;
        if (!villager.onGround() || !this.seatPos.closerToCenterThan(villager.position(), SIT_DISTANCE)) {
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.seatPos, SPEED, 1));
            return;
        }

        if (SeatEntity.sit(world, this.seatPos, villager)) {
            this.endTime = gameTime + SitDown.getSitTicks(villager);
            villager.getPersistentData().putBoolean(SITTING, true);
            if (villager instanceof ToadEntity toad)
                toad.showEmotion(ToadEmotion.HAPPY, 60);
        }
        this.seatPos = null;
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (SitDown.isSeated(villager) && SitDown.canStandUp(villager))
            SitDown.standUp(world, villager);

        villager.getPersistentData().remove(SITTING);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.nextStartTime = SitDown.getNextStartTime(villager, gameTime);
        this.seatPos = null;
    }

    private static boolean isSeated(Villager villager) {
        Entity seat = villager.getVehicle();

        return seat != null && seat.getType().is(TagRegistry.SITTABLE_ENTITIES);
    }

    private static boolean isSittingByChoice(Villager villager) {
        return villager.getPersistentData().getBoolean(SITTING);
    }

    private static boolean canStandUp(Villager villager) {
        return SitDown.isSittingByChoice(villager) || !CreateCompat.isLoaded() || !CreateCompat.isWorking(villager);
    }

    private static boolean canStaySeated(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();

        if (SitDown.isSittingByChoice(toad))
            return SitDown.canRelax(toad);
        return SitDown.canStandUp(toad) && !brain.isActive(Activity.REST) && !brain.isActive(Activity.PANIC);
    }

    private static void standUp(ServerLevel world, Villager villager) {
        Entity seat = villager.getVehicle();
        Vec3 exit = SeatEntity.findExit(world, seat.blockPosition(), villager.getDirection(), villager);

        villager.stopRiding();
        if (exit != null)
            villager.teleportTo(exit.x, exit.y, exit.z);
    }

    private static boolean canRelax(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();

        return (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET) || brain.isActive(Activity.PLAY)) && !toad.isSleeping() && !toad.isUsingShell()
                && !brain.hasMemoryValue(MemoryModuleType.HURT_BY) && !brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)
                && brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).flatMap(entities -> entities
                .findClosest(entity -> toad.closerThan(entity, ENEMY_DISTANCE) && toad.canAttack(entity))).isEmpty();
    }

    private static long getNextStartTime(Villager villager, long gameTime) {
        return gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
    }

    private static int getSitTicks(Villager villager) {
        return villager.isBaby() ? villager.getRandom().nextIntBetweenInclusive(MIN_BABY_SIT_TICKS, MAX_BABY_SIT_TICKS)
                : villager.getRandom().nextIntBetweenInclusive(MIN_SIT_TICKS, MAX_SIT_TICKS);
    }

    @Nullable
    private static BlockPos findSeat(ServerLevel world, ToadEntity toad) {
        List<BlockPos> seats = new ArrayList<>();

        for (BlockPos pos : BlockPos.withinManhattan(toad.blockPosition(), SEARCH_RANGE, SEARCH_HEIGHT, SEARCH_RANGE)) {
            if (world.getBlockState(pos).is(TagRegistry.SITTABLE_BLOCKS))
                seats.add(pos.immutable());
        }

        AABB range = new AABB(toad.blockPosition()).inflate(SEARCH_RANGE, SEARCH_HEIGHT, SEARCH_RANGE);
        for (Entity seat : world.getEntities(toad, range, entity -> entity.getType().is(TagRegistry.SITTABLE_ENTITIES)))
            seats.add(seat.blockPosition());

        Util.shuffle(seats, toad.getRandom());
        return seats.stream().filter(pos -> SeatEntity.canSit(world, pos, toad)).findFirst().orElse(null);
    }
}