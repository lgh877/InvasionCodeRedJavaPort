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
        double scale=sizeScale(m);
        if (t==1) { motion(m,0,2.3*scale,0.6); m.actionProgress=1; }
        if (t>=1) ramHit(world,m,true);
        if (++m.ramGroupTicks>=120) { finish(m); return; }
        if (t>=2) {
            if (!m.onGround()) m.actionProgress=2;
            if (m.onGround() && (m.actionProgress==2 || m.getDeltaMovement().y<=0)) { phase(m,anims_ram); return; }
            Vec3 v=m.getDeltaMovement();
            if (m.isInWaterOrBubble() || m.isInLava()) {
                Vec3 flat=new Vec3(v.x,0,v.z).add(local(m,0,0,0.12));
                if (flat.lengthSqr()>0.36*scale*scale) flat=flat.normalize().scale(0.6*scale);
                v=new Vec3(flat.x,v.y,flat.z);
            } else {
                if (m.verticalCollision && v.y>0) v=new Vec3(v.x,-Math.max(2.3*scale,Math.abs(v.y)),v.z);
                if (m.horizontalCollision) v=new Vec3(-local(m,0,0,0.6).x,v.y,-local(m,0,0,0.6).z);
                v=v.add(0,-0.32*scale,0);
            }
            m.setDeltaMovement(v);
            m.hasImpulse=true;
        }
    }
}
