package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.MemoryRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.block.FarmBlock;

public class CheerForPlayer extends Behavior<Villager> {
    private static final int DURATION = 100;
    private static final int HOP_INTERVAL = 12;

    public CheerForPlayer() {
        super(ImmutableMap.of(MemoryRegistry.CHEER_TARGET.get(), MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        return !villager.isSleeping() && !villager.isTrading() && !villager.getBrain().isActive(Activity.PANIC)
                && !(villager instanceof ToadEntity toad && toad.isGrieving());
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            toad.showEmotion(ToadEmotion.GRIN, DURATION);
            toad.triggerAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.CHEER);
        }
        villager.playSound(SoundEvents.VILLAGER_CELEBRATE, 1.0F, 0.9F + villager.getRandom().nextFloat() * 0.2F);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        LivingEntity target = villager.getBrain().getMemory(MemoryRegistry.CHEER_TARGET.get()).orElse(null);

        return target != null && target.isAlive() && target.level() == world && this.checkExtraStartConditions(world, villager);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getBrain().getMemory(MemoryRegistry.CHEER_TARGET.get())
                .ifPresent(target -> BehaviorUtils.lookAtEntity(villager, target));

        if (villager instanceof ToadEntity toad && (gameTime + villager.getId()) % HOP_INTERVAL == 0 && villager.onGround()
                && !(world.getBlockState(villager.getOnPos()).getBlock() instanceof FarmBlock))
            toad.jump(1.5 + villager.getRandom().nextDouble() * 1.5);
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryRegistry.CHEER_TARGET.get());

        if (villager instanceof ToadEntity toad)
            toad.stopTriggeredAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.CHEER);
    }
}