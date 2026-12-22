package com.wenxin2.marioverse.blocks.entities;

import com.wenxin2.marioverse.registries.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EnchantedCandyCaneBlockEntity extends BlockEntity {
    public EnchantedCandyCaneBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.ENCHANTED_CANDY_CANE_BLOCK_ENTITY.get(), pos, state);
    }
}
