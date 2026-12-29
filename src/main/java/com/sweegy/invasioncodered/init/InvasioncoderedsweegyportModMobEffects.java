package com.sweegy.invasioncodered.init;

import net.minecraft.core.registries.Registries;
import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import com.sweegy.invasioncodered.potion.CursedRageMobEffect;
import net.minecraft.world.effect.MobEffect;
//? if <1.21.1 {
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

*///?}

public class InvasioncoderedsweegyportModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(Registries.MOB_EFFECT, InvasioncoderedsweegyportMod.MODID);
    //? if <1.21.1 {
    public static final RegistryObject<MobEffect> CURSED_RAGE = REGISTRY.register("cursed_rage", CursedRageMobEffect::new);
    //?} else {
    
    /*public static final DeferredHolder<MobEffect, MobEffect> CURSED_RAGE = REGISTRY.register("cursed_rage", CursedRageMobEffect::new);
    
    *///?}
}
