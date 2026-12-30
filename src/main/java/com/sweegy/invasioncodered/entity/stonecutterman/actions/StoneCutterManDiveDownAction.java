package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManDiveDownAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (t==0) { motionForward(m,m.getBbWidth()*-2.000000034059798,0.5714285811599422); hit(world,m,2.500000042574747,3.571428632249638,3.142857196379682,false,1f,false,1,false); }
        if (t>=3) next(m,new int[]{0,anims_dirtattack,anims_upperprep,anims_uppercut,anims_roll,anims_kick},new int[]{16,10,10,10,10,10});
    }
}
