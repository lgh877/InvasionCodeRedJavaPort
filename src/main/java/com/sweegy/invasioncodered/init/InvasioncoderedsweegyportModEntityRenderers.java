package com.sweegy.invasioncodered.init;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.client.renderer.*;
//? if <1.21.1 {
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.api.distmarker.Dist;
//?} else {

/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;

*///?}

import net.minecraft.client.renderer.entity.ThrownItemRenderer;

//? if <1.21.1 {
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?} else {

/*@EventBusSubscriber(value = Dist.CLIENT)

*///?}
public class InvasioncoderedsweegyportModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.GASHSLIT.get(), GashslitRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.GASH_SLIT_SLASH_PROJECTILE.get(), GashSlitSlashProjectileRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.GASHSLIT_SLASH_BIG_PROJECTILE.get(), GashslitSlashBigProjectileRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON.get(), GashslitDragonRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.DAMAGE_CONFIGURABLE_SMALL_FIREBALL.get(), ThrownItemRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.STONECUTTER_MAN.get(), StoneCutterManRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.RAVAGER_HUNTER.get(), RavagerHunterRenderer::new);
		event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.CUCCITA.get(), CuccitaRenderer::new);
        event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.CUCCITA_TAMED.get(), CuccitaTamedRenderer::new);
        event.registerEntityRenderer(InvasioncoderedsweegyportModEntities.GASHSLIT_DRAGON_TAMED.get(), GashslitDragonTamedRenderer::new);
    }
}
