package com.sweegy.invasioncodered.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
//? if <1.21.1 {
import net.minecraftforge.registries.DeferredRegister;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredRegister;

*///?}

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleType;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

public class InvasioncoderedsweegyportModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, InvasioncoderedsweegyportMod.MODID);
    //? if <1.21.1 {
    public static final Supplier<SimpleParticleType> GASHSLIT_CRIT_PARTICLE = REGISTRY.register("gashslit_crit_particle", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> GASHSLIT_SMOKE_PARTICLE = REGISTRY.register("gashslit_smoke_particle", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> GASHSLIT_SLASH_BARRAGE_PARTICLE = REGISTRY.register("gashslit_slash_barrage_particle", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> GASHSLIT_POPFLAME_PARTICLE = REGISTRY.register("gashslit_popflame_particle", () -> new SimpleParticleType(false));
    public static final Supplier<SimpleParticleType> CLAW = REGISTRY.register("claw", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> SLICE = REGISTRY.register("slice", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> STONE_CUTTER_LAND = REGISTRY.register("stonecutter_land", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> STONE_CUTTER_MAN_SIDE_STEP = REGISTRY.register("stonecutterman_sidestepsmoke", () -> new SimpleParticleType(true));
    public static final Supplier<SimpleParticleType> BLACK_SMOKE = REGISTRY.register("blacksmoke", () -> new SimpleParticleType(true));
    //?} else {
    
    /*public static final Supplier<SimpleParticleType> GASHSLIT_CRIT_PARTICLE = REGISTRY.register("gashslit_crit_particle", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> GASHSLIT_SMOKE_PARTICLE = REGISTRY.register("gashslit_smoke_particle", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> GASHSLIT_SLASH_BARRAGE_PARTICLE = REGISTRY.register("gashslit_slash_barrage_particle", () -> new SimpleParticleType(false) {});
    public static final Supplier<SimpleParticleType> GASHSLIT_POPFLAME_PARTICLE = REGISTRY.register("gashslit_popflame_particle", () -> new SimpleParticleType(false) {});
    public static final Supplier<SimpleParticleType> CLAW = REGISTRY.register("claw", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> SLICE = REGISTRY.register("slice", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> STONE_CUTTER_LAND = REGISTRY.register("stonecutter_land", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> STONE_CUTTER_MAN_SIDE_STEP = REGISTRY.register("stonecutterman_sidestepsmoke", () -> new SimpleParticleType(true) {});
    public static final Supplier<SimpleParticleType> BLACK_SMOKE = REGISTRY.register("blacksmoke", () -> new SimpleParticleType(true) {});
    
    *///?}
}
