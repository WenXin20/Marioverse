package com.wenxin2.marioverse.entities.spawn_rules;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;

public class DaytimeSpawnRules {
    private static final int DAYTIME_SPAWN_RARITY = 50;

    public static boolean passesDaytimeChance(ServerLevelAccessor levelAccessor, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != MobSpawnType.NATURAL
                || !levelAccessor.getLevel().isDay()
                || levelAccessor.getBrightness(LightLayer.SKY, pos) == 0
                || random.nextInt(DAYTIME_SPAWN_RARITY) == 0;
    }

    public static boolean canSpawnInDaytime(ServerLevelAccessor levelAccessor, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return levelAccessor.getLevel().isDay()
                && levelAccessor.getBrightness(LightLayer.BLOCK, pos) == 0
                && DaytimeSpawnRules.passesDaytimeChance(levelAccessor, spawnType, pos, random);
    }
}
