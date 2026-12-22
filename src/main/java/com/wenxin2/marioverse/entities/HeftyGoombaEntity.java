package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.entities.ai.controls.AmphibiousMoveControl;
import com.wenxin2.marioverse.entities.ai.goals.GoombaRideGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSitGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSleepGoal;
import com.wenxin2.marioverse.entities.ai.goals.LookAtEntityTagGoal;
import com.wenxin2.marioverse.entities.ai.goals.NearestAttackableTagGoal;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;

public class HeftyGoombaEntity extends SplittingGoombaEntity implements GeoEntity {
    public HeftyGoombaEntity(EntityType<? extends HeftyGoombaEntity> type, Level world) {
        super(type, world);
        this.setPathfindingMalus(PathType.DOOR_OPEN, 1.0F);
        this.setPathfindingMalus(PathType.WATER, 1.0F);
        this.moveControl = new AmphibiousMoveControl(this, 85, 10, 0.6F, 1.0F, true);
        this.xpReward = 6;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.HEFTY_GOOMBA_HURT.get();
    }

    @NotNull
    @Override
    public SoundEvent getStompSound() {
        return SoundRegistry.HEFTY_GOOMBA_STOMP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        SoundType soundtype = state.getSoundType(this.level(), pos, this);
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        this.playSound(SoundRegistry.HEFTY_GOOMBA_STEP.get(), 1.0F, pitch);
        this.playSound(soundtype.getStepSound(), soundtype.getVolume() * 0.15F, soundtype.getPitch());
    }

    @Override
    protected SoundEvent getBumpSound() {
        return SoundRegistry.HEFTY_GOOMBA_BUMP.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.8F;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 0.6D, false));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(3, new LookAtEntityTagGoal(this, TagRegistry.HEFTY_GOOMBA_CAN_ATTACK, 8.0F, 1.0F));
        this.goalSelector.addGoal(1, new GoombaSitGoal(this, 0.25F, 1200, 3000, 300));
        this.goalSelector.addGoal(1, new GoombaSleepGoal(this, 0.1F, 2400, 6000));
        this.goalSelector.addGoal(6, new GoombaRideGoal(this, 0.01F));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(1, new NearestAttackableTagGoal(this, TagRegistry.HEFTY_GOOMBA_CAN_ATTACK, true));
    }

    @Override
    protected TagKey<EntityType<?>> getCanAttackTag() {
        return TagRegistry.HEFTY_GOOMBA_CAN_ATTACK;
    }

    @Override
    protected EntityType<? extends GoombaEntity> getSplitType() {
        return EntityRegistry.GOOMBA.get();
    }

    @Override
    protected int getBaseSplitCount() {
        return ConfigRegistry.GOOMBA_SPLIT_COUNT.get();
    }

    @Override
    protected int getRandomSplitCount() {
        return ConfigRegistry.GOOMBA_SPLIT_RANDOM_COUNT.get();
    }
}
