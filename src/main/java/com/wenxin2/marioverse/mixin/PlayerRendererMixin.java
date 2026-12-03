package com.wenxin2.marioverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.utils.ResizeState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @WrapOperation(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private void mv$scaleSwimOffset(PoseStack poseStack, float x, float y, float z, Operation<Void> original,
                                    @Local(argsOnly = true) AbstractClientPlayer player,
                                    @Local(argsOnly = true, ordinal = 2) float partialTick) {
        float height = ResizeState.getHeight(player, partialTick);
        float width = ResizeState.getWidth(player, partialTick);

        original.call(poseStack, x * width, y * height, z * width);
    }
}
