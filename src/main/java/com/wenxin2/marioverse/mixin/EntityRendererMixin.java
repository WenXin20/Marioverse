package com.wenxin2.marioverse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.wenxin2.marioverse.utils.ResizeState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {
    @ModifyReturnValue(method = "getShadowRadius(Lnet/minecraft/world/entity/Entity;)F", at = @At("RETURN"))
    private float mv$scaleShadowRadius(float original, @Local(argsOnly = true) T entity) {
        if (!(entity instanceof LivingEntity livingEntity))
            return original;

        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return original * ResizeState.getWidth(livingEntity, partialTick);
    }
}
