package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManKnockedAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) { m.setNoGravity(false); addVertical(m,0.7142857264499277); }
        if (t>=1 && t<=19) {
            addForward(m,-0.1000000017029899);
            particles(m,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_MAN_SIDE_STEP.get(),m.position().add(0,m.getEyeHeight(),0),1,0,0,0,0);
        }
        if (t>=20) { recovery(m); finish(m); }
    }
}
