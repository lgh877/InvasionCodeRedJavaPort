package com.sweegy.invasioncodered.event;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import com.sweegy.invasioncodered.item.RoseDiamondSwordItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
//? if <1.21.1 {
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
//?} else {

/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

*///?}

//? if <1.21.1 {
@Mod.EventBusSubscriber(value = Dist.CLIENT)
//?} else {

/*@EventBusSubscriber(value = Dist.CLIENT)

*///?}
public class RoseDiamondSwordClientEvent {

    private static boolean wasBlocking = false;

    @SubscribeEvent
    //? if <1.21.1 {
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
    //?} else {
    
    /*public static void onClientTick(ClientTickEvent.Post event) {

    
    *///?}
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null) return;

        boolean canBlock = RoseDiamondSwordItem.canBlock(player);

        if (canBlock) {
            wasBlocking = true;
            mc.options.keyUse.setDown(true);
        } else if (wasBlocking) {
            wasBlocking = false;
            mc.options.keyUse.setDown(false);
        }
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (RoseDiamondSwordItem.isBlocking(mc.player)) {
            if (event.isAttack()) {
                event.setSwingHand(false);
                event.setCanceled(true);
            }
        }
    }
}
