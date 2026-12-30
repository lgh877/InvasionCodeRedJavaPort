package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManRollAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (!m.onGround() || t<6) motionForward(m,m.getDeltaMovement().y,0.8571428717399132);
        if (t>=9) next(m,new int[]{0,anims_sidemove2,anims_ram,anims_uppercut,anims_kick},new int[]{16,10,10,4,10});
    }
}
