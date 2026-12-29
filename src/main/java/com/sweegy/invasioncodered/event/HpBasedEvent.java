package com.sweegy.invasioncodered.event;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModAttributes;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModMobEffects;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModParticleTypes;
import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModSounds;
import com.sweegy.invasioncodered.util.ServerLevelRelatedUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
//? if <1.21.1 {
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {

/*import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;

*///?}

//? if <1.21.1 {
@Mod.EventBusSubscriber
//?} else {

/*@EventBusSubscriber

*///?}
public class HpBasedEvent {

    private static final int SUSANOO_COOLDOWN_TICKS = 600;

    @SubscribeEvent
    //? if <1.21.1 {
    public static void onLivingDamage(LivingDamageEvent event) {
    //?} else {
    
    /*public static void onLivingDamage(LivingDamageEvent.Pre event) {
    
    *///?}
        LivingEntity entity = event.getEntity();

        if (entity.level().isClientSide()) {
            return;
        }

        float currentHealth = entity.getHealth();
        //? if <1.21.1 {
        float finalDamage = event.getAmount();
        //?} else {
        
        /*float finalDamage = event.getNewDamage();
        
        *///?}
        float predictedHealth = currentHealth - finalDamage;
        float maxHealth = entity.getMaxHealth();

        if (predictedHealth <= 0) {
            return;
        }

        long currentTime = entity.level().getGameTime();
        CompoundTag persistentData = entity.getPersistentData();

        activateSusanooState(event, entity, predictedHealth, maxHealth, currentTime, persistentData);

    }

    //? if <1.21.1 {
    private static void activateSusanooState(LivingDamageEvent event, LivingEntity entity, float predictedHealth, float maxHealth, long currentTime, CompoundTag persistentData) {
    //?} else {
    
    /*private static void activateSusanooState(LivingDamageEvent.Pre event, LivingEntity entity, float predictedHealth, float maxHealth, long currentTime, CompoundTag persistentData) {
    
    *///?}
        if (predictedHealth < maxHealth * 0.5f) {
            //? if <1.21.1 {
            AttributeInstance stateChecker = entity.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER.get());
            //?} else {
            
            /*AttributeInstance stateChecker = entity.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER);
            
            *///?}

            if (stateChecker != null && stateChecker.getValue() > 3.5) {
                long cooldownEndTime = persistentData.getLong("SusanooStateCooldown");

                if (currentTime > cooldownEndTime) {
                    //? if <1.21.1 {
                    event.setAmount(event.getAmount() * 0.1f);
                    //?} else {
                    
                    /*event.setNewDamage(event.getNewDamage() * 0.1f);
                    
                    *///?}

                    //? if <1.21.1 {
                    entity.addEffect(new MobEffectInstance(InvasioncoderedsweegyportModMobEffects.CURSED_RAGE.get(), 300, 0, true, false));
                    //?} else {
                    
                    /*entity.addEffect(new MobEffectInstance(InvasioncoderedsweegyportModMobEffects.CURSED_RAGE, 300, 0, true, false));
                    
                    *///?}
                    persistentData.putLong("SusanooStateCooldown", currentTime + SUSANOO_COOLDOWN_TICKS);
                    entity.level().playSound(null, entity.blockPosition(), InvasioncoderedsweegyportModSounds.CURSED_RAGE_OCCUR.get(), SoundSource.NEUTRAL, 2, entity.getVoicePitch());
                    ServerLevelRelatedUtils.sendParticles(
                            (ServerLevel) entity.level(),
                            InvasioncoderedsweegyportModParticleTypes.GASHSLIT_POPFLAME_PARTICLE.get(),
                            entity.getRandomX(entity.getBbWidth() * 0.5),
                            entity.getRandomY(),
                            entity.getRandomZ(entity.getBbWidth() * 0.5),
                            (int) (entity.getBbWidth() * entity.getBbHeight() * 20),
                            0, 0, 0, 0.2D);
                }
            }
        }
    }
}
