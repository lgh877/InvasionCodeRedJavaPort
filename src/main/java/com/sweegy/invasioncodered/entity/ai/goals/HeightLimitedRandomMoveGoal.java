package com.sweegy.invasioncodered.entity.ai.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class HeightLimitedRandomMoveGoal extends VexLikeRandomMoveGoal {

    private final PathfinderMob controlledMob;
    private final int maxFlightHeight;

    public HeightLimitedRandomMoveGoal(PathfinderMob mob, int maxFlightHeight) {
        super(mob);
        this.controlledMob = mob;
        this.maxFlightHeight = Math.max(1, maxFlightHeight);
    }

    protected boolean shouldLimitHeight() {
        return true;
    }

    @Override
    public void tick() {
        if (!shouldLimitHeight()) {
            super.tick();
            return;
        }

        Mob mob = this.controlledMob;
        BlockPos origin = getBlockPosition();
        Level level = mob.level();

        for (int i = 0; i < 3; i++) {
            BlockPos candidate = origin.offset(
                    mob.getRandom().nextInt(15) - 7,
                    mob.getRandom().nextInt(11) - 5,
                    mob.getRandom().nextInt(15) - 7
            );

            if (!level.hasChunkAt(candidate)) {
                continue;
            }

            int surfaceY = level.getHeight(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    candidate.getX(),
                    candidate.getZ()
            );

            if (surfaceY <= level.getMinBuildHeight()) {
                continue;
            }

            int maxY = Math.min(
                    surfaceY + maxFlightHeight - 1,
                    level.getMaxBuildHeight() - 1
            );

            if (candidate.getY() > maxY) {
                candidate = new BlockPos(
                        candidate.getX(),
                        maxY,
                        candidate.getZ()
                );
            }

            if (!level.isEmptyBlock(candidate)) {
                continue;
            }

            double x = candidate.getX() + 0.5D;
            double y = candidate.getY() + 0.5D;
            double z = candidate.getZ() + 0.5D;

            mob.getMoveControl().setWantedPosition(
                    x, y, z, 0.25D
            );

            if (mob.getTarget() == null) {
                mob.getLookControl().setLookAt(
                        x, y, z, 180.0F, 20.0F
                );
            }

            break;
        }
    }
}