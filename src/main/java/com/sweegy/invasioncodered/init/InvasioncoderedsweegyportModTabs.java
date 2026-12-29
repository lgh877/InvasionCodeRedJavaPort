package com.sweegy.invasioncodered.init;

import net.minecraft.ChatFormatting;
//? if <1.21.1 {
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

*///?}

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

public class InvasioncoderedsweegyportModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, InvasioncoderedsweegyportMod.MODID);
	//? if <1.21.1 {
	public static final RegistryObject<CreativeModeTab> ICR = REGISTRY.register("invasion_code_red_mod_tab",
	//?} else {
	
	/*public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ICR = REGISTRY.register("invasion_code_red_mod_tab",
	
	*///?}
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.invasioncodered.icr_mod_tab").withStyle(ChatFormatting.RED)).icon(() -> new ItemStack(InvasioncoderedsweegyportModItems.ICR_TAB_ITEM.get())).displayItems((parameters, tabData) -> {

                tabData.accept(InvasioncoderedsweegyportModItems.GASH_INGOT.get());
				tabData.accept(InvasioncoderedsweegyportModItems.GASH_UPGRADE_SMITHING_TEMPLATE.get());
				tabData.accept(InvasioncoderedsweegyportModItems.RED_COIN.get());

				tabData.accept(InvasioncoderedsweegyportModItems.ROSE_DIAMOND_SWORD.get());

				tabData.accept(InvasioncoderedsweegyportModItems.CURSED_ARMOR_HELMET.get());
				tabData.accept(InvasioncoderedsweegyportModItems.CURSED_ARMOR_CHESTPLATE.get());
				tabData.accept(InvasioncoderedsweegyportModItems.CURSED_ARMOR_LEGGINGS.get());
				tabData.accept(InvasioncoderedsweegyportModItems.CURSED_ARMOR_BOOTS.get());

				tabData.accept(InvasioncoderedsweegyportModItems.GASHSLIT_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.GASHSLIT_DRAGON_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.GASHSLIT_DRAGON_TAMED_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.STONE_CUTTER_MAN_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.RAVAGER_HUNTER_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.CUCCITA_SPAWN_EGG.get());
				tabData.accept(InvasioncoderedsweegyportModItems.CUCCITA_TAMED_SPAWN_EGG.get());
			}).build());
}
