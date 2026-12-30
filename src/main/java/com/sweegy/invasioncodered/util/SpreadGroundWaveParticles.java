package com.sweegy.invasioncodered.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class SpreadGroundWaveParticles extends GroundWaveParticles {
    private interface Velocity { Vec3 get(Entity entity); }
    private Velocity generator = entity -> new Vec3(0,0.12,0);

    public static CompoundTag spreadEvent(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance, Vec3 baseSpreadDirection, double randomScale, double minVelocity, double maxVelocity) {
        return spreadEvent(origin,yaw,length,width,maxGroundSearchHeight,duration,start,minRotation,maxRotation,branchChance,baseSpreadDirection,randomScale,minVelocity,maxVelocity,DEFAULT_SPACING);
    }

    public static CompoundTag spreadEvent(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance, Vec3 baseSpreadDirection, double randomScale, double minVelocity, double maxVelocity, double spacing) {
        return spreadEvent(origin,yaw,length,width,maxGroundSearchHeight,duration,start,minRotation,maxRotation,branchChance,baseSpreadDirection,randomScale,minVelocity,maxVelocity,spacing,DEFAULT_PATH_THICKNESS);
    }

    public static CompoundTag spreadEvent(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance, Vec3 baseSpreadDirection, double randomScale, double minVelocity, double maxVelocity, double spacing, double pathThickness) {
        if (!(randomScale >= 0 && Double.isFinite(randomScale) && minVelocity >= 0 && maxVelocity >= minVelocity && Double.isFinite(maxVelocity))) throw new IllegalArgumentException("Invalid spread");
        CompoundTag tag = event(origin,yaw,length,width,maxGroundSearchHeight,duration,start,minRotation,maxRotation,branchChance,spacing,pathThickness);
        tag.putDouble("spreadX",baseSpreadDirection.x);
        tag.putDouble("spreadY",baseSpreadDirection.y);
        tag.putDouble("spreadZ",baseSpreadDirection.z);
        tag.putDouble("randomScale",randomScale);
        tag.putDouble("minVelocity",minVelocity);
        tag.putDouble("maxVelocity",maxVelocity);
        return tag;
    }

    @Override
    protected void onEvent(CompoundTag event) {
        if (!event.contains("randomScale")) {
            Vec3 fixed = new Vec3(0,0.12,0);
            generator = entity -> fixed;
            return;
        }
        Vec3 direction = new Vec3(event.getDouble("spreadX"),event.getDouble("spreadY"),event.getDouble("spreadZ")).normalize();
        double spread = event.getDouble("randomScale"), min = event.getDouble("minVelocity"), max = event.getDouble("maxVelocity");
        if (spread == 0) {
            if (min == max) {
                Vec3 fixed = direction.scale(min);
                generator = entity -> fixed;
            } else generator = entity -> direction.scale(min+entity.level().getRandom().nextDouble()*(max-min));
        } else if (min == max) {
            generator = entity -> randomDirection(entity,direction,spread).scale(min);
        } else generator = entity -> randomDirection(entity,direction,spread).scale(min+entity.level().getRandom().nextDouble()*(max-min));
    }

    private static Vec3 randomDirection(Entity entity, Vec3 direction, double spread) {
        RandomSource random = entity.level().getRandom();
        return direction.add((random.nextDouble()*2-1)*spread,(random.nextDouble()*2-1)*spread,(random.nextDouble()*2-1)*spread).normalize();
    }

    @Override
    protected Vec3 velocity(Entity entity) { return generator.get(entity); }
}
