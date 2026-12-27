package com.wenxin2.marioverse.mixin;

import com.wenxin2.marioverse.entities.SteeringHolder;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mob.class)
public abstract class MobSteeringMixin implements SteeringHolder {
    @Unique @Nullable private ItemBasedSteering mv$steering;

    @Nullable
    @Override
    public ItemBasedSteering mv$getSteering() {
        return this.mv$steering;
    }

    @Override
    public void mv$setSteering(ItemBasedSteering steering) {
        this.mv$steering = steering;
    }
}