package com.sweegy.invasioncodered.event;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
//? if <1.21.1 {
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
//?} else {

/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

*///?}

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModAttributes;

//? if <1.21.1 {
@Mod.EventBusSubscriber
//?} else {

/*@EventBusSubscriber

*///?}
public class AttackDamageBonusEvent {

    @SubscribeEvent
    //? if <1.21.1 {
    public static void onEntityAttacked(LivingHurtEvent event) {
    //?} else {
    
    /*public static void onEntityAttacked(LivingIncomingDamageEvent event) {
    
    *///?}
        if (event != null && event.getSource() != null && event.getSource().getEntity() != null) {
            Entity sourceEntity = event.getSource().getEntity();

            if (sourceEntity instanceof LivingEntity attacker) {
                float initialDamage = event.getAmount();

                initialDamage = processGashslitAttackBonus(attacker, initialDamage);

                event.setAmount(initialDamage);
            }
        }
    }

    private static float processGashslitAttackBonus(LivingEntity attacker, float amount) {
        //? if <1.21.1 {
        AttributeInstance stateChecker = attacker.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER.get());
        //?} else {
        
        /*AttributeInstance stateChecker = attacker.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER);
        
        *///?}
        if (stateChecker != null && stateChecker.getValue() > 9) {
            amount = amount * 1.2f;
        }
        return amount;
    }
}
