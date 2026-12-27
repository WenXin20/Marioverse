package com.wenxin2.marioverse.entities;

import net.minecraft.world.entity.ItemBasedSteering;
import org.jetbrains.annotations.Nullable;

public interface Steerable {
    @Nullable ItemBasedSteering mv$getSteering();

    void mv$setSteering(ItemBasedSteering steering);
}