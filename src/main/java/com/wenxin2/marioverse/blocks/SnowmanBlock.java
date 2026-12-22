package com.wenxin2.marioverse.blocks;

import com.mojang.serialization.MapCodec;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.blocks.states.TripleBlockStates;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.entities.projectiles.LargeSnowballProjectile;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.CriteriaTriggerRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SnowmanBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<SnowmanBlock> CODEC = BlockBehaviour.simpleCodec(SnowmanBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty LAYERS = BlockStatePropertyRegistry.LAYERS_8;
    public static final EnumProperty<TripleBlockStates> PART = BlockStatePropertyRegistry.TRIPLE_PART;
    public static final IntegerProperty SEGMENTS = BlockStatePropertyRegistry.SEGMENTS;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final float PILE_SIZE_PER_SEGMENT = 0.25F;
    public static final int MAX_SEGMENTS = 3;

    protected static final VoxelShape BODY = Shapes
            .or(Block.box(1, 0, 1, 15, 14, 15),
                    Block.box(2, 14, 2, 14, 16, 14)).optimize();
    protected static final VoxelShape HEAD = Block
            .box(2, 0, 2, 14, 10, 14);
    protected static final VoxelShape SINGLE_HEAD = Block
            .box(2, 0, 2, 14, 12, 14);
    protected static final VoxelShape LARGE_BODY = Block
            .box(0, 0, 0, 16, 16, 16);
    protected static final VoxelShape SHORT_STACK = Shapes
            .or(BODY, HEAD.move(0, 1, 0)).optimize();
    protected static final VoxelShape TALL_STACK = Shapes
            .or(LARGE_BODY, BODY.move(0, 1, 0), HEAD.move(0, 2, 0)).optimize();
    protected static final VoxelShape[] SNOW_BY_LAYER = IntStream.rangeClosed(0, SnowLayerBlock.MAX_HEIGHT)
            .mapToObj(layers -> Block.box(0, 0, 0, 16, layers * 2, 16)).toArray(VoxelShape[]::new);
    protected static final Map<Direction, VoxelShape> NOSE = SnowmanBlock.createNoseShapes(2, 4);
    protected static final Map<Direction, VoxelShape> SINGLE_NOSE = SnowmanBlock.createNoseShapes(4, 4);
    protected static final Map<Direction, VoxelShape> APPLE_NOSE = SnowmanBlock.createNoseShapes(2, 2);
    protected static final Map<Direction, VoxelShape> SINGLE_APPLE_NOSE = SnowmanBlock.createNoseShapes(4, 2);

    public SnowmanBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LAYERS, 0)
                .setValue(PART, TripleBlockStates.BOTTOM).setValue(SEGMENTS, 2).setValue(WATERLOGGED, Boolean.FALSE));
    }

    @NotNull
    @Override
    public MapCodec<SnowmanBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateBuilder) {
        stateBuilder.add(FACING, LAYERS, PART, SEGMENTS, WATERLOGGED);
    }

    @NotNull
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
        int segments = state.getValue(SEGMENTS);
        VoxelShape stack = switch (segments) {
            case 1 -> SINGLE_HEAD;
            case 2 -> SHORT_STACK;
            default -> TALL_STACK;
        };
        BlockPos headPos = SnowmanBlock.getBottomPos(state, pos).above(segments - 1);

        if (blockGetter.getBlockEntity(headPos) instanceof SnowmanBlockEntity head && head.hasNose()) {
            Map<Direction, VoxelShape> noses = SnowmanNose.isAppleNose(head.getNose())
                    ? (segments == 1 ? SINGLE_APPLE_NOSE : APPLE_NOSE)
                    : (segments == 1 ? SINGLE_NOSE : NOSE);

            stack = Shapes.or(stack, noses.get(state.getValue(FACING)).move(0, segments - 1, 0));
        }
        return Shapes.or(stack.move(0, -SnowmanBlock.getPartOffset(state), 0), SNOW_BY_LAYER[state.getValue(LAYERS)]);
    }

    @NotNull
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
        VoxelShape part = switch (state.getValue(PART)) {
            case TOP -> state.getValue(SEGMENTS) == 1 ? SINGLE_HEAD : HEAD;
            case MIDDLE -> BODY;
            case BOTTOM -> state.getValue(SEGMENTS) == MAX_SEGMENTS ? LARGE_BODY : BODY;
        };
        int layers = state.getValue(LAYERS);

        return Shapes.or(part, SNOW_BY_LAYER[layers == SnowLayerBlock.MAX_HEIGHT ? layers : Math.max(layers - 1, 0)]);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @NotNull
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SnowmanBlockEntity(pos, state);
    }

    @NotNull
    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader levelReader, BlockPos pos) {
        if (SnowmanBlock.getPartOffset(state) != 0)
            return true;
        return Block.canSupportCenter(levelReader, pos.below(), Direction.UP);
    }

    @NotNull
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor levelAccessor,
                                  BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED))
            levelAccessor.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(levelAccessor));

        if ((direction.getAxis() == Direction.Axis.Y && !SnowmanBlock.isConnected(state, direction, neighborState))
                || !state.canSurvive(levelAccessor, pos))
            return state.getValue(WATERLOGGED) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();

        BlockState updated = direction == Direction.DOWN && !SnowmanBlock.canHoldSnow(levelAccessor, pos, state)
                ? state.setValue(LAYERS, 0) : state;
        return super.updateShape(updated, direction, neighborState, levelAccessor, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE)
            snowmanBE.dropContents(level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        List<Integer> layers = SnowmanBlock.getSnowLayers(level, bottomPos, state.getValue(SEGMENTS));
        boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);

        if (destroyed)
            for (int i = 0; i < layers.size(); i++)
                SnowmanBlock.placeSnowLayers(level, bottomPos.above(i), layers.get(i));
        return destroyed;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return SnowmanBlock.getPartOffset(state) == 0;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int segments = state.getValue(SEGMENTS);
        BlockPos topPos = pos.above(segments - 1);

        if (SnowmanBlock.isMelting(level, pos, topPos)) {
            BlockPos snowPos = SnowmanBlock.findSnowTarget(level, pos, segments, false);

            if (snowPos != null)
                SnowmanBlock.changeSnowLayers(level, snowPos, -1);
            else if (random.nextInt(4) == 0)
                SnowmanBlock.meltSnowman(level, pos, state);
        } else if (SnowmanBlock.isSnowingOn(level, pos, topPos)) {
            BlockPos snowPos = SnowmanBlock.findSnowTarget(level, pos, segments, true);

            if (snowPos != null && level.getBlockState(snowPos).getValue(LAYERS)
                    < level.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT))
                SnowmanBlock.changeSnowLayers(level, snowPos, 1);
        }
    }

    @NotNull
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @NotNull
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @NotNull
    @Override
    public ItemStack getCloneItemStack(LevelReader levelReader, BlockPos pos, BlockState state) {
        return new ItemStack(switch (state.getValue(SEGMENTS)) {
            case 1 -> ItemRegistry.LARGE_SNOWBALL.get();
            case 2 -> ItemRegistry.SNOWMAN.get();
            default -> ItemRegistry.TALL_SNOWMAN.get();
        });
    }

    @NotNull
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        int segments = state.getValue(SEGMENTS);

        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof SnowLayerBlock) {
            BlockPos snowPos = SnowmanBlock.findSnowTarget(level, bottomPos, segments, true);

            if (snowPos == null)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (!level.isClientSide) {
                SnowmanBlock.changeSnowLayers(level, snowPos, 1);
                SnowmanDecorations.playSound(level, snowPos.getCenter(), SoundEvents.SNOW_PLACE, SoundSource.BLOCKS);
                stack.consume(1, player);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, snowPos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.canPerformAction(ItemAbilities.SHOVEL_DIG)) {
            BlockPos snowPos = SnowmanBlock.findSnowTarget(level, bottomPos, segments, false);

            if (snowPos != null) {
                if (!level.isClientSide) {
                    SnowmanBlock.changeSnowLayers(level, snowPos, -1);
                    Block.popResource(level, snowPos, new ItemStack(Items.SNOWBALL));
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                    SnowmanDecorations.playSound(level, snowPos.getCenter(), SoundEvents.SNOW_BREAK, SoundSource.PLAYERS);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, snowPos);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        if (SnowmanDecorations.isAnimatingItem(stack)) {
            if (!level.isClientSide && SnowmanBlock.animateSnowman(level, pos, state, player))
                stack.consume(1, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (SnowmanDecorations.isShears(stack)) {
            if (!SnowmanBlock.canShearSnowman(state, snowmanBE))
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (!level.isClientSide) {
                ItemStack removed = SnowmanBlock.shearSnowman(level, pos, state);

                SnowmanDecorations.triggerNoseCriteria(player, removed, CriteriaTriggerRegistry.SNOWMAN_NOSE_STOLEN.get());
                Block.popResourceFromFace(level, pos, hitResult.getDirection(), removed);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                SnowmanDecorations.playSound(level, pos.getCenter(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS);
                level.gameEvent(player, GameEvent.SHEAR, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!SnowmanBlock.decorateSnowman(level, pos, state, stack, true, null)) {
            if (SnowmanDecorations.getTargetPart(stack, SnowmanBlock.getSnowmanPart(state)) == null)
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            return this.useWithoutItem(state, level, pos, player, hitResult).consumesAction()
                    ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.CONSUME;
        }

        if (!level.isClientSide) {
            BlockState facingState = SnowmanBlock.faceClickedSide(level, pos, state, player, hitResult);
            SnowmanDecorations.playDecorateSound(level, pos.getCenter(), stack, SoundSource.BLOCKS);
            SnowmanBlock.decorateSnowman(level, pos, facingState, stack, false,
                    SnowmanDecorations.getClickedSide(pos.getCenter(), facingState.getValue(FACING).toYRot(), hitResult.getLocation()));
            SnowmanDecorations.triggerNoseCriteria(player, stack, CriteriaTriggerRegistry.SNOWMAN_NOSE_ADDED.get());
            stack.consume(1, player);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @NotNull
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (SnowmanBlock.getSnowmanPart(state) != SnowmanPart.HEAD || hitResult.getDirection() != state.getValue(FACING)
                || !(level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE) || !snowmanBE.hasFullFace())
            return InteractionResult.PASS;

        if (!level.isClientSide) {
            snowmanBE.setExpression(snowmanBE.getExpression().next());
            snowmanBE.markUpdated();
            SnowmanDecorations.playSound(level, pos.getCenter(), SoundEvents.SNOW_HIT, SoundSource.BLOCKS);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static BlockPos getBottomPos(BlockState state, BlockPos pos) {
        return pos.below(SnowmanBlock.getPartOffset(state));
    }

    public static int getPartOffset(BlockState state) {
        return switch (state.getValue(PART)) {
            case TOP -> state.getValue(SEGMENTS) - 1;
            case MIDDLE -> 1;
            case BOTTOM -> 0;
        };
    }

    public static BlockPos getBuildPos(Level level, BlockPos pos) {
        return SnowmanBlock.isFullSnow(level.getBlockState(pos)) ? pos.above() : pos;
    }

    private static boolean isFullSnow(BlockState state) {
        return state.getBlock() instanceof SnowLayerBlock && state.getValue(SnowLayerBlock.LAYERS) == SnowLayerBlock.MAX_HEIGHT;
    }

    public static boolean canBuildSnowman(Level level, BlockPos pos, int segments) {
        for (int i = 0; i < segments; i++)
            if (!SnowmanBlock.canPlacePart(level, pos.above(i)))
                return false;
        return !(level.getBlockState(pos.below()).getBlock() instanceof SnowmanBlock)
                && Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    public static boolean canGrowSnowman(Level level, BlockPos pos, BlockState state) {
        int segments = state.getValue(SEGMENTS);

        return segments < MAX_SEGMENTS && SnowmanBlock.canPlacePart(level, SnowmanBlock.getBottomPos(state, pos).above(segments));
    }

    public static boolean buildSnowman(Level level, BlockPos pos, Direction facing) {
        return SnowmanBlock.buildSnowman(level, pos, facing, 2);
    }

    public static boolean buildSnowman(Level level, BlockPos pos, Direction facing, int segments) {
        if (!SnowmanBlock.canBuildSnowman(level, pos, segments))
            return false;

        BlockState replaced = level.getBlockState(pos);
        int layers = replaced.getBlock() instanceof SnowLayerBlock ? replaced.getValue(SnowLayerBlock.LAYERS) : 0;

        SnowmanBlock.placeParts(level, pos, facing, segments, segments == MAX_SEGMENTS ? List.of() : List.of(layers));
        SnowmanBlock.playBuildEffects(level, pos.above(segments - 1));
        return true;
    }

    public static boolean growSnowman(Level level, BlockPos pos, BlockState state) {
        int segments = state.getValue(SEGMENTS);
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        List<CompoundTag> data = SnowmanBlock.savePartData(level, bottomPos, segments);

        if (data == null || !SnowmanBlock.canGrowSnowman(level, pos, state))
            return false;

        SnowmanBlock.placeParts(level, bottomPos, state.getValue(FACING), segments + 1, List.of());
        SnowmanBlock.loadPart(level, bottomPos, new CompoundTag());

        for (int i = 0; i < segments; i++)
            SnowmanBlock.loadPart(level, bottomPos.above(i + 1), data.get(i));
        SnowmanBlock.playBuildEffects(level, bottomPos.above(segments));
        return true;
    }

    public static void ramSnowman(Level level, BlockPos pos, BlockState state) {
        int segments = state.getValue(SEGMENTS);
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        BlockState bottomState = level.getBlockState(bottomPos);

        if (!(bottomState.getBlock() instanceof SnowmanBlock))
            return;

        for (int i = 1; i < segments; i++)
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, bottomPos.above(i), Block.getId(level.getBlockState(bottomPos.above(i))));
        level.destroyBlock(bottomPos, false);
        LargeSnowballProjectile.spreadSnowPile(level, bottomPos, 1.0F + segments * PILE_SIZE_PER_SEGMENT);
    }

    private static boolean shrinkSnowman(Level level, BlockPos pos, BlockState state) {
        int segments = state.getValue(SEGMENTS);
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        BlockPos topPos = bottomPos.above(segments - 1);
        List<CompoundTag> data = SnowmanBlock.savePartData(level, bottomPos, segments);

        if (segments <= 1 || data == null || !(level.getBlockEntity(bottomPos) instanceof SnowmanBlockEntity bottom))
            return false;

        List<Integer> layers = SnowmanBlock.getSnowLayers(level, bottomPos, segments);

        bottom.dropContents(level, bottomPos);
        SnowmanBlock.loadPart(level, topPos, new CompoundTag());
        SnowmanBlock.placeParts(level, bottomPos, state.getValue(FACING), segments - 1, layers);

        for (int i = 1; i < segments; i++)
            SnowmanBlock.loadPart(level, bottomPos.above(i - 1), data.get(i));

        if (level.getBlockState(topPos).getBlock() instanceof SnowmanBlock)
            level.removeBlock(topPos, false);
        if (layers.size() == segments)
            SnowmanBlock.placeSnowLayers(level, topPos, layers.getLast());
        return true;
    }

    private static void meltSnowman(Level level, BlockPos pos, BlockState state) {
        SnowmanDecorations.playSound(level, pos.getCenter(), SoundEvents.SNOW_BREAK, SoundSource.BLOCKS);

        if (state.getValue(SEGMENTS) > 1)
            SnowmanBlock.shrinkSnowman(level, pos, state);
        else level.removeBlock(pos, false);
    }

    private static boolean isMelting(Level level, BlockPos bottomPos, BlockPos topPos) {
        if (!ConfigRegistry.SNOWMAN_MELTS.get())
            return false;
        return level.getBiome(bottomPos).is(TagRegistry.MELTS_SNOWMAN)
                || Math.max(level.getBrightness(LightLayer.BLOCK, bottomPos), level.getBrightness(LightLayer.BLOCK, topPos)) > 11;
    }

    private static boolean isSnowingOn(Level level, BlockPos bottomPos, BlockPos topPos) {
        return ConfigRegistry.SNOWMAN_SNOW_ACCUMULATION.get() && level.isRaining() && level.canSeeSky(topPos.above())
                && level.getBiome(bottomPos).value().getPrecipitationAt(bottomPos) == Biome.Precipitation.SNOW;
    }

    private static boolean isLargeBody(BlockState state) {
        return state.getValue(PART) == TripleBlockStates.BOTTOM && state.getValue(SEGMENTS) == MAX_SEGMENTS;
    }

    private static boolean canHoldSnow(LevelReader level, BlockPos pos, BlockState state) {
        if (state.getValue(WATERLOGGED) || SnowmanBlock.isLargeBody(state))
            return false;
        if (SnowmanBlock.getPartOffset(state) == 0)
            return true;

        BlockState below = level.getBlockState(pos.below());

        return below.getBlock() instanceof SnowmanBlock
                && (SnowmanBlock.isLargeBody(below) || below.getValue(LAYERS) == SnowLayerBlock.MAX_HEIGHT);
    }

    private static boolean canAddSnow(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(LAYERS) < SnowLayerBlock.MAX_HEIGHT && SnowmanBlock.canHoldSnow(level, pos, state);
    }

    @Nullable
    private static BlockPos findSnowTarget(Level level, BlockPos bottomPos, int segments, boolean adding) {
        for (int i = 0; i < segments; i++) {
            BlockPos partPos = adding ? bottomPos.above(i) : bottomPos.above(segments - 1 - i);
            BlockState partState = level.getBlockState(partPos);

            if (!(partState.getBlock() instanceof SnowmanBlock))
                return null;
            if (adding ? SnowmanBlock.canAddSnow(level, partPos, partState) : partState.getValue(LAYERS) > 0)
                return partPos;
        }
        return null;
    }

    private static void changeSnowLayers(Level level, BlockPos pos, int amount) {
        BlockState state = level.getBlockState(pos);

        level.setBlock(pos, state.setValue(LAYERS, state.getValue(LAYERS) + amount), Block.UPDATE_ALL);
    }

    @Nullable
    private static List<CompoundTag> savePartData(Level level, BlockPos bottomPos, int segments) {
        List<CompoundTag> data = new ArrayList<>();

        for (int i = 0; i < segments; i++) {
            if (!(level.getBlockEntity(bottomPos.above(i)) instanceof SnowmanBlockEntity snowmanBE))
                return null;
            data.add(snowmanBE.saveCustomOnly(level.registryAccess()));
        }
        return data;
    }

    private static void loadPart(Level level, BlockPos pos, CompoundTag data) {
        if (level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE) {
            snowmanBE.loadCustomOnly(data, level.registryAccess());
            snowmanBE.markUpdated();
        }
    }

    private static boolean canPlacePart(Level level, BlockPos pos) {
        return level.getBlockState(pos).canBeReplaced() && !SnowmanBlock.isFullSnow(level.getBlockState(pos))
                && level.isUnobstructed(BlockRegistry.SNOWMAN.get().defaultBlockState(), pos, CollisionContext.empty());
    }

    private static void placeParts(Level level, BlockPos bottomPos, Direction facing, int segments, List<Integer> layers) {
        List<TripleBlockStates> parts = switch (segments) {
            case 1 -> List.of(TripleBlockStates.TOP);
            case 2 -> List.of(TripleBlockStates.BOTTOM, TripleBlockStates.TOP);
            default -> List.of(TripleBlockStates.BOTTOM, TripleBlockStates.MIDDLE, TripleBlockStates.TOP);
        };
        BlockState snowman = BlockRegistry.SNOWMAN.get().defaultBlockState().setValue(FACING, facing).setValue(SEGMENTS, segments);

        for (int i = 0; i < parts.size(); i++) {
            BlockPos partPos = bottomPos.above(i);
            boolean waterlogged = level.getFluidState(partPos).getType() == Fluids.WATER;

            level.setBlock(partPos, snowman.setValue(PART, parts.get(i)).setValue(WATERLOGGED, waterlogged)
                            .setValue(LAYERS, i < layers.size() && !waterlogged ? layers.get(i) : 0),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        for (int i = 0; i < parts.size(); i++)
            level.getBlockState(bottomPos.above(i)).updateNeighbourShapes(level, bottomPos.above(i), Block.UPDATE_ALL);
    }

    private static List<Integer> getSnowLayers(Level level, BlockPos bottomPos, int segments) {
        List<Integer> layers = new ArrayList<>();

        for (int i = segments == MAX_SEGMENTS ? 1 : 0; i < segments; i++)
            layers.add(level.getBlockState(bottomPos.above(i)).getOptionalValue(LAYERS).orElse(0));
        return layers;
    }

    private static void placeSnowLayers(Level level, BlockPos pos, int layers) {
        BlockState snow = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, Math.max(layers, 1));

        if (layers > 0 && level.getBlockState(pos).isAir() && snow.canSurvive(level, pos))
            level.setBlock(pos, snow, Block.UPDATE_ALL);
    }

    private static void playBuildEffects(Level level, BlockPos pos) {
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        level.playSound(null, pos, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 1.0F, pitch);
        level.gameEvent(null, GameEvent.BLOCK_PLACE, pos);
    }

    private static boolean isConnected(BlockState state, Direction direction, BlockState neighborState) {
        TripleBlockStates expected = SnowmanBlock.getNeighborPart(state, direction);

        if (expected == null)
            return true;
        return neighborState.is(state.getBlock()) && neighborState.getValue(PART) == expected
                && neighborState.getValue(SEGMENTS).equals(state.getValue(SEGMENTS));
    }

    @Nullable
    private static TripleBlockStates getNeighborPart(BlockState state, Direction direction) {
        int segments = state.getValue(SEGMENTS);

        return switch (state.getValue(PART)) {
            case BOTTOM -> direction == Direction.UP ? (segments == MAX_SEGMENTS ? TripleBlockStates.MIDDLE : TripleBlockStates.TOP) : null;
            case MIDDLE -> direction == Direction.UP ? TripleBlockStates.TOP : TripleBlockStates.BOTTOM;
            case TOP -> direction != Direction.DOWN || segments == 1 ? null
                    : segments == MAX_SEGMENTS ? TripleBlockStates.MIDDLE : TripleBlockStates.BOTTOM;
        };
    }

    public static SnowmanPart getSnowmanPart(BlockState state) {
        return switch (state.getValue(PART)) {
            case TOP -> SnowmanPart.HEAD;
            case MIDDLE -> SnowmanPart.BODY;
            case BOTTOM -> state.getValue(SEGMENTS) == MAX_SEGMENTS ? SnowmanPart.LARGE_BODY : SnowmanPart.BODY;
        };
    }

    public static boolean decorateSnowman(Level level, BlockPos pos, BlockState state, ItemStack stack, boolean simulate,
                                          @Nullable HumanoidArm side) {
        SnowmanPart part = SnowmanDecorations.getTargetPart(stack, SnowmanBlock.getSnowmanPart(state));
        SnowmanBlockEntity snowmanBE = part == null ? null : SnowmanBlock.getPartBlockEntity(level, pos, state, part);

        if (snowmanBE == null || !SnowmanDecorations.decorate(snowmanBE, part, stack, simulate, side))
            return false;

        if (!simulate)
            snowmanBE.markUpdated();
        return true;
    }

    public static boolean canShearSnowman(BlockState state, SnowmanBlockEntity snowmanBE) {
        return SnowmanDecorations.canShear(snowmanBE, SnowmanBlock.getSnowmanPart(state)) || SnowmanBlock.canShearSegment(state);
    }

    public static ItemStack shearSnowman(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE))
            return ItemStack.EMPTY;

        SnowmanPart part = SnowmanBlock.getSnowmanPart(state);

        if (!SnowmanDecorations.canShear(snowmanBE, part))
            return SnowmanBlock.canShearSegment(state) && SnowmanBlock.removeBottomSegment(level, pos, state)
                    ? new ItemStack(ItemRegistry.LARGE_SNOWBALL.get()) : ItemStack.EMPTY;

        ItemStack removed = SnowmanDecorations.shear(snowmanBE, part);

        if (!removed.isEmpty())
            snowmanBE.markUpdated();
        return removed;
    }

    private static boolean canShearSegment(BlockState state) {
        return SnowmanBlock.getPartOffset(state) == 0;
    }

    private static boolean removeBottomSegment(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(SEGMENTS) > 1)
            return SnowmanBlock.shrinkSnowman(level, pos, state);
        if (!level.removeBlock(pos, false))
            return false;

        SnowmanBlock.placeSnowLayers(level, pos, state.getValue(LAYERS));
        return true;
    }

    @Nullable
    public static SnowmanBlockEntity getPartBlockEntity(Level level, BlockPos pos, BlockState state, SnowmanPart part) {
        int segments = state.getValue(SEGMENTS);
        int offset = switch (part) {
            case LARGE_BODY -> segments == MAX_SEGMENTS ? 0 : -1;
            case BODY -> segments == MAX_SEGMENTS ? 1 : segments == 2 ? 0 : -1;
            case HEAD -> segments - 1;
        };

        if (offset < 0)
            return null;
        return level.getBlockEntity(SnowmanBlock.getBottomPos(state, pos).above(offset)) instanceof SnowmanBlockEntity snowmanBE ? snowmanBE : null;
    }

    private static Map<Direction, VoxelShape> createNoseShapes(double y, double length) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

        shapes.put(Direction.NORTH, Block.box(7, y, 2 - length, 9, y + 2, 2));
        shapes.put(Direction.SOUTH, Block.box(7, y, 14, 9, y + 2, 14 + length));
        shapes.put(Direction.WEST, Block.box(2 - length, y, 7, 2, y + 2, 9));
        shapes.put(Direction.EAST, Block.box(14, y, 7, 14 + length, y + 2, 9));
        return shapes;
    }

    public static boolean animateSnowman(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity builder) {
        if (!(level instanceof ServerLevel serverLevel))
            return false;

        int segments = state.getValue(SEGMENTS);
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        int layers = level.getBlockState(bottomPos).getOptionalValue(LAYERS).orElse(0);
        float yaw = state.getValue(FACING).toYRot();
        List<SnowmanEntity> segmentEntities = new ArrayList<>();

        for (int i = 0; i < segments; i++) {
            if (!(level.getBlockEntity(bottomPos.above(i)) instanceof SnowmanBlockEntity snowmanBE))
                return false;

            SnowmanEntity segment = SnowmanBlock.getSegmentType(SnowmanBlock.getSnowmanPart(snowmanBE.getBlockState())).create(level);

            if (segment == null)
                return false;

            SnowmanDecorations.copy(snowmanBE, segment);
            segment.setDefaultExpression(segment.hasFullFace() ? segment.getExpression() : null);
            segment.setPersistenceRequired();
            segment.setOwnerUUID(builder == null ? null : builder.getUUID());
            segmentEntities.add(segment);
        }

        for (int i = 0; i < segments; i++) {
            BlockPos partPos = bottomPos.above(i);

            SnowmanBlock.loadPart(level, partPos, new CompoundTag());
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, partPos, Block.getId(level.getBlockState(partPos)));
        }

        for (int i = segments - 1; i >= 0; i--)
            level.removeBlock(bottomPos.above(i), false);

        SnowmanBlock.placeSnowLayers(level, bottomPos, layers);

        VoxelShape ground = level.getBlockState(bottomPos).getCollisionShape(level, bottomPos);
        double y = bottomPos.getY() + (ground.isEmpty() ? 0.0 : ground.max(Direction.Axis.Y));
        SnowmanEntity below = null;

        for (SnowmanEntity segment : segmentEntities) {
            segment.moveTo(bottomPos.getX() + 0.5, below == null ? y : below.getY() + below.getBbHeight(),
                    bottomPos.getZ() + 0.5, yaw, 0.0F);
            segment.setYHeadRot(yaw);
            segment.setYBodyRot(yaw);

            if (below != null)
                segment.startRiding(below, true);
            below = segment;
        }

        serverLevel.addFreshEntityWithPassengers(segmentEntities.getFirst());
        SnowmanDecorations.playSound(level, segmentEntities.getLast().position(), SoundEvents.SNOW_GOLEM_AMBIENT, SoundSource.NEUTRAL);

        if (builder instanceof ServerPlayer player)
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, segmentEntities.getLast());
        return true;
    }

    public static EntityType<? extends SnowmanEntity> getSegmentType(SnowmanPart part) {
        return switch (part) {
            case HEAD -> EntityRegistry.SNOWMAN.get();
            case BODY -> EntityRegistry.SNOWMAN_BODY.get();
            case LARGE_BODY -> EntityRegistry.SNOWMAN_LARGE_BODY.get();
        };
    }

    private static BlockState faceClickedSide(Level level, BlockPos pos, BlockState state, Player player, BlockHitResult hitResult) {
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);
        int segments = state.getValue(SEGMENTS);
        Direction clicked = hitResult.getDirection();
        Direction facing = clicked.getAxis().isHorizontal() ? clicked : player.getDirection().getOpposite();

        if (facing == state.getValue(FACING) || SnowmanBlock.isDecorated(level, bottomPos, segments))
            return state;

        for (int i = 0; i < segments; i++) {
            BlockPos partPos = bottomPos.above(i);

            level.setBlock(partPos, level.getBlockState(partPos).setValue(FACING, facing), Block.UPDATE_ALL);
        }
        return state.setValue(FACING, facing);
    }

    private static boolean isDecorated(Level level, BlockPos bottomPos, int segments) {
        for (int i = 0; i < segments; i++) {
            if (level.getBlockEntity(bottomPos.above(i)) instanceof SnowmanBlockEntity snowmanBE
                    && SnowmanDecorations.hasDecorations(snowmanBE))
                return true;
        }
        return false;
    }
}