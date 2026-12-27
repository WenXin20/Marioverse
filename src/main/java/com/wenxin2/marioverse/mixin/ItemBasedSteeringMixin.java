package com.wenxin2.marioverse.mixin;

import com.wenxin2.marioverse.entities.SteeringHolder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ItemBasedSteering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemBasedSteering.class)
public abstract class ItemBasedSteeringMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mv$storeSteering(SynchedEntityData data, EntityDataAccessor<Integer> boostTime,
                                  EntityDataAccessor<Boolean> hasSaddle, CallbackInfo info) {
        if (((SynchedEntityDataAccessor) data).mv$getEntity() instanceof SteeringHolder holder)
            holder.mv$setSteering((ItemBasedSteering) (Object) this);
    }
}