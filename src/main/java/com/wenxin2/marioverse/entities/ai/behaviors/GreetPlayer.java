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
import net.minecraft.world.level.block.FarmBlock;
import org.jetbrains.annotations.Nullable;

public class GreetPlayer extends Behavior<Villager> {
    private static final int DURATION = 40;
    private static final int FORGET_TIME = 2400;
    private static final int HOP_INTERVAL = 12;
    private static final double GREET_DISTANCE = 6.0;
    private static final double LEAVE_DISTANCE = 12.0;
    private final Map<UUID, Long> lastSeen = new HashMap<>();
    @Nullable private Player player;
    private boolean friendly;
    private int ticks;

    public GreetPlayer() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        Player nearest = villager.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER).orElse(null);

        if (nearest == null || villager.isTrading() || villager.isSleeping() || !villager.closerThan(nearest, GREET_DISTANCE)
                || villager.getBrain().hasMemoryValue(MemoryRegistry.CHEER_TARGET.get())
                || (villager instanceof ToadEntity toad && toad.isGrieving()))
            return false;

        Long seenTime = this.lastSeen.put(nearest.getUUID(), world.getGameTime());
        this.player = nearest;
        return seenTime == null || world.getGameTime() - seenTime >= FORGET_TIME;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.ticks = 0;
        this.friendly = villager.getPlayerReputation(this.player) >= 0;

        villager.playSound(this.friendly ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO, 1.0F,
                0.9F + villager.getRandom().nextFloat() * 0.2F);
        world.broadcastEntityEvent(villager, this.friendly ? EntityEvent.VILLAGER_HAPPY : EntityEvent.VILLAGER_ANGRY);

        if (villager instanceof ToadEntity toad) {
            toad.showEmotion(this.friendly ? ToadEmotion.HAPPY : ToadEmotion.ANGRY, DURATION);
            if (this.friendly)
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
        this.ticks++;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        BehaviorUtils.lookAtEntity(villager, this.player);

        if (this.friendly && this.ticks % HOP_INTERVAL == 0 && villager.onGround()
                && !(world.getBlockState(villager.getOnPos()).getBlock() instanceof FarmBlock))
            villager.getJumpControl().jump();
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        this.player = null;
    }
}