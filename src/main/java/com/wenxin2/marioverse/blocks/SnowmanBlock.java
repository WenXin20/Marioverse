package com.wenxin2.marioverse.blocks;

import com.mojang.serialization.MapCodec;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.blocks.states.TripleBlockStates;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SnowmanBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<SnowmanBlock> CODEC = BlockBehaviour.simpleCodec(SnowmanBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<TripleBlockStates> PART = BlockStatePropertyRegistry.TRIPLE_PART;
    public static final BooleanProperty TALL = BlockStatePropertyRegistry.TALL;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    protected static final VoxelShape BODY = Shapes
            .or(Block.box(1, 0, 1, 15, 14, 15),
                    Block.box(2, 14, 2, 14, 16, 14)).optimize();
    protected static final VoxelShape HEAD = Block
            .box(2, 0, 2, 14, 10, 14);
    protected static final VoxelShape LARGE_BODY = Block
            .box(0, 0, 0, 16, 16, 16);
    protected static final VoxelShape SHORT_STACK = Shapes
            .or(BODY, HEAD.move(0, 1, 0)).optimize();
    protected static final VoxelShape TALL_STACK = Shapes
            .or(LARGE_BODY, BODY.move(0, 1, 0), HEAD.move(0, 2, 0)).optimize();

    public SnowmanBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(PART, TripleBlockStates.BOTTOM).setValue(TALL, Boolean.FALSE).setValue(WATERLOGGED, Boolean.FALSE));
    }

    @NotNull
    @Override
    public MapCodec<SnowmanBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateBuilder) {
        stateBuilder.add(FACING, PART, TALL, WATERLOGGED);
    }

    @NotNull
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
        VoxelShape stack = state.getValue(TALL) ? TALL_STACK : SHORT_STACK;
        return stack.move(0, -SnowmanBlock.getPartOffset(state), 0);
    }

    @NotNull
    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(PART)) {
            case TOP -> HEAD;
            case MIDDLE -> BODY;
            case BOTTOM -> state.getValue(TALL) ? LARGE_BODY : BODY;
        };
    }

    @NotNull
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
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
        if (state.getValue(PART) != TripleBlockStates.BOTTOM)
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
        return super.updateShape(state, direction, neighborState, levelAccessor, pos, neighborPos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE)
            snowmanBE.dropContents(level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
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
        return new ItemStack(ItemRegistry.LARGE_SNOWBALL.get());
    }

    @NotNull
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (SnowmanDecorations.isShears(stack)) {
            if (!SnowmanDecorations.canShear(snowmanBE, SnowmanBlock.getSnowmanPart(state)))
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (!level.isClientSide) {
                Block.popResourceFromFace(level, pos, hitResult.getDirection(), SnowmanBlock.shearSnowman(level, pos, state));
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                SnowmanDecorations.playSound(level, pos.getCenter(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS);
                level.gameEvent(player, GameEvent.SHEAR, pos);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!SnowmanBlock.decorateSnowman(level, pos, state, stack, true, null))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!level.isClientSide) {
            SnowmanDecorations.playDecorateSound(level, pos.getCenter(), stack, SoundSource.BLOCKS);
            SnowmanBlock.decorateSnowman(level, pos, state, stack, false,
                    SnowmanDecorations.getClickedSide(pos.getCenter(), state.getValue(FACING).toYRot(), hitResult.getLocation()));
            stack.consume(1, player);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    public static BlockPos getBottomPos(BlockState state, BlockPos pos) {
        return pos.below(SnowmanBlock.getPartOffset(state));
    }

    public static int getPartOffset(BlockState state) {
        return switch (state.getValue(PART)) {
            case TOP -> state.getValue(TALL) ? 2 : 1;
            case MIDDLE -> 1;
            case BOTTOM -> 0;
        };
    }

    public static boolean buildSnowman(Level level, BlockPos pos, Direction facing) {
        if (!SnowmanBlock.canPlacePart(level, pos) || !SnowmanBlock.canPlacePart(level, pos.above())
                || !Block.canSupportCenter(level, pos.below(), Direction.UP))
            return false;

        SnowmanBlock.placeParts(level, pos, facing, false);
        SnowmanBlock.playBuildEffects(level, pos.above());
        return true;
    }

    public static boolean growSnowman(Level level, BlockPos pos, BlockState state) {
        BlockPos bottomPos = SnowmanBlock.getBottomPos(state, pos);

        if (state.getValue(TALL) || !(level.getBlockEntity(bottomPos) instanceof SnowmanBlockEntity body)
                || !(level.getBlockEntity(bottomPos.above()) instanceof SnowmanBlockEntity head)
                || !SnowmanBlock.canPlacePart(level, bottomPos.above(2)))
            return false;

        CompoundTag bodyData = body.saveCustomOnly(level.registryAccess());
        CompoundTag headData = head.saveCustomOnly(level.registryAccess());

        SnowmanBlock.placeParts(level, bottomPos, state.getValue(FACING), true);
        SnowmanBlock.loadPart(level, bottomPos, new CompoundTag());
        SnowmanBlock.loadPart(level, bottomPos.above(), bodyData);
        SnowmanBlock.loadPart(level, bottomPos.above(2), headData);
        SnowmanBlock.playBuildEffects(level, bottomPos.above(2));
        return true;
    }

    private static void loadPart(Level level, BlockPos pos, CompoundTag data) {
        if (level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE) {
            snowmanBE.loadCustomOnly(data, level.registryAccess());
            snowmanBE.markUpdated();
        }
    }

    private static boolean canPlacePart(Level level, BlockPos pos) {
        return level.getBlockState(pos).canBeReplaced()
                && level.isUnobstructed(BlockRegistry.SNOWMAN.get().defaultBlockState(), pos, CollisionContext.empty());
    }

    private static void placeParts(Level level, BlockPos bottomPos, Direction facing, boolean tall) {
        List<TripleBlockStates> parts = tall
                ? List.of(TripleBlockStates.BOTTOM, TripleBlockStates.MIDDLE, TripleBlockStates.TOP)
                : List.of(TripleBlockStates.BOTTOM, TripleBlockStates.TOP);
        BlockState snowman = BlockRegistry.SNOWMAN.get().defaultBlockState().setValue(FACING, facing).setValue(TALL, tall);

        for (int i = 0; i < parts.size(); i++) {
            BlockPos partPos = bottomPos.above(i);
            level.setBlock(partPos, snowman.setValue(PART, parts.get(i))
                            .setValue(WATERLOGGED, level.getFluidState(partPos).getType() == Fluids.WATER),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        for (int i = 0; i < parts.size(); i++)
            level.getBlockState(bottomPos.above(i)).updateNeighbourShapes(level, bottomPos.above(i), Block.UPDATE_ALL);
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
                && neighborState.getValue(TALL) == state.getValue(TALL);
    }

    @Nullable
    private static TripleBlockStates getNeighborPart(BlockState state, Direction direction) {
        boolean tall = state.getValue(TALL);

        return switch (state.getValue(PART)) {
            case BOTTOM -> direction == Direction.UP ? (tall ? TripleBlockStates.MIDDLE : TripleBlockStates.TOP) : null;
            case MIDDLE -> direction == Direction.UP ? TripleBlockStates.TOP : TripleBlockStates.BOTTOM;
            case TOP -> direction == Direction.DOWN ? (tall ? TripleBlockStates.MIDDLE : TripleBlockStates.BOTTOM) : null;
        };
    }

    public static SnowmanPart getSnowmanPart(BlockState state) {
        return switch (state.getValue(PART)) {
            case TOP -> SnowmanPart.HEAD;
            case MIDDLE -> SnowmanPart.BODY;
            case BOTTOM -> state.getValue(TALL) ? SnowmanPart.LARGE_BODY : SnowmanPart.BODY;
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

    public static ItemStack shearSnowman(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof SnowmanBlockEntity snowmanBE))
            return ItemStack.EMPTY;

        ItemStack removed = SnowmanDecorations.shear(snowmanBE, SnowmanBlock.getSnowmanPart(state));

        if (!removed.isEmpty())
            snowmanBE.markUpdated();
        return removed;
    }

    @Nullable
    public static SnowmanBlockEntity getPartBlockEntity(Level level, BlockPos pos, BlockState state, SnowmanPart part) {
        boolean tall = state.getValue(TALL);

        if (part == SnowmanPart.LARGE_BODY && !tall)
            return null;

        int offset = switch (part) {
            case LARGE_BODY -> 0;
            case BODY -> tall ? 1 : 0;
            case HEAD -> tall ? 2 : 1;
        };
        return level.getBlockEntity(SnowmanBlock.getBottomPos(state, pos).above(offset)) instanceof SnowmanBlockEntity snowmanBE ? snowmanBE : null;
    }
}