package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

public class HaveBaby extends Behavior<Villager> {
    private static final double PARTNER_DISTANCE = 8.0;
    private static final double TOUCH_DISTANCE = 2.25;
    private static final float SPEED = 0.5F;
    private static final int BED_DISTANCE = 48;
    private static final int HEART_CHANCE = 35;
    private static final int MAX_DURATION = 350;
    private static final int MAX_WAIT_TICKS = 325;
    private static final int MIN_WAIT_TICKS = 275;
    private static final int PARENT_COOLDOWN = 6000;
    @Nullable private ToadEntity partner;
    private long birthTime;

    public HaveBaby() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || !toad.canHaveBaby())
            return false;

        this.partner = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> entity instanceof ToadEntity other
                        && toad.closerThan(other, PARTNER_DISTANCE) && toad.canHaveBabyWith(other)))
                .map(ToadEntity.class::cast).orElse(null);
        return this.partner != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.birthTime = gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_WAIT_TICKS, MAX_WAIT_TICKS);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return gameTime <= this.birthTime && this.partner != null && this.partner.isAlive()
                && villager instanceof ToadEntity toad && toad.canHaveBabyWith(this.partner);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad) || this.partner == null)
            return;

        BehaviorUtils.lockGazeAndWalkToEachOther(toad, this.partner, SPEED, 2);
        if (!toad.closerThan(this.partner, TOUCH_DISTANCE))
            return;

        if (gameTime >= this.birthTime) {
            toad.eatAndDigestFood();
            this.partner.eatAndDigestFood();
            this.haveBaby(world, toad, this.partner);
        } else if (toad.getRandom().nextInt(HEART_CHANCE) == 0) {
            world.broadcastEntityEvent(toad, EntityEvent.LOVE_HEARTS);
            world.broadcastEntityEvent(this.partner, EntityEvent.LOVE_HEARTS);
        }
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.partner = null;
    }

    private void haveBaby(ServerLevel world, ToadEntity toad, ToadEntity partner) {
        Optional<BlockPos> bed = world.getPoiManager().take(type -> type.is(PoiTypes.HOME),
                (type, pos) -> HaveBaby.canReach(toad, pos, type), toad.blockPosition(), BED_DISTANCE);

        if (bed.isEmpty()) {
            world.broadcastEntityEvent(toad, EntityEvent.VILLAGER_ANGRY);
            world.broadcastEntityEvent(partner, EntityEvent.VILLAGER_ANGRY);
            return;
        }

        ToadEntity baby = toad.getBreedOffspring(world, partner);
        if (baby != null) {
            baby.setAge(AgeableMob.BABY_START_AGE);
            baby.moveTo(toad.getX(), toad.getY(), toad.getZ(), 0.0F, 0.0F);
            world.addFreshEntityWithPassengers(baby);
        }
        if (baby == null || !baby.isAddedToLevel()) {
            world.getPoiManager().release(bed.get());
            return;
        }

        toad.setAge(PARENT_COOLDOWN);
        partner.setAge(PARENT_COOLDOWN);
        toad.showEmotion(ToadEmotion.GRIN, 100);
        partner.showEmotion(ToadEmotion.GRIN, 100);
        baby.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(world.dimension(), bed.get()));
        world.broadcastEntityEvent(baby, EntityEvent.LOVE_HEARTS);
    }

    private static boolean canReach(ToadEntity toad, BlockPos pos, Holder<PoiType> type) {
        Path path = toad.getNavigation().createPath(pos, type.value().validRange());
        return path != null && path.canReach();
    }
}