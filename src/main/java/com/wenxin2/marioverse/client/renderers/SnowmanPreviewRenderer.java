package com.wenxin2.marioverse.client.renderers;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.integration.SnowmanBuildingRecipe;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

public class SnowmanPreviewRenderer {
    private static final Map<EntityType<?>, Entity> ENTITIES = new HashMap<>();
    private static final float DROP_HEIGHT = 1.25F;
    private static final int FRAME_TICKS = 30;
    private static final float HEAD_OFFSET = 2.0F / 16.0F;
    private static final float HOP_HEIGHT = 0.2F;
    private static final float HOP_SPEED = 0.3F;
    private static final int ITEM_SIZE = 16;
    private static final float ITEM_Z = 250.0F;
    private static final float ROTATION_X = 30.0F;
    private static final float ROTATION_Y = 225.0F;
    private static final float YAW = 180.0F;

    public static void render(GuiGraphics graphics, SnowmanBuildingRecipe recipe, ItemStack addedItem, float x, float y, float scale) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;

        if (level == null)
            return;

        float time = level.getGameTime() + minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        int frame = (int) (time / FRAME_TICKS) % recipe.getFrameCount();
        float progress = time % FRAME_TICKS / FRAME_TICKS;
        boolean lastFrame = frame == recipe.getFrameCount() - 1;
        int segments = recipe.getSegments(frame);
        int decorations = recipe.getDecorations(frame);
        float hop = recipe.bringsToLife() && lastFrame ? Mth.abs(Mth.sin(time * HOP_SPEED)) * HOP_HEIGHT : 0.0F;
        Entity snowball = SnowmanPreviewRenderer.getEntity(EntityRegistry.LARGE_SNOWBALL.get(), level);
        PoseStack poseStack = graphics.pose();
        MultiBufferSource.BufferSource bufferSource = graphics.bufferSource();
        Vector3f itemPosition = null;
        float top;

        poseStack.pushPose();
        poseStack.translate(x, y, 100.0F);
        poseStack.scale(scale, -scale, scale);
        poseStack.mulPose(Axis.XP.rotationDegrees(ROTATION_X));
        poseStack.mulPose(Axis.YP.rotationDegrees(ROTATION_Y));
        poseStack.translate(0.0F, (1.0F - recipe.endSegments() - DROP_HEIGHT) * 0.5F, 0.0F);
        Lighting.setupFor3DItems();

        poseStack.pushPose();
        poseStack.translate(-0.5F, -1.0F, -0.5F);
        minecraft.getBlockRenderer().renderSingleBlock(Blocks.SNOW_BLOCK.defaultBlockState(), poseStack, bufferSource,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        if (segments == 1)
            top = SnowmanPreviewRenderer.renderEntity(snowball, poseStack, bufferSource, 0.0F);
        else {
            List<SnowmanPart> parts = segments == SnowmanBlock.MAX_SEGMENTS
                    ? List.of(SnowmanPart.LARGE_BODY, SnowmanPart.BODY, SnowmanPart.HEAD) : List.of(SnowmanPart.BODY, SnowmanPart.HEAD);

            top = 0.0F;

            for (int i = 0; i < parts.size(); i++) {
                SnowmanPart part = parts.get(i);
                float offset = part == SnowmanPart.HEAD ? HEAD_OFFSET : 0.0F;
                Entity entity = SnowmanPreviewRenderer.getEntity(SnowmanBlock.getSegmentType(part), level);

                if (entity instanceof SnowmanEntity snowman)
                    SnowmanPreviewRenderer.decorate(snowman, part == recipe.decoratedPart() ? decorations : 0, addedItem);
                top = SnowmanPreviewRenderer.renderEntity(entity, poseStack, bufferSource, i + hop - offset);
            }
        }

        if (!lastFrame) {
            float dropY = top + DROP_HEIGHT * (1.0F - progress * progress);

            if (addedItem.is(ItemRegistry.LARGE_SNOWBALL))
                SnowmanPreviewRenderer.renderEntity(snowball, poseStack, bufferSource, dropY);
            else itemPosition = poseStack.last().pose().transformPosition(0.0F, dropY, 0.0F, new Vector3f());
        }

        graphics.flush();
        poseStack.popPose();

        if (itemPosition != null) {
            poseStack.pushPose();
            poseStack.translate(itemPosition.x() - ITEM_SIZE * 0.5F, itemPosition.y() - ITEM_SIZE, ITEM_Z);
            graphics.renderItem(addedItem, 0, 0);
            poseStack.popPose();
        }
    }

    public static ItemStack getDisplayedItem(SnowmanBuildingRecipe recipe, List<ItemStack> items) {
        Level level = Minecraft.getInstance().level;

        if (items.isEmpty() || level == null)
            return ItemStack.EMPTY;
        return items.get((int) (level.getGameTime() / ((long) FRAME_TICKS * recipe.getFrameCount()) % items.size()));
    }

    private static void decorate(SnowmanEntity snowman, int decorations, ItemStack stack) {
        snowman.setButtons(Collections.emptyList());
        snowman.setExpression(SnowmanExpression.HAPPY);
        snowman.setFace(Collections.emptyList());
        snowman.setHeadItem(ItemStack.EMPTY);
        snowman.setLeftArm(ItemStack.EMPTY);
        snowman.setNose(SnowmanNose.NONE);
        snowman.setRightArm(ItemStack.EMPTY);
        snowman.setScarf(ItemStack.EMPTY);

        for (int i = 0; i < decorations; i++)
            SnowmanDecorations.decorate(snowman, snowman.getSnowmanPart(), stack, false, null);
    }

    private static float renderEntity(@Nullable Entity entity, PoseStack poseStack, MultiBufferSource bufferSource, float y) {
        if (entity == null)
            return y;

        entity.setYRot(YAW);
        entity.yRotO = YAW;

        if (entity instanceof LivingEntity living) {
            living.yBodyRot = YAW;
            living.yBodyRotO = YAW;
            living.yHeadRot = YAW;
            living.yHeadRotO = YAW;
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, y, 0.0F);
        Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity).render(entity, YAW, 1.0F, poseStack,
                bufferSource, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
        return y + entity.getBbHeight();
    }

    @Nullable
    private static Entity getEntity(EntityType<?> type, Level level) {
        Entity entity = ENTITIES.get(type);

        if (entity == null || entity.level() != level) {
            entity = type.create(level);

            if (entity == null)
                return null;
            if (entity instanceof SnowmanEntity snowman)
                snowman.setDisplay(true);
            ENTITIES.put(type, entity);
        }
        return entity;
    }
}
