package com.wenxin2.marioverse.datagen;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class BiomeTagsGen extends BiomeTagsProvider {
    public BiomeTagsGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Marioverse.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookupProvider) {
        tag(TagRegistry.CAVE_PIRANHA_PLANT_CANNOT_SPAWN)
                .add(Biomes.DEEP_DARK);

        tag(TagRegistry.DEEP_CAVE_PIRANHA_PLANT_CANNOT_SPAWN)
                .add(Biomes.DEEP_DARK);

        tag(TagRegistry.HAS_BOO)
                .add(Biomes.DARK_FOREST)
                .add(Biomes.SOUL_SAND_VALLEY);

        tag(TagRegistry.HAS_CAVE_PIRANHA_PLANT)
                .addTag(BiomeTags.IS_OVERWORLD);

        tag(TagRegistry.HAS_DEEP_CAVE_PIRANHA_PLANT)
                .addTag(BiomeTags.IS_OVERWORLD);

        tag(TagRegistry.HAS_CHEEP_CHEEP)
                .addTag(BiomeTags.IS_OVERWORLD);

        tag(TagRegistry.HAS_COLD_CHEEP_CHEEP)
                .addTag(Tags.Biomes.IS_COLD_END)
                .addTag(Tags.Biomes.IS_COLD_OVERWORLD)
                .addTag(Tags.Biomes.IS_SNOWY);

        tag(TagRegistry.HAS_CORAL_TOWERS)
                .add(Biomes.WARM_OCEAN);

        tag(TagRegistry.HAS_DEEP_CHEEP)
                .addTag(Tags.Biomes.IS_DEEP_OCEAN);

        tag(TagRegistry.HAS_EEP_CHEEP)
                .addTag(BiomeTags.IS_OVERWORLD);

        tag(TagRegistry.HAS_WARM_CHEEP_CHEEP)
                .addTag(Tags.Biomes.IS_HOT_NETHER)
                .addTag(Tags.Biomes.IS_HOT_OVERWORLD);

        tag(TagRegistry.HAS_SPINY_CHEEP_CHEEP)
                .addTag(Tags.Biomes.IS_HOT_OVERWORLD)
                .addTag(BiomeTags.IS_JUNGLE);

        tag(TagRegistry.HAS_DRY_BONES)
                .add(Biomes.DARK_FOREST)
                .add(Biomes.SOUL_SAND_VALLEY);

        tag(TagRegistry.HAS_FIRE_GOOMBA)
                .addTag(BiomeTags.IS_NETHER);

        tag(TagRegistry.HAS_GOOMBA)
                .addTag(Tags.Biomes.IS_PLAINS)
                .addTag(Tags.Biomes.IS_SWAMP)
                .addTag(BiomeTags.IS_FOREST)
                .add(Biomes.DARK_FOREST)
                .add(Biomes.PLAINS)
                .add(Biomes.SUNFLOWER_PLAINS);

        tag(TagRegistry.HAS_KOOPA_TROOPA)
                .addTag(Tags.Biomes.IS_BEACH)
                .addTag(Tags.Biomes.IS_PLAINS)
                .add(Biomes.BEACH)
                .add(Biomes.PLAINS)
                .add(Biomes.SNOWY_BEACH)
                .add(Biomes.SUNFLOWER_PLAINS);

        tag(TagRegistry.HAS_KOOPA_TROOPA_RARE)
                .addTag(BiomeTags.IS_FOREST)
                .add(Biomes.FOREST);

        tag(TagRegistry.HAS_PIRANHA_PLANT)
                .addTag(Tags.Biomes.IS_JUNGLE)
                .addTag(BiomeTags.IS_JUNGLE);

        tag(TagRegistry.HAS_POKEY)
                .addTag(Tags.Biomes.IS_DESERT);

        tag(TagRegistry.HAS_POKEY_RARE)
                .addTag(Tags.Biomes.IS_BADLANDS);

        tag(TagRegistry.HAS_PORCUPUFFER)
                .addTag(Tags.Biomes.IS_DEEP_OCEAN);

        tag(TagRegistry.HAS_SNOW_POKEY)
                .addTag(Tags.Biomes.IS_SNOWY);

        tag(TagRegistry.HAS_SNOWMAN)
                .addTag(Tags.Biomes.IS_SNOWY);

        tag(TagRegistry.HAS_SPLUNKIN)
                .addTag(Tags.Biomes.IS_JUNGLE)
                .addTag(BiomeTags.IS_JUNGLE)
                .add(Biomes.DARK_FOREST);

        tag(TagRegistry.HAS_TROPICAL_PIRANHA_PLANT)
                .addTag(Tags.Biomes.IS_JUNGLE)
                .addTag(BiomeTags.IS_JUNGLE)
                .add(Biomes.LUSH_CAVES);


        tag(TagRegistry.MELTS_SNOWMAN)
                .addTag(BiomeTags.SNOW_GOLEM_MELTS);


        tag(TagRegistry.HAS_BRICK_LANES)
                .addTag(Tags.Biomes.IS_MUSHROOM)
                .addTag(Tags.Biomes.IS_PLAINS)
                .addTag(BiomeTags.IS_SAVANNA)
                .add(Biomes.MUSHROOM_FIELDS)
                .add(Biomes.PLAINS)
                .add(Biomes.SNOWY_PLAINS)
                .add(Biomes.SUNFLOWER_PLAINS);

        tag(TagRegistry.HAS_CLASSIC_UNDERGROUND)
                .addTag(Tags.Biomes.IS_MUSHROOM)
                .addTag(Tags.Biomes.IS_PLAINS)
                .addTag(Tags.Biomes.IS_SPOOKY)
                .addTag(Tags.Biomes.IS_SWAMP)
                .addTag(BiomeTags.IS_FOREST)
                .addTag(BiomeTags.IS_HILL)
                .addTag(BiomeTags.IS_JUNGLE)
                .addTag(BiomeTags.IS_SAVANNA)
                .addTag(BiomeTags.IS_TAIGA)
                .add(Biomes.MUSHROOM_FIELDS)
                .add(Biomes.PLAINS)
                .add(Biomes.SNOWY_PLAINS)
                .add(Biomes.SUNFLOWER_PLAINS);

        tag(TagRegistry.HAS_PIPE_TOWERS)
                .add(Biomes.MUSHROOM_FIELDS);

        tag(TagRegistry.HAS_QUICKSAND)
                .addTag(Tags.Biomes.IS_BEACH)
                .addTag(Tags.Biomes.IS_DESERT);

        tag(TagRegistry.HAS_RED_QUICKSAND)
                .addTag(Tags.Biomes.IS_BADLANDS);

        tag(TagRegistry.HAS_SUBMERGED_PIPES)
                .addTag(BiomeTags.IS_OVERWORLD);

        tag(TagRegistry.HAS_TRAMPOLINE_CAPS)
                .addTag(Tags.Biomes.IS_MUSHROOM);
    }
}