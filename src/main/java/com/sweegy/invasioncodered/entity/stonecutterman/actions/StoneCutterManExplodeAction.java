package com.sweegy.invasioncodered.entity.stonecutterman.actions;

import static com.sweegy.invasioncodered.client.model.animations.indices.StoneCutterManAnimationIndex.*;
import static com.sweegy.invasioncodered.entity.stonecutterman.actions.StoneCutterManCombat.*;
import com.sweegy.invasioncodered.entity.stonecutterman.StoneCutterManEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;

public class StoneCutterManExplodeAction {
    public static void execute(LevelAccessor world, StoneCutterManEntity m, double x, double y, double z) {
        int t=tick(m,false);
        motion(m,0,0,0);
        if (t>=1 && t<44) particles(m,ParticleTypes.CAMPFIRE_COSY_SMOKE,m.position().add(0,m.getBbHeight()*0.5,0),(t+5)/10,0,0,0,(t+5)*0.01);
        if (t>=44) { m.level().explode(m,m.getX(),m.getY(),m.getZ(),6f,Level.ExplosionInteraction.MOB); m.setActionState(anims_dead); }
    }
}
