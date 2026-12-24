package com.wenxin2.marioverse.event_handlers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import com.wenxin2.marioverse.client.PipeTravelRotations;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.BlueMushroomTrampolineCapBlock;
import com.wenxin2.marioverse.blocks.ClearWarpPipeBlock;
import com.wenxin2.marioverse.blocks.HedgeBlock;
import com.wenxin2.marioverse.blocks.MushroomTrampolineCapBlock;
import com.wenxin2.marioverse.blocks.QuicksandBlock;
import com.wenxin2.marioverse.blocks.RedMushroomTrampolineCapBlock;
import com.wenxin2.marioverse.blocks.WarpPipeBlock;
import com.wenxin2.marioverse.blocks.entities.BaseWarpBlockEntity;
import com.wenxin2.marioverse.blocks.states.ArrowDirection;
import com.wenxin2.marioverse.client.QuicksandOverlay;
import com.wenxin2.marioverse.client.RedQuicksandOverlay;
import com.wenxin2.marioverse.client.ShellArmPose;
import com.wenxin2.marioverse.client.models.blocks.WarpDoorModel;
import com.wenxin2.marioverse.client.models.blocks.WarpTrapDoorModel;
import com.wenxin2.marioverse.client.models.loaders.DisguisedBlockModelLoader;
import com.wenxin2.marioverse.client.models.loaders.SolidBucketModelLoader;
import com.wenxin2.marioverse.client.renderers.PaintingBlockRippleRenderer;
import com.wenxin2.marioverse.client.renderers.ResizeGlowRenderType;
import com.wenxin2.marioverse.client.renderers.SuperStarGlowRenderer;
import com.wenxin2.marioverse.client.renderers.SuperStarRenderType;
import com.wenxin2.marioverse.client.renderers.costumes.CostumeArmRenderer;
import com.wenxin2.marioverse.client.renderers.entities.layers.SnowmanNoseLayer;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ShellEntity;
import com.wenxin2.marioverse.entities.variants.CheepCheepVariants;
import com.wenxin2.marioverse.entities.variants.PiranhaPlantVariants;
import com.wenxin2.marioverse.entities.variants.PorcupufferVariants;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import com.wenxin2.marioverse.integration.fast_paintings_compat.FastPaintingsProvider;
import com.wenxin2.marioverse.integration.sable_compat.SableProvider;
import com.wenxin2.marioverse.items.ArrowSignItem;
import com.wenxin2.marioverse.network.server_bound.data.BouncePayload;
import com.wenxin2.marioverse.network.server_bound.data.DoubleJumpPayload;
import com.wenxin2.marioverse.network.server_bound.data.FireballShootPayload;
import com.wenxin2.marioverse.network.server_bound.data.IceBallShootPayload;
import com.wenxin2.marioverse.network.server_bound.data.SquashEntityPayload;
import com.wenxin2.marioverse.network.server_bound.data.ThrowHeldShellPayload;
import com.wenxin2.marioverse.power_up.PowerUpType;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.KeybindRegistry;
import com.wenxin2.marioverse.registries.PowerUpTypeRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.sounds.FadeInAndOutSoundInstance;
import com.wenxin2.marioverse.sounds.FadingSoundInstance;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredBlock;

