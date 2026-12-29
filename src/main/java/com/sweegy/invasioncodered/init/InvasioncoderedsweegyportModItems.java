package com.sweegy.invasioncodered.init;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import com.sweegy.invasioncodered.item.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
//? if <1.21.1 {
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.common.ForgeSpawnEggItem;
//?} else {

/*import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

*///?}

import net.minecraft.world.item.Item;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

public class InvasioncoderedsweegyportModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(Registries.ITEM, InvasioncoderedsweegyportMod.MODID);
    public static final Supplier<Item> GASHSLIT_SPAWN_EGG;
    public static final Supplier<Item> ROSE_DIAMOND_SWORD;
    public static final Supplier<Item> ICR_TAB_ITEM;
    public static final Supplier<Item> GASHSLIT_DRAGON_SPAWN_EGG;
    public static final Supplier<Item> GASHSLIT_DRAGON_TAMED_SPAWN_EGG;
    public static final Supplier<Item> GASH_INGOT;
    public static final Supplier<Item> GASH_UPGRADE_SMITHING_TEMPLATE;
    public static final Supplier<Item> CURSED_ARMOR_HELMET;
    public static final Supplier<Item> CURSED_ARMOR_CHESTPLATE;
    public static final Supplier<Item> CURSED_ARMOR_LEGGINGS;
    public static final Supplier<Item> CURSED_ARMOR_BOOTS;
    public static final Supplier<Item> RED_COIN;
    public static final Supplier<Item> STONE_CUTTER_MAN_SPAWN_EGG;
    public static final Supplier<Item> RAVAGER_HUNTER_SPAWN_EGG;
    public static final Supplier<Item> CUCCITA_SPAWN_EGG;
    public static final Supplier<Item> CUCCITA_TAMED_SPAWN_EGG;

    static {
        //? if <1.21.1 {
        GASHSLIT_SPAWN_EGG = REGISTRY.register("gashslit_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT, -1, -1, new Item.Properties()) {
        //?} else {
        
        /*GASHSLIT_SPAWN_EGG = REGISTRY.register("gashslit_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT, -1, -1, new Item.Properties()) {
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.RED);
            }
        });
        //? if <1.21.1 {
        STONE_CUTTER_MAN_SPAWN_EGG = REGISTRY.register("stonecutterman_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.STONECUTTER_MAN, -1, -1, new Item.Properties()) {
        //?} else {
        
        /*STONE_CUTTER_MAN_SPAWN_EGG = REGISTRY.register("stonecutterman_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.STONECUTTER_MAN, -1, -1, new Item.Properties()) {
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.GRAY);
            }
        });
        //? if <1.21.1 {
        RAVAGER_HUNTER_SPAWN_EGG = REGISTRY.register("ravager_hunter_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.RAVAGER_HUNTER, -1, -1, new Item.Properties()) {
        //?} else {
        
        /*RAVAGER_HUNTER_SPAWN_EGG = REGISTRY.register("ravager_hunter_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.RAVAGER_HUNTER, -1, -1, new Item.Properties()) {
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.GRAY);
            }
        });
        //? if <1.21.1 {
        CUCCITA_TAMED_SPAWN_EGG = REGISTRY.register("cuccita_tamed_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.CUCCITA_TAMED, -1, -1, new Item.Properties()) {
        //?} else {
        
        /*CUCCITA_TAMED_SPAWN_EGG = REGISTRY.register("cuccita_tamed_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.CUCCITA_TAMED, -1, -1, new Item.Properties()) {
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.GRAY);
            }
        });
        //? if <1.21.1 {
        CUCCITA_SPAWN_EGG = REGISTRY.register("cuccita_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.CUCCITA, -1, -1, new Item.Properties()) {
        //?} else {
        
        /*CUCCITA_SPAWN_EGG = REGISTRY.register("cuccita_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.CUCCITA, -1, -1, new Item.Properties()) {
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.GRAY);
            }
        });
        ROSE_DIAMOND_SWORD = REGISTRY.register("rose_diamond_sword", RoseDiamondSwordItem::new);
        ICR_TAB_ITEM = REGISTRY.register("icr_tab_item", ICRTabItemItem::new);
        //? if <1.21.1 {
        GASHSLIT_DRAGON_SPAWN_EGG = REGISTRY.register("gashslit_dragon_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON, -1, -1, new Item.Properties()){
        //?} else {
        
        /*GASHSLIT_DRAGON_SPAWN_EGG = REGISTRY.register("gashslit_dragon_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON, -1, -1, new Item.Properties()){
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.RED);
            }
        });
        //? if <1.21.1 {
        GASHSLIT_DRAGON_TAMED_SPAWN_EGG = REGISTRY.register("gashslit_dragon_tamed_spawn_egg", () -> new ForgeSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON_TAMED, -1, -1, new Item.Properties()){
        //?} else {
        
        /*GASHSLIT_DRAGON_TAMED_SPAWN_EGG = REGISTRY.register("gashslit_dragon_tamed_spawn_egg", () -> new DeferredSpawnEggItem(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON_TAMED, -1, -1, new Item.Properties()){
        
        *///?}
            @Override
            public Component getName(ItemStack stack) {
                return ((MutableComponent) super.getName(stack)).withStyle(ChatFormatting.RED);
            }
        });
        GASH_INGOT = REGISTRY.register("gash_ingot", GashIngotItem::new);
        GASH_UPGRADE_SMITHING_TEMPLATE = REGISTRY.register("gash_upgrade_smithing_template", GashUpgradeSmithingTemplateItem::new);
        CURSED_ARMOR_HELMET = REGISTRY.register("cursed_armor_helmet", CursedArmorItem.Helmet::new);
        CURSED_ARMOR_CHESTPLATE = REGISTRY.register("cursed_armor_chestplate", CursedArmorItem.Chestplate::new);
        CURSED_ARMOR_LEGGINGS = REGISTRY.register("cursed_armor_leggings", CursedArmorItem.Leggings::new);
        CURSED_ARMOR_BOOTS = REGISTRY.register("cursed_armor_boots", CursedArmorItem.Boots::new);
        RED_COIN = REGISTRY.register("red_coin", RedCoinItem::new);
    }
}
