package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import org.jetbrains.annotations.Nullable;

public class UseWeapon extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int ATTACK_COOLDOWN = 20;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final double GIVE_UP_DISTANCE = 14.0;
    private static final float SPEED = 0.7F;
    @Nullable private LivingEntity target;
    private long nextAttackTime;

    public UseWeapon() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || !UseWeapon.canFight(toad))
            return false;

        this.target = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> toad.closerThan(entity, SEARCH_DISTANCE) && toad.canUseWeaponOn(entity)))
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.NEAREST_HOSTILE);

        if (villager instanceof ToadEntity toad)
            toad.showEmotion(ToadEmotion.ANGRY, DURATION);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && this.target != null && UseWeapon.canFight(toad)
                && toad.canUseWeaponOn(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        BehaviorUtils.lookAtEntity(villager, this.target);

        if (!villager.isWithinMeleeAttackRange(this.target) || !villager.hasLineOfSight(this.target)) {
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, SPEED, 0));
            return;
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        if (gameTime >= this.nextAttackTime) {
            this.nextAttackTime = gameTime + ATTACK_COOLDOWN;
            villager.swing(InteractionHand.MAIN_HAND);
            villager.doHurtTarget(this.target);
            if (villager instanceof ToadEntity toad)
                toad.triggerAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.ATTACK);
        }
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            boolean hasWon = this.target != null && !this.target.isAlive();
            toad.showEmotion(hasWon ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, hasWon ? 60 : 0);
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.target = null;
    }

    private static boolean canFight(ToadEntity toad) {
        return !toad.isUsingShell() && !toad.hasFlower() && !toad.hasSuperStar() && !toad.isSleeping() && !toad.isTrading()
                && (!toad.isPassenger() || toad.isOnMount());
    }
}