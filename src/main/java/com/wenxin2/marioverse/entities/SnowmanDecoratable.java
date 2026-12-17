package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface SnowmanDecoratable {
    int MAX_FACE_COAL = 3;

    ItemStack getHeadItem();

    void setHeadItem(ItemStack stack);

    ItemStack getScarf();

    void setScarf(ItemStack stack);

    ItemStack getNose();

    void setNose(ItemStack stack);

    List<ItemStack> getFace();

    void setFace(List<ItemStack> face);

    SnowmanExpression getExpression();

    void setExpression(SnowmanExpression expression);

    ItemStack getLeftArm();

    void setLeftArm(ItemStack stack);

    ItemStack getRightArm();

    void setRightArm(ItemStack stack);

    List<ItemStack> getButtons();

    void setButtons(List<ItemStack> buttons);

    default boolean hasFace() {
        return !this.getFace().isEmpty();
    }

    default int getFaceCount() {
        return this.getFace().size();
    }

    default boolean hasFullFace() {
        return this.getFaceCount() >= MAX_FACE_COAL;
    }

    default boolean hasNose() {
        return !this.getNose().isEmpty();
    }

    default boolean hasLeftArm() {
        return !this.getLeftArm().isEmpty();
    }

    default boolean hasRightArm() {
        return !this.getRightArm().isEmpty();
    }

    default int getButtonCount() {
        return this.getButtons().size();
    }
}