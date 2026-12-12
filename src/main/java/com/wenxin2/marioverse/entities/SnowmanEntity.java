package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.states.SnowmanNose;
import com.wenxin2.marioverse.registries.ItemRegistry;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SnowmanEntity extends PathfinderMob implements GeoEntity {
    public static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    public static final RawAnimation WALK_INVERSE = RawAnimation.begin().thenLoop("move.walk_inverse");
    private static final EntityDataAccessor<Boolean> DATA_FACE = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LEFT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_RIGHT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_BUTTONS = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_NOSE = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Nullable private RawAnimation currentAnimation;
    private boolean display;

    public SnowmanEntity(EntityType<? extends SnowmanEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FACE, false);
        builder.define(DATA_LEFT_ARM, false);
        builder.define(DATA_RIGHT_ARM, false);
        builder.define(DATA_BUTTONS, 0);
        builder.define(DATA_NOSE, SnowmanNose.NONE.ordinal());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Face", this.hasFace());
        tag.putBoolean("LeftArm", this.hasLeftArm());
        tag.putBoolean("RightArm", this.hasRightArm());
        tag.putInt("Buttons", this.getButtons());
        tag.putString("Nose", this.getNose().getSerializedName());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setFace(tag.getBoolean("Face"));
        this.setLeftArm(tag.getBoolean("LeftArm"));
        this.setRightArm(tag.getBoolean("RightArm"));
        this.setButtons(tag.getInt("Buttons"));
        this.setNose(SnowmanNose.byName(tag.getString("Nose")));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "Walk", 5, this::walkController));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isPassenger()) {
            SnowmanEntity bottom = this.getBottomSegment();

            this.setYRot(bottom.getYRot());
            this.yRotO = bottom.yRotO;
            this.yBodyRot = bottom.yBodyRot;
            this.yBodyRotO = bottom.yBodyRotO;
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (bottom == this)
            super.knockback(strength, x, z);
        else bottom.knockback(strength, x, z);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SNOW_GOLEM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SNOW_GOLEM_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SNOW_GOLEM_DEATH;
    }

    @Nullable
    @Override
    public ItemStack getPickedResult(@NotNull HitResult target) {
        return new ItemStack(ItemRegistry.SNOWMAN_SPAWN_EGG.get());
    }

    public boolean hasFace() {
        return this.entityData.get(DATA_FACE);
    }

    public void setFace(boolean hasFace) {
        this.entityData.set(DATA_FACE, hasFace);
    }

    public boolean hasLeftArm() {
        return this.entityData.get(DATA_LEFT_ARM);
    }

    public void setLeftArm(boolean hasLeftArm) {
        this.entityData.set(DATA_LEFT_ARM, hasLeftArm);
    }

    public boolean hasRightArm() {
        return this.entityData.get(DATA_RIGHT_ARM);
    }

    public void setRightArm(boolean hasRightArm) {
        this.entityData.set(DATA_RIGHT_ARM, hasRightArm);
    }

    public int getButtons() {
        return this.entityData.get(DATA_BUTTONS);
    }

    public void setButtons(int buttons) {
        this.entityData.set(DATA_BUTTONS, Mth.clamp(buttons, 0, SnowmanBlockEntity.MAX_BUTTONS));
    }

    public SnowmanNose getNose() {
        return SnowmanNose.values()[Mth.clamp(this.entityData.get(DATA_NOSE), 0, SnowmanNose.values().length - 1)];
    }

    public void setNose(SnowmanNose nose) {
        this.entityData.set(DATA_NOSE, nose.ordinal());
    }

    @Nullable
    public RawAnimation getCurrentAnimation() {
        return this.currentAnimation;
    }

    public void setCurrentAnimation(@Nullable RawAnimation animation) {
        this.currentAnimation = animation;
    }

    public boolean isDisplay() {
        return this.display;
    }

    public void setDisplay(boolean display) {
        this.display = display;
    }

    @Nullable
    public SnowmanEntity getHeadSegment() {
        SnowmanEntity current = this;

        while (current.getFirstPassenger() instanceof SnowmanEntity passenger)
            current = passenger;
        return current instanceof SnowmanBodyEntity ? null : current;
    }

    public SnowmanEntity getBottomSegment() {
        SnowmanEntity current = this;

        while (current.getVehicle() instanceof SnowmanEntity vehicle)
            current = vehicle;
        return current;
    }

    protected <E extends GeoAnimatable> PlayState walkController(final AnimationState<E> event) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (bottom.getDeltaMovement().horizontalDistance() <= 0.001) {
            this.setCurrentAnimation(null);
            return PlayState.STOP;
        }

        if (bottom == this) {
            this.setCurrentAnimation(WALK);
            return event.setAndContinue(WALK);
        }

        if (this.getVehicle() instanceof SnowmanEntity vehicle && vehicle.getCurrentAnimation() != null) {
            RawAnimation animation = vehicle.getCurrentAnimation() == WALK ? WALK_INVERSE : WALK;

            this.setCurrentAnimation(animation);
            return event.setAndContinue(animation);
        }

        this.setCurrentAnimation(null);
        return PlayState.STOP;
    }
}