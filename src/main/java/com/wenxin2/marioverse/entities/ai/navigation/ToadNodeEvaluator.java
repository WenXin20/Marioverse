package com.wenxin2.marioverse.entities.ai.navigation;

import com.wenxin2.marioverse.entities.ToadEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class ToadNodeEvaluator extends WalkNodeEvaluator {
    public static final int MAX_CLIMB = 4;
    private static final int MAX_JUMP_DISTANCE = 5;
    private static final int MAX_JUMPS_PER_SIDE = 2;
    private static final double FRIENDLY_SEARCH_DISTANCE = 16.0;
    private static final double FRIENDLY_DISTANCE = 2.5;
    private static final float FRIENDLY_COST = 8.0F;
    private static final int[] LANDING_OFFSETS = {0, 1, -1, 2, -2, 3, -3, 4};
    private final LongSet jumps = new LongOpenHashSet();
    private final List<BlockPos> friendlies = new ArrayList<>();

    @Override
    public void prepare(PathNavigationRegion region, Mob mob) {
        super.prepare(region, mob);
        this.jumps.clear();
        this.friendlies.clear();

        if (mob instanceof ToadEntity toad && toad.hasSuperStar()) {
            for (LivingEntity entity : toad.level().getEntitiesOfClass(LivingEntity.class,
                    toad.getBoundingBox().inflate(FRIENDLY_SEARCH_DISTANCE), ToadEntity::isFriendly)) {
                if (entity != toad)
                    this.friendlies.add(entity.blockPosition());
            }
        }
    }

    @Override
    public int getNeighbors(Node[] neighbors, Node node) {
        int count = super.getNeighbors(neighbors, node);

        if (this.getCachedPathType(node.x, node.y, node.z) != PathType.WALKABLE)
            return count;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!this.canWalkTowards(node, direction))
                count = this.addJumps(neighbors, count, node, direction);
        }
        return count;
    }

    public boolean isJump(Node from, Node to) {
        return this.jumps.contains(ToadNodeEvaluator.getJumpKey(from, to));
    }

    public float getFriendlyCost(Node node) {
        for (BlockPos friendly : this.friendlies) {
            if (friendly.closerThan(node.asBlockPos(), FRIENDLY_DISTANCE))
                return FRIENDLY_COST;
        }
        return 0.0F;
    }

    private int addJumps(Node[] neighbors, int count, Node node, Direction direction) {
        int found = 0;

        for (int distance = 1; distance <= MAX_JUMP_DISTANCE && found < MAX_JUMPS_PER_SIDE && count < neighbors.length; distance++) {
            int x = node.x + direction.getStepX() * distance;
            int z = node.z + direction.getStepZ() * distance;

            for (int offset : LANDING_OFFSETS) {
                if ((distance == 1 && offset < 2) || !this.canLandOn(x, node.y + offset, z)
                        || !this.canJumpTo(node, direction, distance, node.y + offset))
                    continue;

                Node landing = this.getNode(x, node.y + offset, z);
                found++;

                if (!landing.closed) {
                    landing.type = PathType.WALKABLE;
                    landing.costMalus = Math.max(landing.costMalus, 0.0F);
                    this.jumps.add(ToadNodeEvaluator.getJumpKey(node, landing));
                    neighbors[count++] = landing;
                }
                break;
            }
        }
        return count;
    }

    private boolean canWalkTowards(Node node, Direction direction) {
        int x = node.x + direction.getStepX();
        int z = node.z + direction.getStepZ();
        PathType type = this.getCachedPathType(x, node.y, z);

        if (type == PathType.OPEN)
            return this.getCachedPathType(x, node.y - 1, z) == PathType.WALKABLE;
        if (type != PathType.WATER && this.mob.getPathfindingMalus(type) >= 0.0F)
            return true;
        return type != PathType.FENCE && this.getCachedPathType(x, node.y + 1, z) == PathType.WALKABLE;
    }

    private boolean canLandOn(int x, int y, int z) {
        BlockPos ground = new BlockPos(x, y - 1, z);

        return this.getCachedPathType(x, y, z) == PathType.WALKABLE
                && this.getCachedPathType(x, y - 1, z) != PathType.FENCE
                && !(this.currentContext.getBlockState(ground).getBlock() instanceof FarmBlock);
    }

    private boolean canJumpTo(Node node, Direction direction, int distance, int landingY) {
        for (int travelY = Math.max(node.y, landingY); travelY <= node.y + MAX_CLIMB; travelY++) {
            if (this.isColumnClear(node.x, node.y, travelY + 1, node.z)
                    && this.isColumnClear(node.x + direction.getStepX() * distance, landingY, travelY + 1,
                    node.z + direction.getStepZ() * distance)
                    && this.isCrossingClear(node, direction, distance, travelY))
                return true;
        }
        return false;
    }

    private boolean isCrossingClear(Node node, Direction direction, int distance, int travelY) {
        for (int step = 1; step < distance; step++) {
            if (!this.isColumnClear(node.x + direction.getStepX() * step, travelY, travelY + 1,
                    node.z + direction.getStepZ() * step))
                return false;
        }
        return true;
    }

    private boolean isColumnClear(int x, int minY, int maxY, int z) {
        for (int y = minY; y <= maxY; y++) {
            PathType type = this.getCachedPathType(x, y, z);
            if ((type != PathType.OPEN && type != PathType.WALKABLE)
                    || this.getCachedPathType(x, y - 1, z) == PathType.FENCE)
                return false;
        }
        return true;
    }

    private static long getJumpKey(Node from, Node to) {
        return ((long) from.hashCode() << 32) ^ (to.hashCode() & 0xFFFFFFFFL);
    }
}