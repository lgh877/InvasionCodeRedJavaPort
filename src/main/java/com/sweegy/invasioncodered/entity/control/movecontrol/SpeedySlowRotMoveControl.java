package com.sweegy.invasioncodered.entity.control.movecontrol;


import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SpeedySlowRotMoveControl extends MoveControl {
    public float rotationLimit = 90;

    private static final double MIN_SPEED_SQR = 0.0144D;
    private static final double FORWARD_MARGIN = 0.15D;
    private static final int MAX_NODE_CHECKS = 24;

    public SpeedySlowRotMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation == Operation.MOVE_TO) {
            Path path = this.mob.getNavigation().getPath();

            if (path != null && !path.isDone()
                    && isCurrentPathTarget(path)) {

                int initialIndex = path.getNextNodeIndex();

                Vec3 velocity = this.mob.getDeltaMovement();
                double vx = velocity.x;
                double vz = velocity.z;
                double speedSq = vx * vx + vz * vz;

                if (speedSq >= MIN_SPEED_SQR) {
                    skipNodesAlongVelocity(
                            path, vx, vz, Math.sqrt(speedSq)
                    );
                    skipCloserNodes(path);
                }

                if (path.getNextNodeIndex() != initialIndex) {
                    if (path.isDone()) {
                        this.operation = Operation.WAIT;
                    } else {
                        Vec3 next = path.getNextEntityPos(this.mob);

                        setWantedPosition(
                                next.x, next.y, next.z,
                                this.speedModifier
                        );
                    }
                }
            }
        }

        super.tick();
    }

    private boolean isCurrentPathTarget(Path path) {
        Vec3 current = path.getNextEntityPos(this.mob);

        return Math.abs(this.wantedX - current.x) < 0.01D
                && Math.abs(this.wantedZ - current.z) < 0.01D;
    }

    private void skipNodesAlongVelocity(
            Path path, double vx, double vz, double speed
    ) {
        double dirX = vx / speed;
        double dirZ = vz / speed;

        double sideTolerance = Math.min(
                0.75D, Math.max(0.35D, speed * 0.15D)
        );

        int checks = 0;

        while (!path.isDone() && checks++ < MAX_NODE_CHECKS) {
            int index = path.getNextNodeIndex();
            Vec3 node = path.getEntityPosAtNode(this.mob, index);

            double dx = node.x - this.mob.getX();
            double dz = node.z - this.mob.getZ();

            double forward = dx * dirX + dz * dirZ;
            double sideways = Math.abs(dx * dirZ - dz * dirX);

            if (sideways > sideTolerance
                    || forward > speed + FORWARD_MARGIN
                    || forward < -Math.max(speed * 2.0D, 1.0D)) {
                break;
            }

            int nextIndex = index + 1;

            if (nextIndex >= path.getNodeCount()) {
                if (forward <= 0.0D) {
                    path.advance();
                }
                break;
            }

            Vec3 next = path.getEntityPosAtNode(
                    this.mob, nextIndex
            );

            if (!isClearTo(next)) {
                break;
            }

            path.advance();
        }
    }

    private void skipCloserNodes(Path path) {
        while (!path.isDone()
                && path.getNextNodeIndex() + 4 < path.getNodeCount()) {

            int nextIndex = path.getNextNodeIndex() + 3;

            Vec3 current = path.getEntityPosAtNode(
                    this.mob, path.getNextNodeIndex()
            );
            Vec3 candidate = path.getEntityPosAtNode(
                    this.mob, nextIndex
            );

            double currentDx = current.x - this.mob.getX();
            double currentDz = current.z - this.mob.getZ();
            double nextDx = candidate.x - this.mob.getX();
            double nextDz = candidate.z - this.mob.getZ();

            double currentDistSq =
                    currentDx * currentDx + currentDz * currentDz;

            double nextDistSq =
                    nextDx * nextDx + nextDz * nextDz;

            if (nextDistSq >= currentDistSq
                    || !isClearTo(candidate)) {
                break;
            }

            path.setNextNodeIndex(nextIndex);
        }
    }

    private boolean isClearTo(Vec3 target) {
        double halfHeight = this.mob.getBbHeight() * 0.5D;

        Vec3 from = this.mob.position().add(
                0.0D, halfHeight, 0.0D
        );
        Vec3 to = target.add(
                0.0D, halfHeight, 0.0D
        );

        return this.mob.level().clip(
                new ClipContext(
                        from,
                        to,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        this.mob
                )
        ).getType() == HitResult.Type.MISS;
    }

    @Override
    protected float rotlerp(
            float p_24992_, float p_24993_, float p_24994_
    ) {
        return super.rotlerp(
                p_24992_, p_24993_, rotationLimit
        );
    }
}
