package com.wenxin2.marioverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.client.EntityScaleTransforms;
import com.wenxin2.marioverse.client.PipeTravelRotations;
import com.wenxin2.marioverse.client.renderers.EntityEffectBufferSource;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {
    @WrapOperation(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;setupRotations(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V"))
    private void mv$setupScaledRotations(LivingEntityRenderer<T, M> renderer, T entity, PoseStack poseStack, float bob, float bodyRot,
                                         float partialTick, float scale, Operation<Void> original) {
        EntityScaleTransforms.apply(entity, poseStack, partialTick,
                stack -> PipeTravelRotations.applyRotations(entity, stack, partialTick, scale),
                stack -> original.call(renderer, entity, stack, bob, bodyRot, partialTick, scale));
    }

    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource mv$wrapEffectBuffer(MultiBufferSource bufferSource, @Local(argsOnly = true) T entity,
                                                     @Local(argsOnly = true, ordinal = 1) float partialTicks) {
        return EntityEffectBufferSource.wrap(entity, bufferSource, partialTicks);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void mv$flushEffectBuffer(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
                                         int packedLight, CallbackInfo ci) {
        if (buffer instanceof EntityEffectBufferSource effectBuffer)
            effectBuffer.flush(entity, poseStack);
    }
}
