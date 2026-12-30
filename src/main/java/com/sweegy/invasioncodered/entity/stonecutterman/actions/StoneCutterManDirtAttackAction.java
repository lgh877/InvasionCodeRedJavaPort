package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManDirtAttackAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) m.setNoGravity(false);
        if (t<=15) look(m,45);
        if (t<=16) motion(m,0,0,0);
        if (t==17) {
            m.dirtOrigin=m.position();
            m.dirtYaw=m.yBodyRot;
            double scale=sizeScale(m);
            m.startGroundWave(m.dirtOrigin,m.dirtYaw,9.9*scale,7.4*scale,2.5*scale,7,10,30,0.45,new net.minecraft.world.phys.Vec3(0,1,0),0.45,0.08,0.18);
            add(m,0,0,-0.4);
        }
        if (t>=17 && t<=23 && m.dirtOrigin!=null) {
            damage(world,m,box(m,m.dirtOrigin,m.dirtYaw,7.4,5,t<=19?6:9.9,false,true),1f,false,1,false,true,false);
        }
        if (t>=45) next(m,new int[]{0,anims_dirtattack,anims_roll,anims_kick},new int[]{36,10,10,10});
    }
}
