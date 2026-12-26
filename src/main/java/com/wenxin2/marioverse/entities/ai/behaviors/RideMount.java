package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class RideMount extends Behavior<Villager> {
    private static final int MAX_DURATION = 12000;
    private static final int WALK_TICKS = 300;
    private static final int RETURN_TICKS = 400;
    private static final int DEFEND_TICKS = 200;
    private static final int DANGER_CHECK_INTERVAL = 20;
    private static final int MIN_RIDE_TICKS = 600;
    private static final int MAX_RIDE_TICKS = 1200;
    private static final int MIN_COOLDOWN = 2400;
    private static final int MAX_COOLDOWN = 6000;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final double MOUNT_DISTANCE = 2.5;
    private static final double RIDE_DISTANCE = 24.0;
    private static final double HOME_DISTANCE = 3.0;
    private static final double RIDE_PACE = 0.38;
    private static final double DEFEND_PACE = 0.48;
    private static final float SPEED = 0.6F;
    @Nullable private PathfinderMob mount;
    @Nullable private BlockPos home;
    private long endTime;
    private long nextStartTime;

    public RideMount() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad))
            return false;
        if (toad.isRidingMount() && toad.getVehicle() instanceof PathfinderMob vehicle) {
            this.mount = vehicle;
            return true;
        }
        if (this.nextStartTime == 0L)
            this.nextStartTime = RideMount.getNextStartTime(toad, world.getGameTime());
        if (toad.isBaby() || toad.isPassenger() || toad.isTrading() || toad.isSleeping() || toad.isUsingShell())
            return false;

        boolean isInDanger = (world.getGameTime() + toad.getId()) % DANGER_CHECK_INTERVAL == 0 && RideMount.isInDanger(toad);
        if (!isInDanger && (world.getGameTime() < this.nextStartTime || !RideMount.canPlay(toad)
                || toad.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)))
            return false;

        if (!isInDanger)
            this.nextStartTime = RideMount.getNextStartTime(toad, world.getGameTime());
        this.mount = world.getEntitiesOfClass(PathfinderMob.class, toad.getBoundingBox().inflate(SEARCH_DISTANCE, 3.0, SEARCH_DISTANCE),
                        mob -> RideMount.canMount(mob) && (!isInDanger || mob instanceof AbstractHorse)).stream()
                .min((first, second) -> Double.compare(first.distanceToSqr(toad), second.distanceToSqr(toad))).orElse(null);
        return this.mount != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.endTime = gameTime + WALK_TICKS;

        if (villager instanceof ToadEntity toad && toad.isRidingMount())
            this.startRide(toad, gameTime);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.mount == null || !this.mount.isAlive())
            return false;
        if (!toad.isRidingMount())
            return !toad.isPassenger() && gameTime < this.endTime && RideMount.canMount(this.mount)
                    && (RideMount.canPlay(toad) || RideMount.isInDanger(toad));

        boolean isHome = this.home != null && this.home.closerToCenterThan(toad.position(), HOME_DISTANCE);
        return this.mount.isInLava() || RideMount.isInDanger(toad) || gameTime < this.endTime
                || (!isHome && gameTime < this.endTime + RETURN_TICKS);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.mount == null)
            return;
        if (toad.isRidingMount()) {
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
            if (toad.isRidingMount()) {
                toad.getNavigation().stop();
                toad.stopRiding();
            }
            toad.clearProp();
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.nextStartTime = RideMount.getNextStartTime(villager, gameTime);
        this.mount = null;
        this.home = null;
    }

    private void startRide(ToadEntity toad, long gameTime) {
        this.home = toad.blockPosition();
        this.endTime = gameTime + toad.getRandom().nextIntBetweenInclusive(MIN_RIDE_TICKS, MAX_RIDE_TICKS);
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        if (this.mount instanceof Pig)
            toad.holdProp(new ItemStack(Items.CARROT_ON_A_STICK));
        else if (this.mount instanceof Strider)
            toad.holdProp(new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK));
        if (!RideMount.isInDanger(toad))
            toad.showEmotion(ToadEmotion.GRIN, 100);
    }

    private void ride(ToadEntity toad, long gameTime) {
        Brain<Villager> brain = toad.getBrain();
        boolean isInDanger = RideMount.isInDanger(toad);
        double pace = isInDanger ? DEFEND_PACE : RIDE_PACE;

        this.mount.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.mount.getNavigation().setSpeedModifier(pace / Math.max(0.05, this.mount.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        toad.setYRot(this.mount.getYRot());

        if (isInDanger) {
            this.endTime = Math.max(this.endTime, gameTime + DEFEND_TICKS);
            return;
        }
        if (toad.isTrading())
            return;
        if (!RideMount.canPlay(toad))
            this.endTime = Math.min(this.endTime, gameTime);

        if (this.home != null && (gameTime >= this.endTime || !this.home.closerToCenterThan(toad.position(), RIDE_DISTANCE)))
            brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.home, SPEED, 2));
        else if (!brain.hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            Vec3 target = LandRandomPos.getPos(toad, 12, 5, this.mount::getWalkTargetValue);
            if (target != null)
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 2));
        }
    }

    private static boolean canMount(PathfinderMob mob) {
        return mob.getType().is(TagRegistry.TOAD_MOUNTS) && mob.isAlive() && !mob.isBaby() && !mob.isNoAi()
                && !mob.isVehicle() && !mob.isPassenger() && !mob.isLeashed() && !mob.isInWater();
    }

    private static boolean canPlay(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();
        return (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET)) && !toad.isGrieving();
    }

    private static boolean isInDanger(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();

        return brain.hasMemoryValue(MemoryModuleType.HURT_BY_ENTITY) || brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)
                || brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(toad::isAttackedBy)).isPresent();
    }

    private static long getNextStartTime(Villager villager, long gameTime) {
        return gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
    }
}