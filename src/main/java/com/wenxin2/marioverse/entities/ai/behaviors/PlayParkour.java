package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.ai.navigation.ToadPath;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PlayParkour extends Behavior<Villager> {
    private static final int MIN_COOLDOWN = 200;
    private static final int MAX_COOLDOWN = 600;
    private static final int ATTEMPTS = 3;
    private static final int RANGE = 10;
    private static final int MAX_HEIGHT = 6;
    private static final int MAX_DEPTH = 3;
    private static final float SPEED = 0.65F;
    @Nullable private BlockPos spot;
    private long nextStartTime;

    public PlayParkour() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime || !toad.onGround()
                || toad.isGrieving() || toad.isTrading() || toad.isSleeping() || toad.isPassenger())
            return false;

        int cooldown = toad.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);
        this.nextStartTime = world.getGameTime() + (toad.isBaby() ? cooldown / 2 : cooldown);
        this.spot = PlayParkour.findSpot(world, toad);
        return this.spot != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.spot, SPEED, 0));

        if (villager instanceof ToadEntity toad)
            toad.showEmotion(ToadEmotion.HAPPY, 100);
    }

    @Nullable
    private static BlockPos findSpot(ServerLevel world, ToadEntity toad) {
        RandomSource random = toad.getRandom();

        for (int i = 0; i < ATTEMPTS; i++) {
            BlockPos column = toad.blockPosition().offset(random.nextIntBetweenInclusive(-RANGE, RANGE), 0,
                    random.nextIntBetweenInclusive(-RANGE, RANGE));
            BlockPos ground = PlayParkour.findGround(world, column);

            if (ground != null && toad.getNavigation().createPath(ground, 0) instanceof ToadPath path
                    && path.canReach() && path.hasJumps())
                return ground;
        }
        return null;
    }

    @Nullable
    private static BlockPos findGround(ServerLevel world, BlockPos column) {
        for (int offset = MAX_HEIGHT; offset >= -MAX_DEPTH; offset--) {
            BlockPos pos = column.above(offset);
            BlockState ground = world.getBlockState(pos.below());

            if (ground.isFaceSturdy(world, pos.below(), Direction.UP) && !(ground.getBlock() instanceof FarmBlock)
                    && world.getBlockState(pos).isAir() && world.getBlockState(pos.above()).isAir())
                return pos;
        }
        return null;
    }
}