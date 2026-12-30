package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import com.sweegy.invasioncodered.util.EntityUtil;
import com.sweegy.invasioncodered.util.ServerLevelRelatedUtils;
import com.sweegy.invasioncodered.util.math.RotatableHitbox;
import com.sweegy.invasioncodered.util.math.VectorHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Combat v4: actionTicks is a server tick counter, shared across ram phases. */
public final class StoneCutterManCombatV4 {
    private StoneCutterManCombatV4() {}

    static boolean within(StoneCutterManEntity m, double range, boolean height) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) return false;
        double dy = t.getY() - m.getY();
        return Math.hypot(t.getX()-m.getX(), t.getZ()-m.getZ()) <= range
                && (!height || (dy >= -1.8 && dy <= 2.0));
    }

    private static void look(StoneCutterManEntity m, float limit) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) return;
        double dx = t.getX()-m.getX(), dz = t.getZ()-m.getZ();
        if (dx*dx+dz*dz < 1e-8) return;
        float yaw = m.yBodyRot + Mth.clamp(Mth.wrapDegrees((float)(Math.atan2(dz, dx)*180/Math.PI)-90-m.yBodyRot), -limit, limit);
        m.setYRot(yaw); m.yBodyRot = yaw; m.setYHeadRot(yaw);
    }

    private static void motion(StoneCutterManEntity m, double side, double y, double forward) {
        Vec3 f = VectorHelper.calculateFlatViewVector(m.yBodyRot);
        Vec3 s = VectorHelper.calculateFlatViewVector(m.yBodyRot + 90);
        m.setDeltaMovement(f.x*forward+s.x*side, y, f.z*forward+s.z*side);
        m.hasImpulse = true;
    }

    private static void approach(StoneCutterManEntity m, double speed) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive()) { motion(m,0,m.getDeltaMovement().y,0); return; }
        double dx=t.getX()-m.getX(), dz=t.getZ()-m.getZ(), d=Math.hypot(dx,dz);
        double v=Math.min(d,speed);
        m.setDeltaMovement(d>1e-8 ? dx/d*v : 0,m.getDeltaMovement().y,d>1e-8 ? dz/d*v : 0);
        m.hasImpulse=true;
    }

    private static void hit(LevelAccessor world, StoneCutterManEntity m, double w, double h, double d, boolean centered, float multiplier, boolean melee) {
        Vec3 f=VectorHelper.calculateFlatViewVector(m.yBodyRot);
        double offset=centered?0:d*0.5;
        RotatableHitbox box=new RotatableHitbox(new Vec3(m.getX()+f.x*offset,m.getY()+h*0.5,m.getZ()+f.z*offset),w,h,d,m.yBodyRot,0,0);
        boolean landed=false;
        for (LivingEntity t:world.getEntitiesOfClass(LivingEntity.class,box.getBoundingAABB(), e->e!=m && e.isAlive() && !m.isAlliedTo(e) && e.canBeSeenAsEnemy())) {
            if (!box.isColliding(t.getBoundingBox())) continue;
            // Continuous attacks retain vanilla damage immunity; do not force damage every tick.
            if (melee) t.invulnerableTime=0;
            if (t.hurt(m.damageSources().mobAttack(m),(float)m.getAttributeValue(Attributes.ATTACK_DAMAGE)*m.getDamageMultiplier()*multiplier)) {
                EntityUtil.applyKnockback(m,t,m.getAttributeValue(Attributes.ATTACK_KNOCKBACK)*(multiplier>1?2:1));
                landed |= t==m.getTarget();
            }
        }
        if (melee && landed) {
            m.addEffect(new MobEffectInstance(MobEffects.REGENERATION,20,5,false,false));
            m.avoidTicks=3;
        }
    }

    private static void finish(StoneCutterManEntity m) { m.setActionState(0); }
    private static void phase(StoneCutterManEntity m,int id) {
        int elapsed=m.actionTicks;
        m.setActionState(id);
        m.actionTicks=elapsed;
        m.setInAction(true);
        m.setStopLegAnim(id==anims_spin);
    }

    public static void execute(LevelAccessor world, StoneCutterManEntity m,double x,double y,double z) {
        int id=m.getActionState(), t=m.actionTicks++;
        m.setInAction(true);
        m.getNavigation().stop();
        m.setStopLegAnim(id!=anims_ram);
        switch(id) {
            case anims_attack, anims_attack2, anims_attack3 -> {
                if(t==2 || t==3) look(m,180);
                if(t==3) {m.setNoGravity(true); motion(m,0,0.02,0);}
                if(t==4) {motion(m,0,0,0); approach(m,id==anims_attack3?0.287670445:0.57534089);}
                if(t==6) {
                    m.setNoGravity(false);
                    m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get());
                    hit(world,m,2,2,2,false,id==anims_attack3?1.21f:1f,true);
                }
                if(t==8 && within(m,4.3,true) && m.getRandom().nextInt(100)<30) {
                    int a=id==anims_attack?anims_attack2:anims_attack;
                    int b=id==anims_attack3?anims_attack2:anims_attack3;
                    m.setActionState(m.getRandom().nextBoolean()?a:b); return;
                }
                if(t>=12) finish(m);
            }
            case anims_intro -> {
                look(m,30);
                if(t==2) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_INTRO.get(),2f,m.getVoicePitch());
                if(t>=41) m.setActionState(anims_spam);
            }
            case anims_spam -> {
                look(m,60);
                if(t==0) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_SPAM.get(),2f,m.getVoicePitch());
                if(t>=4 && t<=25) {motion(m,0,m.getDeltaMovement().y,2); hit(world,m,2,2,2,false,1,false);}
                if(t>=25) finish(m);
            }
            case anims_intro_ram -> {
                look(m,50);
                if(t>=54) {m.canBounce=m.getRandom().nextBoolean(); m.setActionState(anims_ram);}
            }
            case anims_ram -> {
                look(m,50); approach(m,0.96); hit(world,m,2,3,2.5,false,1,false);
                if(t>=94) {finish(m); return;}
                if(m.canBounce && within(m,3.657,false) && m.onGround()) phase(m,anims_spin);
            }
            case anims_spin -> {
                if(m.actionProgress==0) {look(m,180); motion(m,0,2.3,0.6); m.actionProgress=1;}
                else {
                    if(!m.onGround()) m.actionProgress=2;
                    m.setDeltaMovement(m.getDeltaMovement().add(0,-0.32,0)); m.hasImpulse=true;
                    hit(world,m,2,3,2,true,1,false);
                    if(m.actionProgress==2 && m.onGround() && t<94) {phase(m,anims_ram); return;}
                }
                if(t>=94) finish(m);
            }
            case anims_air -> {
                m.setAnimSpeed(3);
                if(t<2) look(m,60);
                if(t==2) {look(m,180); motion(m,0,0.85,1.15); m.actionProgress=1;}
                if(t>2 && m.actionProgress==1 && !m.onGround()) m.actionProgress=2;
                if(t>2 && m.actionProgress==2 && m.onGround()) {m.setActionState(anims_airland); return;}
                if(t>=100) finish(m);
            }
            case anims_airland -> {
                if(t==0) motion(m,0,m.getDeltaMovement().y,0);
                if(t<=13) {
                    hit(world,m,4,2.5,4,true,1,false);
                    ServerLevelRelatedUtils.sendParticles((ServerLevel)world,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(),m.getX(),m.getEyeY(),m.getZ(),30,0,0,0,1);
                }
                if(t>=14) finish(m);
            }
            case anims_sidemove, anims_sidemove2 -> {
                m.setAnimSpeed(2);
                if(t==0) m.push(0,0.3,0);
                if(t>=1 && t<=9) {
                    Vec3 v=VectorHelper.calculateFlatViewVector(m.yBodyRot+(id==anims_sidemove?90:-90)).scale(0.3);
                    m.push(v.x,0,v.z);
                    ServerLevelRelatedUtils.sendParticles((ServerLevel)world,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_MAN_SIDE_STEP.get(),m.getX(),m.getY()+0.2,m.getZ(),1,0,0,0,0);
                }
                if(t>=10) finish(m);
            }
            case anims_knocked -> {if(t>=20) finish(m);}
            case anims_Explode -> {
                m.setDeltaMovement(Vec3.ZERO);
                if(t<44) ServerLevelRelatedUtils.sendParticles((ServerLevel)world,ParticleTypes.CAMPFIRE_COSY_SMOKE,x,y+m.getBbHeight()*0.5,z,(t+5)/10,0,0,0,(t+5)*0.01);
                if(t>=44) {m.level().explode(m,x,y,z,6f,Level.ExplosionInteraction.MOB); m.setActionState(anims_dead);}
            }
            case anims_dead -> {if(t>=80) m.discard();}
            default -> finish(m);
        }
    }
}
