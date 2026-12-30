package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManSideMoveRightAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) m.setAnimSpeed(2);
        if (t==1) addVertical(m,0.4285714358699566);
        if (t>=1 && t<=9) {
            addSide(m,-0.4285714358699566);
            particles(m,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_MAN_SIDE_STEP.get(),m.position().add(0,0.2,0),1,0,0,0,0);
        }
        if (t>=13) {
            recovery(m);
            next(m,new int[]{0,anims_dirtattack,anims_roll,anims_kick},new int[]{16,10,10,30});
        }
    }
}
