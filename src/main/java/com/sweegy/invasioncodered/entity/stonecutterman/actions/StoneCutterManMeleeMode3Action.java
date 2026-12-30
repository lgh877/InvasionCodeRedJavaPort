package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManMeleeMode3Action {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==2 || t==3) look(m,180);
        if (t==3) { m.setNoGravity(true); motion(m,0,0.02*sizeScale(m),0); }
        if (t==4) { motion(m,0,0,0); approach(m,0.287670445,0); }
        if (t==6) {
            m.setNoGravity(false);
            m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get());
            hit(world,m,1.75,2,2,false,1.21f,true,2,true);
        }
        if (t==8 && within(m,4.3,true) && m.getRandom().nextInt(100)<30) {
            next(m,new int[]{anims_attack,anims_attack2},new int[]{1,1});
            return;
        }
        if (t>=12) finish(m);
    }
}
