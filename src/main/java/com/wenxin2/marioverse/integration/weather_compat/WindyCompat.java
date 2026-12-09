package com.wenxin2.marioverse.integration.weather_compat;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import xyz.bonfiremc.windy.WindyConfig;

public class WindyCompat {
    private static final double MIN_SCALE = 0.5;
    private static final double MAX_SCALE = 1.75;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        WindyConfig config = WindyConfig.get();
        if (!config.spawnWind)
            return null;

        double scale = config.getHeightSpawnRateMultiplier(pos.getY()) * config.getBiomeSpawnRateMultiplier(level.getBiome(pos));
        float strength = WeatherWindProvider.getVanillaStrength(level) * (float) Mth.clamp(scale, MIN_SCALE, MAX_SCALE);
        return WeatherWindProvider.getVanillaWind(level, strength);
    }
}
