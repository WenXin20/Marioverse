package com.wenxin2.marioverse.integration.weather_compat;

public record FlagWind(float strength, float waveSpeed, float directionX, float directionZ, boolean fromWeatherMod) {
    public static final float MAX_STRENGTH = 1.25F;
    public static final float MIN_WAVE_SPEED = 0.03F;
    public static final float MAX_WAVE_SPEED = 0.8F;

    public static FlagWind of(double strength, double waveSpeed, double x, double z, boolean fromWeatherMod) {
        double length = Math.sqrt(x * x + z * z);
        float clamped = Double.isFinite(strength) ? (float) Math.max(0.0, Math.min(MAX_STRENGTH, strength)) : 0.0F;
        float clampedSpeed = Double.isFinite(waveSpeed)
                ? (float) Math.max(MIN_WAVE_SPEED, Math.min(MAX_WAVE_SPEED, waveSpeed)) : MIN_WAVE_SPEED;

        if (!Double.isFinite(length) || length < 1.0E-4)
            return new FlagWind(clamped, clampedSpeed, 0.0F, 0.0F, fromWeatherMod);
        return new FlagWind(clamped, clampedSpeed, (float) (x / length), (float) (z / length), fromWeatherMod);
    }
}
