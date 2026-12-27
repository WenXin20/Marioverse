package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.power_ups.BasePowerUpEntity;
import com.wenxin2.marioverse.entities.power_ups.FireFlowerEntity;
import com.wenxin2.marioverse.entities.power_ups.IceFlowerEntity;
import com.wenxin2.marioverse.entities.power_ups.OneUpMushroomEntity;
import com.wenxin2.marioverse.entities.power_ups.SuperMushroomEntity;
import com.wenxin2.marioverse.entities.power_ups.SuperStarEntity;
import com.wenxin2.marioverse.event_handlers.TickEventHandlers;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

public class CollectPowerUp extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int SEARCH_INTERVAL = 20;
    private static final int GIVE_UP_COOLDOWN = 200;
    private static final int PLAYER_HEAD_START = 60;
    private static final double SEARCH_DISTANCE = 12.0;
    private static final float SPEED = 0.7F;
    @Nullable private BasePowerUpEntity powerUp;
    private long nextStartTime;

    public CollectPowerUp() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime || !CollectPowerUp.canCollect(toad))
            return false;

        this.nextStartTime = world.getGameTime() + SEARCH_INTERVAL;
        this.powerUp = world.getEntitiesOfClass(BasePowerUpEntity.class, toad.getBoundingBox().inflate(SEARCH_DISTANCE),
                        entity -> entity.tickCount >= PLAYER_HEAD_START && CollectPowerUp.wants(toad, entity) && toad.hasLineOfSight(entity))
                .stream().min(Comparator.comparingDouble(toad::distanceToSqr)).orElse(null);
        return this.powerUp != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad)
            toad.showEmotion(ToadEmotion.HAPPY, DURATION);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && this.powerUp != null && this.powerUp.isAlive()
                && CollectPowerUp.canCollect(toad) && CollectPowerUp.wants(toad, this.powerUp)
                && toad.closerThan(this.powerUp, SEARCH_DISTANCE * 1.5);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        BehaviorUtils.lookAtEntity(villager, this.powerUp);
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.powerUp, SPEED, 0));

        if (villager.getBoundingBox().inflate(0.3).intersects(this.powerUp.getBoundingBox()))
            this.powerUp.collideWithEntity(villager);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        boolean wasCollected = this.powerUp != null && !this.powerUp.isAlive() && villager.closerThan(this.powerUp, 2.0);

        if (villager instanceof ToadEntity toad)
            toad.showEmotion(wasCollected ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, wasCollected ? 60 : 0);
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.nextStartTime = gameTime + (wasCollected ? SEARCH_INTERVAL : GIVE_UP_COOLDOWN);
        this.powerUp = null;
    }

    private static boolean canCollect(ToadEntity toad) {
        return !toad.isUsingShell() && !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger() && !toad.getBrain().isActive(Activity.PANIC);
    }

    private static boolean wants(ToadEntity toad, BasePowerUpEntity powerUp) {
        EntityType<?> type = toad.getType();

        if (type.is(TagRegistry.CANNOT_CONSUME_POWER_UPS))
            return false;
        if (powerUp instanceof FireFlowerEntity)
            return !toad.hasFlower() && type.is(TagRegistry.CAN_CONSUME_FIRE_FLOWERS);
        if (powerUp instanceof IceFlowerEntity)
            return !toad.hasFlower() && type.is(TagRegistry.CAN_CONSUME_ICE_FLOWERS);
        if (powerUp instanceof SuperStarEntity)
            return !toad.hasSuperStar() && type.is(TagRegistry.CAN_CONSUME_SUPER_STARS);
        if (powerUp instanceof OneUpMushroomEntity)
            return toad.getCurio(ToadEntity.CHARM_SLOT).isEmpty()
                    && !toad.getOffhandItem().is(ItemRegistry.ONE_UP_MUSHROOM.get())
                    && type.is(TagRegistry.CAN_CONSUME_ONE_UPS);
        return powerUp instanceof SuperMushroomEntity && type.is(TagRegistry.CAN_CONSUME_SUPER_MUSHROOMS)
                && (toad.getHealth() < toad.getMaxHealth() || TickEventHandlers.hasFlag(toad, DataAttachmentRegistry.HAS_MINI_MUSHROOM));
    }
}