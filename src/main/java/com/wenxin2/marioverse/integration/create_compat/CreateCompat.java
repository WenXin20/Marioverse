package com.wenxin2.marioverse.integration.create_compat;

import com.simibubi.create.content.contraptions.actors.seat.SeatBlock;
import com.simibubi.create.content.logistics.stockTicker.StockTickerInteractionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

public class CreateCompat {
    public static final String MOD_ID = "create";
    private static final String TRAIN_HAT = "TrainHat";
    private static Boolean createLoaded;

    public static boolean isLoaded() {
        if (createLoaded == null)
            createLoaded = ModList.get().isLoaded(CreateCompat.MOD_ID);
        return createLoaded;
    }

    public static boolean isWorking(LivingEntity entity) {
        return entity.getPersistentData().contains(TRAIN_HAT) || StockTickerInteractionHandler.getStockTickerPosition(entity) != null;
    }

    public static boolean sitDown(Level level, BlockPos pos, LivingEntity entity) {
        if (!(level.getBlockState(pos).getBlock() instanceof SeatBlock))
            return false;

        SeatBlock.sitDown(level, pos, entity);
        return entity.isPassenger();
    }
}