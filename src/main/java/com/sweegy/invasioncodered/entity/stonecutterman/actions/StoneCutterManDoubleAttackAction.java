package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManDoubleAttackAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,45);
        motion(m,0,0,0);
        if (t==0) m.setNoGravity(true);
        if (t==4 || t==20 || t==36) attackSound(m);
        if ((t>=3 && t<=4) || (t>=19 && t<=20)) approach(m,0.57534089,0.8);
        if (t>=35 && t<=36) approach(m,0.287670445,0.8);
        if ((t>=4 && t<=9) || (t>=20 && t<=25) || (t>=36 && t<=39)) hit(world,m,1.75,2.5,3.7,false,1f,false,1,false);
        if (t>=39) {
            m.setNoGravity(false);
            next(m,new int[]{0,-anims_ram,anims_uppercut,anims_kick},new int[]{16,10,10,10});
        }
    }
}
