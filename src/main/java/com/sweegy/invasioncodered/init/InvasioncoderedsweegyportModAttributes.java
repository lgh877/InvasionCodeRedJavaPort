package com.sweegy.invasioncodered.init;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import net.minecraft.core.registries.Registries;
//? if <1.21.1 {
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

*///?}

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.ai.attributes.Attribute;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

//? if <1.21.1 {
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
//?} else {

/*@EventBusSubscriber

*///?}
public class InvasioncoderedsweegyportModAttributes {
	public static final DeferredRegister<Attribute> REGISTRY = DeferredRegister.create(Registries.ATTRIBUTE, InvasioncoderedsweegyportMod.MODID);
	//? if <1.21.1 {
	public static final RegistryObject<Attribute> GASHSLIT_EQUITMENT_STATE_CHECKER = REGISTRY.register("gashslit_equitment_state_checker",
	//?} else {
	
	/*public static final DeferredHolder<Attribute, Attribute> GASHSLIT_EQUITMENT_STATE_CHECKER = REGISTRY.register("gashslit_equitment_state_checker",
	
	*///?}
			() -> new RangedAttribute("attribute.invasioncodered.gashslit_equitment_state_checker", 0, 0, 10).setSyncable(true));

	@SubscribeEvent
	public static void addAttributes(EntityAttributeModificationEvent event) {
		//? if <1.21.1 {
		event.getTypes().forEach(entity -> event.add(entity, GASHSLIT_EQUITMENT_STATE_CHECKER.get()));
		//?} else {
		
		/*event.getTypes().forEach(entity -> event.add(entity, GASHSLIT_EQUITMENT_STATE_CHECKER));
		
		*///?}
	}

	//? if <1.21.1 {
	@Mod.EventBusSubscriber
	//?} else {
	
	/*@EventBusSubscriber
	
	*///?}
	public static class PlayerAttributesSync {
		@SubscribeEvent
		public static void playerClone(PlayerEvent.Clone event) {
			Player oldPlayer = event.getOriginal();
			Player newPlayer = event.getEntity();
			//? if <1.21.1 {
			newPlayer.getAttribute(GASHSLIT_EQUITMENT_STATE_CHECKER.get()).setBaseValue(oldPlayer.getAttribute(GASHSLIT_EQUITMENT_STATE_CHECKER.get()).getBaseValue());
			//?} else {
			
			/*newPlayer.getAttribute(GASHSLIT_EQUITMENT_STATE_CHECKER).setBaseValue(oldPlayer.getAttribute(GASHSLIT_EQUITMENT_STATE_CHECKER).getBaseValue());
			
			*///?}
		}
	}
}
