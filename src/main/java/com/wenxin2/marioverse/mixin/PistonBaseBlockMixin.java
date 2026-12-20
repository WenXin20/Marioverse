package com.wenxin2.marioverse.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.wenxin2.marioverse.blocks.CandyCaneBlock;
import com.wenxin2.marioverse.blocks.EnchantedCandyCaneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
    @WrapOperation(method = "isPushable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"), require = 0)
    private static boolean mv$pushEnchantedCandyCane(BlockState state, Operation<Boolean> original) {
        return !(state.getBlock() instanceof EnchantedCandyCaneBlock) && original.call(state);
    }

    @WrapOperation(method = "moveBlocks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/piston/MovingPistonBlock;newMovingBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;ZZ)Lnet/minecraft/world/level/block/entity/BlockEntity;"), require = 0)
    private BlockEntity mv$breakCandyCaneSnow(BlockPos movedPos, BlockState movingState, BlockState movedState, Direction facing,
                                              boolean extending, boolean isSourcePiston, Operation<BlockEntity> original, Level level) {
        if (movedState.getBlock() instanceof CandyCaneBlock && movedState.getValue(CandyCaneBlock.LAYERS) > 0) {
            BlockPos oldPos = movedPos.relative(extending ? facing.getOpposite() : facing);

            level.addDestroyBlockEffect(oldPos, Blocks.SNOW.defaultBlockState()
                    .setValue(SnowLayerBlock.LAYERS, movedState.getValue(CandyCaneBlock.LAYERS)));
            movedState = movedState.setValue(CandyCaneBlock.LAYERS, 0);
        }
        return original.call(movedPos, movingState, movedState, facing, extending, isSourcePiston);
    }
}
