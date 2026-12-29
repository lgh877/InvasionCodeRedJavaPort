package com.sweegy.invasioncodered.entity.cuccita;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
//? if <1.21.1 {
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
//?}
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
//? if <1.21.1 {
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {

/*import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

*///?}

//? if <1.21.1 {
@Mod.EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
//?} else {

/*@EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID)

*///?}
public final class CuccitaProjectileDeflection {

    private static final double REFLECTION_SPEED_SCALE = 0.66D;
    private static final double MIN_VECTOR_SQR = 0.00001d;
    private static final double HIT_MARGIN = 0.30D;
    private static final double EXIT_MARGIN = 0.05D;
    private static final double GROUND_CHECK_DISTANCE = 1.25D;
    private static final double MIN_GROUND_RISE = 0.30D;
    private static final double EARLY_FLIGHT_TICKS = 2.0D;

    private CuccitaProjectileDeflection() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (projectile.level().isClientSide()
                || !(event.getRayTraceResult() instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof CuccitaEntity) && !(target instanceof CuccitaTamedEntity)) return;

        if (tryDeflect((Mob) target, projectile)) {

            event.setCanceled(true);
        }
    }

    static boolean tryDeflect(Mob mob, Projectile projectile) {
        return tryDeflectInternal(mob, projectile);
    }

    static boolean tryDeflect(Mob mob, Projectile projectile, Vec3 hitPosition) {
        return tryDeflectInternal(mob, projectile);
    }

    private static boolean tryDeflectInternal(Mob mob, Projectile projectile) {
        if (mob.level().isClientSide() || !mob.isAlive() || mob.swinging
                || projectile.isRemoved()) return false;
        if (!(mob instanceof CuccitaEntity) && !(mob instanceof CuccitaTamedEntity)) return false;

        if (projectile.getOwner() == mob) return true;

        Vec3 incoming = projectile.getDeltaMovement();
        if (incoming.lengthSqr() < MIN_VECTOR_SQR) return false;

        Vec3 start = projectile.position();
        double speed = incoming.length();
        Vec3 direction = incoming.scale(1.0D / speed);
        AABB box = mob.getBoundingBox();
        AABB expanded = box.inflate(HIT_MARGIN);
        Vec3 contact = expanded.contains(start) ? start
                : expanded.clip(start, start.add(incoming)).orElse(start);

        Vec3 normal = sphereNormal(box, start, direction, contact);
        double speedScale = REFLECTION_SPEED_SCALE;
        if (!Double.isFinite(speedScale) || speedScale <= 0.0D) {
            speedScale = 1.0D;
        }
        double reflectedSpeed = speed * speedScale;
        Vec3 outgoing = reflect(incoming, normal).scale(speedScale);

        double backoff = Math.min(EXIT_MARGIN, start.distanceTo(contact));
        Vec3 launch = contact.subtract(direction.scale(backoff));
        if (!projectile.level().noCollision(projectile,
                projectile.getBoundingBox().move(launch.subtract(start)))
                || clipBlocks(projectile, start, launch).getType() != HitResult.Type.MISS) {
            launch = start;
        }

        boolean groundAdjusted = needsGroundCorrection(projectile, launch, outgoing);
        if (groundAdjusted) {
            outgoing = raiseDirection(outgoing, normal, direction, reflectedSpeed);
        }

        projectile.setOwner(mob);
        projectile.setDeltaMovement(outgoing);

        //? if <1.21.1 {
        if (projectile instanceof AbstractHurtingProjectile fireball) {
            Vec3 acceleration = new Vec3(fireball.xPower, fireball.yPower, fireball.zPower);
            Vec3 reflectedAcceleration = groundAdjusted
                    ? outgoing.scale(acceleration.length() / reflectedSpeed)
                    : reflect(acceleration, normal);
            fireball.xPower = reflectedAcceleration.x;
            fireball.yPower = reflectedAcceleration.y;
            fireball.zPower = reflectedAcceleration.z;
        }
        //?}

        projectile.setPos(launch.x, launch.y, launch.z);

        float yaw = (float) (Mth.atan2(outgoing.x, outgoing.z) * (180.0D / Math.PI));
        float pitch = (float) (Mth.atan2(outgoing.y, outgoing.horizontalDistance()) * (180.0D / Math.PI));
        projectile.setYRot(yaw);
        projectile.setXRot(pitch);
        projectile.yRotO = yaw;
        projectile.xRotO = pitch;
        projectile.hasImpulse = true;
        projectile.hurtMarked = true;

        if (mob instanceof CuccitaEntity wild) {
            wild.beginDeflection();
        } else if (mob instanceof CuccitaTamedEntity tamed) {
            tamed.beginDeflection();
        }
        return true;
    }

    private static Vec3 sphereNormal(AABB box, Vec3 start, Vec3 direction, Vec3 contact) {
        Vec3 center = box.getCenter();
        double radius = Math.max(box.getXsize(), Math.max(box.getYsize(), box.getZsize())) * 0.5D;
        Vec3 relative = start.subtract(center);
        double b = relative.dot(direction);
        double c = relative.lengthSqr() - radius * radius;
        double discriminant = b * b - c;
        if (discriminant >= 0.0D) {
            double entry = -b - Math.sqrt(discriminant);
            Vec3 radial = relative.add(direction.scale(entry));
            if (radial.lengthSqr() > MIN_VECTOR_SQR && entry >= -radius * 2.0D) {
                Vec3 normal = radial.normalize();
                if (normal.dot(direction) <= 0.0D) return normal;
            }
        }
        Vec3 radial = contact.subtract(center);
        if (radial.lengthSqr() > MIN_VECTOR_SQR) {
            Vec3 normal = radial.normalize();
            if (normal.dot(direction) < 0.0D) return normal;

            Vec3 tangentNormal = radial.subtract(direction.scale(radial.dot(direction)));
            if (tangentNormal.lengthSqr() > MIN_VECTOR_SQR) return tangentNormal.normalize();
        }
        return direction.reverse();
    }

    private static BlockHitResult clipBlocks(Projectile projectile, Vec3 from, Vec3 to) {
        return projectile.level().clip(new ClipContext(from, to,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
    }

    private static boolean needsGroundCorrection(Projectile projectile, Vec3 launch, Vec3 outgoing) {
        double speed = outgoing.length();
        if (outgoing.y >= speed * MIN_GROUND_RISE) return false;
        BlockHitResult below = clipBlocks(projectile, launch,
                launch.add(0.0D, -GROUND_CHECK_DISTANCE, 0.0D));
        if (below.getType() == HitResult.Type.BLOCK && below.getDirection() == Direction.UP) return true;

        Vec3 predicted = launch.add(outgoing.scale(EARLY_FLIGHT_TICKS))
                .add(0.0D, projectile.isNoGravity() ? 0.0D : -0.10D, 0.0D);
        BlockHitResult ahead = clipBlocks(projectile, launch, predicted);
        return ahead.getType() == HitResult.Type.BLOCK && ahead.getDirection() == Direction.UP;
    }

    private static Vec3 raiseDirection(Vec3 outgoing, Vec3 normal, Vec3 incomingDirection, double speed) {
        Vec3 horizontal = new Vec3(outgoing.x, 0.0D, outgoing.z);
        if (horizontal.lengthSqr() < MIN_VECTOR_SQR) {
            horizontal = new Vec3(normal.x, 0.0D, normal.z);
        }
        if (horizontal.lengthSqr() < MIN_VECTOR_SQR) {
            horizontal = new Vec3(-incomingDirection.x, 0.0D, -incomingDirection.z);
        }
        if (horizontal.lengthSqr() < MIN_VECTOR_SQR) {
            horizontal = new Vec3(1.0D, 0.0D, 0.0D);
        }

        double horizontalSpeed = speed * Math.sqrt(1.0D - MIN_GROUND_RISE * MIN_GROUND_RISE);
        return horizontal.normalize().scale(horizontalSpeed).add(0.0D, speed * MIN_GROUND_RISE, 0.0D);
    }

    private static Vec3 reflect(Vec3 vector, Vec3 normal) {
        return vector.subtract(normal.scale(2.0D * vector.dot(normal)));
    }
}
