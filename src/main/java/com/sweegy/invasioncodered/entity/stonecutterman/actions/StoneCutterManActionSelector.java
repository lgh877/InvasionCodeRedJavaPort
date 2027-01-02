package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import com.sweegy.invasioncodered.entity.ai.actions.AbstractActionSelector;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.util.TargetContext;
import net.minecraft.world.entity.Entity;

public class StoneCutterManActionSelector extends AbstractActionSelector<StoneCutterManEntity> {
    public static final StoneCutterManActionSelector INSTANCE = new StoneCutterManActionSelector();
    private static final int[] IDS = {anims_attack,anims_attack2,anims_attack3,anims_intro,anims_intro_ram,anims_air,anims_roll,anims_kick,anims_running,anims_dirtattack};
    private static final int[] WEIGHTS = {9,11,9,10,12,6,8,5,10,10};
    private static final double[] RANGES = {8.285714426819162,8.285714426819162,6.857142973919306,22.57142895581772,Double.POSITIVE_INFINITY,22.14285751994776,Double.POSITIVE_INFINITY,8.285714426819162,Double.POSITIVE_INFINITY,14.14285738370857};

    private StoneCutterManActionSelector() {}

    @Override
    protected void chooseAction(StoneCutterManEntity mob, Entity target, TargetContext ctx) {
        if (mob.avoidTicks > 0) { mob.avoidTicks--; return; }
        if (!mob.onGround() || mob.isNoAi()) return;
        int total=0;
        for (int i=0;i<IDS.length;i++) {
            if (StoneCutterManCombat.within(mob,RANGES[i],i<3)) total+=WEIGHTS[i];
        }
        if (total==0) { selectFallback(mob); return; }
        int choice=mob.getRandom().nextInt(total);
        for (int i=0;i<IDS.length;i++) {
            if (!StoneCutterManCombat.within(mob,RANGES[i],i<3)) continue;
            choice-=WEIGHTS[i];
            if (choice>=0) continue;
            int id=IDS[i];
            if (i>=3 && ++mob.selectionAttempts[id]<5) { selectFallback(mob); return; }
            mob.selectionAttempts[id]=0;
            mob.setActionState(id);
            if (id==anims_intro) mob.spamAttackReady=true;
            return;
        }
    }
    private static void selectFallback(StoneCutterManEntity mob) {
        int[] ids = {anims_attack, anims_attack2, anims_attack3, anims_running, anims_doubleattack2};
        int[] weights = {10, 10, 10, 2, 2};
        double[] ranges = {8.285714426819162, 8.285714426819162, 6.857142973919306, Double.POSITIVE_INFINITY, 4.285714358699567};
        boolean doubleAttackReady = mob.selectionAttempts[anims_running] >= 5;
        int total = 0;
        for (int i = 0; i < ids.length; i++) {
            if (i >= 3 && !doubleAttackReady) continue;
            if (StoneCutterManCombat.within(mob, ranges[i], i != 3)) total += weights[i];
        }
        if (total == 0) return;
        int choice = mob.getRandom().nextInt(total);
        for (int i = 0; i < ids.length; i++) {
            if (i >= 3 && !doubleAttackReady) continue;
            if (!StoneCutterManCombat.within(mob, ranges[i], i != 3)) continue;
            choice -= weights[i];
            if (choice >= 0) continue;
            mob.selectionAttempts[ids[i]] = 0;
            mob.setActionState(ids[i]);
            return;
        }
    }
}
