package com.wenxin2.marioverse.integration.weather_compat;

import com.macatmovie.livingwind.api.ClientWindApi;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class LivingWindCompat {
    private static final double STORM_STRENGTH = 1.3;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        if (!ClientWindApi.hasWindState())
            return null;

        double speed = ClientWindApi.strengthAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) / STORM_STRENGTH;
        float angle = ClientWindApi.directionDegrees() * Mth.DEG_TO_RAD;
        return FlagWind.of(speed, WeatherWindProvider.getWaveSpeedForWind(speed), -Mth.sin(angle), Mth.cos(angle), true);
    }
}
