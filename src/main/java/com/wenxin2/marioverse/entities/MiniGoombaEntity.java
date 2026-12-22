package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.ai.controls.AmphibiousMoveControl;
import com.wenxin2.marioverse.entities.ai.goals.GoombaRideGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSitGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSleepGoal;
import com.wenxin2.marioverse.entities.ai.goals.LookAtEntityTagGoal;
import com.wenxin2.marioverse.entities.ai.goals.NearestAttackableTagGoal;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DamageSourceRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;

public class MiniGoombaEntity extends GoombaEntity implements GeoEntity {
    public LivingEntity stuckTo;
    private double currentX, currentY, currentZ;
    private double targetX, targetY, targetZ;
    private final Random random = new Random();
    private static final ResourceLocation SLOWDOWN_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "mini_goomba_slowdown");

    private static final double SLOWDOWN_FACTOR = 0.15;
    private static final double MAX_SLOWDOWN_FACTOR = 0.9;
    private static final double MOVE_SPEED = 0.25;
    private static final double POSITION_THRESHOLD = 0.05;
    private static final double ATTACH_SEARCH_RADIUS = 8.0;
    private int currentSide = -1;
    private int currentCooldown = 0;
    private int switchCooldown = 20;
    private double easingFactor = 0.1;
    private boolean hasReachedTarget = false;

    public MiniGoombaEntity(EntityType<? extends MiniGoombaEntity> type, Level world) {
        super(type, world);
        this.setPathfindingMalus(PathType.DOOR_OPEN, 1.0F);
        this.setPathfindingMalus(PathType.WATER, 2.0F);
        this.moveControl = new AmphibiousMoveControl(this, 85, 10, 0.6F, 1.0F, true);
        this.xpReward = 1;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.MINI_GOOMBA_HURT.get();
    }

    @NotNull
    @Override
    public SoundEvent getStompSound() {
        return SoundRegistry.MINI_GOOMBA_STOMP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        SoundType soundtype = state.getSoundType(this.level(), pos, this);
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        this.playSound(SoundRegistry.MINI_GOOMBA_STEP.get(), 1.0F, pitch);
        this.playSound(soundtype.getStepSound(), soundtype.getVolume() * 0.15F, soundtype.getPitch());
    }

    @Override
    protected SoundEvent getBumpSound() {
        return SoundRegistry.MINI_GOOMBA_BUMP.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.8F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(3, new LookAtEntityTagGoal(this, TagRegistry.MINI_GOOMBA_CAN_ATTACH, 8.0F, 1.0F));
        this.goalSelector.addGoal(1, new GoombaSitGoal(this, 0.25F, 1200, 3000, 300));
        this.goalSelector.addGoal(1, new GoombaSleepGoal(this, 0.1F, 2400, 6000));
        this.goalSelector.addGoal(6, new GoombaRideGoal(this, 0.01F));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(1, new NearestAttackableTagGoal(this, TagRegistry.MINI_GOOMBA_CAN_ATTACH, true));
    }

    @Override
    public boolean isWalking() {
        return (this.getDeltaMovement().horizontalDistance() >= 0.001
                && this.getDeltaMovement().horizontalDistance() < 0.5)
                || this.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof RandomStrollGoal
                || this.walkDist > 0);
    }

    @Override
    public void tick() {
        super.tick();

        if (stuckTo != null && stuckTo.getDeltaMovement().y > 0) {
            this.removeSpeedModifier(stuckTo);
            this.hurt(DamageSourceRegistry.defeated(this, stuckTo), 1.0F);
            stuckTo = null;
        } else if (stuckTo != null && (this.isDeadOrDying() || stuckTo.isSpectator())) {
            this.removeSpeedModifier(stuckTo);
            stuckTo = null;
        } else if (stuckTo != null && stuckTo.isAlive() && this.getY() >= stuckTo.getY()
                && this.isAlive() && !(stuckTo.getDeltaMovement().y > 0)) {
            double distanceToTarget = distanceToTarget();
            if (distanceToTarget < POSITION_THRESHOLD)
                this.generateRandomOffsets(stuckTo);
            this.moveTowardsTarget();
            this.resetFallDistance();
            this.setPos(stuckTo.getX() + currentX, stuckTo.getY() + currentY, stuckTo.getZ() + currentZ);
        }

        if (currentCooldown > 0)
            currentCooldown--;
    }

    @Override
    protected void doPush(Entity entity) {
        this.attachToEntity(entity);
        super.doPush(entity);
    }

    @Override
    public void die(DamageSource source) {
        if (stuckTo != null) {
            this.removeSpeedModifier(stuckTo);
            stuckTo = null;
        }
        super.die(source);
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return (stuckTo == null || ConfigRegistry.MINI_GOOMBAS_PUSH.get()) && super.canCollideWith(entity);
    }

    @Override
    public boolean canBeCollidedWith() {
        return (stuckTo == null || ConfigRegistry.MINI_GOOMBAS_PUSH.get()) && super.canBeCollidedWith();
    }

    @Override
    public boolean isColliding(BlockPos pos, BlockState state) {
        return (stuckTo == null || ConfigRegistry.MINI_GOOMBAS_PUSH.get()) && super.isColliding(pos, state);
    }

    @Override
    protected void pushEntities() {
        if (stuckTo == null || ConfigRegistry.MINI_GOOMBAS_PUSH.get())
            super.pushEntities();
    }

    @Override
    public void push(Entity entity) {
        if (stuckTo == null || ConfigRegistry.MINI_GOOMBAS_PUSH.get())
            super.push(entity);
    }

    @Override
    public boolean isInWall() {
        return stuckTo == null && super.isInWall();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return false;
    }

    @Override
    protected boolean canBiteOnContact() {
        return false;
    }

    public void attachToEntity(Entity entity) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (entity instanceof LivingEntity livingEntity && !this.isNoAi()
                && !livingEntity.isSpectator()
                && (!this.isPassenger() && !(this.getVehicle() instanceof MiniGoombaEntity))
                && (livingEntity.getType().is(TagRegistry.MINI_GOOMBA_CAN_ATTACH)
                || ConfigRegistry.MINI_GOOMBAS_ATTACH_ALL_MOBS.get())) {
            if (this.stuckTo == null && this.isAlive())
                this.playSound(SoundRegistry.MINI_GOOMBA_ATTACH.get(), 1.0F, pitch);
            this.stuckTo = livingEntity;
            this.generateRandomOffsets(stuckTo);
            this.addSpeedModifier(stuckTo);
        }
    }

    private int countAttachedGoombas(LivingEntity livingEntity) {
        List<MiniGoombaEntity> attached = livingEntity.level().getEntitiesOfClass(MiniGoombaEntity.class,
                livingEntity.getBoundingBox().inflate(ATTACH_SEARCH_RADIUS),
                goomba -> goomba.stuckTo == livingEntity);
        return attached.size();
    }

    private void addSpeedModifier(LivingEntity livingEntity) {
        AttributeInstance speedAttribute = livingEntity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute == null)
            return;

        int attachedCount = this.countAttachedGoombas(livingEntity);
        double totalSlowdown = Math.min(MAX_SLOWDOWN_FACTOR, SLOWDOWN_FACTOR * attachedCount);

        if (speedAttribute.hasModifier(SLOWDOWN_MODIFIER))
            speedAttribute.removeModifier(SLOWDOWN_MODIFIER);

        AttributeModifier slowdownModifier = new AttributeModifier(
                SLOWDOWN_MODIFIER, -totalSlowdown,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        speedAttribute.addTransientModifier(slowdownModifier);
    }

    private void removeSpeedModifier(LivingEntity livingEntity) {
        AttributeInstance speedAttribute = livingEntity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute == null)
            return;

        if (speedAttribute.hasModifier(SLOWDOWN_MODIFIER))
            speedAttribute.removeModifier(SLOWDOWN_MODIFIER);

        int remainingCount = Math.max(0, this.countAttachedGoombas(livingEntity) - 1);
        if (remainingCount > 0) {
            double totalSlowdown = Math.min(MAX_SLOWDOWN_FACTOR, SLOWDOWN_FACTOR * remainingCount);
            AttributeModifier slowdownModifier = new AttributeModifier(
                    SLOWDOWN_MODIFIER, -totalSlowdown,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            speedAttribute.addTransientModifier(slowdownModifier);
        }
    }

    private double randomOffset(double min, double max) {
        return Mth.lerp(random.nextDouble(), min, max);
    }

    private void generateRandomOffsets(Entity entity) {
        double width = entity.getBbWidth() + 0.8;
        double height = entity.getBbHeight() + 0.8;
        int newSide = random.nextInt(6);

        if (currentCooldown > 0)
            return;

        while (newSide == currentSide)
            newSide = random.nextInt(6);
        currentSide = newSide;

        switch (currentSide) {
            case 0: // Top side
                targetX = randomOffset(-width / 2, width / 2);
                targetY = height;
                targetZ = randomOffset(-width / 2, width / 2);
                break;
            case 1: // Bottom side
                targetX = randomOffset(-width / 2, width / 2);
                targetY = 0.5;
                targetZ = randomOffset(-width / 2, width / 2);
                break;
            case 2: // Front side (positive Z)
                targetX = randomOffset(-width / 2, width / 2);
                targetY = randomOffset(0, height);
                targetZ = width / 2;
                break;
            case 3: // Back side (negative Z)
                targetX = randomOffset(-width / 2, width / 2);
                targetY = randomOffset(0, height);
                targetZ = -width / 2;
                break;
            case 4: // Right side (positive X)
                targetX = width / 2;
                targetY = randomOffset(0, height);
                targetZ = randomOffset(-width / 2, width / 2);
                break;
            case 5: // Left side (negative X)
                targetX = -width / 2;
                targetY = randomOffset(0, height);
                targetZ = randomOffset(-width / 2, width / 2);
                break;
        }
        if (currentCooldown == 0)
            currentCooldown = switchCooldown;
        hasReachedTarget = false;
    }

    private double distanceToTarget() {
        return Math.sqrt(
                (targetX - currentX) * (targetX - currentX) +
                        (targetY - currentY) * (targetY - currentY) +
                        (targetZ - currentZ) * (targetZ - currentZ)
        );
    }

    private void moveTowardsTarget() {
        if (!hasReachedTarget) {
            currentX += (targetX - currentX) * easingFactor * MOVE_SPEED;
            currentY += (targetY - currentY) * easingFactor * MOVE_SPEED;
            currentZ += (targetZ - currentZ) * easingFactor * MOVE_SPEED;

            if (distanceToTarget() < 0.1)
                hasReachedTarget = true;
            if (hasReachedTarget && currentCooldown <= 0)
                generateRandomOffsets(stuckTo);
        }
    }
}