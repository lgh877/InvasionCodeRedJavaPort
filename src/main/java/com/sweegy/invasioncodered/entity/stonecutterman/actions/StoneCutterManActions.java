package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex;
import com.sweegy.invasioncodered.entity.ai.actions.ActionCommand;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;

import java.util.HashMap;
import java.util.Map;

public class StoneCutterManActions {
    public static final Map<Integer, ActionCommand<StoneCutterManEntity>> COMMAND_MAP = new HashMap<>();

    static {
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack2, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack3, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_dead, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_knocked, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_spam, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_intro, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_ram, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_spin, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_sidemove, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_sidemove2, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_air, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_airland, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_Explode, StoneCutterManCombat::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_intro_ram, StoneCutterManCombat::execute);
    }
}
