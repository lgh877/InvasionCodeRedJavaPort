package com.sweegy.invasioncodered.event;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.item.RoseDiamondSwordItem;
import net.minecraft.world.InteractionHand;
//? if <1.21.1 {
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {

/*import net.neoforged.neoforge.event.tick.PlayerTickEvent;

*///?}
import net.minecraft.world.entity.player.Player;
//? if <1.21.1 {
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {

/*import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;

*///?}

//? if <1.21.1 {
@Mod.EventBusSubscriber
//?} else {

/*@EventBusSubscriber

*///?}
public class RoseDiamondSwordBlockEvent {
    @SubscribeEvent
    //? if <1.21.1 {
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
    //?} else {
    
    /*public static void onPlayerTick(PlayerTickEvent.Post event) {

        Player player = event.getEntity();
    
    *///?}

        boolean canBlock = RoseDiamondSwordItem.canBlock(player);
        boolean isUsingCustomSword = player.isUsingItem() && player.getUseItem().getItem() instanceof RoseDiamondSwordItem;

        if (canBlock && !isUsingCustomSword) {
            player.startUsingItem(InteractionHand.MAIN_HAND);
        } else if (!canBlock && isUsingCustomSword) {
            player.releaseUsingItem();
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (RoseDiamondSwordItem.isBlocking(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (RoseDiamondSwordItem.isBlocking(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (RoseDiamondSwordItem.isBlocking(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (RoseDiamondSwordItem.isBlocking(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (RoseDiamondSwordItem.isBlocking(event.getEntity())) {
            event.setCanceled(true);
        }
    }
}
