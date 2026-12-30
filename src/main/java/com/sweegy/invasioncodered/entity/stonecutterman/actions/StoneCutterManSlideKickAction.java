package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManSlideKickAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) {
            look(m,60);
            m.slideKickYaw=m.yBodyRot;
            m.setNoGravity(false);
        }
        m.setYRot(m.slideKickYaw);
        m.yBodyRot=m.slideKickYaw;
        m.setYHeadRot(m.slideKickYaw);
        if (t>=2 && t<=7) motionForward(m,m.getDeltaMovement().y,2.000000034059798);
        if (t>=3 && t<=10) damage(world,m,box(m,m.position(),m.slideKickYaw,2.000000034059798,2.857142905799711,2.857142905799711,false,false),1f,false,1,false,false,false);
        if (m.onGround()) {
            // rolldirt 파티클을 위한 임시 파티클
            particles(m,ParticleTypes.POOF,m.position().add(0,0.2,0),5,0.4,0.05,0.4,0.04);
        }
        if (t>=11) finish(m);
    }
}
