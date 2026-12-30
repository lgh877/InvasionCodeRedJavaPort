package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import net.minecraft.world.level.LevelAccessor;

public class StoneCutterManLandingAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        if (t==0) { motionVertical(m,m.getDeltaMovement().y); resistance(m); }
        if (t<=13) {
            float damage=(float)m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)*m.getDamageMultiplier();
            for (var target:m.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,box(m,m.position(),m.yBodyRot,5.714285811599422,3.571428632249638,5.714285811599422,true,false).getBoundingAABB(),e->enemy(m,e))) {
                if (Math.hypot(target.getX()-m.getX(),target.getZ()-m.getZ())>m.getBbWidth()*2.857142905799711) continue;
                target.invulnerableTime=0;
                target.hurt(m.damageSources().mobAttack(m),damage);
            }
            particles(m,InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(),m.position().add(0,m.getEyeHeight(),0),30,0,0,0,1);
        }
        if (t>=14) finish(m);
    }
}
