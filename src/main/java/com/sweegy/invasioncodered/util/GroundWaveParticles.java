package com.sweegy.invasioncodered.util;

import com.sweegy.invasioncodered.util.math.VectorHelper;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GroundWaveParticles {
    public static final double DEFAULT_SPACING = 0.1;
    public static final double DEFAULT_PATH_THICKNESS = 0.0;
    private CompoundTag lastEvent;
    private List<Sample> samples = List.of();
    private int age, duration, cursor;
    private double groundSearch;
    private static final int MAX_BRANCHES = 16;

    private record Sample(Vec3 position, double progress) {}

    public static CompoundTag event(Vec3 origin, float yaw, double length, double width, double groundSearch, int duration, long start) {
        return event(origin,yaw,length,width,groundSearch,duration,start,5,20,0.25);
    }

    public static CompoundTag event(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance) {
        return event(origin,yaw,length,width,maxGroundSearchHeight,duration,start,minRotation,maxRotation,branchChance,DEFAULT_SPACING);
    }

    public static CompoundTag event(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance, double spacing) {
        return event(origin,yaw,length,width,maxGroundSearchHeight,duration,start,minRotation,maxRotation,branchChance,spacing,DEFAULT_PATH_THICKNESS);
    }

    public static CompoundTag event(Vec3 origin, float yaw, double length, double width, double maxGroundSearchHeight, int duration, long start, double minRotation, double maxRotation, double branchChance, double spacing, double pathThickness) {
        if (!(pathThickness >= 0 && pathThickness <= 128 && Math.ceil(pathThickness/(2*spacing)) <= 64)) throw new IllegalArgumentException("Invalid path thickness");
        if (!(spacing >= 0.01 && Double.isFinite(spacing))) throw new IllegalArgumentException("Invalid particle spacing");
        CompoundTag tag = new CompoundTag();
        tag.putDouble("x",origin.x);
        tag.putDouble("y",origin.y);
        tag.putDouble("z",origin.z);
        tag.putFloat("yaw",yaw);
        tag.putDouble("length",length);
        tag.putDouble("width",width);
        tag.putDouble("groundSearch",maxGroundSearchHeight);
        tag.putDouble("minRotation",minRotation);
        tag.putDouble("maxRotation",maxRotation);
        tag.putDouble("branchChance",branchChance);
        tag.putDouble("spacing",spacing);
        tag.putDouble("pathThickness",pathThickness);
        tag.putInt("duration",duration);
        tag.putLong("start",start);
        return tag;
    }

    public void tick(Entity entity, CompoundTag event) {
        if (!entity.level().isClientSide()) return;
        if (event != lastEvent) {
            lastEvent = event;
            samples = List.of();
            cursor = age = 0;
            if (!event.contains("start")) return;
            duration = event.getInt("duration");
            long delay = entity.level().getGameTime()-event.getLong("start");
            if (duration < 1 || delay > duration+3L) return;
            double length = event.getDouble("length"), width = event.getDouble("width");
            groundSearch = event.getDouble("groundSearch");
            double spacing = event.contains("spacing") ? event.getDouble("spacing") : DEFAULT_SPACING;
            if (!(spacing >= 0.01 && Double.isFinite(spacing))) return;
            double pathThickness = event.contains("pathThickness") ? event.getDouble("pathThickness") : DEFAULT_PATH_THICKNESS;
            if (!(pathThickness >= 0 && pathThickness <= 128 && Math.ceil(pathThickness/(2*spacing)) <= 64)) return;
            if (!(length > 0 && length <= 128 && width > 0 && width <= 128 && groundSearch > 0 && groundSearch <= 64)) return;
            Vec3 origin = new Vec3(event.getDouble("x"),event.getDouble("y"),event.getDouble("z"));
            Vec3 forward = VectorHelper.calculateFlatViewVector(event.getFloat("yaw"));
            Vec3 side = VectorHelper.calculateFlatViewVector(event.getFloat("yaw")-90);
            List<Sample> path = new ArrayList<>();
            double minRotation = event.contains("minRotation") ? event.getDouble("minRotation") : 5;
            double maxRotation = event.contains("maxRotation") ? event.getDouble("maxRotation") : 20;
            double branchChance = event.contains("branchChance") ? event.getDouble("branchChance") : 0.25;
            if (!(minRotation >= 0 && maxRotation >= minRotation && maxRotation <= 80 && branchChance >= 0 && branchChance <= 1)) return;
            java.util.Random random = new java.util.Random(event.getLong("start") ^ entity.getId());
            List<double[]> knots = new ArrayList<>();
            knots.add(new double[]{0,0});
            double lateral = 0, heading = 0;
            int segments = Math.max(1,(int)Math.ceil(length/1.5)), branches = 0;
            for (int i=1;i<=segments;i++) {
                double from = (i-1)/(double)segments, to = i/(double)segments;
                double turn = minRotation == maxRotation ? minRotation : minRotation + random.nextDouble()*(maxRotation-minRotation);
                heading = Math.max(-80,Math.min(80,heading+(random.nextBoolean()?turn:-turn)));
                lateral = Math.max(-0.5,Math.min(0.5,lateral+Math.tan(Math.toRadians(heading))*length/segments/width));
                knots.add(new double[]{to,lateral});
                if (i < segments && branches < MAX_BRANCHES && branchChance > 0 && random.nextDouble() < branchChance) {
                    double end = Math.min(1,to+0.25);
                    double offset = (random.nextBoolean()?1:-1)*Math.tan(Math.toRadians(Math.max(15,turn)))*(end-to)*length/width;
                    double edge = Math.max(-0.5,Math.min(0.5,lateral+offset));
                    sample(path,origin,forward,side,length,width,spacing,pathThickness,new double[][]{{to,lateral},{end,edge}});
                    branches++;
                }
            }
            sample(path,origin,forward,side,length,width,spacing,pathThickness,knots.toArray(new double[0][]));
            onEvent(event);
            path.sort(Comparator.comparingDouble(Sample::progress));
            samples = path;
        }
        if (cursor >= samples.size()) return;
        double progress = duration == 1 ? 1 : Math.min(1,age/(double)(duration-1));
        while (cursor < samples.size() && samples.get(cursor).progress() <= progress+1e-9) {
            Vec3 pos = samples.get(cursor++).position();
            var hit = entity.level().clip(new ClipContext(pos.add(0,groundSearch,0),pos.add(0,-groundSearch,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
            if (hit.getType() != HitResult.Type.BLOCK) continue;
            var state = entity.level().getBlockState(hit.getBlockPos());
            if (state.isAir()) continue;
            Vec3 at = hit.getLocation();
            Vec3 velocity = velocity(entity);
            entity.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK,state),at.x,at.y+0.05,at.z,velocity.x,velocity.y,velocity.z);
        }
        age++;
        if (cursor >= samples.size()) samples = List.of();
    }

    protected void onEvent(CompoundTag event) {}

    protected Vec3 velocity(Entity entity) { return new Vec3(0,0.12,0); }

    private static void sample(List<Sample> out, Vec3 origin, Vec3 forward, Vec3 side, double length, double width, double spacing, double pathThickness, double[][] knots) {
        double traversed = 0, next = 0;
        for (int i=1;i<knots.length;i++) {
            double[] a = knots[i-1], b = knots[i];
            Vec3 start = origin.add(forward.scale(a[0]*length)).add(side.scale(a[1]*width));
            Vec3 end = origin.add(forward.scale(b[0]*length)).add(side.scale(b[1]*width));
            double segment = start.distanceTo(end);
            if (segment <= 1e-9) continue;
            Vec3 normal = pathThickness == 0 ? Vec3.ZERO : new Vec3(-(end.z-start.z)/segment,0,(end.x-start.x)/segment);
            int halfRows = (int)Math.ceil(pathThickness/(2*spacing));
            while (next <= traversed+segment+1e-9) {
                double fraction = Math.max(0,Math.min(1,(next-traversed)/segment));
                sampleRow(out,start.lerp(end,fraction),a[0]+(b[0]-a[0])*fraction,normal,pathThickness,halfRows);
                next += spacing;
            }
            traversed += segment;
            if (i == knots.length-1 && next-spacing < traversed-1e-9) sampleRow(out,end,b[0],normal,pathThickness,halfRows);
        }
    }
    private static void sampleRow(List<Sample> out, Vec3 center, double progress, Vec3 normal, double thickness, int halfRows) {
        out.add(new Sample(center,progress));
        if (halfRows == 0) return;
        double step = thickness/(2*halfRows);
        for (int i=1;i<=halfRows;i++) {
            Vec3 offset = normal.scale(i*step);
            out.add(new Sample(center.add(offset),progress));
            out.add(new Sample(center.subtract(offset),progress));
        }
    }
}
