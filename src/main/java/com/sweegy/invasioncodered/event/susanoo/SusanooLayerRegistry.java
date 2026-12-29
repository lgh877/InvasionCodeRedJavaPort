package com.sweegy.invasioncodered.event.susanoo;

//? if >=1.21.1 {

/*import net.minecraft.client.resources.PlayerSkin;

import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.logging.LogUtils;
import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelSusanoGashslit;
import com.sweegy.invasioncodered.client.renderer.layer.GlobalSusanooLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
//? if <1.21.1 {
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {

/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

*///?}
import org.slf4j.Logger;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

//? if <1.21.1 {
@Mod.EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?} else {

/*@EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID, value = Dist.CLIENT)

*///?}
public class SusanooLayerRegistry {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ModelSusanoGashslit<LivingEntity> sharedModel = new ModelSusanoGashslit<>(event.getContext().bakeLayer(ModelSusanoGashslit.LAYER_LOCATION));
        Set<LivingEntityRenderer<?, ?>> processed = Collections.newSetFromMap(new IdentityHashMap<>());
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            LivingEntityRenderer renderer;
            try {
                //? if <1.21.1 {
                renderer = event.getRenderer((EntityType) type);
                //?} else {
                
                /*var candidate = event.getRenderer(type);
                renderer = candidate instanceof LivingEntityRenderer<?, ?> living ? living : null;
                
                *///?}
            } catch (ClassCastException nonLivingRenderer) {
                continue;
            } catch (Exception exception) {
                LOGGER.warn("Failed to resolve renderer for entity type {}", BuiltInRegistries.ENTITY_TYPE.getKey(type), exception);
                continue;
            }
            addLayer(renderer, sharedModel, processed, String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(type)));
        }
        //? if <1.21.1 {
        for (String skinType : event.getSkins()) {
            LivingEntityRenderer<?, ?> renderer = event.getSkin(skinType);
            addLayer(renderer, sharedModel, processed, "player/" + skinType);
        //?} else {
        
        /*for (PlayerSkin.Model skinType : event.getSkins()) {
            var renderer = event.getSkin(skinType);
            if (renderer instanceof LivingEntityRenderer<?, ?> living) {
                addLayer(living, sharedModel, processed, "player/" + skinType);
            }
        
        *///?}
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLayer(LivingEntityRenderer renderer, ModelSusanoGashslit<LivingEntity> sharedModel, Set<LivingEntityRenderer<?, ?>> processed, String key) {
        if (renderer == null || !processed.add(renderer)) {
            return;
        }
        try {
            renderer.addLayer(new GlobalSusanooLayer(renderer, sharedModel));
        } catch (Exception exception) {
            LOGGER.warn("Failed to add Susanoo layer to {}", key, exception);
        }
    }
}
