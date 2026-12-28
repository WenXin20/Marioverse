package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.PacifierState;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;

public class UsePacifier extends Behavior<Villager> {
    private static final float PLAY_CHANCE = 0.6F;
    private static final int MAX_COOLDOWN = 6000;
    private static final int MAX_DURATION = 13000;
    private static final int MAX_USE_TICKS = 500;
    private static final int MAX_WANT_TICKS = 100;
    private static final int MIN_COOLDOWN = 2400;
    private static final int MIN_USE_TICKS = 200;
    private static final int MIN_WANT_TICKS = 50;
    private boolean isPlaying;
    private long endTime;
    private long nextStartTime;
    private long wantEndTime;

    public UsePacifier() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || !toad.isBaby())
            return false;
        if (this.nextStartTime == 0L)
            this.nextStartTime = UsePacifier.getNextStartTime(toad, world.getGameTime());
        return toad.canUsePacifier() && (UsePacifier.isTired(toad) || world.getGameTime() >= this.nextStartTime);
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.isPlaying = villager.getRandom().nextFloat() < PLAY_CHANCE;
        this.wantEndTime = gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_WANT_TICKS, MAX_WANT_TICKS);
        this.endTime = this.wantEndTime + villager.getRandom().nextIntBetweenInclusive(MIN_USE_TICKS, MAX_USE_TICKS);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && toad.canUsePacifier()
                && (UsePacifier.isTired(toad) || gameTime < this.endTime);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        if (!toad.isSleeping() && gameTime < this.wantEndTime)
            toad.setPacifierState(PacifierState.WANTED);
        else toad.setPacifierState(this.isPlaying && !UsePacifier.isTired(toad) ? PacifierState.PLAYING : PacifierState.IN_MOUTH);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad)
            toad.setPacifierState(PacifierState.NONE);
        this.nextStartTime = UsePacifier.getNextStartTime(villager, gameTime);
    }

    private static boolean isTired(ToadEntity toad) {
        return toad.isSleeping() || toad.getBrain().isActive(Activity.REST);
    }

    private static long getNextStartTime(Villager villager, long gameTime) {
        return gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
    }
}