package com.wenxin2.marioverse.integration.weather_compat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import weather2.util.WindReader;

public class Weather2Compat {
    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        if (WindReader.getWeatherManagerFor(level) == null)
            return null;

        float angle = WindReader.getWindAngle(level, Vec3.atCenterOf(pos)) * Mth.DEG_TO_RAD;
        float speed = WindReader.getWindSpeed(level, pos);
        return FlagWind.of(speed, WeatherWindProvider.getWaveSpeedForWind(speed), -Mth.sin(angle), Mth.cos(angle), true);
    }
}
