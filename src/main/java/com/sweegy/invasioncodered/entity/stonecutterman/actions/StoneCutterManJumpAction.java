package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManJumpAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) { m.setAnimSpeed(3); resistance(m); }
        if (t<2) look(m,60);
        if (t==2) {
            look(m,180);
            motionForward(m,m.getBbWidth()*1.214285734964877,1.642857170834834);
            m.actionProgress=1;
            double radius=m.getBbWidth()*2.857142905799711;
            for (var target:m.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,m.getBoundingBox().inflate(radius,m.getBbWidth()*1.428571452899855,radius),e->enemy(m,e))) {
                double dx=target.getX()-m.getX(), dz=target.getZ()-m.getZ(), dist=Math.hypot(dx,dz);
                if (dist>1e-6 && dist<=radius) { target.push(dx/dist*1.3,0.55,dz/dist*1.3); target.hurtMarked=true; }
            }
            particles(m,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(),m.position().add(0,0.2,0),50,0,0,0,1);
        }
        if (t>2) {
            if (!m.onGround()) m.actionProgress=2;
            if ((m.onGround() && m.actionProgress==2) || m.isInWaterOrBubble() || m.isInLava()) { m.setActionState(anims_airland); return; }
        }
        if (t>=100) finish(m);
    }
}
