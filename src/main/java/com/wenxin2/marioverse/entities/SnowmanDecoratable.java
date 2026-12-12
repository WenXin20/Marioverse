package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.blocks.states.SnowmanNose;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface SnowmanDecoratable {
    ItemStack getHeadItem();

    void setHeadItem(ItemStack stack);

    ItemStack getScarf();

    void setScarf(ItemStack stack);

    SnowmanNose getNose();

    void setNose(SnowmanNose nose);

    ItemStack getFace();

    void setFace(ItemStack stack);

    ItemStack getLeftArm();

    void setLeftArm(ItemStack stack);

    ItemStack getRightArm();

    void setRightArm(ItemStack stack);

    List<ItemStack> getButtons();

    void setButtons(List<ItemStack> buttons);

    default boolean hasFace() {
        return !this.getFace().isEmpty();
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
