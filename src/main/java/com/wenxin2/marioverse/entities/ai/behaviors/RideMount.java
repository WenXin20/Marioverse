package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.SaddledHandler;
import com.wenxin2.marioverse.mixin.EntityAccessor;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.EnumSet;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RideMount extends Behavior<Villager> {
    private static final double DEFEND_PACE = 0.48;
    private static final double HOME_DISTANCE = 3.0;
    private static final double MOUNT_DISTANCE = 2.5;
    private static final double RIDE_DISTANCE = 24.0;
    private static final double RIDE_PACE = 0.38;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final float SPEED = 0.6F;
    private static final int CHECK_INTERVAL = 20;
    private static final int DEFEND_TICKS = 200;
    private static final int INVITE_COOLDOWN = 600;
    private static final int MAX_COOLDOWN = 6000;
    private static final int MAX_DURATION = 12000;
    private static final int MAX_RIDERS = 2;
    private static final int MAX_RIDE_TICKS = 1200;
    private static final int MIN_COOLDOWN = 2400;
    private static final int MIN_RIDE_TICKS = 600;
    private static final int RETURN_TICKS = 400;
    private static final int WAIT_TICKS = 120;
    private static final int WALK_TICKS = 300;
    @Nullable private Mob mount;
    @Nullable private BlockPos home;
    private boolean isDriver;
    private long endTime;
    private long nextDefendTime;
    private long nextInviteTime;
    private long nextStartTime;
    private long waitEndTime;

    public RideMount() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad))
            return false;
        if (toad.isOnMount() && toad.getVehicle() instanceof Mob vehicle) {
            this.mount = vehicle;
            return true;
        }
        if (this.nextStartTime == 0L)
            this.nextStartTime = RideMount.getNextStartTime(toad, world.getGameTime());
        if (toad.isPassenger() || toad.isVehicle() || toad.isTrading() || toad.isSleeping() || toad.isUsingShell())
            return false;

        boolean isCheckTick = (world.getGameTime() + toad.getId()) % CHECK_INTERVAL == 0;
        if (isCheckTick && !toad.isBaby() && world.getGameTime() >= this.nextDefendTime && RideMount.isInDanger(toad)) {
            this.mount = RideMount.findMount(world, toad, mob -> RideMount.getSteeringItem(mob).isEmpty());
            return this.mount != null;
        }
        if (!RideMount.canPlay(toad))
            return false;

        if (isCheckTick && world.getGameTime() >= this.nextInviteTime) {
            this.mount = RideMount.findMount(world, toad, Entity::isVehicle);
            if (this.mount != null)
                return true;
        }
        if (world.getGameTime() < this.nextStartTime || toad.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET))
            return false;

        this.nextStartTime = RideMount.getNextStartTime(toad, world.getGameTime());
        this.mount = RideMount.findMount(world, toad, mob -> true);
        return this.mount != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.endTime = gameTime + WALK_TICKS;

        if (villager instanceof ToadEntity toad && toad.isOnMount())
            this.startRide(toad, gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.mount == null || !this.mount.isAlive())
            return false;
        if (!toad.isOnMount())
            return !toad.isPassenger() && gameTime < this.endTime && RideMount.canMount(this.mount, toad)
                    && (RideMount.canPlay(toad) || RideMount.isInDanger(toad));

        if (this.mount.isInLava())
            return true;
        if (!this.isDriver && this.mount.getFirstPassenger() == toad)
            return RideMount.isInDanger(toad) && toad.isRidingMount();
        if (!this.isDriver)
            return true;
        if (!toad.isRidingMount())
            return gameTime < this.endTime;

        boolean isHome = this.home != null && this.home.closerToCenterThan(toad.position(), HOME_DISTANCE);
        return RideMount.isInDanger(toad) || gameTime < this.endTime || (!isHome && gameTime < this.endTime + RETURN_TICKS);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.mount == null)
            return;
        if (toad.isOnMount()) {
            this.ride(toad, gameTime);
            return;
        }
        if (!toad.closerThan(this.mount, MOUNT_DISTANCE)) {
            toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.mount, SPEED, 1));
            return;
        }

        if (this.mount instanceof Camel camel && camel.isCamelSitting())
            camel.standUpInstantly();
        if (this.mount instanceof AbstractHorse horse)
            horse.setEating(false);

        this.mount.getNavigation().stop();
        if (toad.startRiding(this.mount))
            this.startRide(toad, gameTime);
        else this.mount = null;
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            if (toad.isOnMount()) {
                if (!toad.isRidingMount())
                    this.nextDefendTime = gameTime + INVITE_COOLDOWN;
                toad.getNavigation().stop();
                toad.stopRiding();
            }
            toad.clearProp();
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.nextStartTime = RideMount.getNextStartTime(villager, gameTime);
        this.nextInviteTime = gameTime + INVITE_COOLDOWN;
        this.mount = null;
        this.home = null;
    }

    private void startRide(ToadEntity toad, long gameTime) {
        this.home = toad.blockPosition();
        this.isDriver = this.mount.getFirstPassenger() == toad;
        this.endTime = gameTime + toad.getRandom().nextIntBetweenInclusive(MIN_RIDE_TICKS, MAX_RIDE_TICKS);
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        for (WrappedGoal wrappedGoal : this.mount.goalSelector.getAvailableGoals()) {
            if (wrappedGoal.getGoal() instanceof FollowParentGoal followGoal)
                followGoal.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        ItemStack steeringItem = RideMount.getSteeringItem(this.mount);
        if (this.isDriver && !steeringItem.isEmpty())
            toad.holdProp(steeringItem);
        if (this.isDriver && RideMount.hasFreeSeat(this.mount, toad) && RideMount.hasFriendNearby(toad))
            this.waitEndTime = gameTime + WAIT_TICKS;
        if (!RideMount.isInDanger(toad))
            toad.showEmotion(ToadEmotion.GRIN, 100);
    }

    private void ride(ToadEntity toad, long gameTime) {
        Brain<Villager> brain = toad.getBrain();
        boolean isInDanger = RideMount.isInDanger(toad);
        double pace = isInDanger ? DEFEND_PACE : RIDE_PACE;

        SaddledHandler.equip(this.mount);
        if (!isInDanger && !toad.isTrading() && !RideMount.canPlay(toad))
            this.endTime = Math.min(this.endTime, gameTime);
        if (!toad.isRidingMount()) {
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            return;
        }

        this.mount.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.mount.getNavigation().setSpeedModifier(pace / Math.max(0.05, this.mount.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        toad.setYRot(this.mount.getYRot());

        if (isInDanger) {
            this.endTime = Math.max(this.endTime, gameTime + DEFEND_TICKS);
            return;
        }
        if (toad.isTrading())
            return;

        if (gameTime < this.waitEndTime && this.mount.getPassengers().size() == 1) {
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            return;
        }

        if (this.home != null && (gameTime >= this.endTime || !this.home.closerToCenterThan(toad.position(), RIDE_DISTANCE)))
            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.home, SPEED, 2));
        else if (!brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            Vec3 target = LandRandomPos.getPos(toad, 12, 5,
                    pos -> this.mount instanceof PathfinderMob animal ? animal.getWalkTargetValue(pos) : 0.0);
            if (target != null)
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 2));
        }
    }

    private static boolean canMount(Mob mob, ToadEntity toad) {
        return mob.getType().is(TagRegistry.TOAD_MOUNTS) && mob.isAlive() && (!mob.isBaby() || toad.isBaby()) && !mob.isNoAi()
                && RideMount.hasFreeSeat(mob, toad) && !mob.isPassenger() && !mob.isLeashed() && !mob.isInWater();
    }

    private static boolean hasFreeSeat(Mob mob, ToadEntity toad) {
        return (!mob.isVehicle() || (mob.getFirstPassenger() instanceof ToadEntity && mob.getPassengers().size() < MAX_RIDERS))
                && ((EntityAccessor) mob).mv$canAddPassenger(toad);
    }

    private static ItemStack getSteeringItem(Mob mob) {
        if (mob.getType().is(TagRegistry.TOAD_MOUNTS_CARROT_ON_A_STICK))
            return new ItemStack(Items.CARROT_ON_A_STICK);
        if (mob.getType().is(TagRegistry.TOAD_MOUNTS_WARPED_FUNGUS_ON_A_STICK))
            return new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK);
        return ItemStack.EMPTY;
    }

    private static boolean hasFriendNearby(ToadEntity toad) {
        return !toad.level().getEntitiesOfClass(ToadEntity.class, toad.getBoundingBox().inflate(SEARCH_DISTANCE, 3.0, SEARCH_DISTANCE),
                friend -> friend != toad && !friend.isPassenger() && !friend.isSleeping() && RideMount.canPlay(friend)).isEmpty();
    }

    @Nullable
    private static Mob findMount(ServerLevel world, ToadEntity toad, Predicate<Mob> filter) {
        return world.getEntitiesOfClass(Mob.class, toad.getBoundingBox().inflate(SEARCH_DISTANCE, 3.0, SEARCH_DISTANCE),
                        mob -> RideMount.canMount(mob, toad) && filter.test(mob)).stream()
                .min((first, second) -> Double.compare(first.distanceToSqr(toad), second.distanceToSqr(toad))).orElse(null);
    }

    private static boolean canPlay(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();
        return (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET) || brain.isActive(Activity.PLAY)) && !toad.isGrieving();
    }

    private static boolean isInDanger(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();

        return brain.hasMemoryValue(MemoryModuleType.HURT_BY_ENTITY) || brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)
                || brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(toad::isAttackedBy)).isPresent();
    }

    private static long getNextStartTime(Villager villager, long gameTime) {
        int cooldown = villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
        return gameTime + (villager.isBaby() ? cooldown / 2 : cooldown);
    }
}