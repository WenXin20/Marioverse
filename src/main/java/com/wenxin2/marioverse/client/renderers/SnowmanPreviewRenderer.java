package com.wenxin2.marioverse.client.renderers;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.SnowmanDecoratable;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.integration.SnowmanBuildingRecipe;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class SnowmanPreviewRenderer {
    private static final Map<EntityType<?>, Entity> DISPLAY_ENTITIES = new HashMap<>();
    private static final Map<EntityType<?>, Entity> MOB_ENTITIES = new HashMap<>();
    private static final float DROP_HEIGHT = 1.25F;
    private static final int FRAME_TICKS = 30;
    private static final float HEAD_OFFSET = 2.0F / 16.0F;
    private static final float HOP_HEIGHT = 0.2F;
    private static final float HOP_SPEED = 0.3F;
    private static final int ITEM_SIZE = 16;
    private static final float ITEM_Z = 250.0F;
    private static final double MILLIS_PER_TICK = 50.0;
    private static final float ROTATION_X = 30.0F;
    private static final float ROTATION_Y = 225.0F;
    private static final float YAW = 180.0F;
    @Nullable private static List<ItemStack> arms;
    @Nullable private static List<ItemStack> coal;
    @Nullable private static List<ItemStack> hats;
    @Nullable private static List<ItemStack> noses;

    public static void render(GuiGraphics graphics, SnowmanBuildingRecipe recipe, ItemStack addedItem, float x, float y, float scale) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;

        if (level == null)
            return;

        double ticks = SnowmanPreviewRenderer.getTicks();
        int loopTicks = FRAME_TICKS * recipe.getFrameCount();
        long loop = (long) (ticks / loopTicks);
        float time = (float) (ticks - loop * loopTicks);
        int frame = Math.min((int) (time / FRAME_TICKS), recipe.getFrameCount() - 1);
        float progress = (time - frame * FRAME_TICKS) / FRAME_TICKS;
        boolean lastFrame = frame == recipe.getFrameCount() - 1;
        boolean alive = recipe.bringsToLife() && lastFrame;
        int segments = recipe.getSegments(frame);
        int decorations = recipe.getDecorations(frame);
        float hop = alive ? Mth.abs(Mth.sin(time * HOP_SPEED)) * HOP_HEIGHT : 0.0F;
        Entity snowball = SnowmanPreviewRenderer.getEntity(EntityRegistry.LARGE_SNOWBALL.get(), level, true);
        PoseStack poseStack = graphics.pose();
        MultiBufferSource.BufferSource bufferSource = graphics.bufferSource();
        Matrix4f basePose = new Matrix4f(poseStack.last().pose());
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
        minecraft.getBlockRenderer().renderSingleBlock(BlockRegistry.SHROOMGRASS_BLOCK.get().defaultBlockState(), poseStack, bufferSource,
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
                Entity entity = SnowmanPreviewRenderer.getEntity(SnowmanBlock.getSegmentType(part), level, !alive);

                if (entity instanceof SnowmanEntity snowman) {
                    SnowmanPreviewRenderer.clearDecorations(snowman);

                    if (recipe.bringsToLife())
                        SnowmanPreviewRenderer.decorateRandomly(snowman, RandomSource.create(loop * SnowmanPart.values().length + part.ordinal()));
                    else SnowmanPreviewRenderer.decorate(snowman, part == recipe.decoratedPart() ? decorations : 0, addedItem);
                    snowman.tickCount = (int) ticks;
                }
                top = SnowmanPreviewRenderer.renderEntity(entity, poseStack, bufferSource, i + hop - offset);
            }
        }

        if (!lastFrame) {
            float dropY = top + DROP_HEIGHT * (1.0F - progress * progress);

            if (addedItem.is(ItemRegistry.LARGE_SNOWBALL))
                SnowmanPreviewRenderer.renderEntity(snowball, poseStack, bufferSource, dropY);
            else itemPosition = basePose.invert().mul(poseStack.last().pose()).transformPosition(0.0F, dropY, 0.0F, new Vector3f());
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
        if (items.isEmpty())
            return ItemStack.EMPTY;
        return items.get((int) ((long) (SnowmanPreviewRenderer.getTicks() / (FRAME_TICKS * recipe.getFrameCount())) % items.size()));
    }

    private static double getTicks() {
        return Util.getMillis() / MILLIS_PER_TICK;
    }

    private static void clearDecorations(SnowmanEntity snowman) {
        snowman.setButtons(Collections.emptyList());
        snowman.setExpression(SnowmanExpression.HAPPY);
        snowman.setFace(Collections.emptyList());
        snowman.setHeadItem(ItemStack.EMPTY);
        snowman.setLeftArm(ItemStack.EMPTY);
        snowman.setNose(ItemStack.EMPTY);
        snowman.setRightArm(ItemStack.EMPTY);
        snowman.setScarf(ItemStack.EMPTY);
    }

    private static void decorate(SnowmanEntity snowman, int decorations, ItemStack stack) {
        for (int i = 0; i < decorations; i++)
            SnowmanDecorations.decorate(snowman, snowman.getSnowmanPart(), stack, false, null);
    }

    private static void decorateRandomly(SnowmanEntity snowman, RandomSource random) {
        SnowmanPart part = snowman.getSnowmanPart();

        if (coal == null || noses == null || hats == null || arms == null) {
            coal = SnowmanBuildingRecipe.getCoal();
            noses = SnowmanBuildingRecipe.getNoses();
            hats = SnowmanBuildingRecipe.getHats();
            arms = SnowmanBuildingRecipe.getArms();
        }

        if (part == SnowmanPart.HEAD) {
            SnowmanPreviewRenderer.decorateWith(snowman, coal, SnowmanDecoratable.MAX_FACE_COAL, random);
            SnowmanPreviewRenderer.decorateWith(snowman, noses, 1, random);

            if (random.nextBoolean())
                SnowmanPreviewRenderer.decorateWith(snowman, hats, 1, random);
            snowman.setExpression(Util.getRandom(SnowmanExpression.values(), random));
            return;
        }

        SnowmanPreviewRenderer.decorateWith(snowman, coal, random.nextInt(SnowmanBlockEntity.MAX_BUTTONS + 1), random);

        if (part != SnowmanPart.BODY)
            return;

        SnowmanPreviewRenderer.decorateWith(snowman, arms, 2, random);

        if (random.nextBoolean()) {
            SnowmanDecorations.decorate(snowman, part, new ItemStack(ItemRegistry.SCARF.get()), false, null);
            SnowmanDecorations.decorate(snowman, part, new ItemStack(DyeItem.byColor(Util.getRandom(DyeColor.values(), random))), false, null);
        }
    }

    private static void decorateWith(SnowmanEntity snowman, List<ItemStack> items, int count, RandomSource random) {
        if (items.isEmpty())
            return;

        for (int i = 0; i < count; i++)
            SnowmanDecorations.decorate(snowman, snowman.getSnowmanPart(), Util.getRandom(items, random), false, null);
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
    private static Entity getEntity(EntityType<?> type, Level level, boolean display) {
        Map<EntityType<?>, Entity> entities = display ? DISPLAY_ENTITIES : MOB_ENTITIES;
        Entity entity = entities.get(type);

        if (entity == null || entity.level() != level) {
            entity = type.create(level);

            if (entity == null)
                return null;
            if (entity instanceof SnowmanEntity snowman)
                snowman.setDisplay(display);
            entities.put(type, entity);
        }
        return entity;
    }
}