@EventBusSubscriber(modid = Marioverse.MOD_ID, value = Dist.CLIENT)
public class ClientEventHandlers {
    public static final Map<UUID, FadeInAndOutSoundInstance> ACTIVE_PIPE_SOUNDS = new HashMap<>();
    public static final ResourceLocation QUICKSAND_OVERLAY = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "textures/misc/quicksand_overlay.png");
    public static final ResourceLocation RED_QUICKSAND_OVERLAY = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "textures/misc/red_quicksand_overlay.png");
    public static final ResourceLocation SPLUNKIN_OVERLAY = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "textures/misc/splunkin_pumpkin_blur.png");
    private static final List<CooldownSmoke> COOLDOWN_PIPE_ENTRANCES = new ArrayList<>();
    private static BlockPos cooldownScanCenter;
    private static long cooldownScanTime;

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "super_star_shader"),
                DefaultVertexFormat.NEW_ENTITY),
                shader -> SuperStarRenderType.SUPER_STAR_SHADER = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "super_star_glow_shader"),
                DefaultVertexFormat.NEW_ENTITY),
                shader -> SuperStarRenderType.SUPER_STAR_GLOW_SHADER = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "super_star_particle_shader"),
                DefaultVertexFormat.PARTICLE),
                shader -> SuperStarRenderType.SUPER_STAR_PARTICLE_SHADER = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "resize_glow_shader"),
                DefaultVertexFormat.NEW_ENTITY),
                shader -> ResizeGlowRenderType.RESIZE_GLOW_SHADER = shader);
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> SuperStarGlowRenderer.close());
        event.registerReloadListener((ResourceManagerReloadListener) resourceManager -> SnowmanNoseLayer.clearTextures());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        SuperStarGlowRenderer.onRenderLevelStage(event);

        if (FastPaintingsProvider.isLoaded())
            PaintingBlockRippleRenderer.onRenderLevelStage(event);
    }

    @SubscribeEvent
    public static void registerLoader(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "disguised_block"),
                new DisguisedBlockModelLoader());
        event.register(ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "solid_bucket"),
                new SolidBucketModelLoader());
    }

    @SubscribeEvent
    public static void onModelBake(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        Map<ResourceLocation, List<ModelResourceLocation>> modelsById = new HashMap<>();

        for (ModelResourceLocation mrl : models.keySet())
            modelsById.computeIfAbsent(mrl.id(), id -> new ArrayList<>()).add(mrl);

        ClientEventHandlers.wrapWarpModels(models, modelsById, RegistryEventHandlers.WARP_DOORS,
                List.of("facing=", "half=", "hinge=", "open=", "powered="), WarpDoorModel::new);
        ClientEventHandlers.wrapWarpModels(models, modelsById, RegistryEventHandlers.WARP_TRAPDOORS,
                List.of("facing=", "half=", "open=", "powered=", "waterlogged="), WarpTrapDoorModel::new);
    }

    @SubscribeEvent
    public static void onClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public void renderHelmetOverlay(ItemStack stack, Player player, GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
                renderCustomOverlay(guiGraphics, SPLUNKIN_OVERLAY, 1.0F);
            }
        }, BlockRegistry.SPLUNKIN_CARVED_PUMPKIN.get().asItem());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (Map.Entry<Block, Block> entry : RegistryEventHandlers.WARP_DOORS.entrySet()) {
                Block source = entry.getKey();
                Block warp = entry.getValue();

                for (RenderType layer : ItemBlockRenderTypes.getRenderLayers(source.defaultBlockState()))
                    ItemBlockRenderTypes.setRenderLayer(warp, layer);
            }

            for (Map.Entry<Block, Block> entry : RegistryEventHandlers.WARP_TRAPDOORS.entrySet()) {
                Block source = entry.getKey();
                Block warp = entry.getValue();

                for (RenderType layer : ItemBlockRenderTypes.getRenderLayers(source.defaultBlockState()))
                    ItemBlockRenderTypes.setRenderLayer(warp, layer);
            }

            for (Item item : BuiltInRegistries.ITEM) {
                if (item instanceof ArrowSignItem arrowSignItem) {
                    ItemProperties.register(arrowSignItem,
                            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "arrow_direction"),
                            (stack, level, entity, seed) -> arrowSignDirection(stack));
                    ItemProperties.register(arrowSignItem,
                            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "arrow_dye_color"),
                            (stack, level, entity, seed) -> arrowSignDyeColor(stack));
                }
            }

            ItemProperties.register(ItemRegistry.CHEEP_CHEEP_BUCKET.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "variant"),
                    (stack, level, entity, seed) -> cheepCheepBucket(stack));

            ItemProperties.register(ItemRegistry.CHEEP_CHEEP_SPAWN_EGG.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "variant"),
                    (stack, level, entity, seed) -> cheepCheepVariant(stack));

            ItemProperties.register(ItemRegistry.GOOMBA_SPAWN_EGG.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                    (stack, level, entity, seed) -> goombellaName(stack));

            ItemProperties.register(ItemRegistry.PIRANHA_PLANT_POD.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "variant"),
                    (stack, level, entity, seed) -> piranhaPlantVariant(stack));

            ItemProperties.register(ItemRegistry.PIRANHA_PLANT_SPAWN_EGG.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "variant"),
                    (stack, level, entity, seed) -> piranhaPlantVariant(stack));

            ItemProperties.register(ItemRegistry.PORCUPUFFER_SPAWN_EGG.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                    (stack, level, entity, seed) -> porcupufferVariant(stack));

            ItemProperties.register(BlockRegistry.SNOWY_HEDGE.asItem(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "snowy"),
                    (stack, level, entity, seed) -> snowyHedgeSnowless(stack));

            ItemProperties.register(ItemRegistry.TOAD_SPAWN_EGG.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "variant"),
                    (stack, level, entity, seed) -> toadVariant(stack));

            ItemProperties.register(ItemRegistry.HAT.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.SHIRT.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.PANTS.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.SHOES.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.CROWN.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.BODICE.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.DRESS.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(ItemRegistry.HEELS.get(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "power_up_type"),
                    (stack, level, entity, seed) -> powerUpType(stack));

            ItemProperties.register(BlockRegistry.CLASSIC_CHECKPOINT_FLAG.asItem(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                    (stack, level, entity, seed) -> wonderAmericaName(stack));

            ItemProperties.register(BlockRegistry.CLASSIC_GOAL_POLE.asItem(),
                    ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                    (stack, level, entity, seed) -> wonderAmericaName(stack));

            for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.CHECKPOINT_FLAGS.entrySet()) {
                ItemProperties.register(entry.getValue().asItem(),
                        ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                        (stack, level, entity, seed) -> wonderAmericaName(stack));
            }

            for (Map.Entry<DyeColor, DeferredBlock<Block>> entry : BlockRegistry.GOAL_POLES.entrySet()) {
                ItemProperties.register(entry.getValue().asItem(),
                        ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "custom_name"),
                        (stack, level, entity, seed) -> wonderAmericaName(stack));
            }
        });
    }

    private static float arrowSignDirection(ItemStack stack) {
        ArrowDirection direction = stack.get(DataComponentRegistry.ARROW_SIGN_DIRECTION.get());

        if (direction == null)
            return 0.0F;

        return switch (direction) {
            case UP -> 0.0F;
            case TOP_RIGHT -> 1.0F;
            case RIGHT -> 2.0F;
            case BOTTOM_RIGHT -> 3.0F;
            case DOWN -> 4.0F;
            case BOTTOM_LEFT -> 5.0F;
            case LEFT -> 6.0F;
            case TOP_LEFT -> 7.0F;
            case NONE -> 8.0F;
        };
    }

    private static float arrowSignDyeColor(ItemStack stack) {
        DyeColor dyeColor = stack.get(DataComponentRegistry.DYE_COLOR.get());
        return (float) ((dyeColor != null ? dyeColor : DyeColor.RED).ordinal() + 1);
    }

    private static float snowyHedgeSnowless(ItemStack stack) {
        BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);

        if (properties != null && Boolean.FALSE.equals(properties.get(HedgeBlock.SNOWY)))
            return 1.0F;
        return 0.0F;
    }

    private static float cheepCheepBucket(ItemStack stack) {
        CustomData data = stack.get(DataComponents.BUCKET_ENTITY_DATA);

        if (data == null)
            return 0.0F;

        CompoundTag tag = data.copyTag();

        if (!tag.contains("Variant", Tag.TAG_STRING))
            return 0.0F;

        String variant = tag.getString("Variant");

        if (variant.equals("cold"))
            return 1.0F;
        if (variant.equals("warm"))
            return 2.0F;
        return 0.0F;
    }

    private static float cheepCheepVariant(ItemStack stack) {
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant == null)
            return 0.0F;
        if (variant.equals(CheepCheepVariants.COLD))
            return 1.0F;
        if (variant.equals(CheepCheepVariants.WARM))
            return 2.0F;
        return 0.0F;
    }

    private static float piranhaPlantVariant(ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant == null)
            return 0.0F;
        if (variant.equals(PiranhaPlantVariants.CHOMPER)
                || (name != null && name.getString().equalsIgnoreCase("chomper")))
            return 1.0F;
        if (variant.equals(PiranhaPlantVariants.CAVE))
            return 2.0F;
        if (variant.equals(PiranhaPlantVariants.DEEP_CAVE))
            return 3.0F;
        if (variant.equals(PiranhaPlantVariants.TROPICAL))
            return 4.0F;
        return 0.0F;
    }

    private static float porcupufferVariant(ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant == null)
            return 0.0F;
        if (variant.equals(PorcupufferVariants.MRS_PUFF)
                || (name != null && (name.getString().equalsIgnoreCase("mrs puff")
                    || name.getString().toLowerCase(Locale.ROOT).equals("mrs. puff")
                    || name.getString().toLowerCase(Locale.ROOT).equals("mrs_puff"))))
            return 1.0F;
        if (variant.equals(PorcupufferVariants.QWILFISH) ||
                (name != null && name.getString().equalsIgnoreCase("qwilfish")))
            return 2.0F;
        return 0.0F;
    }

    private static float toadVariant(ItemStack stack) {
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant == null)
            return 0.0F;
        if (variant.equals(ToadVariants.TOADETTE))
            return 1.0F;
        if (variant.equals(ToadVariants.TOADSWORTH))
            return 2.0F;
        return 0.0F;
    }

    private static float powerUpType(ItemStack stack) {
        Holder<PowerUpType> type = stack.get(DataComponentRegistry.POWER_UP_TYPE.get());
        boolean hasFireFlower = type != null && type.value() == PowerUpTypeRegistry.FIRE_FLOWER.value();
        boolean hasIceFlower = type != null && type.value() == PowerUpTypeRegistry.ICE_FLOWER.value();

        if (hasFireFlower)
            return 1.0F;
        if (hasIceFlower)
            return 2.0F;
        return 0.0F;
    }

    private static float goombellaName(ItemStack stack) {
        if (stack.has(DataComponents.CUSTOM_NAME) && stack.get(DataComponents.CUSTOM_NAME) != null) {
            Component name = stack.get(DataComponents.CUSTOM_NAME);
            if (name != null && name.getString().equalsIgnoreCase("goombella"))
                return 1.0F;
        }
        return 0.0F;
    }

    private static float wonderAmericaName(ItemStack stack) {
        if (stack.has(DataComponents.CUSTOM_NAME) && stack.get(DataComponents.CUSTOM_NAME) != null) {
            Component name = stack.get(DataComponents.CUSTOM_NAME);
            if (name != null) {
                if (name.getString().equalsIgnoreCase("america")
                        || name.getString().equalsIgnoreCase("america flag")
                        || name.getString().equalsIgnoreCase("usa")
                        || name.getString().equalsIgnoreCase("usa flag")
                        || name.getString().equalsIgnoreCase("united states of america")
                        || name.getString().equalsIgnoreCase("united states")
                        || name.getString().equalsIgnoreCase("united states flag")
                        || name.getString().equalsIgnoreCase("250th")
                        || name.getString().equalsIgnoreCase("250th Birthday"))
                    return 1.0F;
                if (name.getString().equalsIgnoreCase("wonder")
                        || name.getString().equalsIgnoreCase("wonder flag"))
                    return 2.0F;
            }
        }
        return 0.0F;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;

        QuicksandOverlay.clientTick(minecraft);
        RedQuicksandOverlay.clientTick(minecraft);

        if (player != null) {
            Level level = player.level();
            Vec3 motion = player.getDeltaMovement();
            double minY = player.getBoundingBox().minY;
            HoldableEntity heldShell = HoldableEntity.getHeldEntity(player);

            if (heldShell != null && heldShell.getHeldSlot() >= 0
                    && player.getInventory().selected != heldShell.getHeldSlot())
                player.getInventory().selected = heldShell.getHeldSlot();

            if (!player.isSpectator()) {
                AABB belowBox = player.getBoundingBox()
                        .expandTowards(0, Math.max(motion.y, -0.2), 0);
                BlockPos min = BlockPos.containing(belowBox.minX, belowBox.minY, belowBox.minZ);
                BlockPos max = BlockPos.containing(belowBox.maxX, belowBox.maxY, belowBox.maxZ);

                Object object = null;
                if (SableProvider.isLoaded())
                    object = SableProvider.getContext(level, player);

                for (BlockPos posBelow : BlockPos.betweenClosed(min, max)) {
                    BlockState stateBelow = level.getBlockState(posBelow);
                    BlockPos bouncePos = posBelow.immutable();
                    AABB standBox = player.getBoundingBox();

                    if (object instanceof SableProvider.SableContext context) {
                        BlockPos posEmbedded = context.posEmbedded.below()
                                .offset(posBelow.getX() - min.getX(),
                                        posBelow.getY() - min.getY(),
                                        posBelow.getZ() - min.getZ());
                        BlockPos posWorld = context.posWorld.below()
                                .offset(posBelow.getX() - min.getX(),
                                        posBelow.getY() - min.getY(),
                                        posBelow.getZ() - min.getZ());
                        stateBelow = context.accessor.getBlockState(posEmbedded);

                        if (level instanceof ServerLevel)
                            stateBelow = context.accessor.getServerBlockState(posWorld);

                        double halfWidth = player.getBbWidth() * 0.5;
                        bouncePos = posWorld.immutable();
                        standBox = new AABB(context.posLocal.x - halfWidth, context.posLocal.y - 0.001, context.posLocal.z - halfWidth,
                                context.posLocal.x + halfWidth, context.posLocal.y - 0.001 + player.getBbHeight(), context.posLocal.z + halfWidth);
                    }

                    Block blockBelow = stateBelow.getBlock();
                    boolean canBounce = (stateBelow.is(TagRegistry.BOUNCY_BLOCKS)
                            && !player.getType().is(TagRegistry.CANNOT_BOUNCE_ON_BLOCKS)
                            && !player.isSuppressingBounce() && !player.isNoGravity()
                            && !player.getAbilities().flying)

                            || (blockBelow instanceof MushroomTrampolineCapBlock
                            && !(blockBelow instanceof RedMushroomTrampolineCapBlock)
                            && !player.isSuppressingBounce() && !player.isNoGravity()
                            && !player.getAbilities().flying)

                            || (blockBelow instanceof BlueMushroomTrampolineCapBlock
                            && !stateBelow.getValue(BlockStatePropertyRegistry.ACTIVE)
                            && !player.isSuppressingBounce() && !player.isNoGravity()
                            && !player.getAbilities().flying)

                            || (blockBelow instanceof RedMushroomTrampolineCapBlock
                            && !(blockBelow instanceof BlueMushroomTrampolineCapBlock)
                            && stateBelow.getValue(BlockStatePropertyRegistry.ACTIVE)
                            && !player.isSuppressingBounce() && !player.isNoGravity()
                            && !player.getAbilities().flying);

                    if (canBounce) {
                        if (standBox.minY >= bouncePos.getY() + 0.9 && standBox.deflate(0.05, 0.0, 0.05)
                                .move(0.0, -0.2, 0.0).intersects(new AABB(bouncePos)))
                            player.setOnGround(false);
                        PacketDistributor.sendToServer(new BouncePayload(bouncePos, Minecraft.getInstance().options.keyJump.isDown(), motion.y));
                        break;
                    }
                }
            }

            if (!player.onGround() && !player.getAbilities().flying && player.getData(DataAttachmentRegistry.HAS_DOUBLE_JUMP)
                    && minecraft.options.keyJump.isDown())
                PacketDistributor.sendToServer(new DoubleJumpPayload());

            if (!player.isSpectator()) {
                if (KeybindRegistry.ACTIVATE_POWER_UP.isDown()
                        || (player.isSprinting() && ConfigRegistry.RUNNING_ACTIVATES_POWER_UPS.get())) {
                    PacketDistributor.sendToServer(new FireballShootPayload(player.blockPosition()));
                    PacketDistributor.sendToServer(new IceBallShootPayload(player.blockPosition()));
                }
            }

            if (!player.isSpectator()) {
                if (ConfigRegistry.ENABLE_STOMPABLE_ENEMIES.get()
                        && (player.getType().is(TagRegistry.CAN_STOMP_ENEMIES) || ConfigRegistry.ALL_MOBS_CAN_STOMP.get()
                        || level.getGameRules().getBoolean(Marioverse.ALL_MOBS_CAN_STOMP))
                        && (player.fallDistance > 0 || player.isInWaterOrBubble())) {
                    if (Minecraft.getInstance().options.keyJump.isDown())
                        PacketDistributor.sendToServer(new SquashEntityPayload(true, motion.y, minY));
                    else PacketDistributor.sendToServer(new SquashEntityPayload(false, motion.y, minY));
                }
            }

            if (!ConfigRegistry.DISABLE_WARP_COOLDOWN_PARTICLES.get() && player.getData(DataAttachmentRegistry.WARP_COOLDOWN) > 0
                    && level.getGameTime() % 4 == 0)
                ClientEventHandlers.spawnWarpCooldownParticles(level, player);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        HoldableEntity held = HoldableEntity.getHeldEntity(event.getEntity());

        if (held == null)
            return;

        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
        HumanoidModel.ArmPose pose = held.isHeldOverhead() ? ShellArmPose.getOverheadHoldPose() : ShellArmPose.getShellHoldPose();
        model.rightArmPose = pose;
        model.leftArmPose = pose;
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;

        HoldableEntity held = player != null ? HoldableEntity.getHeldEntity(player) : null;

        if (held == null)
            return;

        event.setCanceled(true);

        if (event.getHand() != InteractionHand.MAIN_HAND || player.isInvisible())
            return;

        PoseStack poseStack = event.getPoseStack();

        if (held.isHeldOverhead()) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.XP.rotationDegrees(player.getViewXRot(event.getPartialTick())));
            poseStack.translate(0.0F, event.getEquipProgress() * -0.6F, 0.0F);
            ClientEventHandlers.renderOverheadHoldingArm(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player, HumanoidArm.RIGHT);
            ClientEventHandlers.renderOverheadHoldingArm(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player, HumanoidArm.LEFT);
            poseStack.popPose();
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.04F + event.getEquipProgress() * -1.2F, -0.72F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        ClientEventHandlers.renderShellHoldingArm(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player, HumanoidArm.RIGHT);
        ClientEventHandlers.renderShellHoldingArm(poseStack, event.getMultiBufferSource(), event.getPackedLight(), player, HumanoidArm.LEFT);
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event) {
        if (CostumeArmRenderer.renderArm(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                event.getPlayer(), event.getArm()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Player player = Minecraft.getInstance().player;

        if (player != null && !player.isSpectator() && HoldableEntity.getHeldEntity(player) != null)
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Player player = Minecraft.getInstance().player;

        if (player == null || !event.isUseItem())
            return;

        HoldableEntity heldShell = HoldableEntity.getHeldEntity(player);

        if (heldShell == null)
            return;

        event.setCanceled(true);
        event.setSwingHand(false);

        if (heldShell.getHoldTicks() < HoldableEntity.THROW_DELAY_TICKS)
            return;

        if (!player.isShiftKeyDown()) {
            PacketDistributor.sendToServer(new ThrowHeldShellPayload(false, BlockPos.ZERO, BlockPos.ZERO, -1));
            player.swing(InteractionHand.MAIN_HAND);
        } else if (Minecraft.getInstance().hitResult instanceof EntityHitResult entityHit) {
            PacketDistributor.sendToServer(new ThrowHeldShellPayload(true, BlockPos.ZERO, BlockPos.ZERO,
                    entityHit.getEntity().getId()));
            player.swing(InteractionHand.MAIN_HAND);
        } else if (Minecraft.getInstance().hitResult instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK) {
            PacketDistributor.sendToServer(new ThrowHeldShellPayload(true,
                    blockHit.getBlockPos().relative(blockHit.getDirection()), blockHit.getBlockPos(), -1));
            player.swing(InteractionHand.MAIN_HAND);
        } else if (heldShell instanceof ShellEntity) {
            PacketDistributor.sendToServer(new ThrowHeldShellPayload(true, BlockPos.ZERO, BlockPos.ZERO, -1));
            player.swing(InteractionHand.MAIN_HAND);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiLayerEvent.Post event) {
        if (!event.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS))
            return;

        GuiGraphics gui = event.getGuiGraphics();
        int w = gui.guiWidth();
        int h = gui.guiHeight();

        float alpha = QuicksandOverlay.getOverlayProgress();
        if (alpha > 0.001F) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1F, 1F, 1F, alpha);

            gui.blit(QUICKSAND_OVERLAY, 0, 0, 0, 0, w, h, w, h);

            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.disableBlend();
        }

        float redAlpha = RedQuicksandOverlay.getOverlayProgress();
        if (redAlpha > 0.001F) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1F, 1F, 1F, redAlpha);

            gui.blit(RED_QUICKSAND_OVERLAY, 0, 0, 0, 0, w, h, w, h);

            RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
            RenderSystem.disableBlend();
        }
    }

    private static boolean isInQuicksand(Camera camera) {
        BlockPos pos = BlockPos.containing(camera.getPosition());
        return !camera.getEntity().isSpectator() && camera.getEntity().level().getBlockState(pos).getBlock() instanceof QuicksandBlock;
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (!isInQuicksand(event.getCamera())) return;

        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(3.0F);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        Camera camera = event.getCamera();
        Level level = camera.getEntity().level();

        BlockPos pos = BlockPos.containing(camera.getPosition());
        BlockState state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof QuicksandBlock quicksand)) return;

        int rgba = quicksand.getDustColor(state, level, pos);

        event.setRed(((rgba >> 16) & 0xFF) / 255F);
        event.setGreen(((rgba >> 8) & 0xFF) / 255F);
        event.setBlue((rgba & 0xFF) / 255F);
    }

    @SubscribeEvent
    public static void onEntityRemoved(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        UUID uuid = entity.getUUID();

        if (!(event.getLevel() instanceof ClientLevel))
            return;

        FadeInAndOutSoundInstance active = ACTIVE_PIPE_SOUNDS.remove(uuid);

        if (active != null) {
            active.startFadeOut();
            entity.setData(DataAttachmentRegistry.PLAYED_INSIDE_PIPE_SOUND, false);
        }
    }

    @SubscribeEvent
    public static void postEntityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        UUID uuid = entity.getUUID();
        Level level = entity.level();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (!(entity.level() instanceof ClientLevel))
            return;

        BlockState state = PipeTravelRotations.getClearPipeState(entity);
        boolean inClearPipe = state.getBlock() instanceof ClearWarpPipeBlock;
        boolean isEntrance = state.hasProperty(ClearWarpPipeBlock.ENTRANCE) && state.getValue(ClearWarpPipeBlock.ENTRANCE);

        if (entity instanceof LivingEntity livingEntity)
            PipeTravelRotations.tick(livingEntity, inClearPipe);

        if (entity instanceof LivingEntity livingEntity && entity.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM)
                && !entity.getData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME)) {
            Minecraft.getInstance().getSoundManager().play(new FadingSoundInstance(livingEntity, SoundRegistry.MEGA_MUSHROOM_THEME.get(),
                    SoundSource.AMBIENT, entity.getRandom(), 100,
                    () -> livingEntity.getData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION),
                    () -> livingEntity.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM)));
            entity.setData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME, true);
        }

        if (entity instanceof LivingEntity livingEntity && entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)
                && !entity.getData(DataAttachmentRegistry.PLAYED_SUPER_STAR_THEME)) {
            Minecraft.getInstance().getSoundManager().play(new FadingSoundInstance(livingEntity, SoundRegistry.SUPER_STAR_THEME.get(),
                    SoundSource.AMBIENT, entity.getRandom(), 100,
                    () -> livingEntity.getData(DataAttachmentRegistry.SUPER_STAR_DURATION),
                    () -> livingEntity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)));
            entity.setData(DataAttachmentRegistry.PLAYED_SUPER_STAR_THEME, true);
        }

        if (entity.getData(DataAttachmentRegistry.PLAYED_EXIT_PIPE_SOUND)
                && !entity.getData(DataAttachmentRegistry.PLAYED_ENTER_PIPE_SOUND) && inClearPipe && isEntrance) {
            entity.playSound(SoundRegistry.CLEAR_PIPE_ENTER.get(), 1.0F, pitch);
            entity.setData(DataAttachmentRegistry.PLAYED_ENTER_PIPE_SOUND, true);
            entity.setData(DataAttachmentRegistry.PLAYED_EXIT_PIPE_SOUND, false);
        }

        if (entity.getData(DataAttachmentRegistry.PLAYED_ENTER_PIPE_SOUND)
                && !entity.getData(DataAttachmentRegistry.PLAYED_EXIT_PIPE_SOUND) && !inClearPipe) {
            entity.playSound(SoundRegistry.CLEAR_PIPE_EXIT.get(), 1.0F, pitch);
            entity.setData(DataAttachmentRegistry.PLAYED_EXIT_PIPE_SOUND, true);
            entity.setData(DataAttachmentRegistry.PLAYED_ENTER_PIPE_SOUND, false);
        }

        if (entity.getData(DataAttachmentRegistry.PLAYED_ENTER_PIPE_SOUND)
                && !entity.getData(DataAttachmentRegistry.PLAYED_EXIT_PIPE_SOUND)
                && !entity.getData(DataAttachmentRegistry.PLAYED_INSIDE_PIPE_SOUND) && inClearPipe) {
            FadeInAndOutSoundInstance insideSound = new FadeInAndOutSoundInstance(entity, SoundRegistry.CLEAR_PIPE_INSIDE.get(),
                    SoundSource.BLOCKS, 20, 10);

            ACTIVE_PIPE_SOUNDS.put(uuid, insideSound);
            Minecraft.getInstance().getSoundManager().play(insideSound);
            entity.setData(DataAttachmentRegistry.PLAYED_INSIDE_PIPE_SOUND, true);
        }

        if (entity.getData(DataAttachmentRegistry.PLAYED_INSIDE_PIPE_SOUND) && !inClearPipe) {
            FadeInAndOutSoundInstance active = ACTIVE_PIPE_SOUNDS.get(uuid);

            if (active != null)
                active.startFadeOut();
            ACTIVE_PIPE_SOUNDS.remove(uuid);
            entity.setData(DataAttachmentRegistry.PLAYED_INSIDE_PIPE_SOUND, false);
        }
    }

    private static void renderCustomOverlay(GuiGraphics guiGraphics, ResourceLocation texture, float alpha) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        guiGraphics.blit(texture, 0, 0, -90, 0.0F, 0.0F,
                guiGraphics.guiWidth(), guiGraphics.guiHeight(),
                guiGraphics.guiWidth(), guiGraphics.guiHeight());
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private record CooldownSmoke(Vec3 pos, Vec3 speed) {}

    private static void spawnWarpCooldownParticles(Level level, Player player) {
        BlockPos playerPos = player.blockPosition();

        if (!playerPos.equals(cooldownScanCenter) || level.getGameTime() - cooldownScanTime >= 20) {
            cooldownScanCenter = playerPos;
            cooldownScanTime = level.getGameTime();
            COOLDOWN_PIPE_ENTRANCES.clear();

            for (BlockPos pos : BlockPos.betweenClosed(playerPos.offset(-3, -3, -3), playerPos.offset(3, 3, 3))) {
                BlockState state = level.getBlockState(pos);

                if (state.getBlock() instanceof WarpPipeBlock && state.getValue(WarpPipeBlock.ENTRANCE) && !state.getValue(WarpPipeBlock.CLOSED)
                        && level.getBlockEntity(pos) instanceof BaseWarpBlockEntity warpBE && warpBE.hasDestinationPos()) {
                    Direction facing = state.getValue(WarpPipeBlock.FACING);
                    COOLDOWN_PIPE_ENTRANCES.add(new CooldownSmoke(
                            Vec3.atCenterOf(pos).add(facing.getStepX() * 0.5, facing.getStepY() * 0.5, facing.getStepZ() * 0.5),
                            new Vec3(facing.getStepX() * 0.02, facing.getStepY() * 0.02 + 0.01, facing.getStepZ() * 0.02)));
                }
            }
        }

        for (CooldownSmoke smoke : COOLDOWN_PIPE_ENTRANCES)
            level.addParticle(ParticleTypes.SMOKE, smoke.pos().x, smoke.pos().y, smoke.pos().z,
                    smoke.speed().x, smoke.speed().y, smoke.speed().z);
    }

    private static void wrapWarpModels(Map<ModelResourceLocation, BakedModel> models,
                                       Map<ResourceLocation, List<ModelResourceLocation>> modelsById,
                                       Map<Block, Block> warpBlocks, List<String> fallbackStates,
                                       BiFunction<BakedModel, BakedModel, BakedModel> wrapper) {
        for (Map.Entry<Block, Block> entry : warpBlocks.entrySet()) {
            ResourceLocation sourceId = BuiltInRegistries.BLOCK.getKey(entry.getKey());
            ResourceLocation warpId = BuiltInRegistries.BLOCK.getKey(entry.getValue());
            BakedModel sourceItemModel = models.get(new ModelResourceLocation(sourceId, "inventory"));
            BakedModel fallbackModel = null;
            boolean searchedFallback = false;

            for (ModelResourceLocation warpMrl : modelsById.getOrDefault(warpId, List.of())) {
                BakedModel sourceBlockModel = models.get(new ModelResourceLocation(sourceId, warpMrl.getVariant()));

                if (sourceBlockModel == null && !searchedFallback) {
                    searchedFallback = true;
                    for (ModelResourceLocation candidate : modelsById.getOrDefault(sourceId, List.of())) {
                        String variant = candidate.getVariant();
                        if (fallbackStates.stream().allMatch(variant::contains)) {
                            fallbackModel = models.get(candidate);
                            break;
                        }
                    }
                }

                if (sourceBlockModel == null)
                    sourceBlockModel = fallbackModel;
                if (sourceBlockModel == null)
                    continue;
                models.put(warpMrl, wrapper.apply(sourceBlockModel, sourceItemModel != null ? sourceItemModel : sourceBlockModel));
            }
        }
    }

    private static void renderShellHoldingArm(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                              AbstractClientPlayer player, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        poseStack.pushPose();
        poseStack.translate(0.35F, 0.08F, side * 0.55F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 9.0F));
        poseStack.translate(side * 0.3F, -1.1F, 0.45F);

        CostumeArmRenderer.renderArm(poseStack, bufferSource, packedLight, player, arm, 1.0F);

        poseStack.popPose();
    }

    private static void renderOverheadHoldingArm(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                                 AbstractClientPlayer player, HumanoidArm arm) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        poseStack.pushPose();
        poseStack.translate(side * 0.5F, -0.38F, -0.4F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * 2.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(-20.0F));
        poseStack.translate(side * 0.3125F, -0.125F, 0.0F);

        CostumeArmRenderer.renderArm(poseStack, bufferSource, packedLight, player, arm, 1.0F);

        poseStack.popPose();
    }
}
