package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.MemoryRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class GreetPlayer extends Behavior<Villager> {
    private static final int DURATION = 40;
    private static final int FORGET_TIME = 2400;
    private static final double GREET_DISTANCE = 6.0;
    private static final double LEAVE_DISTANCE = 12.0;
    private final Map<UUID, Long> lastSeen = new HashMap<>();
    @Nullable private Player player;

    public GreetPlayer() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        Player nearest = villager.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER).orElse(null);

        if (nearest == null || villager.isTrading() || villager.isSleeping() || !villager.closerThan(nearest, GREET_DISTANCE)
                || villager.getBrain().hasMemoryValue(MemoryRegistry.CHEER_TARGET.get())
                || (villager instanceof ToadEntity toad && (toad.isGrieving() || toad.isUsingShell())))
            return false;

        Long seenTime = this.lastSeen.put(nearest.getUUID(), world.getGameTime());
        this.player = nearest;
        return seenTime == null || world.getGameTime() - seenTime >= FORGET_TIME;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        boolean isFriendly = villager.getPlayerReputation(this.player) >= 0;

        villager.playSound(isFriendly ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO, 1.0F,
                0.9F + villager.getRandom().nextFloat() * 0.2F);
        world.broadcastEntityEvent(villager, isFriendly ? EntityEvent.VILLAGER_HAPPY : EntityEvent.VILLAGER_ANGRY);

        if (villager instanceof ToadEntity toad) {
            toad.showEmotion(isFriendly ? ToadEmotion.HAPPY : ToadEmotion.ANGRY, DURATION);
            if (isFriendly)
                toad.triggerAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.WAVE);
        }
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return this.player != null && this.player.isAlive() && !villager.isTrading()
                && villager.closerThan(this.player, LEAVE_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        BehaviorUtils.lookAtEntity(villager, this.player);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        this.player = null;
    }
}