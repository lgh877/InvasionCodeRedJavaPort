package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManRamMode1Action {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        tick(m,true);
        m.setSprinting(true);
        look(m,50);
        approach(m,0.96,0);
        ramHit(world,m,false);
        if (++m.ramGroupTicks>=(m.canBounce?120:80)) { finish(m); return; }
        if (m.canBounce && m.onGround() && within(m,3.657,false)) phase(m,anims_spin);
    }
}
