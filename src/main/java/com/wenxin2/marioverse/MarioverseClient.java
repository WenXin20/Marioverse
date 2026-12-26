package com.wenxin2.marioverse;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.wenxin2.marioverse.blocks.HedgeBlock;
import com.wenxin2.marioverse.blocks.client.BlockSpawnerScreen;
import com.wenxin2.marioverse.blocks.client.QuestionBlockScreen;
import com.wenxin2.marioverse.blocks.client.WarpPipeScreen;
import com.wenxin2.marioverse.blocks.entities.DisguisedBlockEntity;
import com.wenxin2.marioverse.client.ArrowAtlas;
import com.wenxin2.marioverse.client.TrimPaletteSpriteSource;
import com.wenxin2.marioverse.client.particles.EntityShatterParticle;
import com.wenxin2.marioverse.client.particles.GlowingSuspendedTownParticle;
import com.wenxin2.marioverse.client.particles.GravityParticle;
import com.wenxin2.marioverse.client.particles.LargeRewardParticle;
import com.wenxin2.marioverse.client.particles.MediumRewardParticle;
import com.wenxin2.marioverse.client.particles.NoMovementItemParticle;
import com.wenxin2.marioverse.client.particles.PollenParticle;
import com.wenxin2.marioverse.client.particles.RewardParticle;
import com.wenxin2.marioverse.client.particles.SuperStarGlintParticle;
import com.wenxin2.marioverse.client.particles.WarpLinkParticle;
import com.wenxin2.marioverse.client.particles.WarpStarParticle;
import com.wenxin2.marioverse.client.renderers.PaintingRippleRenderTypes;
import com.wenxin2.marioverse.client.renderers.blocks.ArrowSignBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.SnowmanBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.curios.OneUpRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.BlockSpawnerBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.CheckpointFlagBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.entities.SnowmanRenderer;
import com.wenxin2.marioverse.client.renderers.entities.ToadRenderer;
import com.wenxin2.marioverse.client.renderers.flags.FlagRenderTypes;
import com.wenxin2.marioverse.client.renderers.blocks.CoinBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.EnchantedCandyCaneBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.GoalPoleBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.PottedPiranhaPlantBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.StarCoinBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.blocks.WarpPipeBlockEntityRenderer;
import com.wenxin2.marioverse.client.renderers.curios.CostumeCurioRenderer;
import com.wenxin2.marioverse.client.renderers.entities.BooRenderer;
import com.wenxin2.marioverse.client.renderers.entities.CheepCheepRenderer;
import com.wenxin2.marioverse.client.renderers.entities.DeepCheepRenderer;
import com.wenxin2.marioverse.client.renderers.entities.DryBonesPartRenderer;
import com.wenxin2.marioverse.client.renderers.entities.DryBonesRenderer;
import com.wenxin2.marioverse.client.renderers.entities.EepCheepRenderer;
import com.wenxin2.marioverse.client.renderers.entities.FireGoombaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.GoombaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.HeftyGoombaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.IceCubeRenderer;
import com.wenxin2.marioverse.client.renderers.entities.KoopaShellRenderer;
import com.wenxin2.marioverse.client.renderers.entities.KoopaTroopaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.MegaGoombaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.MiniGoombaRenderer;
import com.wenxin2.marioverse.client.renderers.entities.PiranhaPlantRenderer;
import com.wenxin2.marioverse.client.renderers.entities.PokeyBodyRenderer;
import com.wenxin2.marioverse.client.renderers.entities.PokeyRenderer;
import com.wenxin2.marioverse.client.renderers.entities.PorcupufferRenderer;
import com.wenxin2.marioverse.client.renderers.entities.SpinyCheepCheepRenderer;
import com.wenxin2.marioverse.client.renderers.entities.SplunkinRenderer;
import com.wenxin2.marioverse.client.renderers.entities.WoodTypeBoatRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.DashMushroomRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.FireFlowerRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.IceFlowerRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.MegaMushroomRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.MiniMushroomRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.SuperMushroomRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.OneUpMushroomRenderer;
import com.wenxin2.marioverse.client.renderers.entities.power_ups.SuperStarRenderer;
import com.wenxin2.marioverse.client.renderers.entities.projectile.BouncingFireballRenderer;
import com.wenxin2.marioverse.client.renderers.entities.projectile.BouncingIceBallRenderer;
import com.wenxin2.marioverse.client.renderers.entities.projectile.LargeSnowballRenderer;
import com.wenxin2.marioverse.dynamic_pack.DynamicClientResources;
import com.wenxin2.marioverse.event_handlers.RegistryEventHandlers;
import com.wenxin2.marioverse.items.ChristmasHatItem;
import com.wenxin2.marioverse.items.PlasticBucketItem;
import com.wenxin2.marioverse.items.ScarfItem;
import com.wenxin2.marioverse.registries.BlockEntityRegistry;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.MenuRegistry;
import com.wenxin2.marioverse.registries.ParticleRegistry;
import java.util.Optional;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = Marioverse.MOD_ID, value = Dist.CLIENT)
public class MarioverseClient {
    public static void clientSetup(final FMLClientSetupEvent event) {
        CuriosRendererRegistry.register(ItemRegistry.ONE_UP_MUSHROOM.get(), OneUpRenderer::new);

        CuriosRendererRegistry.register(ItemRegistry.CHRISTMAS_HAT.get(), () -> new CostumeCurioRenderer(EquipmentSlot.HEAD));
        CuriosRendererRegistry.register(ItemRegistry.CROWN.get(), () -> new CostumeCurioRenderer(EquipmentSlot.HEAD));
        CuriosRendererRegistry.register(ItemRegistry.HAT.get(), () -> new CostumeCurioRenderer(EquipmentSlot.HEAD));
        CuriosRendererRegistry.register(ItemRegistry.PLASTIC_BUCKET.get(), () -> new CostumeCurioRenderer(EquipmentSlot.HEAD));

        CuriosRendererRegistry.register(ItemRegistry.BODICE.get(), () -> new CostumeCurioRenderer(EquipmentSlot.CHEST));
        CuriosRendererRegistry.register(ItemRegistry.SCARF.get(), () -> new CostumeCurioRenderer(EquipmentSlot.CHEST));
        CuriosRendererRegistry.register(ItemRegistry.SHIRT.get(), () -> new CostumeCurioRenderer(EquipmentSlot.CHEST));

        CuriosRendererRegistry.register(ItemRegistry.DRESS.get(), () -> new CostumeCurioRenderer(EquipmentSlot.LEGS));
        CuriosRendererRegistry.register(ItemRegistry.PANTS.get(), () -> new CostumeCurioRenderer(EquipmentSlot.LEGS));

        CuriosRendererRegistry.register(ItemRegistry.GOLDEN_KOOPA_SHOES.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
        CuriosRendererRegistry.register(ItemRegistry.GREEN_KOOPA_SHOES.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
        CuriosRendererRegistry.register(ItemRegistry.HEELS.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
        CuriosRendererRegistry.register(ItemRegistry.RED_KOOPA_SHOES.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
        CuriosRendererRegistry.register(ItemRegistry.SHOES.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
        CuriosRendererRegistry.register(ItemRegistry.WHITE_KOOPA_SHOES.get(), () -> new CostumeCurioRenderer(EquipmentSlot.FEET));
    }

    @SubscribeEvent
    public static void onClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerBlock(new IClientBlockExtensions() {
            @Override
            public boolean areBreakingParticlesTinted(BlockState state, ClientLevel level, BlockPos pos) {
                return false;
            }
        }, BlockRegistry.BLUE_BLOOMFLOWER.get(),
                BlockRegistry.GRASSY_DEEP_FUNGAL_STONE.get(),
                BlockRegistry.GRASSY_FORTSTONE.get(),
                BlockRegistry.GRASSY_FUNGAL_STONE.get(),
                BlockRegistry.ORANGE_BLOOMFLOWER.get(),
                BlockRegistry.PINK_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_BLUE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_HEDGE.get(),
                BlockRegistry.POTTED_ORANGE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_PINK_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_PINK_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_PURPLE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_RED_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_RED_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_SHORT_SHROOMGRASS.get(),
                BlockRegistry.POTTED_SHROOMGRASS.get(),
                BlockRegistry.POTTED_SHRUBROOM.get(),
                BlockRegistry.POTTED_SNOWY_HEDGE.get(),
                BlockRegistry.POTTED_WHITE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_WHITE_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_YELLOW_BLOOMFLOWER.get(),
                BlockRegistry.PURPLE_BLOOMFLOWER.get(),
                BlockRegistry.RED_BLOOMFLOWER.get(),
                BlockRegistry.SHROOMGRASS_BLOCK.get(),
                BlockRegistry.WHITE_BLOOMFLOWER.get(),
                BlockRegistry.YELLOW_BLOOMFLOWER.get());
    }

    @SubscribeEvent
    private static void registerBlockColors(final RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageGrassColor(level, pos) : GrassColor.getDefaultColor(),
                BlockRegistry.GRASSY_DEEP_FUNGAL_STONE.get(),
                BlockRegistry.GRASSY_FORTSTONE.get(),
                BlockRegistry.GRASSY_FUNGAL_STONE.get(),
                BlockRegistry.POTTED_SHORT_SHROOMGRASS.get(),
                BlockRegistry.POTTED_SHROOMGRASS.get(),
                BlockRegistry.POTTED_SHRUBROOM.get(),
                BlockRegistry.SHORT_SHROOMGRASS.get(),
                BlockRegistry.SHROOMGRASS.get(),
                BlockRegistry.SHROOMGRASS_BLOCK.get(),
                BlockRegistry.SHRUBROOM.get(),
                BlockRegistry.TALL_SHROOMGRASS.get());

        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageFoliageColor(level, pos) : FoliageColor.getDefaultColor(),
                BlockRegistry.BLUE_BLOOMFLOWER.get(),
                BlockRegistry.HEDGE.get(),
                BlockRegistry.MUSHROOT_LEAVES.get(),
                BlockRegistry.ORANGE_BLOOMFLOWER.get(),
                BlockRegistry.PINK_BLOOMFLOWER.get(),
                BlockRegistry.PINK_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_BLUE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_HEDGE.get(),
                BlockRegistry.POTTED_ORANGE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_PINK_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_PINK_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_PURPLE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_RED_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_RED_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_SNOWY_HEDGE.get(),
                BlockRegistry.POTTED_WHITE_BLOOMFLOWER.get(),
                BlockRegistry.POTTED_WHITE_ROSE_HEDGE.get(),
                BlockRegistry.POTTED_YELLOW_BLOOMFLOWER.get(),
                BlockRegistry.PURPLE_BLOOMFLOWER.get(),
                BlockRegistry.RED_BLOOMFLOWER.get(),
                BlockRegistry.RED_ROSE_HEDGE.get(),
                BlockRegistry.SNOWY_HEDGE.get(),
                BlockRegistry.WHITE_BLOOMFLOWER.get(),
                BlockRegistry.WHITE_ROSE_HEDGE.get(),
                BlockRegistry.YELLOW_BLOOMFLOWER.get());

        event.register((state, level, pos, tintIndex) -> level != null && pos != null
                        ? BiomeColors.getAverageWaterColor(level, pos) | 0x0000cc : 0xFFFFFFFF,
                BlockRegistry.WATER_SPOUT.get());

        event.register((state, level, pos, tintIndex) -> {
            if (level != null && pos != null
                    && level.getBlockEntity(pos) instanceof DisguisedBlockEntity blockEntity) {
                BlockState disguiseState = blockEntity.getDisguiseState();

                if (disguiseState != null && !disguiseState.isAir() && !disguiseState.is(BlockRegistry.BLOCK_SPAWNER)) {
                    BlockColors colors = Minecraft.getInstance().getBlockColors();
                    return colors.getColor(disguiseState, level, pos, tintIndex);
                }
            }
            return -1;
        }, BlockRegistry.BLOCK_SPAWNER.get());
    }

    @SubscribeEvent
    private static void registerItemColors(final RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> tintIndex == 0 ? GrassColor.getDefaultColor() : -1,
                BlockRegistry.GRASSY_DEEP_FUNGAL_STONE.get(),
                BlockRegistry.GRASSY_FORTSTONE.get(),
                BlockRegistry.GRASSY_FUNGAL_STONE.get(),
                BlockRegistry.SHROOMGRASS_BLOCK.get(),
                BlockRegistry.SHORT_SHROOMGRASS.get(),
                BlockRegistry.SHROOMGRASS.get(),
                BlockRegistry.SHRUBROOM.get(),
                BlockRegistry.TALL_SHROOMGRASS.get());

        event.register((stack, tintIndex) -> tintIndex == 0 ? FoliageColor.getDefaultColor() : -1,
                BlockRegistry.MUSHROOT_LEAVES.get());

        event.register((stack, tintIndex) -> tintIndex == 0 ? FoliageColor.getDefaultColor() : -1,
                BlockRegistry.HEDGE.get(),
                BlockRegistry.PINK_ROSE_HEDGE.get(),
                BlockRegistry.RED_ROSE_HEDGE.get(),
                BlockRegistry.WHITE_ROSE_HEDGE.get());

        event.register((stack, tintIndex) -> tintIndex == 1 ? FoliageColor.getDefaultColor() : -1,
                BlockRegistry.BLUE_BLOOMFLOWER.get(),
                BlockRegistry.ORANGE_BLOOMFLOWER.get(),
                BlockRegistry.PINK_BLOOMFLOWER.get(),
                BlockRegistry.PURPLE_BLOOMFLOWER.get(),
                BlockRegistry.RED_BLOOMFLOWER.get(),
                BlockRegistry.WHITE_BLOOMFLOWER.get(),
                BlockRegistry.YELLOW_BLOOMFLOWER.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return FoliageColor.getDefaultColor();
            if (tintIndex == 1) {
                BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);
                if (properties != null && Boolean.FALSE.equals(properties.get(HedgeBlock.SNOWY)))
                    return FoliageColor.getDefaultColor();
            }
            return -1;
        }, BlockRegistry.SNOWY_HEDGE.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, PlasticBucketItem.DEFAULT_DYE_COLOR);
            if (tintIndex == 1)
                return 0xFF3F76E4;
            return -1;
        }, ItemRegistry.PLASTIC_WATER_BUCKET.get());

        if (!RegistryEventHandlers.PLASTIC_FLUID_BUCKETS.isEmpty()) {
            DynamicFluidContainerModel.Colors fluidColors = new DynamicFluidContainerModel.Colors();
            event.register((stack, tintIndex) -> {
                if (tintIndex == 0)
                    return DyedItemColor.getOrDefault(stack, PlasticBucketItem.DEFAULT_DYE_COLOR);
                return fluidColors.getColor(stack, tintIndex);
            }, RegistryEventHandlers.PLASTIC_FLUID_BUCKETS.values().toArray(Item[]::new));
        }

        if (!RegistryEventHandlers.PLASTIC_SOLID_BUCKETS.isEmpty())
            event.register((stack, tintIndex) -> {
                if (tintIndex == 0 || tintIndex == 2)
                    return DyedItemColor.getOrDefault(stack, PlasticBucketItem.DEFAULT_DYE_COLOR);
                return -1;
            }, RegistryEventHandlers.PLASTIC_SOLID_BUCKETS.values().toArray(Item[]::new));

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, PlasticBucketItem.DEFAULT_DYE_COLOR);
            return -1;
        }, ItemRegistry.PLASTIC_BUCKET.get(),
                ItemRegistry.PLASTIC_LAVA_BUCKET.get(),
                ItemRegistry.PLASTIC_MILK_BUCKET.get(),
                ItemRegistry.PLASTIC_POWDER_SNOW_BUCKET.get(),
                ItemRegistry.PLASTIC_QUICKSAND_BUCKET.get(),
                ItemRegistry.PLASTIC_RED_QUICKSAND_BUCKET.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, ChristmasHatItem.DEFAULT_DYE_COLOR);
            return -1;
        }, ItemRegistry.CHRISTMAS_HAT.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, ScarfItem.DEFAULT_DYE_COLOR);
            return -1;
        }, ItemRegistry.SCARF.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, 0xFFF6343A);
            return -1;
        }, ItemRegistry.HAT.get(),
        ItemRegistry.SHIRT.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, 0xFF325EFF);
            return -1;
        }, ItemRegistry.PANTS.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, 0xFFA94535);
            return -1;
        }, ItemRegistry.SHOES.get());

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0)
                return DyedItemColor.getOrDefault(stack, 0xFFFF647D);
            return -1;
        }, ItemRegistry.CROWN.get());

        event.register((stack, tintIndex) -> {
                    if (tintIndex == 0)
                        return DyedItemColor.getOrDefault(stack, 0xFFFFC1D7);
                    return -1;
                }, ItemRegistry.BODICE.get(),
                ItemRegistry.DRESS.get(),
                ItemRegistry.HEELS.get());
    }

    @SubscribeEvent
    private static void registerReloadListeners(final RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(ArrowAtlas.get());
    }

    @SubscribeEvent
    private static void registerSpriteSourceTypes(final RegisterSpriteSourceTypesEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "trim_palettes"), TrimPaletteSpriteSource.TYPE);
    }

    @SubscribeEvent
    private static void registerShaders(final RegisterShadersEvent event) {
        PaintingRippleRenderTypes.ripplingPaintingShader = null;
        FlagRenderTypes.wavingFlagShader = null;
        FlagRenderTypes.checkpointGlowShader = null;

        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "rendertype_rippling_painting"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> PaintingRippleRenderTypes.ripplingPaintingShader = shader);
        } catch (Exception exception) {
            Marioverse.LOGGER.error("Failed to load the rippling painting shader", exception);
        }

        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "waving_flag"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> FlagRenderTypes.wavingFlagShader = shader);
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkpoint_glow"), DefaultVertexFormat.NEW_ENTITY),
                    shader -> FlagRenderTypes.checkpointGlowShader = shader);
        } catch (Exception exception) {
            Marioverse.LOGGER.error("Failed to load the flag shaders", exception);
        }
    }

    @SubscribeEvent
    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MenuRegistry.BLOCK_SPAWNER_MENU.get(), BlockSpawnerScreen::new);
        event.register(MenuRegistry.QUESTION_BLOCK_MENU.get(), QuestionBlockScreen::new);
        event.register(MenuRegistry.WARP_PIPE_MENU.get(), WarpPipeScreen::new);
    }

    @SubscribeEvent
    private static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockEntityRegistry.ARROW_SIGN.get(), ArrowSignBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.BLOCK_SPAWNER_BLOCK_ENTITY.get(), BlockSpawnerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.CHECKPOINT_FLAG_BLOCK_ENTITY.get(), CheckpointFlagBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.COIN_BLOCK_ENTITY.get(), CoinBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.ENCHANTED_CANDY_CANE_BLOCK_ENTITY.get(), EnchantedCandyCaneBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.GOAL_POLE_BLOCK_ENTITY.get(), GoalPoleBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.POTTED_PIRANHA_PLANT_BLOCK_ENTITY.get(), PottedPiranhaPlantBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.SNOWMAN_BLOCK_ENTITY.get(), SnowmanBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.STAR_COIN_BLOCK_ENTITY.get(), StarCoinBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockEntityRegistry.WARP_PIPE_BLOCK_ENTITY.get(), WarpPipeBlockEntityRenderer::new);
    }

    @SubscribeEvent
    private static void registerLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WoodTypeBoatRenderer.MUSHROOT_BOAT_LAYER, BoatModel::createBodyModel);
        event.registerLayerDefinition(WoodTypeBoatRenderer.MUSHROOT_CHEST_BOAT_LAYER, ChestBoatModel::createBodyModel);
        event.registerLayerDefinition(WoodTypeBoatRenderer.SPOOKROOT_BOAT_LAYER, BoatModel::createBodyModel);
        event.registerLayerDefinition(WoodTypeBoatRenderer.SPOOKROOT_CHEST_BOAT_LAYER, ChestBoatModel::createBodyModel);
    }

    @SubscribeEvent
    private static void registerEntityRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.MUSHROOT_BOAT.get(),
                context -> new WoodTypeBoatRenderer(context, false,
                        WoodTypeBoatRenderer.MUSHROOT_BOAT_LAYER, Marioverse.id("textures/entity/boat/mushroot.png")));
        event.registerEntityRenderer(EntityRegistry.MUSHROOT_CHEST_BOAT.get(),
                context -> new WoodTypeBoatRenderer(context, true,
                        WoodTypeBoatRenderer.MUSHROOT_CHEST_BOAT_LAYER, Marioverse.id("textures/entity/chest_boat/mushroot.png")));
        event.registerEntityRenderer(EntityRegistry.SPOOKROOT_BOAT.get(),
                context -> new WoodTypeBoatRenderer(context, false,
                        WoodTypeBoatRenderer.SPOOKROOT_BOAT_LAYER, Marioverse.id("textures/entity/boat/spookroot.png")));
        event.registerEntityRenderer(EntityRegistry.SPOOKROOT_CHEST_BOAT.get(),
                context -> new WoodTypeBoatRenderer(context, true,
                        WoodTypeBoatRenderer.SPOOKROOT_CHEST_BOAT_LAYER, Marioverse.id("textures/entity/chest_boat/spookroot.png")));

        event.registerEntityRenderer(EntityRegistry.BOUNCING_FIREBALL.get(), BouncingFireballRenderer::new);
        event.registerEntityRenderer(EntityRegistry.BOUNCING_ICE_BALL.get(), BouncingIceBallRenderer::new);
        event.registerEntityRenderer(EntityRegistry.LARGE_SNOWBALL.get(), LargeSnowballRenderer::new);
        event.registerEntityRenderer(EntityRegistry.ICE_CUBE.get(), IceCubeRenderer::new);

        event.registerEntityRenderer(EntityRegistry.DASH_MUSHROOM.get(), DashMushroomRenderer::new);
        event.registerEntityRenderer(EntityRegistry.FIRE_FLOWER.get(), FireFlowerRenderer::new);
        event.registerEntityRenderer(EntityRegistry.ICE_FLOWER.get(), IceFlowerRenderer::new);
        event.registerEntityRenderer(EntityRegistry.MEGA_MUSHROOM.get(), MegaMushroomRenderer::new);
        event.registerEntityRenderer(EntityRegistry.MINI_MUSHROOM.get(), MiniMushroomRenderer::new);
        event.registerEntityRenderer(EntityRegistry.ONE_UP_MUSHROOM.get(), OneUpMushroomRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SUPER_MUSHROOM.get(), SuperMushroomRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SUPER_STAR.get(), SuperStarRenderer::new);

        event.registerEntityRenderer(EntityRegistry.BOO.get(), BooRenderer::new);
        event.registerEntityRenderer(EntityRegistry.CHEEP_CHEEP.get(), CheepCheepRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DEEP_CHEEP.get(), DeepCheepRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES.get(), DryBonesRenderer::new);
        event.registerEntityRenderer(EntityRegistry.EEP_CHEEP.get(), EepCheepRenderer::new);
        event.registerEntityRenderer(EntityRegistry.FIRE_GOOMBA.get(), FireGoombaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.GOOMBA.get(), GoombaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.GOLD_KOOPA_SHELL.get(), KoopaShellRenderer::new);
        event.registerEntityRenderer(EntityRegistry.GOLD_KOOPA_TROOPA.get(), KoopaTroopaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.GREEN_KOOPA_SHELL.get(), KoopaShellRenderer::new);
        event.registerEntityRenderer(EntityRegistry.GREEN_KOOPA_TROOPA.get(), KoopaTroopaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.HEFTY_GOOMBA.get(), HeftyGoombaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.MEGA_GOOMBA.get(), MegaGoombaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.MINI_GOOMBA.get(), MiniGoombaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PIRANHA_PLANT.get(), PiranhaPlantRenderer::new);
        event.registerEntityRenderer(EntityRegistry.POKEY.get(), PokeyRenderer::new);
        event.registerEntityRenderer(EntityRegistry.POKEY_BODY.get(), PokeyBodyRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PORCUPUFFER.get(), PorcupufferRenderer::new);
        event.registerEntityRenderer(EntityRegistry.RED_KOOPA_SHELL.get(), KoopaShellRenderer::new);
        event.registerEntityRenderer(EntityRegistry.RED_KOOPA_TROOPA.get(), KoopaTroopaRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SEAT.get(), NoopRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SNOW_POKEY.get(), PokeyRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SNOW_POKEY_BODY.get(), PokeyBodyRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SNOWMAN.get(), SnowmanRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SNOWMAN_BODY.get(), SnowmanRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SNOWMAN_LARGE_BODY.get(), SnowmanRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SPINY_CHEEP_CHEEP.get(), SpinyCheepCheepRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SPLUNKIN.get(), SplunkinRenderer::new);
        event.registerEntityRenderer(EntityRegistry.TOAD.get(), ToadRenderer::new);

        event.registerEntityRenderer(EntityRegistry.DRY_BONES_HEAD.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_LEFT_ARM.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_LEFT_LEG.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_RIGHT_ARM.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_RIGHT_LEG.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_SHELL.get(), DryBonesPartRenderer::new);
        event.registerEntityRenderer(EntityRegistry.DRY_BONES_TAIL.get(), DryBonesPartRenderer::new);
    }

    @SubscribeEvent
    private static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpecial(ParticleRegistry.NO_MOVEMENT_ITEM.get(), new NoMovementItemParticle.Provider());
        event.registerSpriteSet(ParticleRegistry.BLUE_STAR.get(), GlowingSuspendedTownParticle.CoinGlintProvider::new);
        event.registerSpriteSet(ParticleRegistry.COIN_GLINT.get(), GlowingSuspendedTownParticle.CoinGlintProvider::new);
        event.registerSpriteSet(ParticleRegistry.EXCELLENT.get(), LargeRewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.FANTASTIC.get(), LargeRewardParticle::new);
        event.registerSpecial(ParticleRegistry.ENTITY_SHATTER.get(), new EntityShatterParticle.Provider());
        event.registerSpriteSet(ParticleRegistry.FIRE_POWERED_UP.get(), GlowingSuspendedTownParticle.FireProvider::new);
        event.registerSpriteSet(ParticleRegistry.GLOWING_STAR.get(), GlowingSuspendedTownParticle.GlowingProvider::new);
        event.registerSpriteSet(ParticleRegistry.GOLD_POLLEN.get(), PollenParticle.PollenProvider::new);
        event.registerSpriteSet(ParticleRegistry.GOOD.get(), RewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.GREAT.get(), MediumRewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.ICE_CUBE_SHATTER.get(), GravityParticle.BreakEntityProvider::new);
        event.registerSpriteSet(ParticleRegistry.ICE_POWERED_UP.get(), GlowingSuspendedTownParticle.FireProvider::new);
        event.registerSpriteSet(ParticleRegistry.ICE_STAR.get(), GlowingSuspendedTownParticle.GlowingProvider::new);
        event.registerSpriteSet(ParticleRegistry.INCREDIBLE.get(), LargeRewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.ONE_UP.get(), RewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.POWERED_UP.get(), GlowingSuspendedTownParticle.FireProvider::new);
        event.registerSpriteSet(ParticleRegistry.RAINBOW_GLINT.get(), SuperStarGlintParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.RED_STAR.get(), GlowingSuspendedTownParticle.CoinGlintProvider::new);
        event.registerSpriteSet(ParticleRegistry.SUPER.get(), MediumRewardParticle::new);
        event.registerSpriteSet(ParticleRegistry.SUSPENDED_FIRE.get(), GlowingSuspendedTownParticle.FireProvider::new);
        event.registerSpriteSet(ParticleRegistry.WARP_LINK.get(), WarpLinkParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.RAINBOW_STAR.get(), WarpStarParticle.Provider::new);
        event.registerSpriteSet(ParticleRegistry.WONDERFUL.get(), LargeRewardParticle::new);
    }

    public static void addPackFinder(final AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            ResourceLocation packLocation = ResourceLocation
                    .fromNamespaceAndPath(Marioverse.MOD_ID, "resourcepacks/marioverse/truly_invisible");
            Component packNameDisplay = Component.translatable("resource_pack.marioverse.truly_invisible");

            event.addPackFinders(packLocation, PackType.CLIENT_RESOURCES, packNameDisplay,
                    PackSource.BUILT_IN, false, Pack.Position.TOP);

            packLocation = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "resourcepacks/marioverse/classic_coins");
            packNameDisplay = Component.translatable("resource_pack.marioverse.classic_coins");
            event.addPackFinders(packLocation, PackType.CLIENT_RESOURCES, packNameDisplay,
                    PackSource.BUILT_IN, false, Pack.Position.TOP);

            packLocation = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "resourcepacks/marioverse/classic_pipes");
            packNameDisplay = Component.translatable("resource_pack.marioverse.classic_pipes");
            event.addPackFinders(packLocation, PackType.CLIENT_RESOURCES, packNameDisplay,
                    PackSource.BUILT_IN, false, Pack.Position.TOP);

            if (ModList.get().isLoaded("fusion")) {
                packLocation = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "resourcepacks/marioverse/classic_pipes_fusion");
                packNameDisplay = Component.translatable("resource_pack.marioverse.classic_pipes_fusion");
                event.addPackFinders(packLocation, PackType.CLIENT_RESOURCES, packNameDisplay,
                        PackSource.BUILT_IN, false, Pack.Position.TOP);
            }

            ResourceLocation dynamicPackLocation = ResourceLocation
                    .fromNamespaceAndPath(Marioverse.MOD_ID, "resourcepacks/marioverse/dynamic_client_resources");
            Component  dynamicPackNameDisplay = Component.translatable("resource_pack.marioverse.dynamic_client_resources");
            PackLocationInfo packLocationInfo = new PackLocationInfo(Marioverse.MOD_ID + ":dynamic_client_resources",
                    dynamicPackNameDisplay, PackSource.BUILT_IN, Optional.of(new KnownPack(Marioverse.MOD_ID, "mod/" + dynamicPackLocation, "22")));

            event.addRepositorySource(consumer -> consumer.accept(Pack.readMetaAndCreate(packLocationInfo,
                            new Pack.ResourcesSupplier() {
                                @Override
                                public PackResources openPrimary(PackLocationInfo info) {
                                    return new DynamicClientResources(info);
                                }

                                @Override
                                public PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                                    return new DynamicClientResources(info);
                                }
                            },
                            PackType.CLIENT_RESOURCES,
                            new PackSelectionConfig(true, Pack.Position.TOP, false)
                    )
            ));
        }
    }
}
