package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManMeleeSpamAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (t==0) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_SPAM.get(),2f,m.getVoicePitch());
        if (t>=4 && t<=25) {
            motion(m,0,m.getDeltaMovement().y,2);
            hit(world,m,1.75,2,2,false,0.4736f,true,0,false);
            if ((t&1)==0) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_ATTACK.get());
            particles(m,InvasioncoderedsweegyportModParticleTypes.SLICE.get(),m.position().add(com.sweegy.invasioncodered.util.math.VectorHelper.calculateFlatViewVector(m.yBodyRot+90).scale(m.getBbWidth()*0.5)).add(0,m.getEyeHeight(),0),1,0,0,0,0);
        }
        if (t>=25) finish(m);
    }
}
