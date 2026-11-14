package com.sweegy.invasioncodered.init;

import com.sweegy.invasioncodered.client.particle.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class InvasioncoderedsweegyportModParticles {
	@SubscribeEvent
	public static void registerParticles(RegisterParticleProvidersEvent event) {
		event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.GASHSLIT_CRIT_PARTICLE.get(), GashslitCritParticleParticle::provider);
		event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.GASHSLIT_SMOKE_PARTICLE.get(), GashslitSmokeParticleParticle::provider);
		event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.GASHSLIT_SLASH_BARRAGE_PARTICLE.get(), GashslitSlashBarrageParticleParticle::provider);
		event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.GASHSLIT_POPFLAME_PARTICLE.get(), GashslitPopflameParticleParticle::provider);
        event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.CLAW.get(), ClawParticle::provider);
        event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.BLACK_SMOKE.get(), BlacksmokeParticle::provider);
        event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_LAND.get(), StonecutterLandParticle::provider);
        event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.STONE_CUTTER_MAN_SIDE_STEP.get(), StonecuttermanSidestepsmokeParticle::provider);
        event.registerSpriteSet(InvasioncoderedsweegyportModParticleTypes.SLICE.get(), SliceParticle::provider);
	}
}