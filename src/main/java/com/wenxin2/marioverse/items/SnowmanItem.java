package com.wenxin2.marioverse.items;

import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import org.jetbrains.annotations.NotNull;

public class SnowmanItem extends Item {
    private static final int TOOLTIP_LINE_AMOUNT = 8;
    private final int segments;

    public SnowmanItem(int segments, Properties properties) {
        super(properties);
        this.segments = segments;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltip) {
        if (Screen.hasShiftDown()) {
            list.add(Component.literal(""));
            for (int lineAmt = 1; lineAmt <= TOOLTIP_LINE_AMOUNT; lineAmt++)
                list.add(Component.translatable("item.marioverse.snowman.tooltip.line" + lineAmt));
            list.add(Component.literal(""));
        } else list.add(Component.translatable("item.marioverse.snowman.tooltip"));
    }

    @NotNull
    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        BlockPos pos = SnowmanBlock.getBuildPos(level, level.getBlockState(clickedPos).getBlock() instanceof SnowLayerBlock
                ? clickedPos : placeContext.getClickedPos());
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if ((player != null && !player.mayUseItemAt(pos, context.getClickedFace(), stack))
                || !SnowmanBlock.canBuildSnowman(level, pos, this.segments))
            return InteractionResult.FAIL;

        if (!level.isClientSide && SnowmanBlock.buildSnowman(level, pos, placeContext.getHorizontalDirection().getOpposite(), this.segments)) {
            SnowmanBlockEntity body = SnowmanBlock.getPartBlockEntity(level, pos, level.getBlockState(pos), SnowmanPart.BODY);

            if (body != null) {
                body.setLeftArm(new ItemStack(Items.STICK));
                body.setRightArm(new ItemStack(Items.STICK));
                body.markUpdated();
            }

            if (player != null)
                player.awardStat(Stats.ITEM_USED.get(this));
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}