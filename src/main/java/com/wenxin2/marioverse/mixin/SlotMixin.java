package com.wenxin2.marioverse.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.wenxin2.marioverse.entities.SaddledHandler;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @Shadow @Final public Container container;

    @Shadow public abstract ItemStack getItem();

    @ModifyReturnValue(method = "mayPickup", at = @At("RETURN"))
    private boolean mv$lockToadSaddle(boolean original) {
        return original && (this.container instanceof Inventory || !SaddledHandler.isSaddle(this.getItem()));
    }
}