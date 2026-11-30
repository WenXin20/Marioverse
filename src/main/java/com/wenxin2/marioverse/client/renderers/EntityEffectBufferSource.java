package com.wenxin2.marioverse.client.renderers;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.wenxin2.marioverse.mixin.CompositeRenderTypeAccessor;
import com.wenxin2.marioverse.mixin.CompositeStateAccessor;
import com.wenxin2.marioverse.mixin.EmptyTextureStateShardAccessor;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.utils.ResizeState;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class EntityEffectBufferSource implements MultiBufferSource {
    private static final int GROW_COLOR = 0xFFFFC23D;
    private static final int SHRINK_COLOR = 0xFF4DB8FF;
    @Nullable
    private static EntityEffectBufferSource active;
    @Nullable
    private final EntityEffectBufferSource previous;
    private final LivingEntity entity;
    private final MultiBufferSource delegate;
    private final float partialTicks;
    private final boolean superStar;
    private final Map<RenderType, EntityVertexCapture> captures = new LinkedHashMap<>();

    public EntityEffectBufferSource(LivingEntity entity, MultiBufferSource delegate, float partialTicks, boolean superStar) {
        this.entity = entity;
        this.delegate = delegate;
        this.partialTicks = partialTicks;
        this.superStar = superStar;
        this.previous = active;
        active = this;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        VertexConsumer buffer = this.delegate.getBuffer(renderType);
        EntityVertexCapture capture = this.captures.get(renderType);

        if (capture == null) {
            capture = EntityEffectBufferSource.createCapture(renderType);
            if (capture == null)
                return buffer;
            this.captures.put(renderType, capture);
        }
        return VertexMultiConsumer.create(capture, buffer);
    }

    public static boolean hasSuperStarEffect(LivingEntity entity) {
        return entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)
                || (!ConfigRegistry.DISABLE_JEB_SHADER.get() && entity.hasCustomName()
                        && "jeb_".equals(entity.getName().getString()));
    }

    public static boolean hasResizeGlow(LivingEntity entity, float partialTicks) {
        return !ConfigRegistry.DISABLE_RESIZE_GLOW.get() && ResizeState.getGlow(entity, partialTicks) > 0.0F;
    }

    @Nullable
    public static EntityEffectBufferSource getActive(@Nullable Entity entity) {
        return active != null && active.entity == entity ? active : null;
    }

    public static MultiBufferSource wrap(LivingEntity entity, MultiBufferSource bufferSource, float partialTicks) {
        if (bufferSource instanceof EntityEffectBufferSource || entity.isInvisible())
            return bufferSource;

        boolean superStar = EntityEffectBufferSource.hasSuperStarEffect(entity);
        if (!superStar && !EntityEffectBufferSource.hasResizeGlow(entity, partialTicks))
            return bufferSource;
        return new EntityEffectBufferSource(entity, bufferSource, partialTicks, superStar);
    }

    public void flush(LivingEntity renderedEntity, PoseStack poseStack) {
        if (renderedEntity != this.entity)
            return;

        active = this.previous;
        if (this.captures.isEmpty())
            return;

        if (this.delegate instanceof MultiBufferSource.BufferSource bufferSource)
            this.captures.keySet().forEach(bufferSource::endBatch);

        if (this.superStar)
            this.renderSuperStar(poseStack);
        else this.renderResizeGlow();

        this.captures.clear();
    }

    private void renderSuperStar(PoseStack poseStack) {
        float scale = poseStack.last().pose().getScale(new Vector3f()).x();
        float time = (this.entity.level().getGameTime() + this.partialTicks) * 0.2F;
        SuperStarRenderType.setUniforms(time, scale > 1.0E-4F ? 1.0F / scale : 1.0F);

        for (EntityVertexCapture capture : this.captures.values())
            capture.replay(this.delegate.getBuffer(SuperStarRenderType.superStar(capture.getTexture(), capture.getLayering())));

        if (SuperStarGlowRenderer.isCapturing()) {
            MultiBufferSource glowBuffers = SuperStarGlowRenderer.getGlowBuffers();
            for (EntityVertexCapture capture : this.captures.values())
                capture.replay(glowBuffers.getBuffer(SuperStarRenderType.superStarGlow(capture.getTexture(), capture.getLayering())));
        }
    }

    private void renderResizeGlow() {
        int alpha = Math.round(ResizeState.getGlow(this.entity, this.partialTicks) * 255.0F);
        int color = FastColor.ARGB32.lerp(ResizeState.getGrowth(this.entity, this.partialTicks), SHRINK_COLOR, GROW_COLOR);
        int tint = FastColor.ARGB32.color(alpha, color);

        for (EntityVertexCapture capture : this.captures.values())
            capture.replay(this.delegate.getBuffer(ResizeGlowRenderType.resizeGlow(capture.getTexture(), capture.getLayering())), tint);
    }

    @Nullable
    private static EntityVertexCapture createCapture(RenderType renderType) {
        if (renderType.format() != DefaultVertexFormat.NEW_ENTITY || renderType.mode() != VertexFormat.Mode.QUADS
                || !(renderType instanceof CompositeRenderTypeAccessor composite))
            return null;

        CompositeStateAccessor state = (CompositeStateAccessor) (Object) composite.mv$getState();
        Optional<ResourceLocation> texture = ((EmptyTextureStateShardAccessor) state.mv$getTextureState()).mv$cutoutTexture();
        return texture.map(location -> new EntityVertexCapture(location, state.mv$getLayeringState())).orElse(null);
    }
}
