package com.wenxin2.marioverse.integration.weather_compat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.confluence.mod.client.handler.WeatherHandler;
import org.jetbrains.annotations.Nullable;

public class ConfluenceCompat {
    private static final double STORM_WIND_SPEED = 13.4112;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        float windSpeed = WeatherHandler.sustainedWindSpeed();
        if (windSpeed <= 0.0F)
            return null;

        double wind = windSpeed / STORM_WIND_SPEED;
        float weather = WeatherWindProvider.getVanillaStrength(level);
        float angle = WeatherHandler.windAngle();
        return FlagWind.of(Math.max(wind, weather),
                Math.max(WeatherWindProvider.getWaveSpeedForWind(wind), WeatherWindProvider.getWaveSpeed(weather)),
                Mth.cos(angle), Mth.sin(angle), true);
    }
}
