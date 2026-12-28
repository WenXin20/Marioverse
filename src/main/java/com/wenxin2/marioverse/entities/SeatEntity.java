package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.integration.create_compat.CreateCompat;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class SeatEntity extends Entity {
    private static final int CHECK_INTERVAL = 10;
    private static final float MAX_HEAD_TURN = 75.0F;
    private static final double SITTING_HEIGHT = 1.4;
    private static final double BACK_HEIGHT = 0.2;
    private static final double BODY_DEPTH = 0.25;
    private static final double PIXEL = 0.0625;

    public SeatEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide)
            return;
        if (this.isVehicle() && this.tickCount % CHECK_INTERVAL == 0 && !this.isSeatValid())
            this.ejectPassengers();
        if (!this.isVehicle())
            this.discard();
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger))
            return;

        super.positionRider(passenger, moveFunction);
        float headTurn = Mth.wrapDegrees(passenger.getYHeadRot() - this.getYRot());
        passenger.setYRot(this.getYRot());
        passenger.setYBodyRot(this.getYRot());
        passenger.setYHeadRot(this.getYRot() + Mth.clamp(headTurn, -MAX_HEAD_TURN, MAX_HEAD_TURN));
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 exit = SeatEntity.findExit(this.level(), this.blockPosition(), this.getDirection(), passenger);
        return exit != null ? exit : Vec3.atBottomCenterOf(this.blockPosition().above());
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    public static boolean canSit(Level level, BlockPos pos, LivingEntity entity) {
        return SeatEntity.findSeat(level, pos) != null || SeatEntity.findSpot(level, pos, entity) != null;
    }

    public static boolean sit(ServerLevel world, BlockPos pos, LivingEntity entity) {
        Entity freeSeat = SeatEntity.findSeat(world, pos);
        if (freeSeat != null)
            return entity.startRiding(freeSeat);

        Spot spot = SeatEntity.findSpot(world, pos, entity);
        if (spot == null)
            return false;
        if (CreateCompat.isLoaded() && CreateCompat.sitDown(world, pos, entity))
            return true;

        SeatEntity seat = EntityRegistry.SEAT.get().create(world);
        if (seat == null)
            return false;

        seat.moveTo(spot.position().x, spot.position().y, spot.position().z, spot.facing().toYRot(), 0.0F);
        world.addFreshEntity(seat);
        return entity.startRiding(seat);
    }

    @Nullable
    public static Vec3 findExit(Level level, BlockPos pos, Direction front, LivingEntity passenger) {
        List<Direction> sides = List.of(front, front.getClockWise(), front.getCounterClockWise(), front.getOpposite());
        List<BlockPos> exits = new ArrayList<>();
        sides.forEach(side -> exits.add(pos.relative(side)));
        sides.forEach(side -> exits.add(pos.relative(side).relative(side.getClockWise())));

        for (BlockPos exit : exits) {
            for (BlockPos floor : List.of(exit, exit.below())) {
                if (level.getBlockState(floor).is(TagRegistry.SITTABLE_BLOCKS) || level.getBlockState(floor.below()).is(TagRegistry.SITTABLE_BLOCKS))
                    continue;
                Vec3 location = DismountHelper.findSafeDismountLocation(passenger.getType(), level, floor, false);
                if (location != null)
                    return location;
            }
        }
        return null;
    }

    private boolean isSeatValid() {
        BlockPos pos = this.blockPosition();

        return this.level().getBlockState(pos).is(TagRegistry.SITTABLE_BLOCKS)
                && this.level().getEntities(this, new AABB(pos), entity -> entity.isVehicle() && !this.hasIndirectPassenger(entity)).isEmpty();
    }

    @Nullable
    private static Entity findSeat(Level level, BlockPos pos) {
        return level.getEntities((Entity) null, new AABB(pos), entity -> entity.getType().is(TagRegistry.SITTABLE_ENTITIES)
                && !entity.isVehicle() && entity.blockPosition().equals(pos) && SeatEntity.hasSpace(level, entity.position()
                .add(0.0, entity.getBbHeight(), 0.0))).stream().findFirst().orElse(null);
    }

    @Nullable
    private static Spot findSpot(Level level, BlockPos pos, LivingEntity entity) {
        BlockState state = level.getBlockState(pos);
        boolean isUpsideDown = state.hasProperty(BlockStateProperties.HALF) && state.getValue(BlockStateProperties.HALF) == Half.TOP;

        if (!state.is(TagRegistry.SITTABLE_BLOCKS) || isUpsideDown || !level.getFluidState(pos).isEmpty()
                || !level.getEntities((Entity) null, new AABB(pos), Entity::isVehicle).isEmpty())
            return null;

        VoxelShape shape = state.getCollisionShape(level, pos);
        Direction front = SeatEntity.getFront(shape);
        double forward = front == null ? 0.0 : SeatEntity.getForwardOffset(shape, front);

        if (front == null)
            front = SeatEntity.getOpenSide(level, pos, entity);
        if (front == null)
            return null;

        double height = SeatEntity.getHeight(shape, front, PIXEL / 2.0);
        if (height <= 0.0 || height > 1.0)
            return null;

        Vec3 position = new Vec3(pos.getX() + 0.5 + front.getStepX() * forward, pos.getY() + height - 0.01,
                pos.getZ() + 0.5 + front.getStepZ() * forward);
        return SeatEntity.hasSpace(level, position) ? new Spot(position, front) : null;
    }

    private static boolean hasSpace(Level level, Vec3 position) {
        return level.noBlockCollision(null, AABB.ofSize(position.add(0.0, SITTING_HEIGHT / 2.0 + PIXEL, 0.0), 0.4, SITTING_HEIGHT, 0.4));
    }

    @Nullable
    private static Direction getOpenSide(Level level, BlockPos pos, LivingEntity entity) {
        for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(entity.getRandom())) {
            BlockPos sidePos = pos.relative(side);
            if (level.getBlockState(sidePos).getCollisionShape(level, sidePos).isEmpty())
                return side;
        }
        return null;
    }

    @Nullable
    private static Direction getFront(VoxelShape shape) {
        Direction front = null;
        double highest = BACK_HEIGHT;

        for (Direction side : Direction.Plane.HORIZONTAL) {
            double difference = SeatEntity.getSideHeight(shape, side.getOpposite()) - SeatEntity.getSideHeight(shape, side);
            if (difference > highest) {
                highest = difference;
                front = side;
            }
        }
        return front;
    }

    private static double getForwardOffset(VoxelShape shape, Direction front) {
        double height = SeatEntity.getHeight(shape, front, PIXEL / 2.0);

        for (int i = 0; i < 4; i++) {
            if (SeatEntity.getHeight(shape, front.getOpposite(), (i + 0.5) * PIXEL) > height + PIXEL)
                return BODY_DEPTH - i * PIXEL;
        }
        return 0.0;
    }

    private static double getSideHeight(VoxelShape shape, Direction side) {
        double height = 0.0;

        for (int i = 3; i < 8; i++)
            height = Math.max(height, SeatEntity.getHeight(shape, side, (i + 0.5) * PIXEL));
        return height;
    }

    private static double getHeight(VoxelShape shape, Direction side, double distance) {
        return Math.max(0.0, shape.max(Direction.Axis.Y, 0.5 + side.getStepZ() * distance, 0.5 + side.getStepX() * distance));
    }

    private record Spot(Vec3 position, Direction facing) {}
}