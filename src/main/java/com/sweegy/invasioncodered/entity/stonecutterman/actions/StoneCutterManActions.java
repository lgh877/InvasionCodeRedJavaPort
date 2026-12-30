package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex;
import com.sweegy.invasioncodered.entity.ai.actions.ActionCommand;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;

import java.util.HashMap;
import java.util.Map;

public class StoneCutterManActions {
    public static final Map<Integer, ActionCommand<StoneCutterManEntity>> COMMAND_MAP = new HashMap<>();

    static {
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack2, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_attack3, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_dead, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_knocked, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_spam, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_intro, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_ram, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_spin, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_sidemove, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_sidemove2, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_air, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_airland, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_Explode, StoneCutterManCombatV4::execute);
        COMMAND_MAP.put(StoneCutterManAnimationIndex.anims_intro_ram, StoneCutterManCombatV4::execute);
    }
}
