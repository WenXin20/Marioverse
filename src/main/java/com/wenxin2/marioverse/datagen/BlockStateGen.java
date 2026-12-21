package com.wenxin2.marioverse.datagen;

import com.google.gson.JsonObject;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.CandyCaneBlock;
import com.wenxin2.marioverse.blocks.HangingArrowSignBlock;
import com.wenxin2.marioverse.blocks.LargeStandingArrowSignBlock;
import com.wenxin2.marioverse.blocks.LargeWallArrowSignBlock;
import com.wenxin2.marioverse.blocks.LogBridgeStairBlock;
import com.wenxin2.marioverse.blocks.LogBridgeBlock;
import com.wenxin2.marioverse.blocks.LoopholeBlock;
import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.StandingArrowSignBlock;
import com.wenxin2.marioverse.blocks.WallArrowSignBlock;
import com.wenxin2.marioverse.blocks.BloomflowerBlock;
import com.wenxin2.marioverse.blocks.BrickPedestalBlock;
import com.wenxin2.marioverse.blocks.BridgeBlock;
import com.wenxin2.marioverse.blocks.ClearWarpPipeBlock;
import com.wenxin2.marioverse.blocks.GoalPoleBlock;
import com.wenxin2.marioverse.blocks.HedgeBlock;
import com.wenxin2.marioverse.blocks.RoseHedgeBlock;
import com.wenxin2.marioverse.blocks.LogPlatformBlock;
import com.wenxin2.marioverse.blocks.PanelBlock;
import com.wenxin2.marioverse.blocks.PicketFenceBlock;
import com.wenxin2.marioverse.blocks.PicketFenceGateBlock;
import com.wenxin2.marioverse.blocks.PottedBloomflowerBlock;
import com.wenxin2.marioverse.blocks.QuestionBlock;
import com.wenxin2.marioverse.blocks.QuestionPanelBlock;
import com.wenxin2.marioverse.blocks.ScrewBlock;
import com.wenxin2.marioverse.blocks.SpikePanelBlock;
import com.wenxin2.marioverse.blocks.SplunkinCarvedPumpkinBlock;
import com.wenxin2.marioverse.blocks.MegaMushroomBlock;
import com.wenxin2.marioverse.blocks.SuperMushroomBlock;
import com.wenxin2.marioverse.blocks.SuperMushroomCapBlock;
import com.wenxin2.marioverse.blocks.SuperMushroomStemBlock;
import com.wenxin2.marioverse.blocks.WarpPipeBlock;
import com.wenxin2.marioverse.blocks.WaterSpoutBlock;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import com.wenxin2.marioverse.blocks.states.ColumnBlockStates;
import com.wenxin2.marioverse.blocks.states.ConnectionBlockStates;
import com.wenxin2.marioverse.blocks.states.HalfBlockStates;
import com.wenxin2.marioverse.data.BlockFamilyExtended;
import com.wenxin2.marioverse.registries.BlockFamilyRegistry;
import com.wenxin2.marioverse.registries.BlockRegistry;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.client.model.generators.VariantBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockStateGen extends BlockStateProvider {
    private final Map<BlockFamilyExtended.Variant, Set<Block>> generatedBlocks = new EnumMap<>(BlockFamilyExtended.Variant.class);

    public BlockStateGen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Marioverse.MOD_ID, existingFileHelper);
    }

    private boolean isBlockGenerated(BlockFamilyExtended.Variant variant, Block block) {
        return !this.generatedBlocks.computeIfAbsent(variant, v -> new HashSet<>()).add(block);
    }

    private ResourceLocation texture(Block block, String suffix) {
        ResourceLocation texture = this.blockTexture(block);
        return texture.withPath(texture.getPath() + suffix);
    }

    private ResourceLocation texture(String prefix, Block block) {
        ResourceLocation texture = this.blockTexture(block);
        String path = texture.getPath();
        int lastSlash = path.lastIndexOf('/');

        return texture.withPath(path.substring(0, lastSlash + 1) + prefix + path.substring(lastSlash + 1));
    }

    private void cubeAllBlocks(Block... blocks) {
        for (Block block : blocks)
            this.cubeAllModel(block, blockTexture(block));
    }

    private void cubeBottomTopBlocks(Block... blocks) {
        for (Block block : blocks)
            this.cubeBottomTopModel(block, texture(block, "_bottom"), blockTexture(block), texture(block, "_top"));
    }

    private void cubeTopBlocks(Block... blocks) {
        for (Block block : blocks)
            this.cubeBottomTopModel(block, texture(block, "_top"), blockTexture(block), texture(block, "_top"));
    }

    private void rotatedMirroredColumnBlocks(Block... blocks) {
        for (Block block : blocks)
            this.rotatedMirroredColumnModel(block, blockTexture(block), texture(block, "_top"));
    }

    private void coralTowerBlocks(Block... blocks) {
        for (Block block : blocks)
            this.coralTowerModel(block, blockTexture(block));
    }

    private void picketFenceBlocks(Block... blocks) {
        for (Block block : blocks)
            this.picketFenceModel(block, blockTexture(block), texture(block, "_back"));
    }

    private void picketFenceGateBlocks(Block... blocks) {
        for (Block block : blocks)
            this.picketFenceGateModel(block, blockTexture(block), texture(block, "_tall"), texture(block, "_side"));
    }

    private void axisBlocks(ResourceLocation texture, Block... blocks) {
        for (Block block : blocks) {
            ModelFile.UncheckedModelFile model = new ModelFile.UncheckedModelFile(modLoc("block/" + this.name(block)));

            if (block instanceof RotatedPillarBlock pillarBlock) {
                this.axisBlock(pillarBlock, texture, texture);
                this.simpleBlockItem(block, model);
            }
        }
    }

    private void topEndAxisBlocks(Block... blocks) {
        for (Block block : blocks) {
            String name = this.name(block);
            ModelFile model = models().cubeColumn(name, blockTexture(block), texture(block, "_top"));
            ModelFile mirroredModel = models().withExistingParent(name + "_mirrored", mcLoc("block/cube_column_mirrored"))
                    .texture("side", blockTexture(block))
                    .texture("end", texture(block, "_top"));

            this.getVariantBuilder(block).forAllStates(state -> {
                Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
                int x = axis == Direction.Axis.Y ? 0 : 90;
                int y = axis == Direction.Axis.X ? 90 : 0;
                int flippedY = axis == Direction.Axis.X ? 90 : 180;

                return ConfiguredModel.builder()
                        .modelFile(model).rotationX(x).rotationY(y)
                        .nextModel().modelFile(mirroredModel).rotationX(x).rotationY(y)
                        .nextModel().modelFile(model).rotationX(x).rotationY(flippedY)
                        .nextModel().modelFile(mirroredModel).rotationX(x).rotationY(flippedY)
                        .build();
            });
            this.simpleBlockItem(block, model);
        }
    }

    private void logBlocks(Block... blocks) {
        for (Block block : blocks) {
            ModelFile.UncheckedModelFile model = new ModelFile.UncheckedModelFile(modLoc("block/" + this.name(block)));

            if (block instanceof RotatedPillarBlock pillarBlock) {
                this.logBlock(pillarBlock);
                this.simpleBlockItem(block, model);
            }
        }
    }

    private String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    @Override
    protected void registerStatesAndModels() {
        String pumpkin = BuiltInRegistries.BLOCK.getKey(Blocks.PUMPKIN).getPath();
        Block quicksand = BlockRegistry.QUICKSAND.get(),
                redQuicksand = BlockRegistry.RED_QUICKSAND.get(),
                spawner = BlockRegistry.BLOCK_SPAWNER.get(),
                blossom = BlockRegistry.DANGO_BLOSSOM.get(),
                blueDotted = BlockRegistry.BLUE_DOTTED_LINE_BLOCK.get(),
                redDotted = BlockRegistry.RED_DOTTED_LINE_BLOCK.get(),
                glow = BlockRegistry.GLOW_BLOCK.get(),
                splunkin = BlockRegistry.SPLUNKIN_CARVED_PUMPKIN.get(),
                lantern = BlockRegistry.SPLUNKIN_O_LANTERN.get();
        Block waterSpout = BlockRegistry.WATER_SPOUT.get();

        this.axisBlocks(modLoc("block/mushroot_log"), BlockRegistry.MUSHROOT_WOOD.get());
        this.axisBlocks(modLoc("block/stripped_mushroot_log"), BlockRegistry.STRIPPED_MUSHROOT_WOOD.get());
        this.axisBlocks(modLoc("block/spookroot_log"), BlockRegistry.SPOOKROOT_WOOD.get());
        this.axisBlocks(modLoc("block/stripped_spookroot_log"), BlockRegistry.STRIPPED_SPOOKROOT_WOOD.get());
        this.cubeAllBlocks(BlockRegistry.DEATH_BLOCK.get(),
                BlockRegistry.MONSTER_DEATH_BLOCK.get(),
                BlockRegistry.MUSHROOT_BOARDS.get(),
                BlockRegistry.MUSHROOT_PANELS.get(),
                BlockRegistry.MUSHROOT_PLANKS.get(),
                BlockRegistry.PASSIVE_DEATH_BLOCK.get(),
                BlockRegistry.PLAYER_DEATH_BLOCK.get(),
                BlockRegistry.SPOOKROOT_BOARDS.get(),
                BlockRegistry.SPOOKROOT_PANELS.get(),
                BlockRegistry.SPOOKROOT_PLANKS.get());
        this.cubeBottomTopBlocks(BlockRegistry.DAISY_ABILITY_BLOCK.get(),
                BlockRegistry.LUIGI_ABILITY_BLOCK.get(),
                BlockRegistry.MARIO_ABILITY_BLOCK.get(),
                BlockRegistry.PEACH_ABILITY_BLOCK.get(),
                BlockRegistry.ROSALINA_ABILITY_BLOCK.get(),
                BlockRegistry.STEVE_ABILITY_BLOCK.get(),
                BlockRegistry.WALUIGI_ABILITY_BLOCK.get(),
                BlockRegistry.WARIO_ABILITY_BLOCK.get());
        this.tintedCubeBottomTopModel(BlockRegistry.MUSHROOT_LEAVES.get(), texture(BlockRegistry.MUSHROOT_LEAVES.get(), "_bottom"),
                blockTexture(BlockRegistry.MUSHROOT_LEAVES.get()), texture(BlockRegistry.MUSHROOT_LEAVES.get(), "_top"));
        this.rotatedMirroredColumnBlocks(BlockRegistry.DEEP_FUNGAL_STONE.get(),
                BlockRegistry.FORTSTONE.get(),
                BlockRegistry.FUNGAL_STONE.get(),
                BlockRegistry.ROCKY_DEEP_FUNGAL_STONE.get(),
                BlockRegistry.ROCKY_FORTSTONE.get(),
                BlockRegistry.ROCKY_FUNGAL_STONE.get());
        this.rotatedMirroredBottomTopModel(BlockRegistry.DEEP_FUNGAL_STONE_FLOOR.get(), modLoc("block/cube_bottom_top_down_mirrored"),
                texture(BlockRegistry.DEEP_FUNGAL_STONE.get(), "_top"),
                blockTexture(BlockRegistry.DEEP_FUNGAL_STONE_FLOOR.get()), texture(BlockRegistry.DEEP_FUNGAL_STONE_FLOOR.get(), "_top"),
                texture(BlockRegistry.DEEP_FUNGAL_STONE_FLOOR.get(), "_top"));
        this.rotatedMirroredBottomTopModel(BlockRegistry.FORTSTONE_FLOOR.get(), mcLoc("minecraft:block/cube_bottom_top"),
                texture(BlockRegistry.FORTSTONE.get(), "_top"),
                blockTexture(BlockRegistry.FORTSTONE_FLOOR.get()), texture(BlockRegistry.FORTSTONE_FLOOR.get(), "_top"),
                texture(BlockRegistry.FORTSTONE_FLOOR.get(), "_top_mirrored"));
        this.rotatedMirroredBottomTopModel(BlockRegistry.FUNGAL_STONE_FLOOR.get(), modLoc("block/cube_bottom_top_down_mirrored"),
                texture(BlockRegistry.FUNGAL_STONE.get(), "_top"),
                blockTexture(BlockRegistry.FUNGAL_STONE_FLOOR.get()), texture(BlockRegistry.FUNGAL_STONE_FLOOR.get(), "_top"),
                texture(BlockRegistry.FUNGAL_STONE_FLOOR.get(), "_top"));
        this.cubeTopBlocks(BlockRegistry.SPOOKROOT_LEAVES.get(),
                BlockRegistry.DARK_SPOOKROOT_LEAVES.get());
        this.coralTowerBlocks(BlockRegistry.BRAIN_CORAL_TOWER.get(),
                BlockRegistry.BUBBLE_CORAL_TOWER.get(),
                BlockRegistry.FIRE_CORAL_TOWER.get(),
                BlockRegistry.HORN_CORAL_TOWER.get(),
                BlockRegistry.TUBE_CORAL_TOWER.get(),
                BlockRegistry.DEAD_BRAIN_CORAL_TOWER.get(),
                BlockRegistry.DEAD_BUBBLE_CORAL_TOWER.get(),
                BlockRegistry.DEAD_FIRE_CORAL_TOWER.get(),
                BlockRegistry.DEAD_HORN_CORAL_TOWER.get(),
                BlockRegistry.DEAD_TUBE_CORAL_TOWER.get());
        this.logBlocks(BlockRegistry.CANDY_CANE_BLOCK.get());
        this.logBlocks(BlockRegistry.MUSHROOT_LOG.get(),
                BlockRegistry.STRIPPED_MUSHROOT_LOG.get());
        this.logBlocks(BlockRegistry.SPOOKROOT_LOG.get(),
                BlockRegistry.STRIPPED_SPOOKROOT_LOG.get());
        this.picketFenceBlocks(BlockRegistry.ACACIA_PICKET_FENCE.get(),
                BlockRegistry.BAMBOO_PICKET_FENCE.get(),
                BlockRegistry.BIRCH_PICKET_FENCE.get(),
                BlockRegistry.CHERRY_PICKET_FENCE.get(),
                BlockRegistry.CRIMSON_PICKET_FENCE.get(),
                BlockRegistry.DARK_OAK_PICKET_FENCE.get(),
                BlockRegistry.JUNGLE_PICKET_FENCE.get(),
                BlockRegistry.MANGROVE_PICKET_FENCE.get(),
                BlockRegistry.MUSHROOT_PICKET_FENCE.get(),
                BlockRegistry.SPOOKROOT_PICKET_FENCE.get(),
                BlockRegistry.OAK_PICKET_FENCE.get(),
                BlockRegistry.SPRUCE_PICKET_FENCE.get(),
                BlockRegistry.WARPED_PICKET_FENCE.get());
        this.picketFenceBlocks(Arrays.stream(DyeColor.values())
                .map(color -> BlockRegistry.PICKET_FENCES.get(color).get())
                .toArray(Block[]::new));
        this.picketFenceGateBlocks(Arrays.stream(DyeColor.values())
                .map(color -> BlockRegistry.PICKET_FENCE_GATES.get(color).get())
                .toArray(Block[]::new));
        this.picketFenceGateBlocks(BlockRegistry.OAK_PICKET_FENCE_GATE.get(),
                BlockRegistry.SPRUCE_PICKET_FENCE_GATE.get(),
                BlockRegistry.BIRCH_PICKET_FENCE_GATE.get(),
                BlockRegistry.ACACIA_PICKET_FENCE_GATE.get(),
                BlockRegistry.JUNGLE_PICKET_FENCE_GATE.get(),
                BlockRegistry.CHERRY_PICKET_FENCE_GATE.get(),
                BlockRegistry.DARK_OAK_PICKET_FENCE_GATE.get(),
                BlockRegistry.MANGROVE_PICKET_FENCE_GATE.get(),
                BlockRegistry.BAMBOO_PICKET_FENCE_GATE.get(),
                BlockRegistry.CRIMSON_PICKET_FENCE_GATE.get(),
                BlockRegistry.WARPED_PICKET_FENCE_GATE.get(),
                BlockRegistry.MUSHROOT_PICKET_FENCE_GATE.get(),
                BlockRegistry.SPOOKROOT_PICKET_FENCE_GATE.get());

        this.topEndAxisBlocks(BlockRegistry.SHROOMSOIL.get(), BlockRegistry.COARSE_SHROOMSOIL.get(),
                BlockRegistry.ROCKY_SHROOMSOIL.get());
        this.blockSpawnerBlockModel(spawner, texture(spawner, "_top"), blockTexture(spawner), texture(spawner, "_top"));
        this.bloomflowerModel(BlockRegistry.BLUE_BLOOMFLOWER.get(),
                modLoc("block/blue_bloomflower_back"), modLoc("block/blue_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.ORANGE_BLOOMFLOWER.get(),
                modLoc("block/orange_bloomflower_back"), modLoc("block/orange_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.PINK_BLOOMFLOWER.get(),
                modLoc("block/pink_bloomflower_back"), modLoc("block/pink_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.PURPLE_BLOOMFLOWER.get(),
                modLoc("block/purple_bloomflower_back"), modLoc("block/purple_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.RED_BLOOMFLOWER.get(),
                modLoc("block/red_bloomflower_back"), modLoc("block/red_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.WHITE_BLOOMFLOWER.get(),
                modLoc("block/white_bloomflower_back"), modLoc("block/white_bloomflower_front"));
        this.bloomflowerModel(BlockRegistry.YELLOW_BLOOMFLOWER.get(),
                modLoc("block/yellow_bloomflower_back"), modLoc("block/yellow_bloomflower_front"));
        this.blossomModel(blossom, blockTexture(blossom), texture(blossom, "_leaves"));
        this.crossModel(BlockRegistry.MUSHROOT_SAPLING.get(), modLoc("block/mushroot_sapling"));
        this.crossFlowerPotModel(BlockRegistry.POTTED_MUSHROOT_SAPLING.get(), modLoc("block/mushroot_sapling"));
        this.crossModel(BlockRegistry.SPOOKROOT_SAPLING.get(), modLoc("block/spookroot_sapling"));
        this.crossFlowerPotModel(BlockRegistry.POTTED_SPOOKROOT_SAPLING.get(), modLoc("block/spookroot_sapling"));
        this.crossModel(BlockRegistry.SPOOKY_SPOOKROOT_SAPLING.get(), modLoc("block/spooky_spookroot_sapling"));
        this.crossFlowerPotModel(BlockRegistry.POTTED_SPOOKY_SPOOKROOT_SAPLING.get(), modLoc("block/spooky_spookroot_sapling"));
        this.cubeInnerOverlayModel(quicksand, texture(quicksand, "_top"), blockTexture(quicksand), texture(quicksand, "_top"));
        this.cubeInnerOverlayModel(redQuicksand, texture(redQuicksand, "_top"), blockTexture(redQuicksand), texture(redQuicksand, "_top"));
        this.cubeMirroredNSModel(BlockRegistry.CALCITE_CHECKERED_TILES.get(), blockTexture(BlockRegistry.CALCITE_CHECKERED_TILES.get()));
        this.candyCaneModel(BlockRegistry.CANDY_CANE.get(), blockTexture(BlockRegistry.CANDY_CANE.get()));
        this.enchantedCandyCaneModel(BlockRegistry.ENCHANTED_CANDY_CANE.get(), blockTexture(BlockRegistry.CANDY_CANE.get()));
        this.dottedLineBlockModel(blueDotted, texture(blueDotted, "_off"), blockTexture(blueDotted), false);
        this.dottedLineBlockModel(redDotted, blockTexture(redDotted), texture(redDotted, "_off"), true);
        this.emptyModel(BlockRegistry.CLASSIC_CHECKPOINT_FLAG.get(), modLoc("item/" + name(BlockRegistry.CLASSIC_CHECKPOINT_FLAG.get())));
        this.emptyModel(BlockRegistry.COIN.get(), blockTexture(BlockRegistry.COIN.get()));
        this.emptyModel(BlockRegistry.STAR_COIN.get(), blockTexture(BlockRegistry.STAR_COIN.get()));
        this.goalPoleModel(BlockRegistry.CLASSIC_GOAL_POLE.get(), name(BlockRegistry.CLASSIC_GOAL_POLE.get()), blockTexture(BlockRegistry.CLASSIC_GOAL_POLE.get()));
        this.hedgeModel(BlockRegistry.HEDGE.get());
        this.hedgeModel(BlockRegistry.SNOWY_HEDGE.get());
        this.hedgeRoseModel(BlockRegistry.PINK_ROSE_HEDGE.get());
        this.hedgeRoseModel(BlockRegistry.RED_ROSE_HEDGE.get());
        this.hedgeRoseModel(BlockRegistry.WHITE_ROSE_HEDGE.get());
        this.horizontalModel(glow, texture(glow, "_front"), blockTexture(glow), blockTexture(glow));
        this.horizontalModel(splunkin, blockTexture(splunkin), mcLoc("block/" + pumpkin + "_side"), mcLoc("block/" + pumpkin + "_top"));
        this.ironSpikeModel(BlockRegistry.IRON_SPIKE.get(), blockTexture(BlockRegistry.IRON_SPIKE.get()));
        this.screwModel(BlockRegistry.DIAMOND_SCREW.get(), blockTexture(BlockRegistry.DIAMOND_SCREW.get()));
        this.screwModel(BlockRegistry.GOLD_SCREW.get(), blockTexture(BlockRegistry.GOLD_SCREW.get()));
        this.screwModel(BlockRegistry.IRON_SCREW.get(), blockTexture(BlockRegistry.IRON_SCREW.get()));
        this.screwModel(BlockRegistry.NETHERITE_SCREW.get(), blockTexture(BlockRegistry.NETHERITE_SCREW.get()));
        this.screwModel(BlockRegistry.COPPER_SCREW.get(), blockTexture(BlockRegistry.COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.EXPOSED_COPPER_SCREW.get(), blockTexture(BlockRegistry.EXPOSED_COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.WEATHERED_COPPER_SCREW.get(), blockTexture(BlockRegistry.WEATHERED_COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.OXIDIZED_COPPER_SCREW.get(), blockTexture(BlockRegistry.OXIDIZED_COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.WAXED_COPPER_SCREW.get(), blockTexture(BlockRegistry.COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.WAXED_EXPOSED_COPPER_SCREW.get(), blockTexture(BlockRegistry.EXPOSED_COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.WAXED_WEATHERED_COPPER_SCREW.get(), blockTexture(BlockRegistry.WEATHERED_COPPER_SCREW.get()));
        this.screwModel(BlockRegistry.WAXED_OXIDIZED_COPPER_SCREW.get(), blockTexture(BlockRegistry.OXIDIZED_COPPER_SCREW.get()));
        this.snowmanModel(BlockRegistry.SNOWMAN.get(), modLoc("block/large_snowball"));
        this.mushroomTrampolineModel(BlockRegistry.BLUE_ON_OFF_MUSHROOM_TRAMPOLINE_BLOCK.get(), false);
        this.mushroomTrampolineModel(BlockRegistry.RED_ON_OFF_MUSHROOM_TRAMPOLINE_BLOCK.get(), true);
        this.mushroomTrampolineModel(BlockRegistry.SCARLET_MUSHROOM_TRAMPOLINE_BLOCK.get());
        this.mushroomTrampolineModel(BlockRegistry.ORANGE_MUSHROOM_TRAMPOLINE_BLOCK.get());
        this.mushroomTrampolineModel(BlockRegistry.LIGHT_BLUE_MUSHROOM_TRAMPOLINE_BLOCK.get());
        this.mushroomTrampolineModel(BlockRegistry.PINK_MUSHROOM_TRAMPOLINE_BLOCK.get());
        this.onOffSwitchModel(BlockRegistry.ON_OFF_SWITCH.get(), modLoc("block/on_switch"), modLoc("block/on_switch_top"),
                modLoc("block/off_switch"), modLoc("block/off_switch_top"));
        this.pipeBubblesModel(BlockRegistry.PIPE_BUBBLES.get());
        this.pottedBloomflowerModel(BlockRegistry.POTTED_BLUE_BLOOMFLOWER.get(),
                modLoc("block/blue_bloomflower_back"), modLoc("block/blue_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_ORANGE_BLOOMFLOWER.get(),
                modLoc("block/orange_bloomflower_back"), modLoc("block/orange_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_PINK_BLOOMFLOWER.get(),
                modLoc("block/pink_bloomflower_back"), modLoc("block/pink_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_PURPLE_BLOOMFLOWER.get(),
                modLoc("block/purple_bloomflower_back"), modLoc("block/purple_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_RED_BLOOMFLOWER.get(),
                modLoc("block/red_bloomflower_back"), modLoc("block/red_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_WHITE_BLOOMFLOWER.get(),
                modLoc("block/white_bloomflower_back"), modLoc("block/white_bloomflower_front"));
        this.pottedBloomflowerModel(BlockRegistry.POTTED_YELLOW_BLOOMFLOWER.get(),
                modLoc("block/yellow_bloomflower_back"), modLoc("block/yellow_bloomflower_front"));
        this.pottedBlossomModel(BlockRegistry.POTTED_DANGO_BLOSSOM.get(), modLoc("block/potted_dango_blossom"),
                modLoc("block/potted_dango_blossom_leaves"));
        this.pottedHedgeModel(BlockRegistry.POTTED_HEDGE.get(), modLoc("block/potted_hedge"), null);
        this.pottedHedgeModel(BlockRegistry.POTTED_SNOWY_HEDGE.get(), modLoc("block/potted_snowy_hedge"), null);
        this.pottedHedgeModel(BlockRegistry.POTTED_PINK_ROSE_HEDGE.get(), modLoc("block/potted_hedge"), modLoc("block/potted_hedge_pink_rose"));
        this.pottedHedgeModel(BlockRegistry.POTTED_RED_ROSE_HEDGE.get(), modLoc("block/potted_hedge"), modLoc("block/potted_hedge_red_rose"));
        this.pottedHedgeModel(BlockRegistry.POTTED_WHITE_ROSE_HEDGE.get(), modLoc("block/potted_hedge"), modLoc("block/potted_hedge_white_rose"));
        this.pottedShrubroomModel(BlockRegistry.POTTED_SHRUBROOM.get());
        this.pottedTrampolineCapBlueModel(BlockRegistry.POTTED_BLUE_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get(), blockTexture(BlockRegistry.BLUE_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get()));
        this.pottedTrampolineCapRedModel(BlockRegistry.POTTED_RED_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get(), blockTexture(BlockRegistry.RED_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get()));
        this.spikePanelModel(BlockRegistry.SPIKE_PANEL.get(), blockTexture(BlockRegistry.SPIKE_PANEL.get()));
        this.shrubroomModel(BlockRegistry.SHRUBROOM.get());
        this.shroomgrassBlockModel(BlockRegistry.GRASSY_DEEP_FUNGAL_STONE.get(), 1, blockTexture(BlockRegistry.DEEP_FUNGAL_STONE.get()),
                modLoc("block/grassy_deep_fungal_stone_top"), "grassy_deep_fungal_stone", "grassy_deep_fungal_stone_overlay", "grassy_deep_fungal_stone_snowy");
        this.shroomgrassBlockModel(BlockRegistry.GRASSY_FORTSTONE.get(), 1, modLoc("block/fortstone_top"),
                modLoc("block/grassy_fortstone_top"), "grassy_fortstone", "grassy_fortstone_overlay", "grassy_fortstone_snowy");
        this.shroomgrassBlockModel(BlockRegistry.GRASSY_FUNGAL_STONE.get(), 1, blockTexture(BlockRegistry.FUNGAL_STONE.get()),
                modLoc("block/grassy_fungal_stone_top"), "grassy_fungal_stone", "grassy_fungal_stone_overlay", "grassy_fungal_stone_snowy");
        this.shroomgrassBlockModel(BlockRegistry.SHROOMGRASS_BLOCK.get(), 4, modLoc("block/shroomsoil_top"),
                modLoc("block/shroomgrass_block_top"), "shroomgrass_block", "shroomgrass_block_overlay", "shroomgrass_block_snowy");
        this.farmlandModel(BlockRegistry.SHROOMSOIL_FARMLAND.get(), modLoc("block/shroomsoil_farmland_side"),
                modLoc("block/shroomsoil_top"), modLoc("block/shroomsoil_farmland"),
                modLoc("block/shroomsoil_farmland_moist_side"), modLoc("block/shroomsoil_farmland_moist"));
        this.pathModel(BlockRegistry.SHROOMSOIL_PATH.get(), modLoc("block/shroomsoil_top"),
                modLoc("block/shroomsoil_path_side"), modLoc("block/shroomsoil_path"));
        this.splunkinOLanternModel(lantern, blockTexture(lantern), mcLoc("block/" + pumpkin + "_side"),
                mcLoc("block/" + pumpkin + "_top"), texture(lantern, "_cracked"), texture(lantern, "_cracked_side"), texture(lantern, "_cracked_top"));
        this.tallShroomgrassModel(BlockRegistry.TALL_SHROOMGRASS.get(), texture(BlockRegistry.TALL_SHROOMGRASS.get(), "_bottom"),
                texture(BlockRegistry.TALL_SHROOMGRASS.get(), "_top"));
        this.tintedCrossModel(BlockRegistry.SHORT_SHROOMGRASS.get(), blockTexture(BlockRegistry.SHORT_SHROOMGRASS.get()));
        this.tintedCrossModel(BlockRegistry.SHROOMGRASS.get(), blockTexture(BlockRegistry.SHROOMGRASS.get()));
        this.tintedCrossFlowerPotModel(BlockRegistry.POTTED_SHORT_SHROOMGRASS.get(), texture("potted_", BlockRegistry.SHORT_SHROOMGRASS.get()));
        this.tintedCrossFlowerPotModel(BlockRegistry.POTTED_SHROOMGRASS.get(), texture("potted_", BlockRegistry.SHROOMGRASS.get()));
        this.trampolineCapBlueModel(BlockRegistry.BLUE_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get(), blockTexture(BlockRegistry.BLUE_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get()));
        this.trampolineCapRedModel(BlockRegistry.RED_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get(), blockTexture(BlockRegistry.RED_ON_OFF_MUSHROOM_TRAMPOLINE_CAP.get()));
        this.cubeAllModel(BlockRegistry.WET_MUD.get(), blockTexture(BlockRegistry.WET_MUD.get()));
        this.dirtPathFarmlandModel(BlockRegistry.WET_MUD_FARMLAND.get(), modLoc("block/wet_mud"),
                modLoc("block/deep_wet_mud_side"), modLoc("block/wet_mud_farmland"));
        this.deepPathModel(BlockRegistry.DEEP_WET_MUD.get());
        this.waterSpoutModel(waterSpout, texture(waterSpout, "_flow"), texture(waterSpout, "_still"),
                texture(waterSpout, "_splash"));

        this.mushroomTrampolinePlantModel(BlockRegistry.BLUE_ON_OFF_MEGA_MUSHROOM_TRAMPOLINE.get(), false, true);
        this.mushroomTrampolinePlantModel(BlockRegistry.BLUE_ON_OFF_MUSHROOM_TRAMPOLINE.get(), false, false);
        this.mushroomTrampolinePlantModel(BlockRegistry.RED_ON_OFF_MEGA_MUSHROOM_TRAMPOLINE.get(), true, true);
        this.mushroomTrampolinePlantModel(BlockRegistry.RED_ON_OFF_MUSHROOM_TRAMPOLINE.get(), true, false);
        this.pottedMushroomTrampolinePlantModel(BlockRegistry.POTTED_BLUE_ON_OFF_MEGA_MUSHROOM_TRAMPOLINE.get(), false, true);
        this.pottedMushroomTrampolinePlantModel(BlockRegistry.POTTED_BLUE_ON_OFF_MUSHROOM_TRAMPOLINE.get(), false, false);
        this.pottedMushroomTrampolinePlantModel(BlockRegistry.POTTED_RED_ON_OFF_MEGA_MUSHROOM_TRAMPOLINE.get(), true, true);
        this.pottedMushroomTrampolinePlantModel(BlockRegistry.POTTED_RED_ON_OFF_MUSHROOM_TRAMPOLINE.get(), true, false);
        this.megaMushroomModels(BlockRegistry.BLUE_MEGA_MUSHROOM.get(),
                BlockRegistry.SCARLET_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.ORANGE_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.LIGHT_BLUE_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.PINK_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.GREEN_MEGA_MUSHROOM.get(),
                BlockRegistry.LIME_MEGA_MUSHROOM.get(),
                BlockRegistry.ORANGE_MEGA_MUSHROOM.get(),
                BlockRegistry.PURPLE_MEGA_MUSHROOM.get(),
                BlockRegistry.RED_MEGA_MUSHROOM.get(),
                BlockRegistry.YELLOW_MEGA_MUSHROOM.get());
        this.pottedMegaMushroomModels(BlockRegistry.POTTED_BLUE_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_SCARLET_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_ORANGE_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_LIGHT_BLUE_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_PINK_MEGA_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_GREEN_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_LIME_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_ORANGE_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_PURPLE_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_RED_MEGA_MUSHROOM.get(),
                BlockRegistry.POTTED_YELLOW_MEGA_MUSHROOM.get());
        this.pottedSuperMushroomModels(BlockRegistry.POTTED_BLUE_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_SCARLET_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_ORANGE_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_LIGHT_BLUE_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_PINK_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.POTTED_GREEN_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_LIME_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_ORANGE_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_PURPLE_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_RED_SUPER_MUSHROOM.get(),
                BlockRegistry.POTTED_YELLOW_SUPER_MUSHROOM.get());
        this.superMushroomCapModels(BlockRegistry.BLUE_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.GREEN_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.LIME_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.ORANGE_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.PURPLE_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.RED_SUPER_MUSHROOM_BLOCK.get(),
                BlockRegistry.YELLOW_SUPER_MUSHROOM_BLOCK.get());
        this.superMushroomModels(BlockRegistry.BLUE_SUPER_MUSHROOM.get(),
                BlockRegistry.SCARLET_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.ORANGE_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.LIGHT_BLUE_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.PINK_MUSHROOM_TRAMPOLINE.get(),
                BlockRegistry.GREEN_SUPER_MUSHROOM.get(),
                BlockRegistry.LIME_SUPER_MUSHROOM.get(),
                BlockRegistry.ORANGE_SUPER_MUSHROOM.get(),
                BlockRegistry.PURPLE_SUPER_MUSHROOM.get(),
                BlockRegistry.RED_SUPER_MUSHROOM.get(),
                BlockRegistry.YELLOW_SUPER_MUSHROOM.get());
        this.superMushroomStemModel(BlockRegistry.SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.BLUE_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.GREEN_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.ORANGE_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.PINK_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.PURPLE_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.RED_SUPER_MUSHROOM_STEM.get());
        this.superMushroomStemModel(BlockRegistry.YELLOW_SUPER_MUSHROOM_STEM.get());
        this.onOffMushroomStemModel(BlockRegistry.BLUE_ON_OFF_SUPER_MUSHROOM_STEM.get(), false);
        this.onOffMushroomStemModel(BlockRegistry.RED_ON_OFF_SUPER_MUSHROOM_STEM.get(), true);

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.CALCITE.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation texture = modLoc("block/" + blockName);

            this.cubeAllModel(entry.getValue().get(), texture);
        }

        this.genArrowSigns();
        this.genButtons();
        this.genDoors();
        this.genFenceGates();
        this.genFences();
        this.genHangingSigns();
        this.genInvisibleQuestionBlocks();
        this.genLogBridgeStairs();
        this.genLogBridges();
        this.genLogPlatforms();
        this.genLoopholes();
        this.genPedestals();
        this.genPressurePlates();
        this.genQuestionBlocks();
        this.genQuestionPanels();
        this.genSigns();
        this.genSimpleBlockWithItem();
        this.genSlabs();
        this.genSmashableBlocks();
        this.genStoneBridges();
        this.genStairs();
        this.genStorageBricks();
        this.genTrapdoors();
        this.genWalls();
        this.genWindowPanes();
        this.genWindows();

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.CHECKPOINT_FLAGS.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation texture = modLoc("item/" + blockName);

            this.emptyModel(entry.getValue().get(), texture);
        }

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.GOAL_POLES.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            String removeColorName = blockName.replace(entry.getKey() + "_", "");
            ResourceLocation texture = modLoc("block/" + removeColorName);

            this.goalPoleModel(entry.getValue().get(), removeColorName, texture);
        }

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.PIPE_JUNCTION.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation texture = modLoc("block/" + blockName);

            this.cubeAllModel(entry.getValue().get(), texture);
        }

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.PARKOUR_BLOCKS.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation texture = modLoc("block/" + blockName);

            this.cubeAllModel(entry.getValue().get(), texture);
        }

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.RHOMBUS_PARKOUR_BLOCKS.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation texture = modLoc("block/" + blockName);

            this.cubeAllModel(entry.getValue().get(), texture);
        }

        for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.WARP_PIPES.entrySet()) {
            String blockName = BuiltInRegistries.BLOCK.getKey(entry.getValue().get()).getPath();
            ResourceLocation entranceTexture = modLoc("block/" + blockName + "_entrance_side");
            ResourceLocation sideTexture = modLoc("block/" + blockName + "_side");
            ResourceLocation bottomTexture = modLoc("block/" + blockName + "_bottom");
            ResourceLocation topTexture = modLoc("block/" + blockName + "_top");
            ResourceLocation topClosedTexture = modLoc("block/" + blockName + "_top_closed");

            this.warpPipeModel(entry.getValue().get(), entranceTexture, bottomTexture, sideTexture, topTexture, topClosedTexture);
        }
    }

    private void genArrowSigns() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(family -> {
            Block arrowSign = family.getVariants().get(BlockFamilyExtended.Variant.ARROW_SIGN);
            Block hangingArrowSign = family.getVariants().get(BlockFamilyExtended.Variant.HANGING_ARROW_SIGN);
            Block wallArrowSign = family.getVariants().get(BlockFamilyExtended.Variant.WALL_ARROW_SIGN);

            if (arrowSign instanceof StandingArrowSignBlock standingSign
                    && wallArrowSign instanceof WallArrowSignBlock wallSign
                    && hangingArrowSign instanceof HangingArrowSignBlock hangingSign) {
                String signName = BuiltInRegistries.BLOCK.getKey(arrowSign).getPath();
                String baseName = signName.replace("_arrow_sign", "");
                ResourceLocation texture = modLoc("item/arrow_sign/" + signName);

                ModelFile hangingSignModel = models().sign(name(hangingSign), texture);
                ModelFile signModel = models().sign(name(standingSign), texture);
                ModelFile wallSignModel = models().sign(name(wallSign), texture);

                this.simpleBlock(hangingSign, new ConfiguredModel(hangingSignModel));
                this.simpleBlock(standingSign, new ConfiguredModel(signModel));
                this.simpleBlock(wallSign, new ConfiguredModel(wallSignModel));
            }

            Block largeArrowSign = family.getVariants().get(BlockFamilyExtended.Variant.LARGE_ARROW_SIGN);
            Block largeWallArrowSign = family.getVariants().get(BlockFamilyExtended.Variant.LARGE_WALL_ARROW_SIGN);

            if (largeArrowSign instanceof LargeStandingArrowSignBlock largeSign
                    && largeWallArrowSign instanceof LargeWallArrowSignBlock largeWallSign) {
                String signName = BuiltInRegistries.BLOCK.getKey(largeArrowSign).getPath();
                String baseName = signName.replace("large_", "").replace("_arrow_sign", "");
                ResourceLocation texture = modLoc("item/large_arrow_sign/" + signName);

                ModelFile largeSignModel = models().sign(name(largeSign), texture);
                ModelFile largeWallSignModel = models().sign(name(largeWallSign), texture);

                this.simpleBlock(largeSign, new ConfiguredModel(largeSignModel));
                this.simpleBlock(largeWallSign, new ConfiguredModel(largeWallSignModel));
            }
        });
    }

    private void genLogBridges() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant bridge = BlockFamilyExtended.Variant.BRIDGE;
            String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
            String removeBridgeName = blockName.replace("_bridge", "");

            ResourceLocation sideTexture = mcLoc("block/" + removeBridgeName);
            ResourceLocation topTexture = mcLoc("block/" + removeBridgeName + "_top");
            ResourceLocation ropeTexture = modLoc("block/bridge_rope");
            ResourceLocation ropeSideTexture = modLoc("block/bridge_rope_side");

            if (variant == bridge) {
                if (block == BlockFamilyRegistry.BAMBOO_BLOCK.get(bridge)
                        || block == BlockFamilyRegistry.STRIPPED_BAMBOO_BLOCK.get(bridge)) {
                    removeBridgeName = blockName.replace("_bridge", "_block");
                    sideTexture = mcLoc("block/" + removeBridgeName);
                    topTexture = mcLoc("block/" + removeBridgeName + "_top");
                    ResourceLocation sideBridgeTexture = modLoc("block/" + blockName + "_side");

                    this.bambooBridgeModel(block, sideTexture, topTexture, sideBridgeTexture, ropeTexture, ropeSideTexture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_LOG.get(bridge)
                        || block == BlockFamilyRegistry.STRIPPED_MUSHROOT_LOG.get(bridge)
                        || block == BlockFamilyRegistry.SPOOKROOT_LOG.get(bridge)
                        || block == BlockFamilyRegistry.STRIPPED_SPOOKROOT_LOG.get(bridge)) {
                    sideTexture = modLoc("block/" + removeBridgeName);
                    topTexture = modLoc("block/" + removeBridgeName + "_top");

                    this.logBridgeModel(block, sideTexture, topTexture, ropeTexture, ropeSideTexture);
                } else this.logBridgeModel(block, sideTexture, topTexture, ropeTexture, ropeSideTexture);
            }
        }));
    }

    private void genLogBridgeStairs() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant bridgeStairs = BlockFamilyExtended.Variant.BRIDGE_STAIRS;
            String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
            String removeBridgeName = blockName.replace("_bridge_stairs", "");

            ResourceLocation sideTexture = mcLoc("block/" + removeBridgeName);
            ResourceLocation topTexture = mcLoc("block/" + removeBridgeName + "_top");
            ResourceLocation ropeTexture = modLoc("block/bridge_rope");
            ResourceLocation ropeSideTexture = modLoc("block/bridge_rope_side");
            ResourceLocation ropeKnotTexture = modLoc("block/bridge_rope_knot");

            if (variant == bridgeStairs) {
                if (block == BlockFamilyRegistry.BAMBOO_BLOCK.get(bridgeStairs)
                        || block == BlockFamilyRegistry.STRIPPED_BAMBOO_BLOCK.get(bridgeStairs)) {
                    removeBridgeName = blockName.replace("_bridge_stairs", "_block");
                    String removeStairsName = blockName.replace("_stairs", "");
                    sideTexture = mcLoc("block/" + removeBridgeName);
                    topTexture = mcLoc("block/" + removeBridgeName + "_top");
                    ResourceLocation sideBridgeTexture = modLoc("block/" + removeStairsName + "_side");

                    this.bambooBridgeStairsModel(block, sideTexture, topTexture, sideBridgeTexture, ropeTexture, ropeSideTexture, ropeKnotTexture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_LOG.get(bridgeStairs)
                        || block == BlockFamilyRegistry.STRIPPED_MUSHROOT_LOG.get(bridgeStairs)
                        || block == BlockFamilyRegistry.SPOOKROOT_LOG.get(bridgeStairs)
                        || block == BlockFamilyRegistry.STRIPPED_SPOOKROOT_LOG.get(bridgeStairs)) {
                    removeBridgeName = blockName.replace("_bridge_stairs", "");
                    sideTexture = modLoc("block/" + removeBridgeName);
                    topTexture = modLoc("block/" + removeBridgeName + "_top");

                    this.bridgeStairsModel(block, sideTexture, topTexture, ropeTexture, ropeSideTexture, ropeKnotTexture);
                } else this.bridgeStairsModel(block, sideTexture, topTexture, ropeTexture, ropeSideTexture, ropeKnotTexture);
            }
        }));
    }

    private void genButtons() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant button = BlockFamilyExtended.Variant.BUTTON;

            if (variant == button && block instanceof ButtonBlock buttonBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeButtonName = blockName.replace("_button", "").replace("brick", "bricks");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.AMETHYST.get(button)) {
                    texture = mcLoc("block/" + removeButtonName + "_block");
                    this.buttonBlock(buttonBlock, texture);
                    this.itemModels().buttonInventory(blockName, texture);
                } else if (block == BlockFamilyRegistry.CALCITE.get(button)) {
                    texture = mcLoc("block/" + removeButtonName);
                    this.buttonBlock(buttonBlock, texture);
                    this.itemModels().buttonInventory(blockName, texture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_PLANKS.get(button)
                        || block == BlockFamilyRegistry.SPOOKROOT_PLANKS.get(button)) {
                    texture = modLoc("block/" + removeButtonName + "_planks");
                    this.buttonBlock(buttonBlock, texture);
                    this.itemModels().buttonInventory(blockName, texture);
                } else {
                    texture = modLoc("block/" + removeButtonName);
                    this.buttonBlock(buttonBlock, texture);
                    this.itemModels().buttonInventory(blockName, texture);
                }
            }
        }));
    }

    private void genDoors() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant door = BlockFamilyExtended.Variant.DOOR;

            if (variant == door && block instanceof DoorBlock doorBlock) {
                if (this.isBlockGenerated(door, block))
                    return;

                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation textureTop = modLoc("block/" + blockName + "_top");
                ResourceLocation textureBottom = modLoc("block/" + blockName + "_bottom");

                this.doorBlock(doorBlock, textureBottom, textureTop);
            }
        }));
    }

    private void genFences() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant fence = BlockFamilyExtended.Variant.FENCE;

            if (variant == fence && block instanceof FenceBlock fenceBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeFenceName = blockName.replace("_fence", "_planks");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.MUSHROOT_BOARDS.get(fence)
                        || block == BlockFamilyRegistry.SPOOKROOT_BOARDS.get(fence)) {
                    removeFenceName = blockName.replace("_fence", "s");
                    texture = modLoc("block/" + removeFenceName);
                    this.fenceBlock(fenceBlock, texture);
                    this.itemModels().fenceInventory(blockName, texture);
                } else {
                    texture = modLoc("block/" + removeFenceName);
                    this.fenceBlock(fenceBlock, texture);
                    this.itemModels().fenceInventory(blockName, texture);
                }
            }
        }));
    }

    private void genFenceGates() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant fenceGate = BlockFamilyExtended.Variant.FENCE_GATE;

            if (variant == fenceGate && block instanceof FenceGateBlock fenceGateBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeFenceGateName = blockName.replace("_fence_gate", "_planks");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.MUSHROOT_BOARDS.get(fenceGate)
                        || block == BlockFamilyRegistry.SPOOKROOT_BOARDS.get(fenceGate)) {
                    removeFenceGateName = blockName.replace("_fence_gate", "s");
                    texture = modLoc("block/" + removeFenceGateName);
                    this.fenceGateBlock(fenceGateBlock, texture);
                    this.itemModels().fenceGate(blockName, texture);
                } else {
                    texture = modLoc("block/" + removeFenceGateName);
                    this.fenceGateBlock(fenceGateBlock, texture);
                    this.itemModels().fenceGate(blockName, texture);
                }
            }
        }));
    }

    private void genHangingSigns() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(family -> {
            BlockFamilyExtended.Variant variant = BlockFamilyExtended.Variant.HANGING_SIGN;
            Block sign = family.getVariants().get(variant);
            Block wallSign = family.getVariants().get(BlockFamilyExtended.Variant.WALL_HANGING_SIGN);

            if (sign instanceof CeilingHangingSignBlock hangingSign
                    && wallSign instanceof WallHangingSignBlock wallHangingSign
                    && !this.isBlockGenerated(variant, sign)) {
                String signName = BuiltInRegistries.BLOCK.getKey(sign).getPath();
                String baseName = signName.replace("_hanging_sign", "");
                ResourceLocation texture = modLoc("block/stripped_" + baseName + "_log");

                this.hangingSignBlock(hangingSign, wallHangingSign, texture);
            }
        });
    }

    private void genInvisibleQuestionBlocks() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant questionBlock = BlockFamilyExtended.Variant.INVISIBLE_QUESTION_BLOCK;

            if (variant == questionBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation emptyTexture;
                ResourceLocation mainTexture;
                ResourceLocation sideTexture;
                ResourceLocation topTexture;
                ResourceLocation invisibleTexture;

                if (block == BlockFamilyRegistry.POLISHED_AMETHYST.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_DEEP_FUNGAL_STONE.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_FUNGAL_STONE.get(questionBlock)) {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    sideTexture = modLoc("block/" + removeInvisibleName + "_side");
                    topTexture = modLoc("block/" + removeInvisibleName + "_top");
                    emptyTexture = modLoc("block/empty_" + removeInvisibleName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockModel(block, removeInvisibleName, sideTexture, topTexture, emptyTexture, invisibleTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_CALCITE.get(questionBlock)) {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    sideTexture = modLoc("block/" + removeInvisibleName + "_side");
                    topTexture = modLoc("block/" + removeInvisibleName + "_top");
                    emptyTexture = modLoc("block/empty_" + removeInvisibleName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockModel(block, removeInvisibleName, sideTexture, topTexture, emptyTexture, invisibleTexture);
                } else if (block == BlockFamilyRegistry.CUT_RED_SANDSTONE.get(questionBlock)
                        || block == BlockFamilyRegistry.CUT_SANDSTONE.get(questionBlock)) {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    String removeQuestionBlockName = removeInvisibleName.replace("_question_block", "");
                    sideTexture = modLoc("block/" + removeInvisibleName + "_side");
                    topTexture = mcLoc("block/" + removeQuestionBlockName + "_top");
                    emptyTexture = modLoc("block/empty_" + removeInvisibleName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockSandstoneModel(block, removeInvisibleName, sideTexture, topTexture, emptyTexture, invisibleTexture);
                } else if (blockName.startsWith("invisible_waxed_")) {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    String removeWaxedName = removeInvisibleName.replace("waxed_", "");
                    mainTexture = modLoc("block/" + removeWaxedName);
                    emptyTexture = modLoc("block/empty_" + removeWaxedName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockModel(block, removeInvisibleName, mainTexture, emptyTexture, invisibleTexture);
                } else if (block == BlockFamilyRegistry.MUD_BRICKS.get(questionBlock)) {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    mainTexture = modLoc("block/" + removeInvisibleName);
                    emptyTexture = modLoc("block/empty_" + removeInvisibleName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockMirroredModel(block, removeInvisibleName, mainTexture, emptyTexture, invisibleTexture,
                            mainTexture.withSuffix("_mirrored"));
                } else {
                    String removeInvisibleName = blockName.replace("invisible_", "");
                    mainTexture = modLoc("block/" + removeInvisibleName);
                    emptyTexture = modLoc("block/empty_" + removeInvisibleName);
                    invisibleTexture = modLoc("block/invisible_question_block");

                    this.invisibleQuestionBlockModel(block, removeInvisibleName, mainTexture, emptyTexture, invisibleTexture);
                }
            }
        }));
    }

    private void genLogPlatforms() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant platform = BlockFamilyExtended.Variant.LOG_PLATFORM;
            String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
            String removePlatformName = blockName.replace("_platform", "");

            ResourceLocation logTexture = mcLoc("block/" + removePlatformName);
            ResourceLocation endTexture = mcLoc("block/" + removePlatformName + "_top");
            ResourceLocation topTexture = modLoc("block/" + blockName);

            if (variant == platform) {
                if (block == BlockFamilyRegistry.BAMBOO_BLOCK.get(platform)
                        || block == BlockFamilyRegistry.STRIPPED_BAMBOO_BLOCK.get(platform)) {
                    removePlatformName = blockName.replace("_platform", "_block");
                    logTexture = mcLoc("block/" + removePlatformName);
                    endTexture = mcLoc("block/" + removePlatformName + "_top");

                    this.logPlatformModel(block, logTexture, endTexture, topTexture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_LOG.get(platform)
                        || block == BlockFamilyRegistry.STRIPPED_MUSHROOT_LOG.get(platform)
                        || block == BlockFamilyRegistry.SPOOKROOT_LOG.get(platform)
                        || block == BlockFamilyRegistry.STRIPPED_SPOOKROOT_LOG.get(platform)) {
                    logTexture = modLoc("block/" + removePlatformName);
                    endTexture = modLoc("block/" + removePlatformName + "_top");

                    this.logPlatformModel(block, logTexture, endTexture, topTexture);
                } else this.logPlatformModel(block, logTexture, endTexture, topTexture);
            }
        }));
    }

    private void genLoopholes() {
        Set<Block> generatedLoopholes = new HashSet<>();
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            if (variant == BlockFamilyExtended.Variant.LOOPHOLE && generatedLoopholes.add(block)) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();

                if (blockName.equals("polished_fortstone_loophole")) {
                    this.loopholeModel(block, "template_polished_loophole", "template_polished_loophole", modLoc("block/" + blockName + "_front"),
                            modLoc("block/" + blockName + "_bottom"), modLoc("block/" + blockName + "_middle"),
                            modLoc("block/" + blockName + "_top"), modLoc("block/" + blockName + "_side"),
                            modLoc("block/polished_fortstone_top"), modLoc("block/polished_fortstone_bottom"));
                } else {
                    ResourceLocation baseBlock = BuiltInRegistries.BLOCK.getKey(blockFamily.getBaseBlock());
                    ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(baseBlock.getNamespace(),
                            "block/" + baseBlock.getPath().replace("waxed_", ""));
                    ResourceLocation topTexture = this.textureOrDefault(texture.withSuffix("_top"), texture);
                    ResourceLocation bottomTexture = this.textureOrDefault(texture.withSuffix("_bottom"), topTexture);

                    boolean mudBricks = blockFamily.getBaseBlock() == Blocks.MUD_BRICKS;
                    String template = mudBricks ? "template_loophole_north_west_mirrored" : "template_loophole";
                    String xTemplate = mudBricks ? "template_loophole_south_west_mirrored" : "template_loophole";

                    this.loopholeModel(block, template, xTemplate, texture, texture, texture, texture, texture, topTexture, bottomTexture);
                }
            }
        }));
    }

    private void genPedestals() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant pedestal = BlockFamilyExtended.Variant.PEDESTAL;

            if (variant == pedestal) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removePedestalName = blockName.replace("_pedestal", "s");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.DEEPSLATE_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.DEEPSLATE_TILES.get(pedestal)
                        || block == BlockFamilyRegistry.END_STONE_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.MOSSY_STONE_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.MUD_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.NETHER_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.PRISMARINE_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.QUARTZ_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.RED_NETHER_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.STONE_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.TUFF_BRICKS.get(pedestal)) {
                    texture = mcLoc("minecraft:block/" + removePedestalName);

                    if (block == BlockFamilyRegistry.MUD_BRICKS.get(pedestal))
                        this.pedestalModel(block, texture, "template_brick_pedestal_north_west_mirrored");
                    else this.pedestalModel(block, texture);
                } else if (block == BlockFamilyRegistry.DEEP_FUNGAL_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.FUNGAL_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.POLISHED_DEEP_FUNGAL_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.POLISHED_FUNGAL_BRICKS.get(pedestal)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE_BRICKS.get(pedestal)) {
                    texture = modLoc("block/" + removePedestalName);

                    this.largeBrickPedestalModel(block, texture);
                } else if (blockName.startsWith("waxed_")) {
                    String unWaxedName = blockName.replace("waxed_", "");
                    removePedestalName = unWaxedName.replace("_pedestal", "");
                    texture = mcLoc("minecraft:block/" + removePedestalName);

                    this.pedestalModel(block, texture);
                } else if (blockName.endsWith("_copper_pedestal") || blockName.endsWith("_block_pedestal")
                        || blockName.endsWith("_prismarine_pedestal")) {
                    String unWaxedName = blockName.replace("waxed_", "");
                    removePedestalName = unWaxedName.replace("_pedestal", "");
                    texture = mcLoc("minecraft:block/" + removePedestalName);

                    this.pedestalModel(block, texture);
                } else if (blockName.startsWith("blackstone_")) {
                    String blackstoneName = blockName.replace("blackstone_", "polished_blackstone_");
                    removePedestalName = blackstoneName.replace("_pedestal", "s");
                    texture = mcLoc("minecraft:block/" + removePedestalName);

                    this.pedestalModel(block, texture);
                } else {
                    texture = modLoc("block/" + removePedestalName);
                    this.pedestalModel(block, texture);
                }
            }
        }));
    }

    private void genPressurePlates() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant pressurePlate = BlockFamilyExtended.Variant.PRESSURE_PLATE;

            if (variant == pressurePlate && block instanceof PressurePlateBlock pressurePlateBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removePressurePlateName = blockName.replace("_pressure_plate", "")
                        .replace("brick", "bricks");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.AMETHYST.get(pressurePlate)) {
                    texture = mcLoc("block/" + removePressurePlateName + "_block");
                    this.pressurePlateBlock(pressurePlateBlock, texture);
                    this.itemModels().pressurePlate(blockName, texture);
                } else if (block == BlockFamilyRegistry.CALCITE.get(pressurePlate)) {
                    texture = mcLoc("block/" + removePressurePlateName);
                    this.pressurePlateBlock(pressurePlateBlock, texture);
                    this.itemModels().pressurePlate(blockName, texture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_PLANKS.get(pressurePlate)
                        || block == BlockFamilyRegistry.SPOOKROOT_PLANKS.get(pressurePlate)) {
                    texture = modLoc("block/" + removePressurePlateName + "_planks");
                    this.pressurePlateBlock(pressurePlateBlock, texture);
                    this.itemModels().pressurePlate(blockName, texture);
                } else {
                    texture = modLoc("block/" + removePressurePlateName);
                    this.pressurePlateBlock(pressurePlateBlock, texture);
                    this.itemModels().pressurePlate(blockName, texture);
                }
            }
        }));
    }

    private void genQuestionBlocks() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant questionBlock = BlockFamilyExtended.Variant.QUESTION_BLOCK;
            BlockFamilyExtended.Variant questionBlockTag = BlockFamilyExtended.Variant.QUESTION_BLOCK_TAG;

            if (variant == questionBlock || variant == questionBlockTag) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation emptyTexture;
                ResourceLocation mainTexture;
                ResourceLocation sideTexture;
                ResourceLocation topTexture;

                if (block == BlockFamilyRegistry.POLISHED_AMETHYST.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_DEEP_FUNGAL_STONE.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE.get(questionBlock)
                        || block == BlockFamilyRegistry.POLISHED_FUNGAL_STONE.get(questionBlock)) {
                    sideTexture = modLoc("block/" + blockName + "_side");
                    topTexture = modLoc("block/" + blockName + "_top");
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockModel(block, sideTexture, topTexture, emptyTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_CALCITE.get(questionBlockTag)) {
                    sideTexture = modLoc("block/" + blockName + "_side");
                    topTexture = modLoc("block/" + blockName + "_top");
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockModel(block, sideTexture, topTexture, emptyTexture);
                } else if (block == BlockFamilyRegistry.PRISMARINE_BRICKS.get(questionBlock)) {
                    sideTexture = modLoc("block/" + blockName);
                    topTexture = modLoc("block/" + blockName + "_top");
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockModel(block, sideTexture, topTexture, emptyTexture);
                } else if (block == BlockFamilyRegistry.CUT_RED_SANDSTONE.get(questionBlock)
                        || block == BlockFamilyRegistry.CUT_SANDSTONE.get(questionBlock)) {
                    String removeQuestionBlockName = blockName.replace("_question_block", "");

                    sideTexture = modLoc("block/" + blockName + "_side");
                    topTexture = mcLoc("block/" + removeQuestionBlockName + "_top");
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockSandstoneModel(block, sideTexture, topTexture, emptyTexture);
                } else if (blockName.startsWith("waxed_")) {
                    String unWaxedName = blockName.replace("waxed_", "");
                    mainTexture = modLoc("block/" + unWaxedName);
                    emptyTexture = modLoc("block/empty_" + unWaxedName);

                    this.questionBlockModel(block, mainTexture, emptyTexture);
                } else if (block == BlockFamilyRegistry.MUD_BRICKS.get(questionBlock)) {
                    mainTexture = modLoc("block/" + blockName);
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockMirroredModel(block, mainTexture, emptyTexture, mainTexture.withSuffix("_mirrored"));
                } else {
                    mainTexture = modLoc("block/" + blockName);
                    emptyTexture = modLoc("block/empty_" + blockName);

                    this.questionBlockModel(block, mainTexture, emptyTexture);
                }
            }
        }));
    }

    private void genQuestionPanels() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant questionPanel = BlockFamilyExtended.Variant.QUESTION_PANEL;

            if (variant == questionPanel) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation bottomTexture = modLoc("block/" + blockName + "_bottom");
                ResourceLocation offTexture = modLoc("block/" + blockName + "_off");
                ResourceLocation topTexture = modLoc("block/" + blockName);

                this.questionPanelModel(block, bottomTexture, topTexture, offTexture);
            }
        }));
    }

    private void genSigns() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(family -> {
            Block sign = family.getVariants().get(BlockFamilyExtended.Variant.SIGN);
            Block wallSign = family.getVariants().get(BlockFamilyExtended.Variant.WALL_SIGN);

            if (sign instanceof StandingSignBlock standingSign
                    && wallSign instanceof WallSignBlock wallSignBlock) {
                String signName = BuiltInRegistries.BLOCK.getKey(sign).getPath();
                String baseName = signName.replace("_sign", "");
                ResourceLocation texture = modLoc("block/" + baseName + "_planks");

                this.signBlock(standingSign, wallSignBlock, texture);
            }
        });
    }

    private static final Set<BlockFamilyExtended.Variant> SIMPLE_BLOCK_VARIANTS = EnumSet.of(
            BlockFamilyExtended.Variant.BRICKS,
            BlockFamilyExtended.Variant.CHISELED,
            BlockFamilyExtended.Variant.COBBLE,
            BlockFamilyExtended.Variant.CRACKED,
            BlockFamilyExtended.Variant.HARD_BLOCK,
            BlockFamilyExtended.Variant.HUGE,
            BlockFamilyExtended.Variant.POLISHED,
            BlockFamilyExtended.Variant.TILES
    );

    private void genSimpleBlockWithItem() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(family -> family.getVariants().forEach((variant, block) -> {
            if (!SIMPLE_BLOCK_VARIANTS.contains(variant) || this.isBlockGenerated(variant, block))
                return;

            String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
            ResourceLocation mainTexture = modLoc("block/" + blockName);

            if (blockName.startsWith("chiseled_deep_fungal_bricks")
                    || blockName.startsWith("chiseled_fungal_bricks")
                    || blockName.startsWith("chiseled_polished_deep_fungal_bricks")
                    || blockName.startsWith("chiseled_polished_fungal_bricks")) {
                ResourceLocation topTexture = modLoc("block/" + blockName + "_top");
                this.cubeBottomTopModel(block, topTexture, mainTexture, topTexture);
            } else if (blockName.equals("polished_fortstone")) {
                this.cubeBottomTopModel(block, modLoc("block/" + blockName + "_bottom"), mainTexture, modLoc("block/" + blockName + "_top"));
            } else this.cubeAllModel(block, mainTexture);
        }));
    }

    private void genSlabs() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant slab = BlockFamilyExtended.Variant.SLAB;

            if (variant == slab && block instanceof SlabBlock slabBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeSlabName = blockName.replace("_slab", "")
                        .replace("board", "boards")
                        .replace("brick", "bricks")
                        .replace("panel", "panels")
                        .replace("tile", "tiles");
                ResourceLocation texture;
                ResourceLocation topTexture;

                if (block == BlockFamilyRegistry.AMETHYST.get(slab)) {
                    texture = mcLoc("block/" + removeSlabName + "_block");
                    this.slabBlock(slabBlock, texture, texture);
                    this.itemModels().slab(blockName, texture, texture, texture);
                } else if (block == BlockFamilyRegistry.CALCITE.get(slab)) {
                    texture = mcLoc("block/" + removeSlabName );
                    this.slabBlock(slabBlock, texture, texture);
                    this.itemModels().slab(blockName, texture, texture, texture);
                } else if (block == BlockFamilyRegistry.CALCITE_CHECKERED_TILES.get(slab)) {
                    texture = modLoc("block/" + removeSlabName );
                    this.slabMirroredNSModel(slabBlock, texture);
                } else if (block == BlockFamilyRegistry.DEEP_FUNGAL_STONE.get(slab)
                        || block == BlockFamilyRegistry.ROCKY_DEEP_FUNGAL_STONE.get(slab)
                        || block == BlockFamilyRegistry.FUNGAL_STONE.get(slab)
                        || block == BlockFamilyRegistry.ROCKY_FUNGAL_STONE.get(slab)) {
                    texture = modLoc("block/" + removeSlabName);
                    topTexture = modLoc("block/" + removeSlabName + "_top");
                    this.slabDoubleBlock(slabBlock, texture, topTexture, topTexture);
                    this.itemModels().slab(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.HARD_DEEP_FUNGAL_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_FORTSTONE_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_FUNGAL_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_MUSHROOT_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_SPOOKROOT_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_OAK_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_SPRUCE_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_BIRCH_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_JUNGLE_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_ACACIA_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_DARK_OAK_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_MANGROVE_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_CHERRY_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_BAMBOO_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_CRIMSON_BLOCK.get(slab)
                        || block == BlockFamilyRegistry.HARD_WARPED_BLOCK.get(slab)) {
                    texture = modLoc("block/" + blockName);
                    topTexture = modLoc("block/" + removeSlabName + "_block");
                    this.slabDoubleBlock(slabBlock, texture, topTexture, topTexture);
                    this.itemModels().slab(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_AMETHYST.get(slab)
                        || BlockRegistry.POLISHED_CALCITE_SLABS.values().stream().anyMatch(polishedSlab -> polishedSlab.get() == block)
                        || block == BlockFamilyRegistry.POLISHED_DEEP_FUNGAL_STONE.get(slab)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE_BRICKS.get(slab)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE_TILES.get(slab)
                        || block == BlockFamilyRegistry.POLISHED_FUNGAL_STONE.get(slab)) {
                    texture = modLoc("block/" + blockName);
                    topTexture = modLoc("block/" + removeSlabName);
                    this.slabDoubleBlock(slabBlock, texture, topTexture, topTexture);
                    this.itemModels().slab(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.FORTSTONE.get(slab)
                        || block == BlockFamilyRegistry.ROCKY_FORTSTONE.get(slab)) {
                    texture = modLoc("block/" + blockName);
                    topTexture = modLoc("block/" + removeSlabName + "_top");
                    this.slabDoubleBlock(slabBlock, texture, topTexture, topTexture);
                    this.itemModels().slab(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_FORTSTONE.get(slab)) {
                    texture = modLoc("block/" + blockName);
                    ResourceLocation bottomTexture = modLoc("block/" + removeSlabName + "_bottom");
                    topTexture = modLoc("block/" + removeSlabName + "_top");
                    this.slabDoubleBlock(slabBlock, texture, bottomTexture, topTexture);
                    this.itemModels().slab(blockName, texture, bottomTexture, topTexture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_PLANKS.get(slab)
                        || block == BlockFamilyRegistry.SPOOKROOT_PLANKS.get(slab)) {
                    texture = modLoc("block/" + removeSlabName + "_planks");
                    this.slabBlock(slabBlock, texture, texture);
                    this.itemModels().slab(blockName, texture, texture, texture);
                } else {
                    texture = modLoc("block/" + removeSlabName);
                    this.slabBlock(slabBlock, texture, texture);
                    this.itemModels().slab(blockName, texture, texture, texture);
                }
            }
        }));
    }

    private void genSmashableBlocks() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant smashableBlock = BlockFamilyExtended.Variant.SMASHABLE_BLOCKS;

            if (variant == smashableBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeSmashableName = blockName.replace("smashable_", "");
                ResourceLocation mainTexture;
                ResourceLocation overlayTexture;

                if (block == BlockFamilyRegistry.AMETHYST_BRICKS.get(smashableBlock)
                        || block == BlockFamilyRegistry.DEEP_FUNGAL_BRICKS.get(smashableBlock)
                        || block == BlockFamilyRegistry.FUNGAL_BRICKS.get(smashableBlock)
                        || block == BlockFamilyRegistry.POLISHED_DEEP_FUNGAL_BRICKS.get(smashableBlock)
                        || block == BlockFamilyRegistry.POLISHED_FUNGAL_BRICKS.get(smashableBlock)) {
                    mainTexture = modLoc("block/" + removeSmashableName);
                    overlayTexture = modLoc("block/" + blockName + "_overlay");

                    this.cubeOverlayModel(block, mainTexture, overlayTexture);
                } else if (removeSmashableName.startsWith("waxed_")) {
                    String unWaxedName = blockName.replace("waxed_", "");
                    removeSmashableName = unWaxedName.replace("smashable_", "");
                    mainTexture = mcLoc("minecraft:block/" + removeSmashableName);
                    overlayTexture = modLoc("block/" + unWaxedName + "_overlay");

                    this.cubeOverlayModel(block, mainTexture, overlayTexture);
                } else if (removeSmashableName.startsWith("blackstone_")) {
                    String crackedBlockName = removeSmashableName.replace("blackstone_", "cracked_polished_blackstone_");
                    mainTexture = mcLoc("minecraft:block/" + crackedBlockName);

                    this.cubeAllModel(block, mainTexture);
                } else if (removeSmashableName.startsWith("deepslate_tiles")) {
                    String crackedBlockName = removeSmashableName.replace("deepslate_tiles", "cracked_deepslate_tiles");
                    mainTexture = mcLoc("minecraft:block/" + crackedBlockName);

                    this.cubeAllModel(block, mainTexture);
                } else if (removeSmashableName.startsWith("nether_")) {
                    String crackedBlockName = removeSmashableName.replace("nether_", "cracked_nether_");
                    mainTexture = mcLoc("minecraft:block/" + crackedBlockName);

                    this.cubeAllModel(block, mainTexture);
                } else if (removeSmashableName.startsWith("stone_")) {
                    String crackedBlockName = removeSmashableName.replace("stone_", "cracked_stone_");
                    mainTexture = mcLoc("minecraft:block/" + crackedBlockName);

                    this.cubeAllModel(block, mainTexture);
                } else {
                    mainTexture = mcLoc("minecraft:block/" + removeSmashableName);
                    overlayTexture = modLoc("block/" + blockName + "_overlay");

                    if (block == BlockFamilyRegistry.MUD_BRICKS.get(smashableBlock))
                        this.cubeOverlayModel(block, mainTexture, overlayTexture, "cube_all_overlay_north_west_mirrored");
                    else this.cubeOverlayModel(block, mainTexture, overlayTexture);
                }
            }
        }));
    }

    private void genStairs() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant stairs = BlockFamilyExtended.Variant.STAIRS;

            if (variant == stairs && block instanceof StairBlock stairBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeStairName = blockName.replace("_stairs", "")
                        .replace("board", "boards")
                        .replace("brick", "bricks")
                        .replace("panel", "panels")
                        .replace("tile", "tiles");
                ResourceLocation texture;
                ResourceLocation topTexture;

                if (block == BlockFamilyRegistry.AMETHYST.get(stairs)) {
                    texture = mcLoc("block/" + removeStairName + "_block");
                    this.stairsBlock(stairBlock, removeStairName, texture);
                    this.itemModels().stairs(blockName, texture, texture, texture);
                } else if (block == BlockFamilyRegistry.CALCITE.get(stairs)) {
                    texture = mcLoc("block/" + removeStairName);
                    this.stairsBlock(stairBlock, removeStairName, texture);
                    this.itemModels().stairs(blockName, texture, texture, texture);
                } else if (block == BlockFamilyRegistry.CALCITE_CHECKERED_TILES.get(stairs)) {
                    texture = modLoc("block/" + removeStairName);
                    this.stairsMirroredNSModel(stairBlock, texture);
                } else if (block == BlockFamilyRegistry.DEEP_FUNGAL_STONE.get(stairs)
                        || block == BlockFamilyRegistry.ROCKY_DEEP_FUNGAL_STONE.get(stairs)
                        || block == BlockFamilyRegistry.FORTSTONE.get(stairs)
                        || block == BlockFamilyRegistry.FUNGAL_STONE.get(stairs)
                        || block == BlockFamilyRegistry.ROCKY_FUNGAL_STONE.get(stairs)
                        || block == BlockFamilyRegistry.ROCKY_FORTSTONE.get(stairs)) {
                    texture = modLoc("block/" + removeStairName);
                    topTexture = modLoc("block/" + removeStairName + "_top");
                    this.stairsBlock(stairBlock, texture, topTexture, topTexture);
                    this.itemModels().stairs(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_FORTSTONE.get(stairs)) {
                    texture = modLoc("block/" + blockName.replace("_stairs", "_slab"));
                    ResourceLocation bottomTexture = modLoc("block/" + removeStairName + "_bottom");
                    topTexture = modLoc("block/" + removeStairName + "_top");
                    this.stairsBottomTopBlock(stairBlock, texture, bottomTexture, topTexture);
                    this.itemModels().stairs(blockName, texture, bottomTexture, topTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_FORTSTONE_BRICKS.get(stairs)
                        || block == BlockFamilyRegistry.POLISHED_FORTSTONE_TILES.get(stairs)) {
                    texture = modLoc("block/" + blockName.replace("_stairs", "_slab"));
                    topTexture = modLoc("block/" + removeStairName);
                    this.stairsBlock(stairBlock, texture, topTexture, topTexture);
                    this.itemModels().stairs(blockName, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.HARD_DEEP_FUNGAL_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_FORTSTONE_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_FUNGAL_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_MUSHROOT_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_SPOOKROOT_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_OAK_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_SPRUCE_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_BIRCH_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_JUNGLE_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_ACACIA_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_DARK_OAK_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_MANGROVE_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_CHERRY_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_BAMBOO_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_CRIMSON_BLOCK.get(stairs)
                        || block == BlockFamilyRegistry.HARD_WARPED_BLOCK.get(stairs)) {
                    texture = modLoc("block/" + removeStairName + "_block");
                    this.stairsBlock(stairBlock, removeStairName, texture);
                    this.itemModels().stairs(blockName, texture, texture, texture);
                } else if (block == BlockFamilyRegistry.MUSHROOT_PLANKS.get(stairs)
                        || block == BlockFamilyRegistry.SPOOKROOT_PLANKS.get(stairs)) {
                    texture = modLoc("block/" + removeStairName + "_planks");
                    this.stairsBlock(stairBlock, removeStairName, texture);
                    this.itemModels().stairs(blockName, texture, texture, texture);
                } else {
                    texture = modLoc("block/" + removeStairName);
                    this.stairsBlock(stairBlock, removeStairName, texture);
                    this.itemModels().stairs(blockName, texture, texture, texture);
                }
            }
        }));
    }

    private void genStoneBridges() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant stoneBridge = BlockFamilyExtended.Variant.STONE_BRIDGE;

            if (variant == stoneBridge && !this.isBlockGenerated(variant, block)) {
                String textureName = BuiltInRegistries.BLOCK.getKey(block).getPath().replace("waxed_", "");
                ResourceLocation frontTexture = modLoc("block/" + textureName);

                this.stoneBridgeModel(block, frontTexture, modLoc("block/" + textureName + "_side"),
                        modLoc("block/" + textureName + "_top"), modLoc("block/" + textureName + "_bottom"));
            }
        }));
    }

    private void genStorageBricks() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant storageBrick = BlockFamilyExtended.Variant.STORAGE_BRICKS;

            if (variant == storageBrick) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeStorageName = blockName.replace("storage_", "");
                String questionBlockName = removeStorageName
                        .replace("block", "question_block")
                        .replace("sandstone_bricks", "sandstone_question_block")
                        .replace("bricks", "question_bricks")
                        .replace("cut_copper", "copper_question_block")
                        .replace("dark_prismarine", "dark_prismarine_question_block")
                        .replace("tiles", "question_tiles");
                ResourceLocation mainTexture;
                ResourceLocation emptyTexture;
                ResourceLocation topTexture;

                if (block == BlockFamilyRegistry.BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.CUT_COPPER.get(storageBrick)
                        || block == BlockFamilyRegistry.DARK_PRISMARINE.get(storageBrick)
                        || block == BlockFamilyRegistry.DEEPSLATE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.DEEPSLATE_TILES.get(storageBrick)
                        || block == BlockFamilyRegistry.END_STONE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.EXPOSED_CUT_COPPER.get(storageBrick)
                        || block == BlockFamilyRegistry.MOSSY_STONE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.MUD_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.NETHER_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.OXIDIZED_CUT_COPPER.get(storageBrick)
                        || block == BlockFamilyRegistry.PRISMARINE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.PURPUR_BLOCK.get(storageBrick)
                        || block == BlockFamilyRegistry.QUARTZ_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.RED_NETHER_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.STONE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.TUFF_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.WEATHERED_CUT_COPPER.get(storageBrick)) {
                    mainTexture = mcLoc("minecraft:block/" + removeStorageName);
                    emptyTexture = modLoc("block/empty_" + questionBlockName);

                    this.storageBrickModel(block, mainTexture, emptyTexture,
                            block == BlockFamilyRegistry.MUD_BRICKS.get(storageBrick));
                } else if (block == BlockFamilyRegistry.RED_SANDSTONE_BRICKS.get(storageBrick)
                        || block == BlockFamilyRegistry.SANDSTONE_BRICKS.get(storageBrick)) {
                    String removeBricksName = removeStorageName.replace("_bricks", "");
                    questionBlockName = removeStorageName
                            .replace("bricks", "question_block");

                    mainTexture = modLoc("block/" + removeStorageName);
                    emptyTexture = modLoc("block/empty_" + questionBlockName);
                    topTexture = mcLoc("block/" + removeBricksName + "_top");

                    this.storageBrickSandstoneModel(block, mainTexture, topTexture, emptyTexture);
                } else if (removeStorageName.startsWith("waxed_")) {
                    String unWaxedName = blockName.replace("waxed_", "");
                    removeStorageName = unWaxedName.replace("storage_", "");
                    questionBlockName = removeStorageName
                            .replace("cut_copper", "copper_question_block");
                    mainTexture = mcLoc("minecraft:block/" + removeStorageName);
                    emptyTexture = modLoc("block/empty_" + questionBlockName);

                    this.storageBrickModel(block, mainTexture, emptyTexture);
                } else if (questionBlockName.startsWith("blackstone_")) {
                    String crackedBlockName = removeStorageName.replace("blackstone_", "polished_blackstone_");
                    mainTexture = mcLoc("minecraft:block/" + crackedBlockName);
                    emptyTexture = modLoc("block/empty_" + questionBlockName);

                    this.storageBrickModel(block, mainTexture, emptyTexture);
                } else if (questionBlockName.contains("calcite_")) {
                    String emptyName = blockName.replace("storage_", "polished_")
                            .replace("_bricks", "");
                    mainTexture = modLoc("block/" + removeStorageName);
                    emptyTexture = modLoc("block/" + emptyName);

                    this.storageBrickModel(block, mainTexture, emptyTexture);
                } else {
                    questionBlockName = removeStorageName
                            .replace("bricks", "question_block")
                            .replace("tiles", "question_block");
                    if (questionBlockName.contains("polished_"))
                        questionBlockName = removeStorageName
                                .replace("bricks", "question_block")
                                .replace("tiles", "question_block")
                                .replace("polished_", "");
                    mainTexture = modLoc("block/" + removeStorageName);
                    emptyTexture = modLoc("block/empty_" + questionBlockName);

                    this.storageBrickModel(block, mainTexture, emptyTexture);
                }
            }
        }));
    }

    private void genTrapdoors() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant trapdoor = BlockFamilyExtended.Variant.TRAPDOOR;

            if (variant == trapdoor && block instanceof TrapDoorBlock trapdoorBlock) {
                if (this.isBlockGenerated(variant, block))
                    return;

                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation texture = modLoc("block/" + blockName);

                if (block == BlockFamilyRegistry.MUSHROOT_PLANKS.get(trapdoor)
                        || block == BlockFamilyRegistry.SPOOKROOT_PLANKS.get(trapdoor)) {
                    this.trapdoorBlockWithRenderType(trapdoorBlock, texture, true, "cutout_mipped");
                } else {
                    this.trapdoorBlock(trapdoorBlock, texture, true);
                }
                this.itemModels().trapdoorOrientableBottom(blockName, texture);
            }
        }));
    }

    private void genWalls() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant wall = BlockFamilyExtended.Variant.WALL;

            if (variant == wall && block instanceof WallBlock wallBlock) {
                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeWallName = blockName.replace("_wall", "")
                        .replace("board", "boards")
                        .replace("brick", "bricks")
                        .replace("panel", "panels")
                        .replace("tile", "tiles");
                ResourceLocation texture;

                if (block == BlockFamilyRegistry.AMETHYST.get(wall)) {
                    texture = mcLoc("block/" + removeWallName + "_block");
                    this.wallBlock(wallBlock, removeWallName, texture);
                    this.itemModels().wallInventory(blockName, texture);
                } else if (block == BlockFamilyRegistry.CALCITE.get(wall)) {
                    texture = mcLoc("block/" + removeWallName);
                    this.wallBlock(wallBlock, removeWallName, texture);
                    this.itemModels().wallInventory(blockName, texture);
                } else if (block == BlockFamilyRegistry.CALCITE_CHECKERED_TILES.get(wall)) {
                    texture = modLoc("block/" + removeWallName);
                    this.wallMirroredNSModel(wallBlock, texture);
                } else if (block == BlockFamilyRegistry.DEEP_FUNGAL_STONE.get(wall)
                        || block == BlockFamilyRegistry.FORTSTONE.get(wall)
                        || block == BlockFamilyRegistry.FUNGAL_STONE.get(wall)
                        || block == BlockFamilyRegistry.ROCKY_DEEP_FUNGAL_STONE.get(wall)
                        || block == BlockFamilyRegistry.ROCKY_FORTSTONE.get(wall)
                        || block == BlockFamilyRegistry.ROCKY_FUNGAL_STONE.get(wall)) {
                    texture = modLoc("block/" + removeWallName);
                    ResourceLocation topTexture = modLoc("block/" + removeWallName + "_top");
                    this.wallBottomTopModel(wallBlock, texture, topTexture, topTexture);
                } else if (block == BlockFamilyRegistry.POLISHED_FORTSTONE.get(wall)) {
                    texture = modLoc("block/" + removeWallName);
                    this.wallBottomTopModel(wallBlock, texture, modLoc("block/" + removeWallName + "_bottom"),
                            modLoc("block/" + removeWallName + "_top"));
                } else if (block == BlockFamilyRegistry.HARD_DEEP_FUNGAL_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_FORTSTONE_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_FUNGAL_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_MUSHROOT_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_SPOOKROOT_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_OAK_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_SPRUCE_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_BIRCH_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_JUNGLE_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_ACACIA_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_DARK_OAK_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_MANGROVE_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_CHERRY_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_BAMBOO_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_CRIMSON_BLOCK.get(wall)
                        || block == BlockFamilyRegistry.HARD_WARPED_BLOCK.get(wall)) {
                    texture = modLoc("block/" + removeWallName + "_block");
                    this.wallBlock(wallBlock, removeWallName, texture);
                    this.itemModels().wallInventory(blockName, texture);
                } else {
                    texture = modLoc("block/" + removeWallName);
                    this.wallBlock(wallBlock, removeWallName, texture);
                    this.itemModels().wallInventory(blockName, texture);
                }
            }
        }));
    }

    private void genWindows() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant window = BlockFamilyExtended.Variant.WINDOW;

            if (variant == window && block instanceof TransparentBlock transparentBlock) {
                if (this.isBlockGenerated(variant, block))
                    return;

                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                ResourceLocation texture = modLoc("block/" + blockName);

                this.cubeAllCutoutModel(transparentBlock, texture);
                this.itemModels().cubeAll(blockName, texture);
            }
        }));
    }

    private void genWindowPanes() {
        BlockFamilyRegistry.getAllExtendedFamilies().forEach(blockFamily -> blockFamily.getVariants().forEach((variant, block) -> {
            BlockFamilyExtended.Variant windowPane = BlockFamilyExtended.Variant.WINDOW_PANE;

            if (variant == windowPane && block instanceof IronBarsBlock paneBlock) {
                if (this.isBlockGenerated(variant, block))
                    return;

                String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();
                String removeName = blockName.replace("_pane", "");
                ResourceLocation texture = modLoc("block/" + removeName);
                ResourceLocation textureTop = modLoc("block/" + blockName + "_top");

                this.paneBlockWithRenderType(paneBlock, texture, textureTop, "cutout_mipped");
            }
        }));
    }

    private void blockSpawnerBlockModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                        ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = this.models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_bottom_top_inner_faces"))
                .texture("bottom", bottomTexture).texture("side", sideTexture)
                .texture("top", topTexture).renderType("cutout_mipped");
        ModelFile modelInvisible = models()
                .withExistingParent("invisible_" + modelName, mcLoc("block/cube_all"))
                .texture("all", modLoc("block/empty")).renderType("cutout_mipped");
        ModelFile modelDisguised = this.models()
                .getBuilder("disguised_" + modelName)
                .parent(this.models().getExistingFile(mcLoc("block/cube_all")))
                .texture("all", modLoc("block/empty")).renderType("cutout_mipped")
                .customLoader((builder, helper) -> new CustomLoaderBuilder<>(
                        ResourceLocation.fromNamespaceAndPath("marioverse", "disguised_block"),
                        builder, helper, false) {
                    @NotNull
                    @Override
                    public JsonObject toJson(JsonObject json) {
                        return super.toJson(json);
                    }
                }).end();

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(BlockStatePropertyRegistry.DISGUISED, false)
                .with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(BlockStatePropertyRegistry.DISGUISED, true)
                .with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(modelDisguised));
        variantBuilder.partialState().with(BlockStatePropertyRegistry.DISGUISED, false)
                .with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelInvisible));
        variantBuilder.partialState().with(BlockStatePropertyRegistry.DISGUISED, true)
                .with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelDisguised));

        this.simpleBlockItem(block, model);
    }

    private void blossomModel(Block block, ResourceLocation blossomTexture, ResourceLocation leavesTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_blossom"))
                .texture("blossom", blossomTexture).texture("leaves", leavesTexture);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().addModels(new ConfiguredModel(model));

        this.simpleBlockItem(block, model);
    }

    private void bambooBridgeModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation sideBridgeTexture,
                                   ResourceLocation ropeTexture, ResourceLocation ropeSideTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        Map<String, ModelFile> bridgeModels = new HashMap<>();

        for (String half : new String[]{"", "_top"}) {
            for (ConnectionBlockStates negative : ConnectionBlockStates.values()) {
                for (ConnectionBlockStates positive : ConnectionBlockStates.values()) {
                    String suffix = half + this.ropeSuffix("negative", negative, "positive", positive);
                    bridgeModels.put(suffix, models()
                            .withExistingParent(modelName + suffix, modLoc("block/template_bamboo_bridge" + suffix))
                            .texture("side", sideTexture).texture("top", topTexture).texture("bridge_side", sideBridgeTexture)
                            .texture("rope", ropeTexture).texture("rope_side", ropeSideTexture));
                }
            }
        }

        this.simpleBlockItem(block, bridgeModels.get(""));
        this.logBridgeBlockState(block, bridgeModels);
    }

    private void stoneBridgeModel(Block block, ResourceLocation frontTexture, ResourceLocation sideTexture,
                                  ResourceLocation topTexture, ResourceLocation bottomTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile modelBottom = models()
                .withExistingParent(modelName, modLoc("block/template_stone_bridge"))
                .texture("front", frontTexture).texture("side", sideTexture)
                .texture("top", topTexture).texture("bottom", bottomTexture);
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", modLoc("block/template_stone_bridge_top"))
                .texture("front", frontTexture).texture("side", sideTexture)
                .texture("top", topTexture).texture("bottom", bottomTexture);

        this.simpleBlockItem(block, modelBottom);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction.Axis axis = state.getValue(BridgeBlock.AXIS);
            HalfBlockStates half = state.getValue(BridgeBlock.HALF);
            ModelFile model = (half == HalfBlockStates.TOP ? modelTop : modelBottom);

            int yRot = (axis == Direction.Axis.X ? 90 : 0);

            return ConfiguredModel.builder().modelFile(model).rotationY(yRot).uvLock(false).build();
        });
    }

    private void logBridgeModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation ropeTexture, ResourceLocation ropeSideTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        Map<String, ModelFile> bridgeModels = new HashMap<>();

        for (String half : new String[]{"", "_top"}) {
            for (ConnectionBlockStates negative : ConnectionBlockStates.values()) {
                for (ConnectionBlockStates positive : ConnectionBlockStates.values()) {
                    String suffix = half + this.ropeSuffix("negative", negative, "positive", positive);
                    bridgeModels.put(suffix, models()
                            .withExistingParent(modelName + suffix, modLoc("block/template_log_bridge" + suffix))
                            .texture("side", sideTexture).texture("top", topTexture)
                            .texture("rope", ropeTexture).texture("rope_side", ropeSideTexture));
                }
            }
        }

        this.simpleBlockItem(block, bridgeModels.get(""));
        this.logBridgeBlockState(block, bridgeModels);
    }

    private void bambooBridgeStairsModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation sideBridgeTexture,
                                         ResourceLocation ropeTexture, ResourceLocation ropeSideTexture, ResourceLocation ropeKnotTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        Map<String, ModelFile> stairModels = new HashMap<>();

        for (String shape : new String[]{"", "_inner", "_outer"}) {
            for (ConnectionBlockStates below : ConnectionBlockStates.values()) {
                for (ConnectionBlockStates above : ConnectionBlockStates.values()) {
                    String suffix = shape + this.ropeSuffix("below", below, "above", above);
                    BlockModelBuilder model = models()
                            .withExistingParent(modelName + suffix, modLoc("block/template_bamboo_bridge_stairs" + suffix))
                            .texture("side", sideTexture).texture("top", topTexture).texture("bridge_side", sideBridgeTexture)
                            .texture("rope", ropeTexture).texture("rope_side", ropeSideTexture);

                    if (!shape.isEmpty())
                        model.texture("rope_knot", ropeKnotTexture);
                    stairModels.put(suffix, model);
                }
            }
        }

        this.simpleBlockItem(block, stairModels.get(""));
        this.bridgeStairsBlockState(block, stairModels);
    }

    private void bridgeStairsModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture,
                                   ResourceLocation ropeTexture, ResourceLocation ropeSideTexture, ResourceLocation ropeKnotTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        Map<String, ModelFile> stairModels = new HashMap<>();

        for (String shape : new String[]{"", "_inner", "_outer"}) {
            for (ConnectionBlockStates below : ConnectionBlockStates.values()) {
                for (ConnectionBlockStates above : ConnectionBlockStates.values()) {
                    String suffix = shape + this.ropeSuffix("below", below, "above", above);
                    BlockModelBuilder model = models()
                            .withExistingParent(modelName + suffix, modLoc("block/template_log_bridge_stairs" + suffix))
                            .texture("side", sideTexture).texture("top", topTexture)
                            .texture("rope", ropeTexture).texture("rope_side", ropeSideTexture);

                    if (!shape.isEmpty())
                        model.texture("rope_knot", ropeKnotTexture);
                    stairModels.put(suffix, model);
                }
            }
        }

        this.simpleBlockItem(block, stairModels.get(""));
        this.bridgeStairsBlockState(block, stairModels);
    }

    private void coralTowerModel(Block block, ResourceLocation crossTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cross"))
                .texture("cross", crossTexture).renderType("cutout_mipped");
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", mcLoc("block/cross"))
                .texture("cross", crossTexture + "_top").renderType("cutout_mipped");
        ModelFile modelItem = models()
                .withExistingParent(modelName + "_inventory", mcLoc("item/generated"))
                .texture("layer0", crossTexture + "_top");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(BlockStatePropertyRegistry.TOP, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(BlockStatePropertyRegistry.TOP, true).addModels(new ConfiguredModel(modelTop));
    }

    private void crossModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cross"))
                .texture("cross", mainTexture)
                .renderType("cutout_mipped");

        simpleBlock(block, model);
    }

    private void crossFlowerPotModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/flower_pot_cross"))
                .texture("plant", mainTexture)
                .renderType("cutout_mipped");

        simpleBlock(block, model);
    }

    private void tintedCrossModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/tinted_cross"))
                .texture("cross", mainTexture)
                .renderType("cutout_mipped");

        simpleBlock(block, model);
    }

    private void tintedCrossFlowerPotModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/tinted_flower_pot_cross"))
                .texture("plant", mainTexture)
                .renderType("cutout_mipped");

        simpleBlock(block, model);
    }

    private void shrubroomModel(Block block) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models().withExistingParent(modelName, modLoc("block/template_shrubroom"));

        simpleBlock(block, model);
    }

    private void pottedShrubroomModel(Block block) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models().withExistingParent(modelName, modLoc("block/template_potted_shrubroom"));

        simpleBlock(block, model);
    }

    private void tallShroomgrassModel(Block block, ResourceLocation bottomTexture, ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile bottomModel = models()
                .withExistingParent(modelName + "_bottom", mcLoc("minecraft:block/tinted_cross"))
                .texture("cross", bottomTexture)
                .renderType("cutout_mipped");
        ModelFile topModel = models()
                .withExistingParent(modelName + "_top", mcLoc("minecraft:block/tinted_cross"))
                .texture("cross", topTexture)
                .renderType("cutout_mipped");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER).addModels(new ConfiguredModel(bottomModel));
        variantBuilder.partialState().with(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER).addModels(new ConfiguredModel(topModel));
    }

    private void cubeAllModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_all"))
                .texture("all", mainTexture);

        simpleBlockWithItem(block, model);
    }

    private void rotatedMirroredColumnModel(Block block, ResourceLocation sideTexture, ResourceLocation endTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_column"))
                .texture("side", sideTexture)
                .texture("end", endTexture);
        ModelFile mirroredModel = models()
                .withExistingParent(modelName + "_mirrored", mcLoc("minecraft:block/cube_column_mirrored"))
                .texture("side", sideTexture)
                .texture("end", endTexture);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
            int xRot = axis == Direction.Axis.Y ? 0 : 90;
            int yRot = axis == Direction.Axis.X ? 90 : 0;
            int yRotFlipped = axis == Direction.Axis.X ? 90 : 180;

            return ConfiguredModel.builder()
                    .modelFile(model).rotationX(xRot).rotationY(yRot)
                    .nextModel().modelFile(mirroredModel).rotationX(xRot).rotationY(yRot)
                    .nextModel().modelFile(model).rotationX(xRot).rotationY(yRotFlipped)
                    .nextModel().modelFile(mirroredModel).rotationX(xRot).rotationY(yRotFlipped)
                    .build();
        });
        simpleBlockItem(block, model);
    }

    private void rotatedMirroredBottomTopModel(Block block, ResourceLocation mirroredParent, ResourceLocation bottomTexture,
                                               ResourceLocation sideTexture, ResourceLocation topTexture,
                                               ResourceLocation mirroredTopTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_bottom_top"))
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", topTexture);
        ModelFile mirroredModel = models()
                .withExistingParent(modelName + "_mirrored", mirroredParent)
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", mirroredTopTexture);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(BlockStateProperties.FACING);
            int xRot = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90;
            int yRot = facing.getAxis().isHorizontal() ? ((int) facing.toYRot() + 180) % 360 : 0;

            return ConfiguredModel.builder()
                    .modelFile(model).rotationX(xRot).rotationY(yRot)
                    .nextModel().modelFile(mirroredModel).rotationX(xRot).rotationY(yRot)
                    .build();
        });
        simpleBlockItem(block, model);
    }

    private void cubeAllCutoutModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_all"))
                .texture("all", mainTexture)
                .renderType("cutout_mipped");

        simpleBlockWithItem(block, model);
    }

    private void cubeBottomTopModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                    ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_bottom_top"))
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", topTexture);

        simpleBlockWithItem(block, model);
    }

    private void tintedCubeBottomTopModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                    ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        var builder = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_bottom_top"))
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", topTexture);

        var element = builder.element().from(0, 0, 0).to(16, 16, 16);
        element = element.face(Direction.UP).texture("#top").cullface(Direction.UP).tintindex(0).end();
        element = element.face(Direction.DOWN).texture("#bottom").cullface(Direction.DOWN).tintindex(0).end();
        element = element.face(Direction.NORTH).texture("#side").cullface(Direction.NORTH).tintindex(0).end();
        element = element.face(Direction.SOUTH).texture("#side").cullface(Direction.SOUTH).tintindex(0).end();
        element = element.face(Direction.WEST).texture("#side").cullface(Direction.WEST).tintindex(0).end();
        element = element.face(Direction.EAST).texture("#side").cullface(Direction.EAST).tintindex(0).end();

        simpleBlockWithItem(block, element.end());
    }

    private void shroomgrassBlockModel(Block block, int sideTexturesCount, ResourceLocation bottomTexture, ResourceLocation topTexture,
                                       String sideTexture, String overlayTexture, String snowySideTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile[] sideVariants = new ModelFile[sideTexturesCount];
        ModelFile[] snowyVariants = new ModelFile[sideTexturesCount];
        for (int i = 0; i < sideVariants.length; i++) {
            String suffix = i == 0 ? "" : "_" + i;

            sideVariants[i] = models()
                    .withExistingParent(modelName + suffix, mcLoc("minecraft:block/grass_block"))
                    .texture("bottom", bottomTexture)
                    .texture("side", modLoc("block/" + sideTexture + suffix))
                    .texture("top", topTexture)
                    .texture("overlay", modLoc("block/" + overlayTexture + suffix))
                    .renderType("cutout_mipped");

            snowyVariants[i] = snowySideTexture == null ? sideVariants[i] : models()
                    .withExistingParent(modelName + "_snowy" + suffix, mcLoc("minecraft:block/cube_bottom_top"))
                    .texture("bottom", bottomTexture)
                    .texture("side", modLoc("block/" + snowySideTexture + suffix))
                    .texture("top", topTexture)
                    .texture("particle", bottomTexture);
        }

        this.grassLikeBlockState(block, sideVariants, snowyVariants);
    }

    private void grassLikeBlockState(Block block, ModelFile[] sideVariants, ModelFile[] snowyVariants) {
        ConfiguredModel[] configuredVariants = new ConfiguredModel[sideVariants.length];
        ConfiguredModel[] configuredSnowyVariants = new ConfiguredModel[snowyVariants.length];
        for (int i = 0; i < sideVariants.length; i++) {
            configuredVariants[i] = new ConfiguredModel(sideVariants[i]);
            configuredSnowyVariants[i] = new ConfiguredModel(snowyVariants[i]);
        }

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(GrassBlock.SNOWY, false).addModels(configuredVariants);
        variantBuilder.partialState().with(GrassBlock.SNOWY, true).addModels(configuredSnowyVariants);

        this.simpleBlockItem(block, sideVariants[0]);
    }

    private void farmlandModel(Block block, ResourceLocation dirtTexture, ResourceLocation bottomTexture,
                               ResourceLocation topTexture, ResourceLocation moistDirtTexture, ResourceLocation moistTopTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile dryModel = models().withExistingParent(modelName, modLoc("block/template_farmland"))
                .texture("dirt", dirtTexture).texture("bottom", bottomTexture).texture("top", topTexture);
        ModelFile moistModel = models().withExistingParent(modelName + "_moist", modLoc("block/template_farmland"))
                .texture("dirt", moistDirtTexture).texture("top", bottomTexture).texture("top", moistTopTexture);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        for (int moisture = 0; moisture < FarmBlock.MAX_MOISTURE; moisture++)
            variantBuilder.partialState().with(FarmBlock.MOISTURE, moisture).addModels(new ConfiguredModel(dryModel));
        variantBuilder.partialState().with(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE).addModels(new ConfiguredModel(moistModel));

        this.simpleBlockItem(block, dryModel);
    }

    private void dirtPathFarmlandModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                        ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile model = models().withExistingParent(modelName, mcLoc("minecraft:block/dirt_path")).texture("particle", topTexture)
                .texture("bottom", bottomTexture).texture("side", sideTexture).texture("top", topTexture);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        for (int moisture = 0; moisture <= FarmBlock.MAX_MOISTURE; moisture++)
            variantBuilder.partialState().with(FarmBlock.MOISTURE, moisture).addModels(new ConfiguredModel(model));

        this.simpleBlockItem(block, model);
    }

    private void pathModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture, ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile model = models().withExistingParent(modelName, mcLoc("minecraft:block/dirt_path")).texture("particle", topTexture)
                .texture("bottom", bottomTexture).texture("side", sideTexture).texture("top", topTexture);

        this.getVariantBuilder(block).partialState().addModels(
                new ConfiguredModel(model, 0, 0, false),
                new ConfiguredModel(model, 0, 90, false),
                new ConfiguredModel(model, 0, 180, false),
                new ConfiguredModel(model, 0, 270, false));

        this.simpleBlockItem(block, model);
    }

    private void deepPathModel(Block block) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile model = models().withExistingParent(modelName, modLoc("block/template_deep_path"));

        this.getVariantBuilder(block).partialState().addModels(new ConfiguredModel(model));

        this.simpleBlockItem(block, model);
    }

    private void cubeBottomTopInnerFacesCutoutModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                                    ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("minecraft:block/cube_bottom_top_inner_faces"))
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", topTexture)
                .renderType("cutout_mipped");

        simpleBlockWithItem(block, model);
    }

    private void cubeInnerOverlayModel(Block block, ResourceLocation bottomTexture, ResourceLocation sideTexture,
                                    ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_inner_overlay"))
                .texture("bottom", bottomTexture)
                .texture("side", sideTexture)
                .texture("top", topTexture);

        simpleBlockWithItem(block, model);
    }

    private void cubeOverlayModel(Block block, ResourceLocation mainTexture, ResourceLocation overlayTexture) {
        this.cubeOverlayModel(block, mainTexture, overlayTexture, "cube_all_overlay");
    }

    private void cubeOverlayModel(Block block, ResourceLocation mainTexture, ResourceLocation overlayTexture, String template) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/" + template))
                .texture("all", mainTexture).texture("overlay", overlayTexture).renderType("cutout_mipped");

        simpleBlockWithItem(block, model);
    }

    private void cubeMirroredNSModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/cube_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");

        simpleBlockWithItem(block, model);
    }

    private void dottedLineBlockModel(Block block, ResourceLocation activeTexture, ResourceLocation inActiveTexture, boolean isItemOn) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_all"))
                .texture("all", activeTexture).renderType("cutout_mipped");
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", mcLoc("block/cube_all"))
                .texture("all", inActiveTexture).renderType("cutout_mipped");

        if (isItemOn)
            simpleBlockItem(block, modelOff);
        else simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = state.getValue(BlockStatePropertyRegistry.ACTIVE);
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void emptyModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models().getBuilder(modelName).texture("particle", mainTexture).renderType("cutout_mipped");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().addModels(new ConfiguredModel(model));
    }

    private void horizontalModel(Block block, ResourceLocation frontTexture, ResourceLocation sideTexture, ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/orientable"))
                .texture("side", sideTexture).texture("front", frontTexture).texture("top", topTexture);

        simpleBlockItem(block, model);
        this.getVariantBuilder(block)
                .forAllStates(state -> ConfiguredModel.builder()
                        .modelFile(model)
                        .rotationY(((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360)
                        .build());
    }

    private void invisibleQuestionBlockModel(Block block, String modelName, ResourceLocation sideTexture, ResourceLocation topTexture,
                                             ResourceLocation emptyTexture, ResourceLocation invisibleTexture) {
        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", sideTexture).texture("top", topTexture);
        ModelFile modelEmpty = models()
                .withExistingParent("empty_invisible_" + modelName, mcLoc("block/cube_all"))
                .texture("all", emptyTexture);
        ModelFile modelInvisible = models()
                .withExistingParent("invisible_" + modelName, mcLoc("block/cube_all"))
                .texture("all", invisibleTexture).renderType("translucent");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(modelEmpty));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelInvisible));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelEmpty));
    }

    private void invisibleQuestionBlockModel(Block block, String modelName, ResourceLocation mainTexture, ResourceLocation emptyTexture,
                                             ResourceLocation invisibleTexture) {
        this.invisibleQuestionBlockMirroredModel(block, modelName, mainTexture, emptyTexture, invisibleTexture, null);
    }

    private void invisibleQuestionBlockMirroredModel(Block block, String modelName, ResourceLocation mainTexture, ResourceLocation emptyTexture,
                                                     ResourceLocation invisibleTexture, @Nullable ResourceLocation mirroredTexture) {
        ModelFile model = mirroredTexture != null
                ? models().withExistingParent(modelName, modLoc("block/cube_bottom_top_north_west_mirrored"))
                        .texture("bottom", emptyTexture).texture("side", mainTexture).texture("side_mirrored", mirroredTexture)
                        .texture("top", emptyTexture)
                : models().withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                        .texture("bottom", emptyTexture).texture("side", mainTexture).texture("top", emptyTexture);
        BlockModelBuilder modelEmpty = models()
                .withExistingParent("empty_invisible_" + modelName,
                        mirroredTexture != null ? modLoc("block/cube_all_north_west_mirrored") : mcLoc("block/cube_all"))
                .texture("all", emptyTexture);
        if (mirroredTexture != null)
            modelEmpty.texture("mirrored", emptyTexture.withSuffix("_mirrored"));
        ModelFile modelInvisible = models()
                .withExistingParent("invisible_" + modelName, mcLoc("block/cube_all"))
                .texture("all", invisibleTexture).renderType("translucent");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(modelEmpty));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelInvisible));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelEmpty));
    }

    private void invisibleQuestionBlockSandstoneModel(Block block, String modelName, ResourceLocation sideTexture, ResourceLocation topTexture,
                                                      ResourceLocation emptyTexture, ResourceLocation invisibleTexture) {
        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", sideTexture).texture("top", topTexture);
        ModelFile modelEmpty = models()
                .withExistingParent("empty_invisible_" + modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", emptyTexture).texture("top", topTexture);
        ModelFile modelInvisible = models()
                .withExistingParent("invisible_" + modelName, mcLoc("block/cube_all"))
                .texture("all", invisibleTexture).renderType("translucent");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, false)
                .addModels(new ConfiguredModel(modelEmpty));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelInvisible));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).with(BlockStatePropertyRegistry.INVISIBLE, true)
                .addModels(new ConfiguredModel(modelEmpty));
    }

    private void goalPoleModel(Block block, String modelName, ResourceLocation mainTexture) {
        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_goal_pole"))
                .texture("side", mainTexture);
        ModelFile modelNone = models()
                .withExistingParent(modelName + "_none",
                        modLoc("block/template_goal_pole_none"))
                .texture("side", mainTexture + "_none");
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top",
                        modLoc("block/template_goal_pole_top"))
                .texture("side", mainTexture + "_top");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(GoalPoleBlock.COLUMN, ColumnBlockStates.BOTTOM).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(GoalPoleBlock.COLUMN, ColumnBlockStates.MIDDLE).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(GoalPoleBlock.COLUMN, ColumnBlockStates.TOP).addModels(new ConfiguredModel(modelTop));
        variantBuilder.partialState().with(GoalPoleBlock.COLUMN, ColumnBlockStates.NONE).addModels(new ConfiguredModel(modelNone));
    }

    private void bloomflowerModel(Block block, ResourceLocation backTexture, ResourceLocation frontTexture) {
        String modelName = this.name(block);
        ModelFile amount1 = models().withExistingParent(modelName + "_1", modLoc("block/template_bloomflower_1"))
                .texture("back", backTexture).texture("front", frontTexture).texture("particle", frontTexture);
        ModelFile amount2 = models().withExistingParent(modelName + "_2", modLoc("block/template_bloomflower_2"))
                .texture("back", backTexture).texture("front", frontTexture).texture("particle", frontTexture);
        ModelFile amount3 = models().withExistingParent(modelName + "_3", modLoc("block/template_bloomflower_3"))
                .texture("back", backTexture).texture("front", frontTexture).texture("particle", frontTexture);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int yRot = (int) facing.toYRot();

            variantBuilder.partialState().with(BloomflowerBlock.FACING, facing).with(BloomflowerBlock.AMOUNT, 1)
                    .addModels(new ConfiguredModel(amount1, 0, yRot, false));
            variantBuilder.partialState().with(BloomflowerBlock.FACING, facing).with(BloomflowerBlock.AMOUNT, 2)
                    .addModels(new ConfiguredModel(amount2, 0, yRot, false));
            variantBuilder.partialState().with(BloomflowerBlock.FACING, facing).with(BloomflowerBlock.AMOUNT, 3)
                    .addModels(new ConfiguredModel(amount3, 0, yRot, false));
        }
    }

    private void pottedBloomflowerModel(Block block, ResourceLocation backTexture, ResourceLocation frontTexture) {
        String modelName = this.name(block);
        ModelFile model = models().withExistingParent(modelName, modLoc("block/template_potted_bloomflower"))
                .texture("back", backTexture).texture("front", frontTexture);
        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);

        for (Direction facing : Direction.Plane.HORIZONTAL)
            variantBuilder.partialState().with(PottedBloomflowerBlock.FACING, facing)
                    .addModels(new ConfiguredModel(model, 0, (int) facing.toYRot(), false));
    }

    private void hedgeBlockState(Block block, ModelFile bottomModel, ModelFile bottomSnowyModel,
                                 ModelFile topModel, ModelFile topSnowyModel) {
        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, false)
                .addModels(new ConfiguredModel(bottomModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, true)
                .addModels(new ConfiguredModel(bottomSnowyModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, false)
                .addModels(new ConfiguredModel(topModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, true)
                .addModels(new ConfiguredModel(topSnowyModel));
    }

    private void hedgeModel(Block block) {
        String modelName = this.name(block);
        ResourceLocation side = texture(block, "_side"), sideTop = texture(block, "_side_top"),
                bottom = texture(block, "_bottom"), top = texture(block, "_top"), leaves = texture(block, "_leaves");
        ResourceLocation leavesSnow = modLoc("block/hedge_leaves_snow"),
                sideTopSnow = modLoc("block/hedge_side_top_snow"), topSnow = modLoc("block/hedge_top_snow");

        ModelFile bottomModel = models().withExistingParent(modelName, modLoc("block/template_hedge"))
                .texture("side", side).texture("bottom", bottom).texture("leaves", leaves);
        ModelFile bottomSnowyModel = models().withExistingParent(modelName + "_snowy", modLoc("block/template_hedge_snowy"))
                .texture("side", side).texture("bottom", bottom).texture("leaves", leaves).texture("leaves_snow", leavesSnow);
        ModelFile topModel = models().withExistingParent(modelName + "_top", modLoc("block/template_hedge_top"))
                .texture("side", sideTop).texture("bottom", bottom).texture("top", top).texture("leaves", leaves);
        ModelFile topSnowyModel = models().withExistingParent(modelName + "_top_snowy", modLoc("block/template_hedge_top_snowy"))
                .texture("side", sideTop).texture("bottom", bottom).texture("top", top).texture("leaves", leaves)
                .texture("side_snow", sideTopSnow).texture("top_snow", topSnow).texture("leaves_snow", leavesSnow);

        this.hedgeBlockState(block, bottomModel, bottomSnowyModel, topModel, topSnowyModel);
    }

    private void hedgeRoseBlockState(Block block, ModelFile flowersBottomModel, ModelFile flowersBottomSnowyModel,
                                     ModelFile flowersTopModel, ModelFile flowersTopSnowyModel, ModelFile plainBottomModel,
                                     ModelFile plainBottomSnowyModel, ModelFile plainTopModel, ModelFile plainTopSnowyModel) {
        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersBottomModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersBottomSnowyModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersTopModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersTopSnowyModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(plainBottomModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, false).with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(plainBottomSnowyModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(plainTopModel));
        variantBuilder.partialState().with(HedgeBlock.TOP, true).with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(plainTopSnowyModel));
    }

    private void hedgeRoseModel(Block block) {
        String modelName = this.name(block);
        ResourceLocation side = texture(block, "_side"), sideTop = texture(block, "_side_top"),
                bottom = texture(block, "_bottom"), top = texture(block, "_top"),
                sideRose = texture(block, "_side_rose"), sideTopRose = texture(block, "_side_top_rose"),
                topRose = texture(block, "_top_rose");
        ResourceLocation leaves = modLoc("block/hedge_leaves"), leavesSnow = modLoc("block/hedge_leaves_snow"),
                sideTopSnow = modLoc("block/hedge_side_top_snow"), topSnow = modLoc("block/hedge_top_snow");
        ResourceLocation plainSide = modLoc("block/hedge_side"), plainSideTop = modLoc("block/hedge_side_top"),
                plainBottom = modLoc("block/hedge_bottom"), plainTop = modLoc("block/hedge_top");

        ModelFile bottomModel = models().withExistingParent(modelName, modLoc("block/template_hedge_rose"))
                .texture("side", side).texture("bottom", bottom).texture("leaves", leaves).texture("side_rose", sideRose);
        ModelFile bottomSnowyModel = models().withExistingParent(modelName + "_snowy", modLoc("block/template_hedge_rose_snowy"))
                .texture("side", side).texture("bottom", bottom).texture("leaves", leaves).texture("side_rose", sideRose)
                .texture("leaves_snow", leavesSnow);
        ModelFile topModel = models().withExistingParent(modelName + "_top", modLoc("block/template_hedge_top_rose"))
                .texture("side", sideTop).texture("bottom", bottom).texture("top", top).texture("leaves", leaves)
                .texture("side_rose", sideTopRose).texture("top_rose", topRose);
        ModelFile topSnowyModel = models().withExistingParent(modelName + "_top_snowy", modLoc("block/template_hedge_top_rose_snowy"))
                .texture("side", sideTop).texture("bottom", bottom).texture("top", top).texture("leaves", leaves)
                .texture("side_rose", sideTopRose).texture("top_rose", topRose)
                .texture("side_snow", sideTopSnow).texture("top_snow", topSnow).texture("leaves_snow", leavesSnow);

        ModelFile noFlowersBottomModel = models().withExistingParent(modelName + "_no_flowers", modLoc("block/template_hedge"))
                .texture("side", plainSide).texture("bottom", plainBottom).texture("leaves", leaves);
        ModelFile noFlowersBottomSnowyModel = models().withExistingParent(modelName + "_no_flowers_snowy", modLoc("block/template_hedge_snowy"))
                .texture("side", plainSide).texture("bottom", plainBottom).texture("leaves", leaves).texture("leaves_snow", leavesSnow);
        ModelFile noFlowersTopModel = models().withExistingParent(modelName + "_no_flowers_top", modLoc("block/template_hedge_top"))
                .texture("side", plainSideTop).texture("bottom", plainBottom).texture("top", plainTop).texture("leaves", leaves);
        ModelFile noFlowersTopSnowyModel = models().withExistingParent(modelName + "_no_flowers_top_snowy", modLoc("block/template_hedge_top_snowy"))
                .texture("side", plainSideTop).texture("bottom", plainBottom).texture("top", plainTop).texture("leaves", leaves)
                .texture("side_snow", sideTopSnow).texture("top_snow", topSnow).texture("leaves_snow", leavesSnow);

        this.hedgeRoseBlockState(block, bottomModel, bottomSnowyModel, topModel, topSnowyModel,
                noFlowersBottomModel, noFlowersBottomSnowyModel, noFlowersTopModel, noFlowersTopSnowyModel);
    }

    private void pottedHedgeModel(Block block, ResourceLocation hedgeTexture, @Nullable ResourceLocation flowersTexture) {
        String modelName = this.name(block);
        ResourceLocation empty = modLoc("block/empty"), snow = modLoc("block/potted_hedge_snow");

        ModelFile plainModel = models().withExistingParent(modelName, modLoc("block/template_potted_hedge"))
                .texture("hedge", hedgeTexture).texture("flower", empty).texture("snow", empty);
        ModelFile snowModel = models().withExistingParent(modelName + "_snow", modLoc("block/template_potted_hedge"))
                .texture("hedge", hedgeTexture).texture("flower", empty).texture("snow", snow);
        ModelFile flowersModel = flowersTexture == null ? plainModel
                : models().withExistingParent(modelName + "_flowers", modLoc("block/template_potted_hedge"))
                        .texture("hedge", hedgeTexture).texture("flower", flowersTexture).texture("snow", empty);
        ModelFile flowersSnowModel = flowersTexture == null ? snowModel
                : models().withExistingParent(modelName + "_flowers_snow", modLoc("block/template_potted_hedge"))
                        .texture("hedge", hedgeTexture).texture("flower", flowersTexture).texture("snow", snow);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(plainModel));
        variantBuilder.partialState().with(HedgeBlock.SNOWY, false).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersModel));
        variantBuilder.partialState().with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, false)
                .addModels(new ConfiguredModel(snowModel));
        variantBuilder.partialState().with(HedgeBlock.SNOWY, true).with(RoseHedgeBlock.FLOWERS, true)
                .addModels(new ConfiguredModel(flowersSnowModel));
    }

    private void ironSpikeModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_spike"))
                .texture("spikes", mainTexture)
                .texture("center", mainTexture + "_center")
                .renderType("cutout_mipped");

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().addModels(new ConfiguredModel(model));
    }

    private void candyCaneModel(Block block, ResourceLocation texture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_candy_cane"))
                .texture("particle", texture).texture("top", texture);

        builder.part().modelFile(model).addModel().condition(CandyCaneBlock.TOP, false)
                .condition(CandyCaneBlock.LAYERS, 0, 1, 2, 3, 4, 5, 6, 7).end();

        for (String suffix : new String[]{"_top", "_top_height12", "_top_height14"}) {
            ModelFile modelTop = models()
                    .withExistingParent(modelName + suffix, modLoc("block/template_candy_cane" + suffix))
                    .texture("particle", texture).texture("top", texture);
            Integer[] layers = switch (suffix) {
                case "_top_height12" -> new Integer[]{6};
                case "_top_height14" -> new Integer[]{7};
                default -> new Integer[]{0, 1, 2, 3, 4, 5};
            };

            for (Direction facing : Direction.Plane.HORIZONTAL)
                builder.part().modelFile(modelTop).rotationY(((int) facing.toYRot() + 180) % 360).addModel()
                        .condition(CandyCaneBlock.TOP, true).condition(CandyCaneBlock.FACING, facing)
                        .condition(CandyCaneBlock.LAYERS, layers).end();
        }
        this.snowLayerParts(builder);
    }

    private void enchantedCandyCaneModel(Block block, ResourceLocation particleTexture) {
        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);
        ModelFile empty = models().getBuilder(this.name(block)).texture("particle", particleTexture).renderType("cutout_mipped");

        builder.part().modelFile(empty).addModel().end();
        this.snowLayerParts(builder);
    }

    private void snowLayerParts(MultiPartBlockStateBuilder builder) {
        for (int layers = 1; layers <= SnowLayerBlock.MAX_HEIGHT; layers++)
            builder.part().modelFile(models().getExistingFile(mcLoc(layers == SnowLayerBlock.MAX_HEIGHT
                            ? "block/snow_block" : "block/snow_height" + layers * 2))).addModel()
                    .condition(CandyCaneBlock.LAYERS, layers).end();
    }

    private void screwModel(Block block, ResourceLocation texture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile screwModel = models()
                .withExistingParent(modelName, modLoc("block/template_screw"))
                .texture("particle", texture).texture("top", texture)
                .texture("bottom", texture + "_bottom").texture("overlay", texture + "_overlay");

        ModelFile[] topModels = new ModelFile[ScrewBlock.MAX_HEIGHT + 1];
        for (int height = 0; height <= ScrewBlock.MAX_HEIGHT; height++) {
            String suffix = height == ScrewBlock.MAX_HEIGHT ? "_top" : "_top_" + height * 2;
            topModels[height] = models()
                    .withExistingParent(modelName + suffix, modLoc("block/template_screw" + suffix))
                    .texture("particle", texture).texture("top", texture)
                    .texture("bottom", texture + "_bottom").texture("overlay", texture + "_overlay");
        }

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(ScrewBlock.FACING);
            ModelFile model = state.getValue(ScrewBlock.TOP) ? topModels[state.getValue(ScrewBlock.HEIGHT)] : screwModel;

            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(facing == Direction.DOWN ? 180 : facing.getAxis().isHorizontal() ? 90 : 0)
                    .rotationY(facing.getAxis().isHorizontal() ? ((int) facing.toYRot() + 180) % 360 : 0)
                    .build();
        });
    }

    private void logPlatformModel(Block block, ResourceLocation logTexture, ResourceLocation endTexture, ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile modelBottom = models()
                .withExistingParent(modelName, modLoc("block/template_log_platform"))
                .texture("log", logTexture).texture("top", topTexture)
                .texture("end", endTexture);
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", modLoc("block/template_log_platform_top"))
                .texture("log", logTexture).texture("top", topTexture)
                .texture("end", endTexture);
        ModelFile modelDouble = models()
                .withExistingParent(modelName + "_double", modLoc("block/template_log_platform_double"))
                .texture("log", logTexture).texture("top", topTexture)
                .texture("end", endTexture);

        this.simpleBlockItem(block, modelBottom);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction.Axis axis = state.getValue(LogPlatformBlock.AXIS);
            SlabType type = state.getValue(LogPlatformBlock.TYPE);

            ModelFile model = switch (type) {
                case TOP -> modelTop;
                case DOUBLE -> modelDouble;
                default -> modelBottom;
            };
            int yRot = (axis == Direction.Axis.X ? 90 : 0);

            return ConfiguredModel.builder().modelFile(model).rotationY(yRot).uvLock(false).build();
        });
    }

    private void loopholeModel(Block block, String template, String xTemplate, ResourceLocation frontTexture,
                               ResourceLocation frontBottomTexture, ResourceLocation frontMiddleTexture, ResourceLocation frontTopTexture,
                               ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation bottomTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile[] modelsZ = this.loopholeModels(modelName, template, frontTexture, frontBottomTexture,
                frontMiddleTexture, frontTopTexture, sideTexture, topTexture, bottomTexture);
        ModelFile[] modelsX = xTemplate.equals(template) ? modelsZ : this.loopholeModels(modelName + "_x", xTemplate, frontTexture,
                frontBottomTexture, frontMiddleTexture, frontTopTexture, sideTexture, topTexture, bottomTexture);

        this.simpleBlockItem(block, modelsZ[0]);

        this.getVariantBuilder(block).forAllStatesExcept(state -> {
            boolean isX = state.getValue(LoopholeBlock.AXIS) == Direction.Axis.X;
            ModelFile[] axisModels = isX ? modelsX : modelsZ;
            ModelFile columnModel = switch (state.getValue(LoopholeBlock.COLUMN)) {
                case BOTTOM -> axisModels[1];
                case MIDDLE -> axisModels[2];
                case TOP -> axisModels[3];
                default -> axisModels[0];
            };

            return ConfiguredModel.builder().modelFile(columnModel).rotationY(isX ? 90 : 0).uvLock(false).build();
        }, LoopholeBlock.WATERLOGGED);
    }

    private ModelFile[] loopholeModels(String modelName, String template, ResourceLocation frontTexture,
                                       ResourceLocation frontBottomTexture, ResourceLocation frontMiddleTexture,
                                       ResourceLocation frontTopTexture, ResourceLocation sideTexture,
                                       ResourceLocation topTexture, ResourceLocation bottomTexture) {
        String[] suffixes = {"", "_bottom", "_middle", "_top"};
        ResourceLocation[] fronts = {frontTexture, frontBottomTexture, frontMiddleTexture, frontTopTexture};
        ModelFile[] columnModels = new ModelFile[suffixes.length];

        for (int i = 0; i < suffixes.length; i++) {
            columnModels[i] = models()
                    .withExistingParent(modelName + suffixes[i], modLoc("block/" + template + suffixes[i]))
                    .texture("particle", sideTexture).texture("front", fronts[i]).texture("side", sideTexture)
                    .texture("top", topTexture).texture("bottom", bottomTexture);
        }
        return columnModels;
    }

    private void pedestalModel(Block block, ResourceLocation mainTexture) {
        this.pedestalModel(block, mainTexture, "template_brick_pedestal");
    }

    private void pedestalModel(Block block, ResourceLocation mainTexture, String template) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top",
                        modLoc("block/" + template + "_top"))
                .texture("bricks", mainTexture);
        ModelFile modelBottom = models()
                .withExistingParent(modelName,
                        modLoc("block/" + template))
                .texture("bricks", mainTexture);

        simpleBlockItem(block, modelTop);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(BrickPedestalBlock.TOP, true).addModels(new ConfiguredModel(modelTop));
        variantBuilder.partialState().with(BrickPedestalBlock.TOP, false).addModels(new ConfiguredModel(modelBottom));
    }

    private void picketFenceModel(Block block, ResourceLocation fenceTexture, ResourceLocation backTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile modelSide = this.models()
                .withExistingParent(modelName, modLoc("block/template_picket_fence"))
                .texture("fence", fenceTexture).texture("back", backTexture);
        ModelFile modelSideTall = this.models()
                .withExistingParent(modelName + "_tall", modLoc("block/template_picket_fence_tall"))
                .texture("fence", fenceTexture).texture("back", backTexture);
        ModelFile modelInner = this.models()
                .withExistingParent(modelName + "_inner_corner", modLoc("block/template_picket_fence_inner_corner"))
                .texture("fence", fenceTexture).texture("back", backTexture);
        ModelFile modelInnerTall = this.models()
                .withExistingParent(modelName + "_inner_corner_tall", modLoc("block/template_picket_fence_inner_corner_tall"))
                .texture("fence", fenceTexture).texture("back", backTexture);
        ModelFile modelOuter = this.models()
                .withExistingParent(modelName + "_outer_corner", modLoc("block/template_picket_fence_outer_corner"))
                .texture("fence", fenceTexture).texture("back", backTexture);
        ModelFile modelOuterTall = this.models()
                .withExistingParent(modelName + "_outer_corner_tall", modLoc("block/template_picket_fence_outer_corner_tall"))
                .texture("fence", fenceTexture).texture("back", backTexture);

        this.simpleBlockItem(block, modelSide);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(PicketFenceBlock.FACING);
            StairsShape shape = state.getValue(PicketFenceBlock.SHAPE);
            boolean isTall = state.getValue(PicketFenceBlock.TALL);

            int yRot = this.getYRotation(facing);
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT)
                yRot += 270;
            yRot %= 360;

            ModelFile model = switch (shape) {
                case STRAIGHT -> isTall ? modelSideTall : modelSide;
                case INNER_LEFT, INNER_RIGHT -> isTall ? modelInnerTall : modelInner;
                case OUTER_LEFT, OUTER_RIGHT -> isTall ? modelOuterTall : modelOuter;
            };
            return ConfiguredModel.builder().modelFile(model).rotationY(yRot).uvLock(false).build();
        });
    }

    private void picketFenceGateModel(Block block, ResourceLocation gateTexture, ResourceLocation gateTallTexture, ResourceLocation postTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();
        Map<String, ModelFile> models = new HashMap<>();

        for (boolean tall : new boolean[]{false, true}) {
            for (boolean open : new boolean[]{false, true}) {
                for (boolean extended : new boolean[]{false, true}) {
                    for (boolean mirrored : new boolean[]{false, true}) {
                        String suffix = (tall ? "_tall" : "") + (open ? "_open" : "") + (extended ? "_extended" : "") + (mirrored ? "_mirrored" : "");
                        ResourceLocation gate = tall ? gateTallTexture : gateTexture;
                        models.put(suffix, this.models()
                                .withExistingParent(modelName + suffix, modLoc("block/template_picket_fence_gate" + suffix))
                                .texture("gate", gate).texture("post", postTexture));
                    }
                }
            }
        }

        this.simpleBlockItem(block, models.get(""));

        this.getVariantBuilder(block).forAllStatesExcept(state -> {
            boolean tall = state.getValue(PicketFenceGateBlock.TALL);
            boolean open = state.getValue(PicketFenceGateBlock.OPEN);
            boolean extended = state.getValue(PicketFenceGateBlock.EXTENDED);

            boolean mirrored = state.getValue(PicketFenceGateBlock.HINGE) == DoorHingeSide.LEFT;

            String suffix = (tall ? "_tall" : "") + (open ? "_open" : "") + (extended ? "_extended" : "") + (mirrored ? "_mirrored" : "");
            int yRot = this.getYRotation(state.getValue(PicketFenceGateBlock.FACING));
            return ConfiguredModel.builder().modelFile(models.get(suffix)).rotationY(yRot).uvLock(false).build();
        }, PicketFenceGateBlock.POWERED, PicketFenceGateBlock.IN_WALL, PicketFenceGateBlock.WATERLOGGED);
    }

    private void pottedTrampolineCapRedModel(Block block, ResourceLocation activeTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_potted_trampoline_cap"))
                .texture("mushroom", activeTexture);
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", modLoc("block/template_potted_trampoline_cap"))
                .texture("mushroom", activeTexture + "_off");

        simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = state.getValue(BlockStatePropertyRegistry.ACTIVE);
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void pottedTrampolineCapBlueModel(Block block, ResourceLocation activeTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_potted_trampoline_cap"))
                .texture("mushroom", activeTexture);
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", modLoc("block/template_potted_trampoline_cap"))
                .texture("mushroom", activeTexture + "_off");

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = !state.getValue(BlockStatePropertyRegistry.ACTIVE);
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void largeBrickPedestalModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", modLoc("block/template_large_brick_pedestal_top"))
                .texture("bricks", mainTexture);
        ModelFile modelBottom = models()
                .withExistingParent(modelName, modLoc("block/template_brick_pedestal"))
                .texture("bricks", mainTexture);

        simpleBlockItem(block, modelTop);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(BrickPedestalBlock.TOP, true).addModels(new ConfiguredModel(modelTop));
        variantBuilder.partialState().with(BrickPedestalBlock.TOP, false).addModels(new ConfiguredModel(modelBottom));
    }

    private void mushroomTrampolineModel(Block block, boolean onWhenActive) {
        String modelName = this.name(block);
        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);

        for (boolean on : new boolean[]{true, false}) {
            String suffix = on ? "" : "_off";
            boolean active = on == onWhenActive;
            ResourceLocation sideTexture = texture(block, suffix), topTexture = texture(block, "_top" + suffix),
                    insideTexture = texture(block, "_inside" + suffix);
            ResourceLocation capTexture = this.textureOrDefault(texture(block, "_cap" + suffix), sideTexture);

            ModelFile modelSide = models()
                    .withExistingParent(modelName + suffix, mcLoc("block/template_single_face"))
                    .texture("texture", sideTexture);
            ModelFile modelCap = models()
                    .withExistingParent(modelName + "_cap" + suffix, mcLoc("block/template_single_face"))
                    .texture("texture", capTexture).texture("particle", sideTexture);
            ModelFile modelTop = models()
                    .withExistingParent(modelName + "_top" + suffix, mcLoc("block/template_single_face"))
                    .texture("texture", topTexture).texture("particle", sideTexture);
            ModelFile modelInside = models()
                    .withExistingParent(modelName + "_inside" + suffix, mcLoc("block/mushroom_block_inside"))
                    .texture("texture", insideTexture).texture("particle", sideTexture);

            if (on)
                simpleBlockItem(block, models()
                        .withExistingParent(modelName + "_inventory", mcLoc("block/cube_bottom_top"))
                        .texture("side", capTexture).texture("bottom", insideTexture).texture("top", topTexture)
                        .texture("particle", sideTexture));

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BooleanProperty property = PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
                int yRot = this.horizontalRotation(Direction.NORTH, direction);

                builder.part().modelFile(modelSide).rotationY(yRot).uvLock(true).addModel()
                        .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(property, true)
                        .condition(SuperMushroomCapBlock.BOTTOM, false).end();
                builder.part().modelFile(modelCap).rotationY(yRot).uvLock(true).addModel()
                        .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(property, true)
                        .condition(SuperMushroomCapBlock.BOTTOM, true).end();
                builder.part().modelFile(modelInside).rotationY(yRot).addModel()
                        .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(property, false).end();
            }

            builder.part().modelFile(modelTop).rotationX(270).uvLock(true).addModel()
                    .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(SuperMushroomCapBlock.UP, true).end();
            builder.part().modelFile(modelInside).rotationX(270).addModel()
                    .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(SuperMushroomCapBlock.UP, false).end();
            builder.part().modelFile(modelTop).rotationX(90).uvLock(true).addModel()
                    .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(SuperMushroomCapBlock.DOWN, true)
                    .condition(SuperMushroomCapBlock.BOTTOM, false).end();
            builder.part().modelFile(modelInside).rotationX(90).addModel()
                    .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(SuperMushroomCapBlock.DOWN, true)
                    .condition(SuperMushroomCapBlock.BOTTOM, true).end();
            builder.part().modelFile(modelInside).rotationX(90).addModel()
                    .condition(BlockStatePropertyRegistry.ACTIVE, active).condition(SuperMushroomCapBlock.DOWN, false).end();
        }
    }

    private void onOffSwitchModel(Block block, ResourceLocation onSideTexture, ResourceLocation onTopTexture,
                                       ResourceLocation offSideTexture, ResourceLocation offTopTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_column"))
                .texture("side", onSideTexture).texture("end", onTopTexture);
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", mcLoc("block/cube_column"))
                .texture("side", offSideTexture).texture("end", offTopTexture);

        simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = state.getValue(BlockStatePropertyRegistry.ACTIVE);;
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void pipeBubblesModel(Block block) {
        ModelFile model = models().getExistingFile(ResourceLocation
                .fromNamespaceAndPath("minecraft", "block/water"));

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().addModels(new ConfiguredModel(model));
    }

    private void pottedBlossomModel(Block block, ResourceLocation blossomTexture, ResourceLocation leavesTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_potted_blossom"))
                .texture("blossom", blossomTexture).texture("leaves", leavesTexture)
                .texture("flower_pot", mcLoc("block/flower_pot"))
                .texture("dirt", mcLoc("block/dirt"));

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().addModels(new ConfiguredModel(model));
    }

    private void questionBlockModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture,
                                    ResourceLocation emptyTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", sideTexture).texture("top", topTexture);
        ModelFile modelEmpty = models()
                .withExistingParent("empty_" + modelName, mcLoc("block/cube_all"))
                .texture("all", emptyTexture);

        simpleBlockItem(block, model);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).addModels(new ConfiguredModel(modelEmpty));
    }

    private void questionBlockModel(Block block, ResourceLocation mainTexture, ResourceLocation emptyTexture) {
        this.questionBlockMirroredModel(block, mainTexture, emptyTexture, null);
    }

    private void questionBlockMirroredModel(Block block, ResourceLocation mainTexture, ResourceLocation emptyTexture,
                                            @Nullable ResourceLocation mirroredTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = mirroredTexture != null
                ? models().withExistingParent(modelName, modLoc("block/cube_bottom_top_north_west_mirrored"))
                        .texture("bottom", emptyTexture).texture("side", mainTexture).texture("side_mirrored", mirroredTexture)
                        .texture("top", emptyTexture)
                : models().withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                        .texture("bottom", emptyTexture).texture("side", mainTexture).texture("top", emptyTexture);
        BlockModelBuilder modelEmpty = models()
                .withExistingParent("empty_" + modelName,
                        mirroredTexture != null ? modLoc("block/cube_all_north_west_mirrored") : mcLoc("block/cube_all"))
                .texture("all", emptyTexture);
        if (mirroredTexture != null)
            modelEmpty.texture("mirrored", emptyTexture.withSuffix("_mirrored"));

        simpleBlockItem(block, model);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).addModels(new ConfiguredModel(modelEmpty));
    }

    private void questionBlockSandstoneModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture,
                                             ResourceLocation emptyTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", sideTexture).texture("top", topTexture);
        ModelFile modelEmpty = models()
                .withExistingParent("empty_" + modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", emptyTexture).texture("top", topTexture);

        simpleBlockItem(block, model);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).addModels(new ConfiguredModel(modelEmpty));
    }

    private void questionPanelModel(Block block, ResourceLocation bottomTexture, ResourceLocation topTexture, ResourceLocation offTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_question_panel"))
                .texture("bottom", bottomTexture).texture("top", topTexture);
        ModelFile modeloff = models()
                .withExistingParent(modelName + "_off", modLoc("block/template_question_panel_off"))
                .texture("bottom", bottomTexture).texture("top", offTexture);

        this.simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(QuestionPanelBlock.FACING);
            AttachFace face = state.getValue(QuestionPanelBlock.FACE);
            boolean powered = state.getValue(QuestionPanelBlock.POWERED);

            return ConfiguredModel.builder()
                    .modelFile(powered ? modeloff : model)
                    .rotationX(face == AttachFace.FLOOR ? 0 : (face == AttachFace.WALL ? 90 : 180))
                    .rotationY((int) (face == AttachFace.CEILING ? facing : facing.getOpposite()).toYRot())
                    .uvLock(face == AttachFace.WALL)
                    .build();
        });
    }

    public void slabDoubleBlock(SlabBlock block, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        slabBlock(block, models().slab(modelName, side, bottom, top),
                models().slabTop(modelName + "_top", side, bottom, top),
                models().withExistingParent(modelName + "_double", mcLoc("block/cube_bottom_top"))
                        .texture("side", side)
                        .texture("bottom", bottom)
                        .texture("top", top));
    }

    private void slabMirroredNSModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/slab_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", modLoc("block/slab_top_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelDouble = models().getExistingFile(mainTexture);

        simpleBlockItem(block, model);

        this.getVariantBuilder(block)
                .partialState().with(SlabBlock.TYPE, SlabType.BOTTOM).addModels(new ConfiguredModel(model))
                .partialState().with(SlabBlock.TYPE, SlabType.TOP).addModels(new ConfiguredModel(modelTop))
                .partialState().with(SlabBlock.TYPE, SlabType.DOUBLE).addModels(new ConfiguredModel(modelDouble));
    }

    private void snowmanModel(Block block, ResourceLocation particleTexture) {
        ModelFile empty = models().getBuilder(this.name(block)).texture("particle", particleTexture).renderType("cutout_mipped");

        this.getVariantBuilder(block).forAllStatesExcept(state -> {
            int layers = state.getValue(SnowmanBlock.LAYERS);
            ModelFile model = layers == 0 ? empty : models().getExistingFile(mcLoc(layers == SnowLayerBlock.MAX_HEIGHT
                    ? "block/snow_block" : "block/snow_height" + layers * 2));

            return ConfiguredModel.builder().modelFile(model).build();
        }, SnowmanBlock.FACING, SnowmanBlock.PART, SnowmanBlock.SEGMENTS, SnowmanBlock.WATERLOGGED);
    }

    private void spikePanelModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_panel"))
                .texture("top", mainTexture)
                .texture("bottom", mainTexture + "_bottom")
                .renderType("solid");
        ModelFile modelSpikes = models()
                .withExistingParent(modelName + "_spikes", modLoc("block/template_spike_panel"))
                .texture("top", mainTexture)
                .texture("bottom", mainTexture + "_bottom")
                .texture("spikes", mainTexture + "_spikes")
                .renderType("cutout_mipped");

        this.getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(PanelBlock.FACING);
            AttachFace face = state.getValue(PanelBlock.FACE);
            boolean spikes = state.getValue(SpikePanelBlock.SPIKES);

            return ConfiguredModel.builder()
                    .modelFile(spikes ? modelSpikes : model)
                    .rotationX(face == AttachFace.FLOOR ? 0 : (face == AttachFace.WALL ? 90 : 180))
                    .rotationY((int) (face == AttachFace.CEILING ? facing : facing.getOpposite()).toYRot())
                    .uvLock(false)
                    .build();
        });
    }

    private void splunkinOLanternModel(Block block, ResourceLocation frontTexture, ResourceLocation sideTexture, ResourceLocation topTexture,
                                       ResourceLocation frontCrackedTexture, ResourceLocation sideCrackedTexture, ResourceLocation topCrackedTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/orientable"))
                .texture("side", sideTexture).texture("front", frontTexture).texture("top", topTexture);
        ModelFile modelCracked = models()
                .withExistingParent(modelName + "_cracked", mcLoc("block/orientable"))
                .texture("side", sideCrackedTexture).texture("front", frontCrackedTexture)
                .texture("top", topCrackedTexture);

        simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean cracked = state.getValue(SplunkinCarvedPumpkinBlock.CRACKED);
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);

            return ConfiguredModel.builder()
                    .modelFile(cracked ? modelCracked : model)
                    .rotationY(((int) facing.toYRot() + 180) % 360)
                    .build();
        });
    }

    private void stairsMirroredNSModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/stairs_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelInner = models()
                .withExistingParent(modelName + "_inner", modLoc("block/inner_stairs_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelOuter = models()
                .withExistingParent(modelName + "_outer", modLoc("block/outer_stairs_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");

        simpleBlockItem(block, model);

        this.getVariantBuilder(block)
                .forAllStatesExcept(state -> {
                    Direction facing = state.getValue(StairBlock.FACING);
                    Half half = state.getValue(StairBlock.HALF);
                    StairsShape shape = state.getValue(StairBlock.SHAPE);
                    int yRot = (int) facing.getClockWise().toYRot();
                    if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT)
                        yRot += 270;
                    if (shape != StairsShape.STRAIGHT && half == Half.TOP)
                        yRot += 90;
                    yRot %= 360;
                    boolean uvlock = yRot != 0 || half == Half.TOP;

                    return ConfiguredModel.builder()
                            .modelFile(shape == StairsShape.STRAIGHT
                                    ? model : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? modelInner : modelOuter)
                            .rotationX(half == Half.BOTTOM ? 0 : 180)
                            .rotationY(yRot)
                            .uvLock(true)
                            .build();
                }, StairBlock.WATERLOGGED);
    }

    private void storageBrickModel(Block block, ResourceLocation mainTexture, ResourceLocation emptyTexture) {
        this.storageBrickModel(block, mainTexture, emptyTexture, false);
    }

    private void storageBrickModel(Block block, ResourceLocation mainTexture, ResourceLocation emptyTexture, boolean northWestMirrored) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc(northWestMirrored ? "block/cube_north_west_mirrored_all" : "block/cube_all"))
                .texture("all", mainTexture);
        BlockModelBuilder modelEmpty = models()
                .withExistingParent("empty_" + modelName,
                        northWestMirrored ? modLoc("block/cube_all_north_west_mirrored") : mcLoc("block/cube_all"))
                .texture("all", emptyTexture);
        if (northWestMirrored)
            modelEmpty.texture("mirrored", emptyTexture.withSuffix("_mirrored"));

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).addModels(new ConfiguredModel(modelEmpty));
    }

    private void storageBrickSandstoneModel(Block block, ResourceLocation mainTexture, ResourceLocation topTexture, ResourceLocation emptyTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, mcLoc("block/cube_all"))
                .texture("all", mainTexture);
        ModelFile modelEmpty = models()
                .withExistingParent("empty_" + modelName, mcLoc("block/cube_bottom_top"))
                .texture("bottom", topTexture).texture("side", emptyTexture).texture("top", topTexture);

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);
        variantBuilder.partialState().with(QuestionBlock.EMPTY, false).addModels(new ConfiguredModel(model));
        variantBuilder.partialState().with(QuestionBlock.EMPTY, true).addModels(new ConfiguredModel(modelEmpty));
    }

    private void trampolineCapRedModel(Block block, ResourceLocation activeTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_trampoline_cap"))
                .texture("mushroom", activeTexture);
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", modLoc("block/template_trampoline_cap"))
                .texture("mushroom", activeTexture + "_off");

        simpleBlockItem(block, model);

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = state.getValue(BlockStatePropertyRegistry.ACTIVE);
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void trampolineCapBlueModel(Block block, ResourceLocation activeTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_trampoline_cap"))
                .texture("mushroom", activeTexture);
        ModelFile modelOff = models()
                .withExistingParent(modelName + "_off", modLoc("block/template_trampoline_cap"))
                .texture("mushroom", activeTexture + "_off");

        this.getVariantBuilder(block).forAllStates(state -> {
            boolean isActive = !state.getValue(BlockStatePropertyRegistry.ACTIVE);
            return ConfiguredModel.builder().modelFile(isActive ? model : modelOff).build();
        });
    }

    private void wallMirroredNSModel(Block block, ResourceLocation mainTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName, modLoc("block/template_wall_post_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelSide = models()
                .withExistingParent(modelName + "_side", modLoc("block/template_wall_side_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelSideTall = models()
                .withExistingParent(modelName + "_side_tall", modLoc("block/template_wall_side_tall_mirrored_ns"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");
        ModelFile modelInventory = models()
                .withExistingParent(modelName + "_inventory", modLoc("block/wall_mirrored_ns_inventory"))
                .texture("main", mainTexture).texture("mirrored", mainTexture + "_mirrored");

        simpleBlockItem(block, modelInventory);

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block)
                .part().modelFile(model).addModel()
                .condition(WallBlock.UP, true).end();
        WALL_PROPS.entrySet().stream()
                .filter(e -> e.getKey().getAxis().isHorizontal())
                .forEach(e -> {
                    wallSidePart(builder, modelSide, e, WallSide.LOW);
                    wallSidePart(builder, modelSideTall, e, WallSide.TALL);
                });
    }

    private void stairsBottomTopBlock(StairBlock block, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile stairs = models().stairs(name, side, bottom, top);
        ModelFile inner = models().stairsInner(name + "_inner", side, bottom, top);
        ModelFile outer = models().stairsOuter(name + "_outer", side, bottom, top);
        ModelFile stairsTop = models().stairs(name + "_top", side, top, bottom);
        ModelFile innerTop = models().stairsInner(name + "_inner_top", side, top, bottom);
        ModelFile outerTop = models().stairsOuter(name + "_outer_top", side, top, bottom);

        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(StairBlock.FACING);
            Half half = state.getValue(StairBlock.HALF);
            StairsShape shape = state.getValue(StairBlock.SHAPE);
            boolean upper = half == Half.TOP;

            int yRot = (int) facing.getClockWise().toYRot();
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) yRot += 270;
            if (shape != StairsShape.STRAIGHT && upper) yRot += 90;
            yRot %= 360;

            ModelFile model = switch (shape) {
                case STRAIGHT -> upper ? stairsTop : stairs;
                case INNER_LEFT, INNER_RIGHT -> upper ? innerTop : inner;
                default -> upper ? outerTop : outer;
            };

            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(upper ? 180 : 0).rotationY(yRot)
                    .uvLock(yRot != 0 || upper).build();
        }, StairBlock.WATERLOGGED);
    }

    private void wallBottomTopModel(Block block, ResourceLocation sideTexture, ResourceLocation bottomTexture, ResourceLocation topTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile model = models()
                .withExistingParent(modelName + "_post", modLoc("block/template_wall_post_bottom_top"))
                .texture("side", sideTexture).texture("bottom", bottomTexture).texture("top", topTexture);
        ModelFile modelSide = models()
                .withExistingParent(modelName + "_side", modLoc("block/template_wall_side_bottom_top"))
                .texture("side", sideTexture).texture("bottom", bottomTexture).texture("top", topTexture);
        ModelFile modelSideTall = models()
                .withExistingParent(modelName + "_side_tall", modLoc("block/template_wall_side_tall_bottom_top"))
                .texture("side", sideTexture).texture("bottom", bottomTexture).texture("top", topTexture);
        ModelFile modelInventory = models()
                .withExistingParent(modelName + "_inventory", modLoc("block/wall_bottom_top_inventory"))
                .texture("side", sideTexture).texture("bottom", bottomTexture).texture("top", topTexture);

        simpleBlockItem(block, modelInventory);

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block)
                .part().modelFile(model).addModel()
                .condition(WallBlock.UP, true).end();
        WALL_PROPS.entrySet().stream()
                .filter(e -> e.getKey().getAxis().isHorizontal())
                .forEach(e -> {
                    wallSidePart(builder, modelSide, e, WallSide.LOW);
                    wallSidePart(builder, modelSideTall, e, WallSide.TALL);
                });
    }

    private void wallSidePart(MultiPartBlockStateBuilder builder, ModelFile model, Map.Entry<Direction, Property<WallSide>> entry, WallSide height) {
        builder.part()
                .modelFile(model)
                .rotationY((((int) entry.getKey().toYRot()) + 180) % 360)
                .uvLock(true)
                .addModel()
                .condition(entry.getValue(), height);
    }

    private void warpPipeModel(Block block, ResourceLocation entranceTexture, ResourceLocation bottomTexture,
                               ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation topClosedTexture) {
        String baseName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        Map<String, ModelFile> modelCache = new HashMap<>();
        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);

        for (Direction direction : Direction.values()) {
            int xRot = getXRotation(direction);
            int yRot = getYRotation(direction);

            for (boolean entrance : new boolean[]{false, true}) {
                for (boolean closed : new boolean[]{false, true}) {
                    String modelName = baseName + "_"
                            + direction.getName()
                            + (entrance ? "_entrance" : "")
                            + (entrance ? (closed ? "_closed" : "") : "");

                    ModelFile model = modelCache.computeIfAbsent(modelName, name -> {
                        ResourceLocation side = entrance ? entranceTexture : sideTexture;
                        ResourceLocation top = entrance ? (closed ? topClosedTexture : topTexture) : bottomTexture;
                        return this.createWarpPipeModel(name, bottomTexture, side, top, direction);
                    });

                    variantBuilder.partialState()
                            .with(WarpPipeBlock.FACING, direction)
                            .with(WarpPipeBlock.ENTRANCE, entrance)
                            .with(WarpPipeBlock.CLOSED, closed)
                            .addModels(new ConfiguredModel(model, xRot, yRot, false));
                }
            }
        }

        ModelFile itemModel = modelCache.get(baseName + "_up_entrance");
        this.simpleBlockItem(block, itemModel);
    }

    private ModelFile createWarpPipeModel(String name, ResourceLocation bottom, ResourceLocation side,
                                          ResourceLocation top, Direction blockDir) {
        return models()
                .withExistingParent(name, mcLoc("minecraft:block/block"))
                .texture("bottom", bottom)
                .texture("side", side)
                .texture("top", top)
                .texture("particle", side)

                .element()
                .from(0, 0, 0)
                .to(16, 16, 16)

                .face(Direction.UP)
                .texture("#top")
                .uvs(getU1(blockDir, Direction.UP), getV1(blockDir, Direction.UP),
                        getU2(blockDir, Direction.UP), getV2(blockDir, Direction.UP))
                .cullface(Direction.UP)
                .end()

                .face(Direction.DOWN)
                .texture("#bottom")
                .uvs(getU1(blockDir, Direction.DOWN), getV1(blockDir, Direction.DOWN),
                        getU2(blockDir, Direction.DOWN), getV2(blockDir, Direction.DOWN))
                .cullface(Direction.DOWN)
                .end()

                .face(Direction.NORTH)
                .texture("#side")
                .uvs(getU1(blockDir, Direction.NORTH), getV1(blockDir, Direction.NORTH),
                        getU2(blockDir, Direction.NORTH), getV2(blockDir, Direction.NORTH))
                .cullface(Direction.NORTH)
                .end()

                .face(Direction.SOUTH)
                .texture("#side")
                .uvs(getU1(blockDir, Direction.SOUTH), getV1(blockDir, Direction.SOUTH),
                        getU2(blockDir, Direction.SOUTH), getV2(blockDir, Direction.SOUTH))
                .cullface(Direction.SOUTH)
                .end()

                .face(Direction.WEST)
                .texture("#side")
                .uvs(getU1(blockDir, Direction.WEST), getV1(blockDir, Direction.WEST),
                        getU2(blockDir, Direction.WEST), getV2(blockDir, Direction.WEST))
                .cullface(Direction.WEST)
                .end()

                .face(Direction.EAST)
                .texture("#side")
                .uvs(getU1(blockDir, Direction.EAST), getV1(blockDir, Direction.EAST),
                        getU2(blockDir, Direction.EAST), getV2(blockDir, Direction.EAST))
                .cullface(Direction.EAST)
                .end()
                .end();
    }

    private void waterSpoutModel(Block block, ResourceLocation sideTexture, ResourceLocation topTexture, ResourceLocation splashTexture) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile[] side = this.waterSpoutParts(modelName, "_side", sideTexture, topTexture, splashTexture);
        ModelFile[] sideLeft = this.waterSpoutParts(modelName, "_side_left", sideTexture, topTexture, splashTexture);
        ModelFile[] sideRight = this.waterSpoutParts(modelName, "_side_right", sideTexture, topTexture, splashTexture);
        ModelFile topCenter = this.waterSpoutPart(modelName, "_top_center", sideTexture, topTexture, splashTexture);
        ModelFile[] topEdge = this.waterSpoutParts(modelName, "_top_edge", sideTexture, topTexture, splashTexture);
        ModelFile[] topCorner = this.waterSpoutParts(modelName, "_top_corner", sideTexture, topTexture, splashTexture);
        ModelFile[] splash = this.waterSpoutParts(modelName, "_splash", sideTexture, topTexture, splashTexture);
        ModelFile[] splashLeft = this.waterSpoutParts(modelName, "_splash_left", sideTexture, topTexture, splashTexture);
        ModelFile[] splashRight = this.waterSpoutParts(modelName, "_splash_right", sideTexture, topTexture, splashTexture);
        ModelFile[] splashExtendLeft = this.waterSpoutParts(modelName, "_splash_extend_left", sideTexture, topTexture, splashTexture);
        ModelFile[] splashExtendRight = this.waterSpoutParts(modelName, "_splash_extend_right", sideTexture, topTexture, splashTexture);

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);

        for (Direction facing : Direction.values()) {
            builder.part().modelFile(topCenter).rotationX(WaterSpoutBlock.getModelXRotation(facing))
                    .rotationY(WaterSpoutBlock.getModelYRotation(facing)).addModel()
                    .condition(WaterSpoutBlock.FACING, facing).condition(BlockStatePropertyRegistry.TOP, true).end();

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BooleanProperty property = PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
                BooleanProperty left = PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getCounterClockWise());
                BooleanProperty right = PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getClockWise());
                int[] rotation = this.waterSpoutRotation(facing, direction);

                this.waterSpoutPart(builder, side, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(property, false).end();
                this.waterSpoutPart(builder, sideLeft, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(property, true).condition(left, false).end();
                this.waterSpoutPart(builder, sideRight, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(property, true).condition(right, false).end();
                this.waterSpoutPart(builder, topEdge, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, true).end();
                this.waterSpoutPart(builder, topCorner, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, true).condition(right, true).end();
                this.waterSpoutPart(builder, splash, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, false).end();
                this.waterSpoutPart(builder, splashLeft, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, false).condition(left, false).end();
                this.waterSpoutPart(builder, splashRight, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, false).condition(right, false).end();
                this.waterSpoutPart(builder, splashExtendLeft, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, false).condition(left, true).end();
                this.waterSpoutPart(builder, splashExtendRight, rotation).condition(WaterSpoutBlock.FACING, facing)
                        .condition(BlockStatePropertyRegistry.TOP, true).condition(property, false).condition(right, true).end();
            }
        }
    }

    private MultiPartBlockStateBuilder.PartBuilder waterSpoutPart(MultiPartBlockStateBuilder builder, ModelFile[] models, int[] rotation) {
        return builder.part().modelFile(models[rotation[0]]).rotationX(rotation[1]).rotationY(rotation[2]).addModel();
    }

    private int[] waterSpoutRotation(Direction facing, Direction local) {
        Direction target = WaterSpoutBlock.getWorldSide(facing, local);

        for (int base = 0; base < 2; base++) {
            Direction baseDirection = base == 0 ? Direction.NORTH : Direction.EAST;
            for (int x = 0; x < 360; x += 90) {
                for (int y = 0; y < 360; y += 90) {
                    if (WaterSpoutBlock.rotateDirection(Direction.UP, x, y) == facing
                            && WaterSpoutBlock.rotateDirection(baseDirection, x, y) == target)
                        return new int[]{base, x, y};
                }
            }
        }
        throw new IllegalStateException("No water spout rotation for " + facing + " " + local);
    }

    private ModelFile[] waterSpoutParts(String modelName, String suffix, ResourceLocation sideTexture,
                                        ResourceLocation topTexture, ResourceLocation splashTexture) {
        return new ModelFile[]{this.waterSpoutPart(modelName, suffix, sideTexture, topTexture, splashTexture),
                this.waterSpoutPart(modelName, suffix + "_east", sideTexture, topTexture, splashTexture)};
    }

    private ModelFile waterSpoutPart(String modelName, String suffix, ResourceLocation sideTexture,
                                     ResourceLocation topTexture, ResourceLocation splashTexture) {
        return models().withExistingParent(modelName + suffix, modLoc("block/template_water_spout" + suffix))
                .texture("side", sideTexture).texture("top", topTexture).texture("splash", splashTexture)
                .texture("particle", sideTexture);
    }

    // Unfinished
    private void clearWarpPipeModel(Block block) {
        String modelName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        ModelFile baseModel = models()
                .withExistingParent(modelName, modLoc("block/clear_warp_pipe/clear_warp_pipe"));

        ModelFile entranceModel = models()
                .withExistingParent(modelName + "_entrance", modLoc("block/clear_warp_pipe/clear_warp_pipe_entrance"));

        ModelFile closedModel = models()
                .withExistingParent(modelName + "_closed", modLoc("block/clear_warp_pipe/clear_warp_pipe_closed"));

        ModelFile entranceClosedModel = models()
                .withExistingParent(modelName + "_entrance_closed", modLoc("block/clear_warp_pipe/clear_warp_pipe_entrance_closed"));

        // Directional Models
        ModelFile northModel = models()
                .withExistingParent(modelName + "_n", modLoc("block/clear_warp_pipe/clear_warp_pipe_n"));
        ModelFile southModel = models()
                .withExistingParent(modelName + "_s", modLoc("block/clear_warp_pipe/clear_warp_pipe_s"));
        ModelFile eastModel = models()
                .withExistingParent(modelName + "_e", modLoc("block/clear_warp_pipe/clear_warp_pipe_e"));
        ModelFile westModel = models()
                .withExistingParent(modelName + "_w", modLoc("block/clear_warp_pipe/clear_warp_pipe_w"));
        ModelFile upModel = models()
                .withExistingParent(modelName + "_u", modLoc("block/clear_warp_pipe/clear_warp_pipe_u"));
        ModelFile downModel = models()
                .withExistingParent(modelName + "_d", modLoc("block/clear_warp_pipe/clear_warp_pipe_d"));

        // Multi-direction Models
        ModelFile nsModel = models()
                .withExistingParent(modelName + "_ns", modLoc("block/clear_warp_pipe/clear_warp_pipe_ns"));
        ModelFile ewModel = models()
                .withExistingParent(modelName + "_ew", modLoc("block/clear_warp_pipe/clear_warp_pipe_ew"));
        ModelFile udModel = models()
                .withExistingParent(modelName + "_ud", modLoc("block/clear_warp_pipe/clear_warp_pipe_ud"));
        ModelFile nsewModel = models()
                .withExistingParent(modelName + "_nsew", modLoc("block/clear_warp_pipe/clear_warp_pipe_nsew"));

        VariantBlockStateBuilder variantBuilder = this.getVariantBuilder(block);

        // Base Pipe (No entrance or closed)
        variantBuilder.partialState()
                .addModels(new ConfiguredModel(baseModel));

        // Entrance Open and Closed Variants
        variantBuilder.partialState().with(ClearWarpPipeBlock.ENTRANCE, true)
                .with(ClearWarpPipeBlock.CLOSED, false)
                .addModels(new ConfiguredModel(entranceModel));

        variantBuilder.partialState().with(ClearWarpPipeBlock.ENTRANCE, true)
                .with(ClearWarpPipeBlock.CLOSED, true)
                .addModels(new ConfiguredModel(entranceClosedModel));

        // Closed Pipe Variant (without "entrance")
        variantBuilder.partialState().with(ClearWarpPipeBlock.CLOSED, true)
                .addModels(new ConfiguredModel(closedModel));

        // Single Connection States
        variantBuilder.partialState().with(ClearWarpPipeBlock.NORTH, true)
                .addModels(new ConfiguredModel(northModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.SOUTH, true)
                .addModels(new ConfiguredModel(southModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.EAST, true)
                .addModels(new ConfiguredModel(eastModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.WEST, true)
                .addModels(new ConfiguredModel(westModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.UP, true)
                .addModels(new ConfiguredModel(upModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.DOWN, true)
                .addModels(new ConfiguredModel(downModel));

        // Multi-Directional Connection States
        variantBuilder.partialState().with(ClearWarpPipeBlock.NORTH, true).with(ClearWarpPipeBlock.SOUTH, true)
                .addModels(new ConfiguredModel(nsModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.EAST, true).with(ClearWarpPipeBlock.WEST, true)
                .addModels(new ConfiguredModel(ewModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.UP, true).with(ClearWarpPipeBlock.DOWN, true)
                .addModels(new ConfiguredModel(udModel));
        variantBuilder.partialState().with(ClearWarpPipeBlock.NORTH, true).with(ClearWarpPipeBlock.SOUTH, true)
                .with(ClearWarpPipeBlock.EAST, true).with(ClearWarpPipeBlock.WEST, true)
                .addModels(new ConfiguredModel(nsewModel));
    }

    private int getXRotation(Direction direction) {
        return switch (direction) {
            case UP -> 0;
            case DOWN -> 180;
            case NORTH, SOUTH, EAST, WEST -> 90;
        };
    }

    private int getYRotation(Direction direction) {
        return switch (direction) {
            case NORTH -> 0;
            case SOUTH -> 180;
            case EAST -> 90;
            case WEST -> 270;
            default -> 0;
        };
    }

    private Direction rotateFace(Direction face, Direction blockDir) {
        if (blockDir == Direction.DOWN)
            return face;
        if (blockDir == Direction.UP)
            return face;

        return switch (blockDir) {
            case NORTH -> face;
            case SOUTH -> face.getOpposite();
            case WEST  -> rotateY(face, 90);
            case EAST  -> rotateY(face, -90);
            default -> face;
        };
    }

    private Direction rotateY(Direction direction, int degrees) {
        if (direction.getAxis().isVertical())
            return direction;
        int steps = ((degrees / 90) % 4 + 4) % 4;

        Direction result = direction;
        for (int i = 0; i < steps; i++) {
            result = result.getClockWise();
        }
        return result;
    }

    private Direction.Axis getFlipAxis(Direction blockDir, Direction faceDir) {
        return switch (blockDir) {
            case UP -> faceDir == Direction.NORTH ? Direction.Axis.Z
                    : faceDir == Direction.WEST ? Direction.Axis.X : null;
            case DOWN -> faceDir == Direction.NORTH ? Direction.Axis.Z
                    : faceDir == Direction.EAST ? Direction.Axis.X : null;
            case NORTH -> faceDir == Direction.NORTH ? Direction.Axis.Z
                    : faceDir == Direction.WEST ? Direction.Axis.X : null;
            case SOUTH -> faceDir == Direction.NORTH ? Direction.Axis.Z
                    : faceDir == Direction.EAST ? Direction.Axis.X : null;
            case EAST -> faceDir == Direction.EAST ? Direction.Axis.Z
                    : faceDir == Direction.SOUTH ? Direction.Axis.Z : null;
            case WEST -> faceDir == Direction.EAST ? Direction.Axis.Z
                    : faceDir == Direction.NORTH ? Direction.Axis.Z : null;
            default -> null;
        };
    }

    private boolean flipU(Direction faceDir, Direction.Axis axis) {
        if (axis == null) return false;

        return switch (faceDir) {
            case UP, DOWN -> axis == Direction.Axis.X || axis == Direction.Axis.Z || axis == Direction.Axis.Y;
            case NORTH, SOUTH, EAST, WEST -> axis == Direction.Axis.X || axis == Direction.Axis.Z;
        };
    }

    private boolean flipV(Direction faceDir, Direction.Axis axis) {
        if (axis == null) return false;

        return switch (faceDir) {
            case UP -> axis == Direction.Axis.X || axis == Direction.Axis.Z || axis == Direction.Axis.Y;
            case NORTH, SOUTH, EAST, WEST, DOWN -> axis == Direction.Axis.Y;
        };
    }

    private float getU1(Direction blockDir, Direction faceDir) {
        Direction rotated = rotateFace(faceDir, blockDir);
        return flipU(rotated, getFlipAxis(blockDir, rotated)) ? 16f : 0f;
    }

    private float getU2(Direction blockDir, Direction faceDir) {
        Direction rotated = rotateFace(faceDir, blockDir);
        return flipU(rotated, getFlipAxis(blockDir, rotated)) ? 0f : 16f;
    }

    private float getV1(Direction blockDir, Direction faceDir) {
        Direction rotated = rotateFace(faceDir, blockDir);
        return flipV(rotated, getFlipAxis(blockDir, rotated)) ? 16f : 0f;
    }

    private float getV2(Direction blockDir, Direction faceDir) {
        Direction rotated = rotateFace(faceDir, blockDir);
        return flipV(rotated, getFlipAxis(blockDir, rotated)) ? 0f : 16f;
    }

    private ResourceLocation textureOrDefault(ResourceLocation texture, ResourceLocation defaultTexture) {
        return this.models().existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")
                ? texture : defaultTexture;
    }

    private void superMushroomStemModel(Block block) {
        String modelName = this.name(block);
        String skirtName = modelName.replace("stem", "skirt");
        ResourceLocation stemTexture = this.textureOrDefault(blockTexture(block), modLoc("block/super_mushroom_stem")),
                insideTexture = this.textureOrDefault(texture(block, "_inside"), modLoc("block/super_mushroom_stem_inside")),
                skirtTexture = this.textureOrDefault(modLoc("block/" + skirtName), modLoc("block/super_mushroom_skirt")),
                skirtTopTexture = this.textureOrDefault(modLoc("block/" + skirtName + "_top"), modLoc("block/super_mushroom_skirt_top"));

        ModelFile modelInventory = models()
                .withExistingParent(modelName + "_inventory", mcLoc("block/cube_bottom_top"))
                .texture("side", skirtTexture).texture("bottom", stemTexture).texture("top", skirtTopTexture)
                .texture("particle", stemTexture);

        simpleBlockItem(block, modelInventory);
        this.superMushroomStemParts(this.getMultipartBuilder(block), modelName, skirtName,
                stemTexture, insideTexture, skirtTexture, skirtTopTexture, null);
    }

    private int horizontalRotation(Direction from, Direction to) {
        return ((to.get2DDataValue() - from.get2DDataValue() + 4) % 4) * 90;
    }

    private void superMushroomCapModels(Block... blocks) {
        ResourceLocation insideTexture = modLoc("block/super_mushroom_block_inside");
        ModelFile modelInside = models()
                .withExistingParent("super_mushroom_block_inside", mcLoc("block/mushroom_block_inside"))
                .texture("texture", insideTexture).texture("particle", insideTexture);

        for (Block block : blocks)
            this.superMushroomCapModel(block, insideTexture, modelInside);
    }

    private void mushroomTrampolineModel(Block block) {
        ResourceLocation insideTexture = texture(block, "_inside");
        ModelFile modelInside = models()
                .withExistingParent(this.name(block) + "_inside", mcLoc("block/mushroom_block_inside"))
                .texture("texture", insideTexture).texture("particle", blockTexture(block));

        this.superMushroomCapModel(block, insideTexture, modelInside);
    }

    private void superMushroomCapModel(Block block, ResourceLocation insideTexture, ModelFile modelInside) {
        String modelName = this.name(block);
        ResourceLocation capTexture = texture(block, "_cap");
        ResourceLocation topTexture = this.textureOrDefault(texture(block, "_top"), blockTexture(block));

        ModelFile modelSide = models()
                .withExistingParent(modelName, mcLoc("block/template_single_face"))
                .texture("texture", blockTexture(block));
        ModelFile modelCap = models()
                .withExistingParent(modelName + "_cap", mcLoc("block/template_single_face"))
                .texture("texture", capTexture).texture("particle", blockTexture(block));
        ModelFile modelTop = models()
                .withExistingParent(modelName + "_top", mcLoc("block/template_single_face"))
                .texture("texture", topTexture).texture("particle", blockTexture(block));
        ModelFile modelInventory = models()
                .withExistingParent(modelName + "_inventory", mcLoc("block/cube_bottom_top"))
                .texture("side", capTexture).texture("bottom", insideTexture).texture("top", topTexture)
                .texture("particle", blockTexture(block));

        simpleBlockItem(block, modelInventory);

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty property = PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
            int yRot = ((int) direction.toYRot() + 180) % 360;

            builder.part().modelFile(modelSide).rotationY(yRot).uvLock(true).addModel()
                    .condition(property, true).condition(SuperMushroomCapBlock.BOTTOM, false).end();
            builder.part().modelFile(modelCap).rotationY(yRot).uvLock(true).addModel()
                    .condition(property, true).condition(SuperMushroomCapBlock.BOTTOM, true).end();
            builder.part().modelFile(modelInside).rotationY(yRot).addModel()
                    .condition(property, false).end();
        }

        builder.part().modelFile(modelTop).rotationX(270).uvLock(true).addModel()
                .condition(SuperMushroomCapBlock.UP, true).end();
        builder.part().modelFile(modelInside).rotationX(270).addModel()
                .condition(SuperMushroomCapBlock.UP, false).end();
        builder.part().modelFile(modelTop).rotationX(90).uvLock(true).addModel()
                .condition(SuperMushroomCapBlock.DOWN, true).condition(SuperMushroomCapBlock.BOTTOM, false).end();
        builder.part().modelFile(modelInside).rotationX(90).addModel()
                .condition(SuperMushroomCapBlock.DOWN, true).condition(SuperMushroomCapBlock.BOTTOM, true).end();
        builder.part().modelFile(modelInside).rotationX(90).addModel()
                .condition(SuperMushroomCapBlock.DOWN, false).end();
    }

    private void superMushroomModels(Block... blocks) {
        ResourceLocation stemTexture = modLoc("block/super_mushroom_thin_stem");
        ModelFile modelStem = models()
                .withExistingParent("super_mushroom_thin_stem", modLoc("block/template_super_mushroom_stem"))
                .texture("stem", stemTexture).texture("particle", stemTexture);

        for (Block block : blocks) {
            ModelFile model = models()
                    .withExistingParent(this.name(block), modLoc("block/template_super_mushroom"))
                    .texture("main", blockTexture(block)).texture("bottom", texture(block, "_bottom"))
                    .texture("particle", blockTexture(block));

            this.getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(state.getValue(SuperMushroomBlock.TOP) ? model : modelStem).build());
        }
    }

    private void mushroomTrampolinePlantModel(Block block, boolean onWhenActive, boolean isMega) {
        String modelName = this.name(block);
        String stemName = isMega ? "mega_mushroom_stem" : "super_mushroom_thin_stem";
        ResourceLocation stemTexture = modLoc("block/" + stemName);
        ResourceLocation template = modLoc(isMega ? "block/template_mega_mushroom" : "block/template_super_mushroom");

        ModelFile modelStem = models()
                .withExistingParent(stemName, modLoc(isMega ? "block/template_mega_mushroom_stem" : "block/template_super_mushroom_stem"))
                .texture("stem", stemTexture).texture("particle", stemTexture);
        BlockModelBuilder model = models().withExistingParent(modelName, template)
                .texture("main", blockTexture(block)).texture("bottom", texture(block, "_bottom"))
                .texture("particle", blockTexture(block));
        BlockModelBuilder modelOff = models().withExistingParent(modelName + "_off", template)
                .texture("main", texture(block, "_off")).texture("bottom", texture(block, "_bottom_off"))
                .texture("particle", texture(block, "_off"));

        if (isMega) {
            model.texture("top", texture(block, "_top"));
            modelOff.texture("top", texture(block, "_top_off"));
        }

        this.getVariantBuilder(block).forAllStates(state -> {
            if (!state.getValue(SuperMushroomBlock.TOP))
                return ConfiguredModel.builder().modelFile(modelStem).build();
            boolean isOn = state.getValue(BlockStatePropertyRegistry.ACTIVE) == onWhenActive;
            return ConfiguredModel.builder().modelFile(isOn ? model : modelOff).build();
        });
    }

    private void pottedMushroomTrampolinePlantModel(Block block, boolean onWhenActive, boolean isMega) {
        String modelName = this.name(block);
        Block mushroom = ((FlowerPotBlock) block).getPotted();
        ResourceLocation template = modLoc(isMega ? "block/template_potted_mega_mushroom" : "block/template_potted_super_mushroom");

        BlockModelBuilder model = models().withExistingParent(modelName, template)
                .texture("main", blockTexture(mushroom)).texture("bottom", texture(mushroom, "_bottom"));
        BlockModelBuilder modelOff = models().withExistingParent(modelName + "_off", template)
                .texture("main", texture(mushroom, "_off")).texture("bottom", texture(mushroom, "_bottom_off"));

        if (isMega) {
            model.texture("top", texture(mushroom, "_top"));
            modelOff.texture("top", texture(mushroom, "_top_off"));
        }

        this.getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(BlockStatePropertyRegistry.ACTIVE) == onWhenActive ? model : modelOff).build());
    }

    private void megaMushroomModels(Block... blocks) {
        ResourceLocation stemTexture = modLoc("block/mega_mushroom_stem");
        ModelFile modelStem = models()
                .withExistingParent("mega_mushroom_stem", modLoc("block/template_mega_mushroom_stem"))
                .texture("stem", stemTexture).texture("particle", stemTexture);

        for (Block block : blocks) {
            ModelFile model = models()
                    .withExistingParent(this.name(block), modLoc("block/template_mega_mushroom"))
                    .texture("main", blockTexture(block)).texture("bottom", texture(block, "_bottom"))
                    .texture("top", texture(block, "_top")).texture("particle", blockTexture(block));

            this.getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(state.getValue(MegaMushroomBlock.TOP) ? model : modelStem).build());
        }
    }

    private void pottedSuperMushroomModels(Block... blocks) {
        for (Block block : blocks) {
            Block mushroom = ((FlowerPotBlock) block).getPotted();

            this.simpleBlock(block, models()
                    .withExistingParent(this.name(block), modLoc("block/template_potted_super_mushroom"))
                    .texture("main", blockTexture(mushroom)).texture("bottom", texture(mushroom, "_bottom")));
        }
    }

    private void pottedMegaMushroomModels(Block... blocks) {
        for (Block block : blocks) {
            Block mushroom = ((FlowerPotBlock) block).getPotted();

            this.simpleBlock(block, models()
                    .withExistingParent(this.name(block), modLoc("block/template_potted_mega_mushroom"))
                    .texture("main", blockTexture(mushroom)).texture("bottom", texture(mushroom, "_bottom"))
                    .texture("top", texture(mushroom, "_top")));
        }
    }

    private void onOffMushroomStemModel(Block block, boolean onWhenActive) {
        String modelName = this.name(block);
        String skirtName = modelName.replace("stem", "skirt");
        ResourceLocation offStemTexture = modLoc("block/super_mushroom_stem"),
                offInsideTexture = modLoc("block/super_mushroom_stem_inside");
        ResourceLocation stemTexture = this.textureOrDefault(blockTexture(block), offStemTexture),
                insideTexture = this.textureOrDefault(texture(block, "_inside"), offInsideTexture),
                skirtTexture = this.textureOrDefault(modLoc("block/" + skirtName), modLoc("block/super_mushroom_skirt")),
                skirtTopTexture = this.textureOrDefault(modLoc("block/" + skirtName + "_top"), modLoc("block/super_mushroom_skirt_top"));

        ModelFile modelInventory = models()
                .withExistingParent(modelName + "_inventory", mcLoc("block/cube_bottom_top"))
                .texture("side", skirtTexture).texture("bottom", stemTexture).texture("top", skirtTopTexture)
                .texture("particle", stemTexture);

        simpleBlockItem(block, modelInventory);

        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block);
        this.superMushroomStemParts(builder, modelName, skirtName,
                stemTexture, insideTexture, skirtTexture, skirtTopTexture, onWhenActive);
        this.superMushroomStemParts(builder, "super_mushroom_stem", "super_mushroom_skirt_off", offStemTexture, offInsideTexture,
                modLoc("block/super_mushroom_skirt_off"), modLoc("block/super_mushroom_skirt_top_off"), !onWhenActive);
    }

    private void superMushroomStemParts(MultiPartBlockStateBuilder builder, String modelName, String skirtName,
                                        ResourceLocation stemTexture, ResourceLocation insideTexture,
                                        ResourceLocation skirtTexture, ResourceLocation skirtTopTexture,
                                        @Nullable Boolean active) {
        ModelFile modelStem = models()
                .withExistingParent(modelName, mcLoc("block/template_single_face")).texture("texture", stemTexture);
        ModelFile modelStemHorizontal = models()
                .withExistingParent(modelName + "_horizontal", modLoc("block/template_single_face_east"))
                .texture("texture", stemTexture);
        ModelFile modelSkirt = models()
                .withExistingParent(skirtName, mcLoc("block/template_single_face"))
                .texture("texture", skirtTexture).texture("particle", stemTexture);
        ModelFile modelSkirtHorizontal = models()
                .withExistingParent(skirtName + "_horizontal", modLoc("block/template_single_face_east"))
                .texture("texture", skirtTexture).texture("particle", stemTexture);
        ModelFile modelSkirtTop = models()
                .withExistingParent(skirtName + "_top", mcLoc("block/template_single_face"))
                .texture("texture", skirtTopTexture).texture("particle", stemTexture);
        ModelFile modelInside = models()
                .withExistingParent(modelName + "_inside", mcLoc("block/mushroom_block_inside"))
                .texture("texture", insideTexture).texture("particle", stemTexture);

        for (Direction face : Direction.values()) {
            BooleanProperty faceProperty = PipeBlock.PROPERTY_BY_DIRECTION.get(face);
            int faceRotX = face == Direction.UP ? 270 : face == Direction.DOWN ? 90 : 0;
            int faceRotY = face.getAxis().isVertical() ? 0 : this.horizontalRotation(Direction.NORTH, face);

            ConfiguredModel.Builder<MultiPartBlockStateBuilder.PartBuilder> insidePart = builder.part()
                    .modelFile(modelInside).rotationX(faceRotX).rotationY(faceRotY);
            this.withActive(insidePart.addModel().condition(faceProperty, false), active).end();

            for (Direction facing : Direction.values()) {
                for (boolean end : new boolean[]{false, true}) {
                    ModelFile model = end ? modelSkirt : modelStem;
                    int rotX = faceRotX, rotY = faceRotY;

                    if (face == facing)
                        model = end ? modelSkirtTop : modelStem;
                    else if (face == facing.getOpposite())
                        model = modelStem;
                    else if (facing == Direction.DOWN) {
                        rotX = 180;
                        rotY = this.horizontalRotation(Direction.SOUTH, face);
                    } else if (facing.getAxis().isHorizontal() && face == Direction.UP)
                        rotY = this.horizontalRotation(Direction.SOUTH, facing);
                    else if (facing.getAxis().isHorizontal() && face == Direction.DOWN)
                        rotY = this.horizontalRotation(Direction.NORTH, facing);
                    else if (facing.getAxis().isHorizontal()) {
                        int steps = this.horizontalRotation(Direction.EAST, face) / 90;
                        Direction textureUp = Direction.from2DDataValue((facing.get2DDataValue() - steps + 4) % 4);

                        model = end ? modelSkirtHorizontal : modelStemHorizontal;
                        rotX = textureUp == Direction.NORTH ? 90 : 270;
                        rotY = steps * 90;
                    }

                    this.withActive(builder.part().modelFile(model).rotationX(rotX).rotationY(rotY).addModel()
                            .condition(faceProperty, true).condition(SuperMushroomStemBlock.FACING, facing)
                            .condition(SuperMushroomStemBlock.END, end), active).end();
                }
            }
        }
    }

    private MultiPartBlockStateBuilder.PartBuilder withActive(MultiPartBlockStateBuilder.PartBuilder part, @Nullable Boolean active) {
        return active == null ? part : part.condition(BlockStatePropertyRegistry.ACTIVE, active);
    }

    private void logBridgeBlockState(Block block, Map<String, ModelFile> bridgeModels) {
        this.getVariantBuilder(block).forAllStatesExcept(state -> {
            boolean xAxis = state.getValue(BridgeBlock.AXIS) == Direction.Axis.X;
            ConnectionBlockStates negative = state.getValue(LogBridgeBlock.NEGATIVE);
            ConnectionBlockStates positive = state.getValue(LogBridgeBlock.POSITIVE);
            String half = state.getValue(BridgeBlock.HALF) == HalfBlockStates.TOP ? "_top" : "";
            String suffix = xAxis
                    ? this.ropeSuffix("negative", positive, "positive", negative)
                    : this.ropeSuffix("negative", negative, "positive", positive);

            return ConfiguredModel.builder().modelFile(bridgeModels.get(half + suffix))
                    .rotationY(xAxis ? 90 : 0).uvLock(false).build();
        }, BridgeBlock.WATERLOGGED);
    }

    private void bridgeStairsBlockState(Block block, Map<String, ModelFile> stairModels) {
        this.getVariantBuilder(block)
                .forAllStatesExcept(state -> {
                    Direction facing = state.getValue(StairBlock.FACING);
                    Half half = state.getValue(StairBlock.HALF);
                    StairsShape shape = state.getValue(StairBlock.SHAPE);

                    int yRot = (int) facing.getClockWise().toYRot();
                    if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT)
                        yRot += 270;
                    if (shape != StairsShape.STRAIGHT && half == Half.TOP)
                        yRot += 90;
                    yRot %= 360;

                    String shapeSuffix = shape == StairsShape.STRAIGHT
                            ? "" : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? "_inner" : "_outer";
                    String ropeSuffix = this.ropeSuffix("below", state.getValue(LogBridgeStairBlock.BELOW),
                            "above", state.getValue(LogBridgeStairBlock.ABOVE));

                    return ConfiguredModel.builder().modelFile(stairModels.get(shapeSuffix + ropeSuffix))
                            .rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRot).uvLock(false).build();
                }, StairBlock.WATERLOGGED);
    }

    private String ropeSuffix(String firstName, ConnectionBlockStates first, String secondName, ConnectionBlockStates second) {
        return (first == ConnectionBlockStates.NONE ? "" : "_" + firstName + "_" + first.getSerializedName())
                + (second == ConnectionBlockStates.NONE ? "" : "_" + secondName + "_" + second.getSerializedName());
    }
}
