package com.wenxin2.marioverse.entities.ai.goals;

import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class NearestAttackableTagGoal extends TargetGoal {
    protected final int randomInterval;
    @Nullable
    protected LivingEntity target;
    protected TargetingConditions targetConditions;
    private final TagKey<EntityType<?>> entityTag;

    public NearestAttackableTagGoal(Mob mob, TagKey<EntityType<?>> entityTag, boolean mustSee) {
        this(mob, entityTag, 10, mustSee, false, null);
    }

    public NearestAttackableTagGoal(Mob mob, TagKey<EntityType<?>> entityTag, int randomInterval, boolean mustSee, boolean mustReach, @Nullable Predicate<LivingEntity> selector) {
        super(mob, mustSee, mustReach);
        this.randomInterval = reducedTickDelay(randomInterval);
        this.entityTag = entityTag;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
        this.targetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(selector);
    }

    @Override
    public boolean canUse() {
        LivingEntity currentTarget = this.mob.getTarget();

        if (currentTarget != null && currentTarget.isSpectator())
            this.mob.setTarget(null);

        if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0
                || this.mob.getData(DataAttachmentRegistry.IS_HIDING.get()))
            return false;

        this.findTarget();
        return this.target != null;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.target);
        this.mob.setData(DataAttachmentRegistry.IS_ATTACKING.get(), true);
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
        this.target = null;
        this.mob.setData(DataAttachmentRegistry.IS_ATTACKING.get(), false);
    }

    protected AABB getTargetSearchArea(double followDistance) {
        return this.mob.getBoundingBox().inflate(followDistance, 8.0, followDistance);
    }

    protected void findTarget() {
        double followDistance = this.getFollowDistance();
        List<LivingEntity> potentialTargets = this.mob.level().getEntitiesOfClass(LivingEntity.class,
                this.getTargetSearchArea(followDistance), this::isPotentialTarget);

        this.target = this.mob.level().getNearestEntity(potentialTargets, this.targetConditions.range(followDistance),
                this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
    }

    public void setTarget(@Nullable LivingEntity target) {
        this.target = target;
    }

    protected boolean isPotentialTarget(LivingEntity entity) {
        return entity.getType().is(this.entityTag);
    }

}