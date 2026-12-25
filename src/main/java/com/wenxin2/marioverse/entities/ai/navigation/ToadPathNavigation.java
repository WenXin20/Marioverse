package com.wenxin2.marioverse.entities.ai.navigation;

import com.wenxin2.marioverse.entities.ai.controls.ToadMoveControl;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;

public class ToadPathNavigation extends GroundPathNavigation {
    private static final double TAKEOFF_DISTANCE = 0.75;
    private static final double LANDING_DISTANCE = 1.0;

    public ToadPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        ToadNodeEvaluator evaluator = new ToadNodeEvaluator();

        this.nodeEvaluator = evaluator;
        this.nodeEvaluator.setCanPassDoors(true);
        return new ToadPathFinder(evaluator, maxVisitedNodes);
    }

    @Override
    public void tick() {
        if (this.path instanceof ToadPath toadPath && !toadPath.isDone() && toadPath.isJump(toadPath.getNextNodeIndex())
                && this.mob.onGround() && this.mob.getMoveControl() instanceof ToadMoveControl moveControl && !moveControl.isJumping())
            this.followJump(toadPath, moveControl);
        super.tick();
    }

    private void followJump(ToadPath path, ToadMoveControl moveControl) {
        Vec3 takeoff = path.getEntityPosAtNode(this.mob, path.getNextNodeIndex() - 1);
        Vec3 landing = path.getNextEntityPos(this.mob);
        landing = new Vec3(landing.x, this.getGroundY(landing), landing.z);

        if (this.isNear(landing, LANDING_DISTANCE))
            return;
        if (!this.isNear(takeoff, TAKEOFF_DISTANCE) || !moveControl.jumpTo(takeoff, landing))
            this.stop();
    }

    private boolean isNear(Vec3 pos, double distance) {
        Vec3 offset = pos.subtract(this.mob.position());
        return offset.horizontalDistance() <= distance && Math.abs(offset.y) < 1.0;
    }
}