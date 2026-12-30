package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManDoubleAttackApproachAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,true);
        look(m,50);
        approach(m,0.5714285811599422,2.857142905799711);
        if (m.onGround() && within(m,4.285714358699567,true)) { m.setActionState(anims_doubleattack2); return; }
        if (t>=99) finish(m);
    }
}
