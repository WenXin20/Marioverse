package com.wenxin2.marioverse.client.renderers.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.blocks.entities.EnchantedCandyCaneBlockEntity;
import com.wenxin2.marioverse.registries.BlockRegistry;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class EnchantedCandyCaneBlockEntityRenderer implements BlockEntityRenderer<EnchantedCandyCaneBlockEntity> {
    private final BlockRenderDispatcher blockRenderer;

    public EnchantedCandyCaneBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(EnchantedCandyCaneBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();

        if (level != null && level.getBlockState(blockEntity.getBlockPos()).is(Blocks.MOVING_PISTON))
            return;
        EnchantedCandyCaneBlockEntityRenderer.renderCane(this.blockRenderer, blockEntity.getBlockState(), poseStack, bufferSource,
                packedLight, packedOverlay);
    }

    public static void renderCane(BlockRenderDispatcher blockRenderer, BlockState enchantedState, PoseStack poseStack,
                                  MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        BlockState state = BlockRegistry.CANDY_CANE.get().withPropertiesOf(enchantedState);
        VertexConsumer buffer = ItemRenderer.getFoilBuffer(bufferSource, Sheets.cutoutBlockSheet(), true, true);

        blockRenderer.getModelRenderer().renderModel(poseStack.last(), buffer, state, blockRenderer.getBlockModel(state),
                1.0F, 1.0F, 1.0F, packedLight, packedOverlay, ModelData.EMPTY, RenderType.cutoutMipped());
    }
}
