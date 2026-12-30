package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManUppercutAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (t==0) attackSound(m);
        if (t==1) motionForward(m,m.getBbWidth()*0.8571428717399132,2.000000034059798);
        if (t<=9) hit(world,m,2.500000042574747,3.571428632249638,3.142857196379682,false,1f,false,1,false);
        if (t>=10) next(m,new int[]{0,anims_roll,anims_ram,anims_divedown,anims_kick},new int[]{3,10,10,10,4});
    }
}
