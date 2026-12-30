package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import com.sweegy.invasioncodered.util.EntityUtil;
import com.sweegy.invasioncodered.util.ServerLevelRelatedUtils;
import com.sweegy.invasioncodered.util.math.RotatableHitbox;
import com.sweegy.invasioncodered.util.math.VectorHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class StoneCutterManCombat {
    private StoneCutterManCombat() {}

    static double sizeScale(StoneCutterManEntity m) { return m.getBbWidth() / (double)0.7f; }

    static boolean within(StoneCutterManEntity m, double range, boolean height) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) return false;
        double dy = t.getY() - m.getY();
        double scale = sizeScale(m);
        return Math.hypot(t.getX()-m.getX(), t.getZ()-m.getZ()) <= range * scale
                && (!height || (dy >= -1.8 * scale && dy <= 2.0 * scale));
    }

    static void look(StoneCutterManEntity m, float limit) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) return;
        double dx = t.getX()-m.getX(), dz = t.getZ()-m.getZ();
        if (dx*dx+dz*dz < 1e-8) return;
        float yaw = m.yBodyRot + Mth.clamp(Mth.wrapDegrees((float)(Math.atan2(dz, dx)*180/Math.PI)-90-m.yBodyRot), -limit, limit);
        m.setYRot(yaw); m.yBodyRot = yaw; m.setYHeadRot(yaw);
    }

    static int tick(StoneCutterManEntity m, boolean legs) {
        m.setInAction(true);
        m.getNavigation().stop();
        m.setStopLegAnim(!legs);
        return m.actionTicks++;
    }

    static Vec3 local(StoneCutterManEntity m, double side, double y, double forward) {
        Vec3 f = VectorHelper.calculateFlatViewVector(m.yBodyRot);
        Vec3 s = VectorHelper.calculateFlatViewVector(m.yBodyRot - 90);
        return new Vec3(f.x*forward+s.x*side, y, f.z*forward+s.z*side);
    }

    static void motion(StoneCutterManEntity m, double side, double y, double forward) {
        m.setDeltaMovement(local(m, side, y, forward));
        m.hasImpulse = true;
    }

    static void add(StoneCutterManEntity m, double side, double y, double forward) {
        m.setDeltaMovement(m.getDeltaMovement().add(local(m, side, y, forward)));
        m.hasImpulse = true;
    }

    static void approach(StoneCutterManEntity m, double speed, double stop) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) { motion(m,0,m.getDeltaMovement().y,0); return; }
        double dx=t.getX()-m.getX(), dz=t.getZ()-m.getZ(), d=Math.hypot(dx,dz);
        double v=Math.min(Math.max(0,d-stop*sizeScale(m)),speed);
        m.setDeltaMovement(d>1e-8 ? dx/d*v : 0,m.getDeltaMovement().y,d>1e-8 ? dz/d*v : 0);
        m.hasImpulse=true;
    }

    static boolean enemy(StoneCutterManEntity m, LivingEntity e) {
        return e!=m && e.isAlive() && !m.isAlliedTo(e) && e.canBeSeenAsEnemy();
    }

    static boolean nearGround(LivingEntity e) {
        if (e.isInWaterOrBubble()) return true;
        AABB b=e.getBoundingBox();
        AABB probe=new AABB(b.minX+1e-5,b.minY-0.300001,b.minZ+1e-5,b.maxX-1e-5,b.minY+1e-6,b.maxZ-1e-5);
        return e.level().getBlockCollisions(e,probe).iterator().hasNext();
    }

    static RotatableHitbox box(StoneCutterManEntity m, Vec3 origin, float yaw, double w, double h, double d, boolean centered, boolean verticalCentered) {
        double scale=sizeScale(m);
        w*=scale; h*=scale; d*=scale;
        Vec3 f=VectorHelper.calculateFlatViewVector(yaw);
        double offset=centered?0:d*0.5;
        return new RotatableHitbox(origin.add(f.x*offset,verticalCentered?0:h*0.5,f.z*offset),w,h,d,yaw,0,0);
    }

    static void hit(LevelAccessor world, StoneCutterManEntity m, double w, double h, double d, boolean centered, float multiplier, boolean reset, double knockback, boolean regen) {
        damage(world,m,box(m,m.position(),m.yBodyRot,w,h,d,centered,false),multiplier,reset,knockback,regen,false,false);
    }

    static void damage(LevelAccessor world, StoneCutterManEntity m, RotatableHitbox box, float multiplier, boolean reset, double knockback, boolean regen, boolean groundOnly, boolean leaves) {
        if (leaves) {
            AABB area=box.getBoundingAABB();
            //? if <1.21.1 {
            if (net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(m.level(), m))
            //?} else {
            /*if (net.neoforged.neoforge.event.EventHooks.canEntityGrief(m.level(), m))
            *///?}
                for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(area.minX),Mth.floor(area.minY),Mth.floor(area.minZ),Mth.floor(area.maxX),Mth.floor(area.maxY),Mth.floor(area.maxZ))) {
                    if (m.level().getBlockState(pos).getBlock() instanceof LeavesBlock && box.isColliding(new AABB(pos.getX(),pos.getY(),pos.getZ(),pos.getX()+1,pos.getY()+1,pos.getZ()+1))) m.level().destroyBlock(pos,true,m);
                }
        }
        boolean isHit = false;
        boolean landed=false;
        for (LivingEntity t:world.getEntitiesOfClass(LivingEntity.class,box.getBoundingAABB(), e->enemy(m,e))) {
            if (!box.isColliding(t.getBoundingBox()) || (groundOnly && !nearGround(t))) continue;
            if (reset) t.invulnerableTime=0;
            if (t.hurt(m.damageSources().mobAttack(m),(float)m.getAttributeValue(Attributes.ATTACK_DAMAGE)*m.getDamageMultiplier()*multiplier)) {
                isHit = true;
                if (knockback>0 && m.getAttribute(Attributes.ATTACK_KNOCKBACK)!=null)
                    EntityUtil.applyKnockback(m,t,m.getAttributeValue(Attributes.ATTACK_KNOCKBACK)*knockback);
                landed |= t==m.getTarget();
            }
        }
        if (isHit && (m.getActionState() == anims_attack || m.getActionState() == anims_attack2 || m.getActionState() == anims_attack3)) {
            m.selectionAttempts[anims_intro]++;
            m.selectionAttempts[anims_intro_ram]++;
            m.selectionAttempts[anims_air]++;
            m.selectionAttempts[anims_roll]++;
            m.selectionAttempts[anims_kick]++;
            m.selectionAttempts[anims_running]++;
            m.selectionAttempts[anims_dirtattack]++;
        }
        if (regen && landed) {
            m.addEffect(new MobEffectInstance(MobEffects.REGENERATION,20,5,false,false));
            m.avoidTicks=3;
        }
    }

    static void particles(StoneCutterManEntity m, ParticleOptions p, Vec3 at, int amount, double sx, double sy, double sz, double speed) {
        if (m.level() instanceof ServerLevel server)
            ServerLevelRelatedUtils.sendParticles(server,p,at.x,at.y,at.z,amount,sx,sy,sz,speed);
    }

    static void attackSound(StoneCutterManEntity m) {
        m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get());
    }

    static void dust(StoneCutterManEntity m, Vec3 origin, float yaw, int tick) {
        double scale=sizeScale(m);
        double distance=9.9*scale*(tick-17)/6.0;
        Vec3 center=origin.add(VectorHelper.calculateFlatViewVector(yaw).scale(distance));
        Vec3 side=VectorHelper.calculateFlatViewVector(yaw-90);
        for (int i=-3;i<=3;i++) {
            Vec3 pos=center.add(side.scale(i*3.7*scale/3.0));
            var result=m.level().clip(new ClipContext(pos.add(0,2.5*scale,0),pos.add(0,-2.5*scale,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,m));
            if (result.getType()==HitResult.Type.BLOCK) {
                var state=m.level().getBlockState(result.getBlockPos());
                if (!state.isAir()) particles(m,new BlockParticleOption(ParticleTypes.BLOCK,state),result.getLocation().add(0,0.05,0),4,0.15*scale,0.08*scale,0.15*scale,0.12);
            }
        }
    }

    static void ramHit(LevelAccessor world, StoneCutterManEntity m, boolean spin) {
        m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get(),1,m.getRandom().nextFloat()*1.5f+0.5f);
        damage(world,m,box(m,m.position(),m.yBodyRot,2,3,spin?2:2.5,spin,false),0.4736f,true,0,false,false,true);
        particles(m,InvasioncoderedsweegyportModParticleTypes.BLACK_SMOKE.get(),m.position().add(0,m.getEyeHeight(),0),3,m.getBbWidth()*0.5,m.getBbWidth()*0.25,m.getBbWidth()*0.5,0.01);
        if (!spin && m.onGround()) {
            // rolldirt 파티클을 위한 임시 파티클
            particles(m,ParticleTypes.POOF,m.position().add(0,0.2,0),4,0.5,0.05,0.5,0.03);
        }
    }

    static void finish(StoneCutterManEntity m) { m.setActionState(0); }

    static void startRam(StoneCutterManEntity m, boolean bounce) {
        m.setActionState(anims_ram);
        m.canBounce=bounce;
    }

    static void phase(StoneCutterManEntity m,int id) {
        int elapsed=m.ramGroupTicks;
        m.setActionState(id);
        m.canBounce=true;
        m.ramGroupTicks=elapsed;
    }

    static void next(StoneCutterManEntity m, int[] ids, int[] weights) {
        if (m.getTarget()==null || !m.getTarget().isAlive()) { finish(m); return; }
        int sum=0;
        for (int weight:weights) sum+=weight;
        int roll=m.getRandom().nextInt(sum);
        for (int i=0;i<ids.length;i++) {
            roll-=weights[i];
            if (roll<0) {
                if (ids[i]==-anims_ram) startRam(m,true);
                else m.setActionState(ids[i]);
                return;
            }
        }
    }

    static void resistance(StoneCutterManEntity m) {
        m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,80,1,false,false));
    }

    static void recovery(StoneCutterManEntity m) {
        m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,80,1,false,false));
    }
}
