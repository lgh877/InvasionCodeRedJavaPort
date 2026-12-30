package com.sweegy.invasioncodered.init;

import net.minecraft.core.registries.Registries;
//? if <1.21.1 {
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

*///?}

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

public class InvasioncoderedsweegyportModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, InvasioncoderedsweegyportMod.MODID);
	//? if <1.21.1 {
	public static final RegistryObject<SoundEvent> GASH_HURT = REGISTRY.register("gash_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_hurt")));
	public static final RegistryObject<SoundEvent> GASH_IDLE = REGISTRY.register("gash_idle", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_idle")));
	public static final RegistryObject<SoundEvent> GASH_DASH = REGISTRY.register("gash_dash", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dash")));
	public static final RegistryObject<SoundEvent> GASH_DEATH = REGISTRY.register("gash_death", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_death")));
	public static final RegistryObject<SoundEvent> GASH_ATTACK = REGISTRY.register("gash_attack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_attack")));
	public static final RegistryObject<SoundEvent> GASH_SLOWATTACK = REGISTRY.register("gash_slowattack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_slowattack")));
	public static final RegistryObject<SoundEvent> GASH_PREPARES_DASH = REGISTRY.register("gash_prepares_dash", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_prepares_dash")));
	public static final RegistryObject<SoundEvent> GASH_SLASH_BARRAGE = REGISTRY.register("gash_slash_barrage", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_slash_barrage")));
	public static final RegistryObject<SoundEvent> GASH_BARRAGE_PREPARE = REGISTRY.register("gash_barrage_prepare", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_barrage_prepare")));
    public static final RegistryObject<SoundEvent> GASH_STEP = REGISTRY.register("gash_step", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_step")));
    public static final RegistryObject<SoundEvent> GASH_DRAGON_HURT = REGISTRY.register("gash_dragon_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dragon_hurt")));
    public static final RegistryObject<SoundEvent> GASH_DRAGON_DEATH = REGISTRY.register("gash_dragon_death", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dragon_death")));
    public static final RegistryObject<SoundEvent> CURSED_SLASH_SHOOT = REGISTRY.register("cursed_slash_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_slash_shoot")));
    public static final RegistryObject<SoundEvent> CURSED_ARMOR_EQUIP = REGISTRY.register("cursed_armor_equip", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_armor_equip")));
    public static final RegistryObject<SoundEvent> CURSED_RAGE_OCCUR = REGISTRY.register("cursed_rage_occur", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_rage_occur")));
    public static final RegistryObject<SoundEvent> STONECUTTERMAN_HURT = REGISTRY.register("stonecutterman_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_hurt")));
    public static final RegistryObject<SoundEvent> STONECUTTERMAN_INTRO = REGISTRY.register("stonecutterman_intro", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_intro")));
    public static final RegistryObject<SoundEvent> STONECUTTERMAN_INTRO_RAM = REGISTRY.register("stonecutterman_intro_ram", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_intro_ram")));
    public static final RegistryObject<SoundEvent> STONECUTTERMAN_SPAM = REGISTRY.register("stonecutterman_spam", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_spam")));
    public static final RegistryObject<SoundEvent> STONECUTTERMAN_ATTACK = REGISTRY.register("stonecutterman_attack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_attack")));
    public static final RegistryObject<SoundEvent> RAVAGER_HUNTER_HURT = REGISTRY.register("ravager_hunter_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:ravager_hunter_hurt")));
	//?} else {
	
	/*public static final DeferredHolder<SoundEvent, SoundEvent> GASH_HURT = REGISTRY.register("gash_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_hurt")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_IDLE = REGISTRY.register("gash_idle", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_idle")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_DASH = REGISTRY.register("gash_dash", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dash")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_DEATH = REGISTRY.register("gash_death", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_death")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_ATTACK = REGISTRY.register("gash_attack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_attack")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_SLOWATTACK = REGISTRY.register("gash_slowattack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_slowattack")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_PREPARES_DASH = REGISTRY.register("gash_prepares_dash", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_prepares_dash")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_SLASH_BARRAGE = REGISTRY.register("gash_slash_barrage", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_slash_barrage")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GASH_BARRAGE_PREPARE = REGISTRY.register("gash_barrage_prepare", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_barrage_prepare")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GASH_STEP = REGISTRY.register("gash_step", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_step")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GASH_DRAGON_HURT = REGISTRY.register("gash_dragon_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dragon_hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> GASH_DRAGON_DEATH = REGISTRY.register("gash_dragon_death", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:gash_dragon_death")));
    public static final DeferredHolder<SoundEvent, SoundEvent> CURSED_SLASH_SHOOT = REGISTRY.register("cursed_slash_shoot", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_slash_shoot")));
    public static final DeferredHolder<SoundEvent, SoundEvent> CURSED_ARMOR_EQUIP = REGISTRY.register("cursed_armor_equip", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_armor_equip")));
    public static final DeferredHolder<SoundEvent, SoundEvent> CURSED_RAGE_OCCUR = REGISTRY.register("cursed_rage_occur", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:cursed_rage_occur")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STONECUTTERMAN_HURT = REGISTRY.register("stonecutterman_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_hurt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STONECUTTERMAN_INTRO = REGISTRY.register("stonecutterman_intro", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_intro")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STONECUTTERMAN_INTRO_RAM = REGISTRY.register("stonecutterman_intro_ram", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_intro_ram")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STONECUTTERMAN_SPAM = REGISTRY.register("stonecutterman_spam", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_spam")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STONECUTTERMAN_ATTACK = REGISTRY.register("stonecutterman_attack", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:stonecutterman_attack")));
    public static final DeferredHolder<SoundEvent, SoundEvent> RAVAGER_HUNTER_HURT = REGISTRY.register("ravager_hunter_hurt", () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("invasioncodered:ravager_hunter_hurt")));
	
	*///?}
}
