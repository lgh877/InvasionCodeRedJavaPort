package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex;
import com.sweegy.invasioncodered.entity.ai.actions.AbstractActionSelector;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.util.TargetContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class StoneCutterManActionSelector extends AbstractActionSelector<StoneCutterManEntity> {
    public static final StoneCutterManActionSelector INSTANCE = new StoneCutterManActionSelector();

    private StoneCutterManActionSelector() {
    }

    @Override
    protected void chooseAction(StoneCutterManEntity mob, Entity target, TargetContext ctx) {
        if (mob.avoidTicks > 0) { mob.avoidTicks--; return; }
        mob.spamAttackReady = false;
        // One equal-weight candidate per existing 8-tick selection interval.
        switch (mob.getRandom().nextInt(6)) {
            case 0 -> { if (StoneCutterManCombatV4.within(mob,5.8,true)) mob.setActionState(StoneCutterManAnimationIndex.anims_attack); }
            case 1 -> { if (StoneCutterManCombatV4.within(mob,5.8,true)) mob.setActionState(StoneCutterManAnimationIndex.anims_attack2); }
            case 2 -> { if (StoneCutterManCombatV4.within(mob,4.8,true)) mob.setActionState(StoneCutterManAnimationIndex.anims_attack3); }
            case 3 -> {
                if (StoneCutterManCombatV4.within(mob,15.8,false) && ++mob.screamCooltime >= 5) {
                    mob.screamCooltime=0; mob.setActionState(StoneCutterManAnimationIndex.anims_intro);
                }
            }
            case 4 -> {
                if (++mob.ramModeCoolTime >= 5) { mob.ramModeCoolTime=0; mob.setActionState(StoneCutterManAnimationIndex.anims_intro_ram); }
            }
            case 5 -> {
                if (++mob.jumpAttackCooltime >= 5) { mob.jumpAttackCooltime=0; mob.setActionState(StoneCutterManAnimationIndex.anims_air); }
            }
        }
    }
}
