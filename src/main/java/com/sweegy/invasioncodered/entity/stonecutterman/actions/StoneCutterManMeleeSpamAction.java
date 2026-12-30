package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;
import com.sweegy.invasioncodered.util.math.RotatableHitbox;
import com.sweegy.invasioncodered.util.math.VectorHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public class StoneCutterManMeleeSpamAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (t==0) {
            m.spamComboCount=0;
            m.spamComboSucceedCount=0;
            m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_SPAM.get(),2f,m.getVoicePitch());
        }
        if (t>=4 && t<=25) {
            double width=m.getBbWidth(), height=m.getBbHeight();
            Vec3 forward=VectorHelper.calculateFlatViewVector(m.yBodyRot);
            Vec3 velocity=forward.scale(m.getAttributeValue(Attributes.MOVEMENT_SPEED)*5);
            m.setDeltaMovement(velocity.x,m.getDeltaMovement().y,velocity.z);
            m.hasImpulse=true;
            RotatableHitbox hitbox=new RotatableHitbox(m.position().add(forward.x*width,height*0.5,forward.z*width),width*2,height,width*2,m.yBodyRot,0,0);
            boolean isHit=false;
            float damage=(float)m.getAttributeValue(Attributes.ATTACK_DAMAGE)*m.getDamageMultiplier()*0.4736f;
            for (LivingEntity target:world.getEntitiesOfClass(LivingEntity.class,hitbox.getBoundingAABB(),e->enemy(m,e))) {
                if (!hitbox.isColliding(target.getBoundingBox())) continue;
                isHit=true;
                target.invulnerableTime=0;
                target.hurt(m.damageSources().mobAttack(m),damage);
            }
            if (isHit) m.spamComboSucceedCount++;
            if ((t&1)==0) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get());
            particles(m,InvasioncoderedsweegyportModParticleTypes.SLICE.get(),m.position().add(com.sweegy.invasioncodered.util.math.VectorHelper.calculateFlatViewVector(m.yBodyRot+90).scale(m.getBbWidth()*0.5)).add(0,m.getEyeHeight(),0),1,0,0,0,0);
            if (m.spamComboCount++>20 || m.spamComboSucceedCount>3) { finish(m); return; }
        }
        if (t>=25) finish(m);
    }
}
