package com.sweegy.invasioncodered.entity.cuccita;
//? if >=1.21.1 {


/*import net.minecraft.resources.ResourceLocation;

*///?}

import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.util.ServerLevelRelatedUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
//? if <1.21.1 {
import java.util.UUID;
//?}
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class CuccitaPounceGoal extends Goal {
    public static final double MIN_HORIZONTAL_WIDTHS = 4.0D;
    public static final double MAX_HORIZONTAL_WIDTHS = 12.0D;
    public static final double MAX_VERTICAL_WIDTHS = 10.0D;
    public static final int COOLDOWN_TICKS = 40;

    private static final int MAX_FLIGHT_TICKS = 160;
    private static final double GRAVITY = 0.08D;
    private static final double VERTICAL_DRAG = 0.98D;
    private static final double AIR_DRAG = 0.91D;
    private static final double HIT_MARGIN_WIDTHS = 0.25D;

    private final Mob mob;
    private final BooleanSupplier blocked;
    private final Consumer<Boolean> stateSetter;
    private final Consumer<Float> pitchSetter;
    private LivingEntity target;
    private Vec3 launchVelocity = Vec3.ZERO;
    private Vec3 previousPosition = Vec3.ZERO;
    private Vec3 launchOrigin = Vec3.ZERO;
    private long nextAttempt;
    private int flightTicks;
    private boolean active;

    public CuccitaPounceGoal(Mob mob, BooleanSupplier blocked,
                             Consumer<Boolean> stateSetter, Consumer<Float> pitchSetter) {
        this.mob = mob;
        this.blocked = blocked;
        this.stateSetter = stateSetter;
        this.pitchSetter = pitchSetter;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (active || mob.level().getGameTime() < nextAttempt || blocked.getAsBoolean()
                || mob.swinging || !mob.onGround() || mob.isInWaterOrBubble()
                || mob.isInLava() || mob.isPassenger() || mob.isVehicle()
                || mob.isNoGravity() || mob.hasEffect(MobEffects.LEVITATION)
                || mob.hasEffect(MobEffects.SLOW_FALLING)) return false;
        LivingEntity candidate = mob.getTarget();
        if (candidate == null || !candidate.isAlive() || !mob.canAttack(candidate)
                || mob.isAlliedTo(candidate)) return false;

        Vec3 offset = candidate.position().add(0.0D, candidate.getBbHeight() * 0.5D, 0.0D)
                .subtract(mob.position());
        double width = mob.getBbWidth();
        double distanceSqr = offset.horizontalDistanceSqr();
        double minimum = width * MIN_HORIZONTAL_WIDTHS;
        double maximum = width * MAX_HORIZONTAL_WIDTHS;
        double maxRise = width * MAX_VERTICAL_WIDTHS;
        if (distanceSqr < minimum * minimum || distanceSqr > maximum * maximum
                || Math.abs(offset.y) > maxRise || !mob.hasLineOfSight(candidate)) return false;

        BlockPos ground = mob.getOnPosLegacy();
        double firstDrag = mob.level().getBlockState(ground)
                .getFriction(mob.level(), ground, mob) * AIR_DRAG;
        double distance = Math.sqrt(distanceSqr);
        launchVelocity = solveLaunch(offset, distance, width, maxRise, firstDrag);
        if (launchVelocity == null) {
            launchVelocity = Vec3.ZERO;
            nextAttempt = mob.level().getGameTime() + 10;
            return false;
        }
        target = candidate;
        return true;
    }

    @Override
    public void start() {
        active = true;
        flightTicks = 0;
        previousPosition = mob.position();
        launchOrigin = previousPosition;
        mob.getNavigation().stop();
        stopInput();
        faceVelocity(launchVelocity);
        stateSetter.accept(true);
        updatePitch(launchVelocity);

        mob.setDeltaMovement(launchVelocity);
        mob.hasImpulse = true;
        mob.hurtMarked = true;
        ServerLevelRelatedUtils.sendParticles(
                (ServerLevel) mob.level(),
                InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(),
                mob.getX(), mob.getY() + 0.2, mob.getZ(),
                20, 0,0, 0, 1);
    }

    @Override
    public boolean canContinueToUse() {
        return active && !blocked.getAsBoolean() && mob.isAlive();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    protected void playSound(Mob mob){

    }

    @Override
    public void tick() {
        if (!active) return;
        stopInput();
        faceVelocity(mob.getDeltaMovement());
        double width = mob.getBbWidth();
        playSound(mob);
        ((ServerLevel) mob.level()).sendParticles(
                InvasioncoderedsweegyportModParticleTypes.BLACK_SMOKE.get(),
                mob.getX(),
                mob.getEyeY(),
                mob.getZ(),
                1,
                width * 0.5D,
                width * 0.25D,
                width * 0.5D,
                0.01D
        );
    }

    void limitTravel() {
        if (!active) return;
        Vec3 offset = mob.position().subtract(launchOrigin);
        Vec3 velocity = mob.getDeltaMovement();
        double maxHorizontal = mob.getBbWidth() * MAX_HORIZONTAL_WIDTHS;
        double remaining = Math.max(0.0D, maxHorizontal - offset.horizontalDistance());
        double horizontalSpeed = velocity.horizontalDistance();
        double factor = horizontalSpeed > remaining ? remaining / horizontalSpeed : 1.0D;
        double maxY = launchOrigin.y + mob.getBbWidth() * MAX_VERTICAL_WIDTHS;
        double vy = velocity.y > 0.0D ? Math.min(velocity.y, Math.max(0.0D, maxY - mob.getY())) : velocity.y;
        if (factor != 1.0D || vy != velocity.y) {
            mob.setDeltaMovement(velocity.x * factor, vy, velocity.z * factor);
        }
    }

    public void afterMovement() {
        if (!active) return;
        if (blocked.getAsBoolean() || !mob.isAlive() || mob.isInWaterOrBubble()
                || mob.isInLava() || mob.isPassenger() || mob.isVehicle()) {
            stop();
            return;
        }
        Vec3 current = mob.position();
        flightTicks++;
        double margin = mob.getBbWidth() * HIT_MARGIN_WIDTHS;
        AABB area = mob.getBoundingBox().expandTowards(previousPosition.subtract(current)).inflate(margin);
        float damage = (float) (mob.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5D);
        for (LivingEntity victim : mob.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != mob && entity.isAlive() && mob.canAttack(entity)
                        && !mob.isAlliedTo(entity))) {
            if (!sweptContact(previousPosition, current, victim) || !mob.hasLineOfSight(victim)) continue;
            victim.invulnerableTime = 0;
            if (victim.hurt(mob.damageSources().mobAttack(mob), damage)) {
                mob.swing(InteractionHand.MAIN_HAND);
            }
        }
        previousPosition = current;
        if (mob.onGround() || flightTicks >= MAX_FLIGHT_TICKS) {
            stop();
            return;
        }
        updatePitch(mob.getDeltaMovement());
    }

    @Override
    public void stop() {
        if (active) {
            nextAttempt = mob.level().getGameTime() + COOLDOWN_TICKS;
            active = false;
            stateSetter.accept(false);
            pitchSetter.accept(0.0F);
        }
        target = null;
        launchVelocity = Vec3.ZERO;
        previousPosition = Vec3.ZERO;
    }

    private void stopInput() {
        mob.setSpeed(0.0F);
        mob.setXxa(0.0F);
        mob.setYya(0.0F);
        mob.setZza(0.0F);
        mob.setJumping(false);
    }

    private void faceVelocity(Vec3 velocity) {
        if (velocity.horizontalDistanceSqr() < 1.0E-6D) return;
        float yaw = (float) (Mth.atan2(-velocity.x, velocity.z) * (180.0D / Math.PI));
        mob.setYRot(yaw);
        mob.setYHeadRot(yaw);
        mob.yBodyRot = yaw;
    }

    private void updatePitch(Vec3 velocity) {
        if (velocity.lengthSqr() < 1.0E-8D) return;
        float pitch = (float) (Mth.atan2(velocity.y, velocity.horizontalDistance()) * (180.0D / Math.PI));
        pitchSetter.accept(Mth.clamp(pitch, -90.0F, 90.0F));
    }

    private boolean sweptContact(Vec3 from, Vec3 to, LivingEntity victim) {
        double margin = mob.getBbWidth() * HIT_MARGIN_WIDTHS;
        double halfWidth = mob.getBbWidth() * 0.5D + margin;
        AABB box = victim.getBoundingBox();
        AABB contact = new AABB(box.minX - halfWidth, box.minY - mob.getBbHeight() - margin,
                box.minZ - halfWidth, box.maxX + halfWidth, box.maxY + margin, box.maxZ + halfWidth);
        return contact.contains(from) || contact.contains(to) || contact.clip(from, to).isPresent();
    }

    private static Vec3 solveLaunch(Vec3 offset, double distance, double width,
                                    double maxRise, double firstDrag) {
        double desiredApex = Math.min(maxRise,
                Math.max(width * 1.5D + distance * 0.15D, offset.y + width * 0.5D));
        if (desiredApex <= 0.0D || desiredApex + 1.0E-6D < offset.y) return null;
        double lo = 0.0D;
        double hi = Math.sqrt(2.0D * GRAVITY * desiredApex) + 0.8D;
        for (int i = 0; i < 18; i++) {
            double mid = (lo + hi) * 0.5D;
            if (apex(mid) <= desiredApex) lo = mid;
            else hi = mid;
        }
        double vy = lo;

        double landingY = offset.y;
        double y = 0.0D;
        double stepY = vy;
        double horizontalSum = 0.0D;
        double stepX = 1.0D;
        for (int i = 0; i < MAX_FLIGHT_TICKS; i++) {
            double nextY = y + stepY;
            if (stepY < 0.0D && y >= landingY && nextY <= landingY) {
                double fraction = (y - landingY) / -stepY;
                horizontalSum += stepX * Mth.clamp(fraction, 0.0D, 1.0D);
                if (horizontalSum < 1.0E-6D) return null;
                double horizontalSpeed = distance / horizontalSum;
                return new Vec3(offset.x / distance * horizontalSpeed, vy,
                        offset.z / distance * horizontalSpeed);
            }
            y = nextY;
            horizontalSum += stepX;
            stepY = (stepY - GRAVITY) * VERTICAL_DRAG;
            stepX *= i == 0 ? firstDrag : AIR_DRAG;
        }
        return null;
    }

    private static double apex(double vy) {
        double y = 0.0D;
        for (int i = 0; i < MAX_FLIGHT_TICKS && vy > 0.0D; i++) {
            y += vy;
            vy = (vy - GRAVITY) * VERTICAL_DRAG;
        }
        return y;
    }
}
