package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManSlideKickAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        look(m,60);
        if (t==0) m.setNoGravity(false);
        if (t<=5) motion(m,0,m.getDeltaMovement().y,1.4);
        if (t>=1 && t<=8) hit(world,m,1.4,2.5,2.2,false,1f,false,1,false);
        if (m.onGround()) {
            // rolldirt 파티클을 위한 임시 파티클
            particles(m,ParticleTypes.POOF,m.position().add(0,0.2,0),5,0.4,0.05,0.4,0.04);
        }
        if (t>=14) finish(m);
    }
}
