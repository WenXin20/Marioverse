package com.wenxin2.marioverse.utils;

import com.wenxin2.marioverse.registries.AttributesRegistry;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class ResizeState {
    private static final int SETTLE_TICKS = 10;
    private static final int NORMAL_DURATION = 12;
    private static final int LARGE_DURATION = 20;
    private static final float LARGE_RATIO = 2.5F;
    private static final float GLOW_SPEED = 0.34F;

    private final AnimatedScale eyeHeight = new AnimatedScale();
    private final AnimatedScale height = new AnimatedScale();
    private final AnimatedScale width = new AnimatedScale();
    private boolean initialized;
    private boolean growing;
    private boolean glowing;
    private int duration;
    private int elapsed;
    private float glow;
    private float glowO;
    private float growth;
    private float growthO;

    public static float getEyeHeight(LivingEntity entity, float partialTick) {
        return ResizeState.getScale(entity, AttributesRegistry.EYE_HEIGHT_SCALE, state -> state.eyeHeight, partialTick);
    }

    public static float getHeight(LivingEntity entity, float partialTick) {
        return ResizeState.getScale(entity, AttributesRegistry.HEIGHT_SCALE, state -> state.height, partialTick);
    }

    public static float getWidth(LivingEntity entity, float partialTick) {
        return ResizeState.getScale(entity, AttributesRegistry.WIDTH_SCALE, state -> state.width, partialTick);
    }

    public static float getGlow(LivingEntity entity, float partialTick) {
        ResizeState state = ((ResizableEntity) entity).mv$getResizeState();
        return state == null ? 0.0F : Mth.lerp(partialTick, state.glowO, state.glow);
    }

    public static float getGrowth(LivingEntity entity, float partialTick) {
        ResizeState state = ((ResizableEntity) entity).mv$getResizeState();
        return state == null ? 0.0F : Mth.lerp(partialTick, state.growthO, state.growth);
    }

    public boolean tick(LivingEntity entity) {
        float targetEyeHeight = ResizeState.getTarget(entity, AttributesRegistry.EYE_HEIGHT_SCALE);
        float targetHeight = ResizeState.getTarget(entity, AttributesRegistry.HEIGHT_SCALE);
        float targetWidth = ResizeState.getTarget(entity, AttributesRegistry.WIDTH_SCALE);

        if (!this.initialized || entity.tickCount <= SETTLE_TICKS) {
            boolean changed = this.eyeHeight.current != targetEyeHeight || this.height.current != targetHeight
                    || this.width.current != targetWidth;

            this.eyeHeight.snap(targetEyeHeight);
            this.height.snap(targetHeight);
            this.width.snap(targetWidth);
            this.elapsed = this.duration;
            this.initialized = true;
            return changed;
        }

        this.eyeHeight.previous = this.eyeHeight.current;
        this.height.previous = this.height.current;
        this.width.previous = this.width.current;

        if (this.eyeHeight.target != targetEyeHeight || this.height.target != targetHeight || this.width.target != targetWidth) {
            this.eyeHeight.retarget(targetEyeHeight);
            this.height.retarget(targetHeight);
            this.width.retarget(targetWidth);
            this.duration = this.height.isLargeChange() || this.width.isLargeChange() ? LARGE_DURATION : NORMAL_DURATION;
            this.elapsed = 0;
            this.glowing = this.height.start != targetHeight || this.width.start != targetWidth;
            this.growing = targetHeight * targetWidth * targetWidth > this.height.start * this.width.start * this.width.start;
        }

        boolean animating = this.elapsed < this.duration;
        if (animating) {
            this.elapsed++;
            float progress = (float) this.elapsed / this.duration;
            float easedProgress = progress * progress * (3.0F - 2.0F * progress);

            this.eyeHeight.update(easedProgress);
            this.height.update(easedProgress);
            this.width.update(easedProgress);
        }

        this.tickGlow();
        return animating;
    }

    public void hold(float eyeHeight, float height, float width) {
        this.eyeHeight.snap(eyeHeight);
        this.height.snap(height);
        this.width.snap(width);
        this.elapsed = this.duration;
        this.initialized = true;
    }

    private void tickGlow() {
        float progress = this.elapsed < this.duration ? (float) this.elapsed / this.duration : 1.0F;
        float targetGlow = this.glowing ? 4.0F * progress * (1.0F - progress) : 0.0F;
        float targetGrowth = this.growing ? 1.0F : 0.0F;

        this.growthO = this.growth;
        this.growth = Mth.approach(this.growth, targetGrowth, GLOW_SPEED);
        if (this.glow == 0.0F) {
            this.growth = targetGrowth;
            this.growthO = targetGrowth;
        }

        this.glowO = this.glow;
        this.glow = Mth.approach(this.glow, targetGlow, GLOW_SPEED);
    }

    private static float getScale(LivingEntity entity, Holder<Attribute> attribute,
                                  Function<ResizeState, AnimatedScale> scaleGetter, float partialTick) {
        ResizeState state = ((ResizableEntity) entity).mv$getResizeState();
        if (state == null || !state.initialized)
            return ResizeState.getTarget(entity, attribute);

        AnimatedScale scale = scaleGetter.apply(state);
        return Mth.lerp(partialTick, scale.previous, scale.current);
    }

    private static float getTarget(LivingEntity entity, Holder<Attribute> attribute) {
        AttributeMap attributes = entity.getAttributes();
        return attributes == null ? 1.0F : (float) attributes.getValue(attribute);
    }

    private static class AnimatedScale {
        private float start = 1.0F;
        private float previous = 1.0F;
        private float current = 1.0F;
        private float target = 1.0F;

        private void snap(float target) {
            this.start = target;
            this.previous = target;
            this.current = target;
            this.target = target;
        }

        private void retarget(float target) {
            this.start = this.current;
            this.target = target;
        }

        private void update(float easedProgress) {
            this.current = easedProgress >= 1.0F ? this.target
                    : this.start * (float) Math.pow(this.target / this.start, easedProgress);
        }

        private boolean isLargeChange() {
            return Math.max(this.start / this.target, this.target / this.start) >= LARGE_RATIO;
        }
    }
}
