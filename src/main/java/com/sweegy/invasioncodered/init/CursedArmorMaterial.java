//? if >=1.21.1 {

/*package com.sweegy.invasioncodered.init;

import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;

public final class CursedArmorMaterial {
    public static final DeferredRegister<ArmorMaterial> REGISTRY =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, InvasioncoderedsweegyportMod.MODID);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CURSED_ARMOR = REGISTRY.register("cursed_armor", () ->
            new ArmorMaterial(
                    Map.of(ArmorItem.Type.BOOTS, 3, ArmorItem.Type.LEGGINGS, 6,
                            ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.HELMET, 3, ArmorItem.Type.BODY, 8),
                    9, InvasioncoderedsweegyportModSounds.CURSED_ARMOR_EQUIP,
                    () -> Ingredient.of(InvasioncoderedsweegyportModItems.GASH_INGOT.get()),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(InvasioncoderedsweegyportMod.MODID, "cursed_armor"))),
                    3.0F, 0.1F));

    private CursedArmorMaterial() {}
}

*///?}
