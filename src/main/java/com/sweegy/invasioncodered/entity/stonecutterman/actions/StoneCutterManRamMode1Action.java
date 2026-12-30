package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import com.sweegy.invasioncodered.util.math.VectorHelper;

public class StoneCutterManRamMode1Action {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=m.actionTicks++;
        m.setInAction(true);
        m.setStopLegAnim(false);
        m.setSprinting(true);
        m.stoneCutterManMoveControl.rotationLimit=50;
        if (++m.ramGroupTicks>=(m.canBounce?120:80)) {
            m.getNavigation().stop();
            finish(m);
            return;
        }
        if (t==0) m.getNavigation().stop();
        ramHit(world,m,false);
        LivingEntity target=m.getTarget();
        if (target==null || !target.isAlive()) {
            m.getNavigation().stop();
            finish(m);
            return;
        }
        double speed=m.getBbWidth()*3.428571486959653;
        boolean close=m.distanceTo(target)-(m.getBbWidth()+target.getBbWidth())/2 < 2.857*m.getBbWidth();
        if (close && m.canBounce && m.onGround()) {
            m.getNavigation().stop();
            phase(m,anims_spin);
            return;
        }
        if (close && !m.canBounce) {
            Vec3 offset=VectorHelper.calculateFlatViewVector(m.yBodyRot).scale(m.getBbWidth()*3);
            m.getNavigation().moveTo(x-offset.x,y,z-offset.z,speed);
        } else {
            m.getNavigation().moveTo(target,speed);
        }
    }
}
