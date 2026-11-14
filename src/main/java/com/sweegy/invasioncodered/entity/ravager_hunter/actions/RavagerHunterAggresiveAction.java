package com.sweegy.invasioncodered.entity.ravager_hunter.actions;

import com.sweegy.invasioncodered.client.model.animations.indices.RavagerHunterAnimationIndex;
import com.sweegy.invasioncodered.entity.ravager_hunter.RavagerHunterEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec2;

public class RavagerHunterAggresiveAction {
    public static void execute(LevelAccessor world, RavagerHunterEntity mob, double x, double y, double z) {
        if((mob.tickCount & 15) == 0){
            if(mob.blockAfterMelee){
                mob.blockAfterMelee = false;
                mob.setActionState(RavagerHunterAnimationIndex.anims_block);
                mob.nextBlockDuration = mob.getRandom().nextInt(60) + 40;
                return;
            }
            LivingEntity target = mob.getTarget();
            if(target != null && target.isAlive()){
                double flatDist = new Vec2((float) (target.getX() - mob.getX()), (float) (target.getZ() - mob.getZ())).length();
                double yDiff = target.getY() - mob.getY();
                double minDist = (mob.getBbWidth() + target.getBbWidth())/2;
                boolean yVailid = yDiff < mob.getBbHeight() && yDiff > -target.getBbHeight();
                mob.blockAfterMelee = mob.getRandom().nextFloat() > 0.95f;
                if(flatDist < minDist + mob.getBbWidth() * 2.5 && yVailid){
                    mob.doHurtTarget(target);
                    mob.swing(InteractionHand.MAIN_HAND);
                    mob.blockAfterMelee = mob.getRandom().nextFloat() > 0.85f;
                }else if(!yVailid || flatDist > minDist + mob.getBbWidth() * 12){
                    mob.setActionState(RavagerHunterAnimationIndex.anims_bowwalk);
                    mob.equipBow();
                }
            }else{
                mob.setActionState(0);
            }
        }
    }
}
