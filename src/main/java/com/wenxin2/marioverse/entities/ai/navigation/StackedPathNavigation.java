package com.wenxin2.marioverse.entities.ai.navigation;

import com.wenxin2.marioverse.entities.ai.PassengerStackCollision;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.jetbrains.annotations.NotNull;

public class StackedPathNavigation extends GroundPathNavigation {
    public StackedPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @NotNull
    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new WalkNodeEvaluator() {
            @Override
            public void prepare(PathNavigationRegion region, Mob mob) {
                super.prepare(region, mob);
                this.entityHeight = Mth.floor(PassengerStackCollision.getStackHeight(mob) + 1.0F);
            }
        };
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }
}