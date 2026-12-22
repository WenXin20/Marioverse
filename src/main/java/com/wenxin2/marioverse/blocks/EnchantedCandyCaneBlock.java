package com.wenxin2.marioverse.blocks;

import com.mojang.serialization.MapCodec;
import com.wenxin2.marioverse.blocks.entities.EnchantedCandyCaneBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class EnchantedCandyCaneBlock extends CandyCaneBlock implements EntityBlock {
    public static final MapCodec<EnchantedCandyCaneBlock> CODEC = simpleCodec(EnchantedCandyCaneBlock::new);

    @NotNull
    @Override
    protected MapCodec<? extends EnchantedCandyCaneBlock> codec() {
        return CODEC;
    }

    public EnchantedCandyCaneBlock(Properties properties) {
        super(properties);
    }

    @NotNull
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnchantedCandyCaneBlockEntity(pos, state);
    }
}
