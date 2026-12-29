package com.wenxin2.marioverse.entities.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.wenxin2.marioverse.entities.ai.behaviors.AvoidFriendlies;
import com.wenxin2.marioverse.entities.ai.behaviors.CheerForPlayer;
import com.wenxin2.marioverse.entities.ai.behaviors.CollectPowerUp;
import com.wenxin2.marioverse.entities.ai.behaviors.FindOwnBed;
import com.wenxin2.marioverse.entities.ai.behaviors.FleeDanger;
import com.wenxin2.marioverse.entities.ai.behaviors.GreetPlayer;
import com.wenxin2.marioverse.entities.ai.behaviors.HaveBaby;
import com.wenxin2.marioverse.entities.ai.behaviors.HoldBaby;
import com.wenxin2.marioverse.entities.ai.behaviors.LaunchFirework;
import com.wenxin2.marioverse.entities.ai.behaviors.PlayGames;
import com.wenxin2.marioverse.entities.ai.behaviors.PlayParkour;
import com.wenxin2.marioverse.entities.ai.behaviors.RideMount;
import com.wenxin2.marioverse.entities.ai.behaviors.SitDown;
import com.wenxin2.marioverse.entities.ai.behaviors.SleepInAnyBed;
import com.wenxin2.marioverse.entities.ai.behaviors.StompEnemy;
import com.wenxin2.marioverse.entities.ai.behaviors.ThrowShell;
import com.wenxin2.marioverse.entities.ai.behaviors.TradeWithToad;
import com.wenxin2.marioverse.entities.ai.behaviors.UsePacifier;
import com.wenxin2.marioverse.entities.ai.behaviors.UsePowerUp;
import com.wenxin2.marioverse.entities.ai.behaviors.UseWeapon;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.MemoryRegistry;
import com.wenxin2.marioverse.registries.SensorRegistry;
import com.wenxin2.marioverse.utils.HolidayUtils;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import net.minecraft.world.entity.ai.behavior.InteractWith;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTarget;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import net.minecraft.world.entity.schedule.ScheduleBuilder;

public class ToadGoalPackages {
    private static final float SPEED = 0.5F;
    private static final int INTERACT_RANGE = 8;
    private static final Schedule NEW_YEAR_SCHEDULE = new ScheduleBuilder(new Schedule())
            .changeActivityAt(10, Activity.IDLE)
            .changeActivityAt(2000, Activity.WORK)
            .changeActivityAt(9000, Activity.MEET)
            .changeActivityAt(11000, Activity.IDLE)
            .changeActivityAt(20000, Activity.REST)
            .build();

    public static void addGoals(Brain<Villager> brain, boolean isBaby) {
        GreetPlayer greetPlayer = new GreetPlayer();
        PlayGames playGames = new PlayGames();

        brain.addActivity(Activity.CORE, ImmutableList.of(
                Pair.of(1, new CheerForPlayer()),
                Pair.of(1, new ThrowShell()),
                Pair.of(1, new StompEnemy()),
                Pair.of(1, new UsePowerUp()),
                Pair.of(1, new UseWeapon()),
                Pair.of(2, new CollectPowerUp()),
                Pair.of(3, new AvoidFriendlies()),
                Pair.of(3, new HoldBaby()),
                Pair.of(3, new UsePacifier()),
                Pair.of(4, new LaunchFirework()),
                Pair.of(4, new RideMount()),
                Pair.of(4, new SitDown()),
                Pair.of(5, new FindOwnBed())));

        brain.addActivity(Activity.PANIC, ImmutableList.of(Pair.of(0, new FleeDanger())));
        brain.addActivity(Activity.REST, ImmutableList.of(Pair.of(2, new SleepInAnyBed())));

        if (isBaby) {
            brain.addActivity(Activity.PLAY, ImmutableList.of(
                    Pair.of(1, greetPlayer),
                    Pair.of(2, new PlayParkour()),
                    Pair.of(3, playGames),
                    Pair.of(4, ToadGoalPackages.visitToads()),
                    Pair.of(5, ToadGoalPackages.lookAtToads())));
        } else {
            brain.addActivityWithConditions(Activity.WORK, ImmutableList.of(
                            Pair.of(1, greetPlayer),
                            Pair.of(5, ToadGoalPackages.lookAtToads())),
                    ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT)));
        }

        brain.addActivityWithConditions(Activity.MEET, ToadGoalPackages.getSocialPackage(greetPlayer),
                ImmutableSet.of(Pair.of(MemoryModuleType.MEETING_POINT, MemoryStatus.VALUE_PRESENT)));
        brain.addActivity(Activity.IDLE, ToadGoalPackages.getSocialPackage(greetPlayer));
        brain.addActivity(Activity.IDLE, ImmutableList.of(
                Pair.of(1, new PlayParkour()),
                Pair.of(3, isBaby ? playGames : new HaveBaby())));
    }

    public static void updateSchedule(Brain<Villager> brain) {
        Schedule schedule = HolidayUtils.isNewYear() ? NEW_YEAR_SCHEDULE : Schedule.VILLAGER_DEFAULT;

        if (brain.getSchedule() != schedule)
            brain.setSchedule(schedule);
    }

    public static ImmutableList<MemoryModuleType<?>> getMemories() {
        return ImmutableList.<MemoryModuleType<?>>builder()
                .addAll(Villager.MEMORY_TYPES)
                .add(MemoryRegistry.CHEER_TARGET.get())
                .build();
    }

    public static ImmutableList<SensorType<? extends Sensor<? super Villager>>> getSensors() {
        ImmutableList.Builder<SensorType<? extends Sensor<? super Villager>>> sensors = ImmutableList.builder();

        for (SensorType<? extends Sensor<? super Villager>> sensor : Villager.SENSOR_TYPES) {
            if (sensor == SensorType.VILLAGER_BABIES)
                sensors.add(SensorRegistry.TOAD_BABIES.get());
            else if (sensor == SensorType.VILLAGER_HOSTILES)
                sensors.add(SensorRegistry.TOAD_HOSTILES.get());
            else if (sensor == SensorType.HURT_BY)
                sensors.add(SensorRegistry.TOAD_HURT_BY.get());
            else sensors.add(sensor);
        }
        return sensors.build();
    }

    private static ImmutableList<Pair<Integer, ? extends BehaviorControl<? super Villager>>> getSocialPackage(GreetPlayer greetPlayer) {
        return ImmutableList.of(
                Pair.of(1, greetPlayer),
                Pair.of(1, ToadGoalPackages.visitToads()),
                Pair.of(3, new GateBehavior<>(
                        ImmutableMap.of(),
                        ImmutableSet.of(MemoryModuleType.INTERACTION_TARGET),
                        GateBehavior.OrderPolicy.ORDERED,
                        GateBehavior.RunningPolicy.RUN_ONE,
                        ImmutableList.of(Pair.of(new TradeWithToad(), 1)))),
                Pair.of(5, ToadGoalPackages.lookAtToads()));
    }

    private static RunOne<Villager> visitToads() {
        return new RunOne<>(ImmutableList.of(
                Pair.of(InteractWith.of(EntityRegistry.TOAD.get(), INTERACT_RANGE, MemoryModuleType.INTERACTION_TARGET, SPEED, 2), 1),
                Pair.of(new DoNothing(100, 200), 2)));
    }

    private static RunOne<Villager> lookAtToads() {
        return new RunOne<>(ImmutableList.of(
                Pair.of(SetEntityLookTarget.create(EntityRegistry.TOAD.get(), INTERACT_RANGE), 1),
                Pair.of(new DoNothing(30, 60), 2)));
    }
}