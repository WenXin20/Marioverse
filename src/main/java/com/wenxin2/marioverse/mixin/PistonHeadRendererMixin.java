package com.wenxin2.marioverse.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.blocks.EnchantedCandyCaneBlock;
import com.wenxin2.marioverse.client.renderers.blocks.EnchantedCandyCaneBlockEntityRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonHeadRenderer.class)
public abstract class PistonHeadRendererMixin {
    @Shadow
    @Final
    private BlockRenderDispatcher blockRenderer;

    @Inject(method = "renderBlock", at = @At("HEAD"), require = 0)
    private void mv$renderEnchantedCandyCane(BlockPos pos, BlockState state, PoseStack poseStack, MultiBufferSource bufferSource,
                                             Level level, boolean checkSides, int packedOverlay, CallbackInfo ci) {
        if (state.getBlock() instanceof EnchantedCandyCaneBlock)
            EnchantedCandyCaneBlockEntityRenderer.renderCane(this.blockRenderer, state, poseStack, bufferSource,
                    LevelRenderer.getLightColor(level, pos), packedOverlay);
    }
}
