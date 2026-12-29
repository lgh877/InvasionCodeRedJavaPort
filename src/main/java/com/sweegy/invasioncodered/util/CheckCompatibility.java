package com.sweegy.invasioncodered.util;

//? if <1.21.1 {
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {

/*import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.SubscribeEvent;

*///?}

//? if <1.21.1 {
@Mod.EventBusSubscriber(modid = "invasioncoderedsweegyport", bus = Mod.EventBusSubscriber.Bus.MOD)
//?} else {

/*@EventBusSubscriber(modid = "invasioncoderedsweegyport")

*///?}
public class CheckCompatibility {
	public static boolean IS_EPIC_FIGHT_LOADED = false;
	@SubscribeEvent
	public static void onCommonSetup(FMLCommonSetupEvent event) {
		IS_EPIC_FIGHT_LOADED = ModList.get().isLoaded("epicfight");
	}
}
