package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class StoneCutterManRamMode2Action {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t<=1) look(m,180);
        double width=m.getBbWidth();
        if (t==1) { motionForward(m,width*3.285714341669667,0.8571428717399132); m.actionProgress=1; }
        if (t>=1) ramHit(world,m,true);
        if (++m.ramGroupTicks>=120) { finish(m); return; }
        if (t>=2) {
            if (!m.onGround()) m.actionProgress=2;
            if (m.onGround() && (m.actionProgress==2 || m.getDeltaMovement().y<=0)) { phase(m,anims_ram); return; }
            Vec3 v=m.getDeltaMovement();
            if (m.isInWaterOrBubble() || m.isInLava()) {
                Vec3 flat=new Vec3(v.x,0,v.z).add(forwardVector(m,0.1714285743479826));
                double maxSpeed=width*0.8571428717399132;
                if (flat.lengthSqr()>maxSpeed*maxSpeed) flat=flat.normalize().scale(maxSpeed);
                v=new Vec3(flat.x,v.y,flat.z);
            } else {
                if (m.verticalCollision && v.y>0) v=new Vec3(v.x,-Math.max(width*3.285714341669667,Math.abs(v.y)),v.z);
                if (m.horizontalCollision) {
                    Vec3 bounce=forwardVector(m,0.8571428717399132);
                    v=new Vec3(-bounce.x,v.y,-bounce.z);
                }
                v=v.add(0,width*-0.4571428649279538,0);
            }
            m.setDeltaMovement(v);
            m.hasImpulse=true;
        }
    }
}
