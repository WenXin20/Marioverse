package com.wenxin2.marioverse.blocks;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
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

public class CandyCaneBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<CandyCaneBlock> CODEC = simpleCodec(CandyCaneBlock::new);
    public static final IntegerProperty LAYERS = BlockStatePropertyRegistry.LAYERS_8;
    public static final BooleanProperty TOP = BlockStatePropertyRegistry.TOP;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape POLE = Block.box(7, 0, 7, 9, 16, 9);

    private final ImmutableMap<BlockState, VoxelShape> shapes;
    private final ImmutableMap<BlockState, VoxelShape> collisionShapes;

    @NotNull
    @Override
    protected MapCodec<? extends CandyCaneBlock> codec() {
        return CODEC;
    }

    public CandyCaneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LAYERS, 0)
                .setValue(TOP, Boolean.TRUE).setValue(WATERLOGGED, Boolean.FALSE));
        this.shapes = this.getShapeForEachState(state -> CandyCaneBlock.createShape(state, state.getValue(LAYERS)));
        this.collisionShapes = this.getShapeForEachState(state ->
                CandyCaneBlock.createShape(state, CandyCaneBlock.getCollisionLayers(state)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LAYERS, TOP, WATERLOGGED);
    }

    @NotNull
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @NotNull
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.collisionShapes.get(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState replaced = context.getLevel().getBlockState(pos);
        BlockState above = context.getLevel().getBlockState(pos.above());

        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(LAYERS, replaced.is(Blocks.SNOW) ? replaced.getValue(SnowLayerBlock.LAYERS) : 0)
                .setValue(TOP, context.isSecondaryUseActive() || !(above.getBlock() instanceof CandyCaneBlock))
                .setValue(WATERLOGGED, context.getLevel().getFluidState(pos).getType() == Fluids.WATER);
    }

    @NotNull
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));

        if (neighborState.is(Blocks.MOVING_PISTON))
            return state;
        if (direction == Direction.DOWN && !CandyCaneBlock.canHoldSnow(state, level, pos))
            return state.setValue(LAYERS, 0);
        if (direction == Direction.UP && !(neighborState.getBlock() instanceof CandyCaneBlock))
            return state.setValue(TOP, true);

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);
        boolean sneaking = placer != null && placer.isShiftKeyDown();

        if (!level.isClientSide && !sneaking && belowState.getBlock() instanceof CandyCaneBlock)
            level.setBlock(belowPos, belowState.setValue(TOP, false), Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (!oldState.is(Blocks.MOVING_PISTON))
            return;

        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);

        if (belowState.getBlock() instanceof CandyCaneBlock && belowState.getValue(TOP))
            level.setBlock(belowPos, belowState.setValue(TOP, false), Block.UPDATE_ALL);
        if (state.getValue(TOP) && level.getBlockState(pos.above()).getBlock() instanceof CandyCaneBlock)
            level.setBlock(pos, state.setValue(TOP, false), Block.UPDATE_ALL);
    }

    @NotNull
    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return SimpleWaterloggedBlock.super.placeLiquid(level, pos, state.setValue(LAYERS, 0), fluidState);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);

        if (destroyed && !level.isClientSide && state.getValue(LAYERS) > 0 && CandyCaneBlock.canHoldSnow(state, level, pos))
            level.setBlock(pos, Blocks.SNOW.defaultBlockState()
                    .setValue(SnowLayerBlock.LAYERS, state.getValue(LAYERS)), Block.UPDATE_ALL);
        return destroyed;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int layers = state.getValue(LAYERS);

        if (level.getBrightness(LightLayer.BLOCK, pos) > 11) {
            if (layers > 0)
                level.setBlock(pos, state.setValue(LAYERS, layers - 1), Block.UPDATE_ALL);
        } else if (layers < Math.min(level.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT), SnowLayerBlock.MAX_HEIGHT)
                && level.isRaining() && level.canSeeSky(pos) && CandyCaneBlock.canHoldSnow(state, level, pos)
                && level.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.SNOW)
            level.setBlock(pos, state.setValue(LAYERS, layers + 1), Block.UPDATE_ALL);
    }

    @NotNull
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        int layers = state.getValue(LAYERS);

        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof SnowLayerBlock
                && layers < SnowLayerBlock.MAX_HEIGHT && CandyCaneBlock.canHoldSnow(state, level, pos)) {
            if (!level.isClientSide) {
                CandyCaneBlock.changeSnowLayers(state, level, pos, player, layers + 1, SoundEvents.SNOW_PLACE);
                stack.consume(1, player);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (stack.canPerformAction(ItemAbilities.SHOVEL_DIG) && layers > 0) {
            if (!level.isClientSide) {
                CandyCaneBlock.changeSnowLayers(state, level, pos, player, layers - 1, SoundEvents.SNOW_BREAK);
                Block.popResource(level, pos, new ItemStack(Items.SNOWBALL));
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    private static boolean canHoldSnow(BlockState state, LevelReader level, BlockPos pos) {
        return !state.getValue(WATERLOGGED) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos);
    }

    private static void changeSnowLayers(BlockState state, Level level, BlockPos pos, Player player, int layers, SoundEvent sound) {
        level.setBlock(pos, state.setValue(LAYERS, layers), Block.UPDATE_ALL);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
    }

    private static int getCollisionLayers(BlockState state) {
        int layers = state.getValue(LAYERS);
        return layers == SnowLayerBlock.MAX_HEIGHT ? layers : Math.max(layers - 1, 0);
    }

    private static VoxelShape createShape(BlockState state, int layers) {
        VoxelShape snow = Block.box(0, 0, 0, 16, layers * 2, 16);

        if (!state.getValue(TOP))
            return Shapes.or(POLE, snow);

        VoxelShape hook = switch (state.getValue(FACING)) {
            case EAST -> Shapes.or(Block.box(7, 14, 0, 9, 16, 7), Block.box(7, 10, 0, 9, 14, 2));
            case SOUTH -> Shapes.or(Block.box(9, 14, 7, 16, 16, 9), Block.box(14, 10, 7, 16, 14, 9));
            case WEST -> Shapes.or(Block.box(7, 14, 9, 9, 16, 16), Block.box(7, 10, 14, 9, 14, 16));
            default -> Shapes.or(Block.box(0, 14, 7, 7, 16, 9), Block.box(0, 10, 7, 2, 14, 9));
        };
        return Shapes.or(POLE, hook, snow);
    }
}
