package com.sweegy.invasioncodered.event;

//? if >=1.21.1 {

/*import net.minecraft.world.entity.EquipmentSlot;

import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.item.RoseDiamondSwordItem;
import net.minecraft.util.Mth;
//? if <1.21.1 {
import net.minecraft.world.InteractionHand;
//?}
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
//? if <1.21.1 {
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
//?} else {

/*import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

*///?}

import net.minecraft.world.entity.LivingEntity;

import com.sweegy.invasioncodered.init.InvasioncoderedsweegyportModAttributes;

//? if <1.21.1 {
@Mod.EventBusSubscriber
//?} else {

/*@EventBusSubscriber

*///?}
public class AttackDamageReductionEvent {
    @SubscribeEvent
    //? if <1.21.1 {
    public static void onEntityAttacked(LivingHurtEvent event) {
    //?} else {
    
    /*public static void onEntityAttacked(LivingIncomingDamageEvent event) {
    
    *///?}
        if (event != null && event.getEntity() != null) {
            LivingEntity entity = event.getEntity();
            float initialDamage = event.getAmount();
            initialDamage = processRoseDiamondSwordBlock(entity, initialDamage);
            initialDamage = processGashslitEquipmentBonus(entity, initialDamage);
            event.setAmount(initialDamage);
        }
    }

    private static float processGashslitEquipmentBonus(LivingEntity entity, float amount) {
        if(amount <= 0) return 0;
        //? if <1.21.1 {
        AttributeInstance stateChecker = entity.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER.get());
        //?} else {
        
        /*AttributeInstance stateChecker = entity.getAttribute(InvasioncoderedsweegyportModAttributes.GASHSLIT_EQUITMENT_STATE_CHECKER);
        
        *///?}
        if (stateChecker != null && stateChecker.getValue() > 9) {
            amount = amount * 0.4f;
        }
        return amount;
    }

    private static float processRoseDiamondSwordBlock(LivingEntity entity, float amount) {
        if (!(entity instanceof Player player)) {
            return amount;
        }

        if (!RoseDiamondSwordItem.isBlocking(player)) {
            return amount;
        }

        if (amount <= 0) {
            return 0;
        }

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        int durabilityDamage = 1 + Mth.floor(amount) / 2;

        //? if <1.21.1 {
        mainHand.hurtAndBreak(durabilityDamage, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        offHand.hurtAndBreak(durabilityDamage, player, p -> p.broadcastBreakEvent(InteractionHand.OFF_HAND));
        //?} else {
        
        /*mainHand.hurtAndBreak(durabilityDamage, player, EquipmentSlot.MAINHAND);
        offHand.hurtAndBreak(durabilityDamage, player, EquipmentSlot.OFFHAND);
        
        *///?}

        return 0;
    }
}
