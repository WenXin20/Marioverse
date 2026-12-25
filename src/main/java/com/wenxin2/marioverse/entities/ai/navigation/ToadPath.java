package com.wenxin2.marioverse.entities.ai.navigation;

import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

public class ToadPath extends Path {
    private final IntSet jumps;

    public ToadPath(List<Node> nodes, BlockPos target, boolean reached, IntSet jumps) {
        super(nodes, target, reached);
        this.jumps = jumps;
    }

    public boolean isJump(int index) {
        return this.jumps.contains(index);
    }

    public boolean hasJumps() {
        return !this.jumps.isEmpty();
    }
}