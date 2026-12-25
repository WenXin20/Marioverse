package com.wenxin2.marioverse.entities.ai.navigation;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import org.jetbrains.annotations.Nullable;

public class ToadPathFinder extends PathFinder {
    private static final float JUMP_COST = 2.0F;
    private final ToadNodeEvaluator evaluator;

    public ToadPathFinder(ToadNodeEvaluator evaluator, int maxVisitedNodes) {
        super(evaluator, maxVisitedNodes);
        this.evaluator = evaluator;
    }

    @Nullable
    @Override
    public Path findPath(PathNavigationRegion region, Mob mob, Set<BlockPos> targets, float maxRange, int accuracy,
                         float searchDepthMultiplier) {
        Path path = super.findPath(region, mob, targets, maxRange, accuracy, searchDepthMultiplier);
        if (path == null)
            return null;

        List<Node> nodes = new ArrayList<>();
        IntSet jumps = new IntOpenHashSet();

        for (int i = 0; i < path.getNodeCount(); i++) {
            nodes.add(path.getNode(i));
            if (i > 0 && this.evaluator.isJump(path.getNode(i - 1), path.getNode(i)))
                jumps.add(i);
        }
        return new ToadPath(nodes, path.getTarget(), path.canReach(), jumps);
    }

    @Override
    protected float distance(Node from, Node to) {
        return super.distance(from, to) + (this.evaluator.isJump(from, to) ? JUMP_COST : 0.0F)
                + this.evaluator.getFriendlyCost(to);
    }
}