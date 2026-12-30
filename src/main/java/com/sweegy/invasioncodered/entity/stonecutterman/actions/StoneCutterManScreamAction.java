package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManScreamAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,30);
        if (t==2) m.playSound(InvasioncoderedsweegyportModSounds.STONECUTTERMAN_INTRO.get(),2f,m.getVoicePitch());
        if (t>=41) {
            if (m.spamAttackReady && m.getTarget()!=null && m.getTarget().isAlive()) m.setActionState(anims_spam);
            else finish(m);
        }
    }
}
