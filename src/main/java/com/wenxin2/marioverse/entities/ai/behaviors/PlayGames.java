package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.PacifierState;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.ai.StompHandler;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class PlayGames extends Behavior<Villager> {
    private static final double CIRCLE_RADIUS = 2.5;
    private static final double CIRCLE_STEP = Math.PI / 4.0;
    private static final double FRIEND_DISTANCE = 8.0;
    private static final double MAX_HOP = 1.2;
    private static final double MIN_HOP = 0.5;
    private static final double REACHED_DISTANCE = 1.2;
    private static final float SPEED = 0.75F;
    private static final int DASH_HOP_CHANCE = 30;
    private static final int MAX_BOUNCES = 3;
    private static final int MAX_COOLDOWN = 400;
    private static final int MAX_DURATION = 240;
    private static final int MIN_COOLDOWN = 100;
    private static final int MIN_DURATION = 120;
    private final StompHandler stomp = new StompHandler(SPEED, MAX_BOUNCES);
    @Nullable private LivingEntity friend;
    private Game game = Game.HOP;
    private double angle;
    private long nextStartTime;

    public PlayGames() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.REGISTERED), MIN_DURATION, MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        return villager instanceof ToadEntity toad && world.getGameTime() >= this.nextStartTime
                && toad.onGround() && PlayGames.canPlay(toad);
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.game = Util.getRandom(Game.values(), villager.getRandom());
        this.friend = PlayGames.findFriend(villager, entity -> this.game == Game.STOMP
                ? PlayGames.canStomp(villager, entity) : ToadEntity.isFriendly(entity));
        this.angle = villager.getRandom().nextDouble() * Math.PI * 2.0;

        if (this.friend == null && (this.game == Game.CIRCLE || this.game == Game.STOMP))
            this.game = Game.DASH;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (!(villager instanceof ToadEntity toad))
            return;

        toad.showEmotion(ToadEmotion.GRIN, MAX_DURATION);
        if (this.game == Game.STOMP)
            this.stomp.start(toad, this.friend);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && PlayGames.canPlay(toad)
                && (this.game != Game.CIRCLE || (this.friend != null && this.friend.isAlive()
                && toad.closerThan(this.friend, FRIEND_DISTANCE * 2.0)))
                && (this.game != Game.STOMP || (!this.stomp.isFinished() && toad.closerThan(this.friend, FRIEND_DISTANCE * 2.0)
                && PlayGames.isStompable(this.friend)));
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        switch (this.game) {
            case HOP -> this.hop(toad);
            case CIRCLE -> this.circle(toad);
            case DASH -> PlayGames.dash(toad);
            case STOMP -> this.stomp.tick(world, toad);
        }
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (villager instanceof ToadEntity toad) {
            this.stomp.stop(toad);
            if (toad.getEmotion() == ToadEmotion.GRIN)
                toad.showEmotion(ToadEmotion.HAPPY, 0);
        }
        this.nextStartTime = gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
        this.friend = null;
    }

    private void hop(ToadEntity toad) {
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (this.friend != null && this.friend.isAlive())
            BehaviorUtils.lookAtEntity(toad, this.friend);
        if (toad.onGround())
            toad.jump(MIN_HOP + toad.getRandom().nextDouble() * (MAX_HOP - MIN_HOP));
    }

    private void circle(ToadEntity toad) {
        Vec3 target = this.getCirclePos();

        if (toad.position().subtract(target).horizontalDistance() < REACHED_DISTANCE || toad.getNavigation().isStuck()) {
            this.angle += CIRCLE_STEP;
            target = this.getCirclePos();
        }
        toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 0));
    }

    private Vec3 getCirclePos() {
        return this.friend.position().add(Math.cos(this.angle) * CIRCLE_RADIUS, 0.0, Math.sin(this.angle) * CIRCLE_RADIUS);
    }

    private static void dash(ToadEntity toad) {
        if (!toad.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            Vec3 target = LandRandomPos.getPos(toad, 8, 3);
            if (target != null)
                toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, SPEED, 1));
        }
        if (toad.onGround() && toad.getRandom().nextInt(DASH_HOP_CHANCE) == 0)
            toad.jump(MIN_HOP);
    }

    @Nullable
    private static LivingEntity findFriend(Villager villager, Predicate<LivingEntity> filter) {
        return villager.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> villager.closerThan(entity, FRIEND_DISTANCE) && filter.test(entity)))
                .orElse(null);
    }

    private static boolean canStomp(Villager villager, LivingEntity entity) {
        return villager instanceof ToadEntity toad && ConfigRegistry.ENABLE_STOMPABLE_ENEMIES.get()
                && PlayGames.isStompable(entity) && StompHandler.canClaim(toad, entity);
    }

    private static boolean isStompable(LivingEntity entity) {
        return entity instanceof ToadEntity toad && toad.isAlive() && !toad.isSleeping() && !toad.isPassenger() && !toad.isVehicle()
                && !toad.isTrading() && !toad.isGrieving() && !toad.hasSuperStar();
    }

    private static boolean canPlay(ToadEntity toad) {
        return toad.isBaby() && !toad.isPassenger() && !toad.isSleeping() && !toad.isInWater() && !toad.isGrieving()
                && toad.getPacifierState() == PacifierState.NONE
                && (toad.getBrain().isActive(Activity.PLAY) || toad.getBrain().isActive(Activity.IDLE));
    }

    private enum Game {
        HOP,
        CIRCLE,
        DASH,
        STOMP
    }
}