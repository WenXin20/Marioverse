package com.wenxin2.marioverse.client.renderers.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.states.TripleBlockStates;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.registries.EntityRegistry;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SnowmanBlockEntityRenderer implements BlockEntityRenderer<SnowmanBlockEntity> {
    private static final float SNOW_OFFSET = 0.005F;
    private final Map<EntityType<? extends SnowmanEntity>, SnowmanEntity> displayEntities = new HashMap<>();
    private final EntityRenderDispatcher entityRenderer;

    public SnowmanBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.getEntityRenderer();
    }

    @Override
    public void render(SnowmanBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();

        if (level == null)
            return;

        BlockState state = blockEntity.getBlockState();
        SnowmanEntity snowman = this.getDisplayEntity(state, level);
        boolean stackedHead = state.getValue(SnowmanBlock.PART) == TripleBlockStates.TOP && state.getValue(SnowmanBlock.SEGMENTS) > 1;

        if (snowman == null)
            return;

        float yaw = state.getValue(SnowmanBlock.FACING).toYRot();

        snowman.setPos(Vec3.atBottomCenterOf(blockEntity.getBlockPos()));
        snowman.setYRot(yaw);
        snowman.yRotO = yaw;
        snowman.yBodyRot = yaw;
        snowman.yBodyRotO = yaw;
        snowman.yHeadRot = yaw;
        snowman.yHeadRotO = yaw;
        snowman.setFace(blockEntity.getFace());
        snowman.setNose(blockEntity.getNose());
        snowman.setLeftArm(blockEntity.getLeftArm());
        snowman.setRightArm(blockEntity.getRightArm());
        snowman.setButtons(blockEntity.getButtons());
        snowman.setItemSlot(EquipmentSlot.HEAD, blockEntity.getHeadItem());
        snowman.setItemSlot(EquipmentSlot.CHEST, blockEntity.getScarf());

        poseStack.pushPose();
            poseStack.translate(0.5F, (stackedHead ? -2.0F / 16.0F : 0.0F)
                    + (state.getValue(SnowmanBlock.LAYERS) > 0 ? SNOW_OFFSET : 0.0F) - 0.01F, 0.5F);
            this.entityRenderer.getRenderer(snowman).render(snowman, yaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @NotNull
    @Override
    public AABB getRenderBoundingBox(SnowmanBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.0);
    }

    @Nullable
    private SnowmanEntity getDisplayEntity(BlockState state, Level level) {
        EntityType<? extends SnowmanEntity> type = switch (state.getValue(SnowmanBlock.PART)) {
            case TOP -> EntityRegistry.SNOWMAN.get();
            case MIDDLE -> EntityRegistry.SNOWMAN_BODY.get();
            case BOTTOM -> state.getValue(SnowmanBlock.SEGMENTS) == SnowmanBlock.MAX_SEGMENTS
                    ? EntityRegistry.SNOWMAN_LARGE_BODY.get() : EntityRegistry.SNOWMAN_BODY.get();
        };
        SnowmanEntity snowman = this.displayEntities.get(type);

        if (snowman == null || snowman.level() != level) {
            snowman = type.create(level);

            if (snowman == null)
                return null;
            snowman.setDisplay(true);
            this.displayEntities.put(type, snowman);
        }
        return snowman;
    }
}