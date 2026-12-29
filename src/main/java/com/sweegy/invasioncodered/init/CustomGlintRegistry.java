package com.sweegy.invasioncodered.init;

//? if <1.21.1 {
import com.mojang.blaze3d.vertex.BufferBuilder;
//?} else {

/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;

*///?}
import com.sweegy.invasioncodered.client.renderer.CustomRenderTypes;
//? if <1.21.1 {
import net.minecraft.client.renderer.RenderType;
//?}
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
//? if <1.21.1 {
import java.util.Map;
//?}
import java.util.Set;

public class CustomGlintRegistry {
    private static final Set<ResourceLocation> REGISTERED_TEXTURES = new HashSet<>();

    public static final ResourceLocation RAGE_GLINT = register("invasioncodered:textures/misc/red_glint.png");

    private static ResourceLocation register(String path) {
        ResourceLocation loc = ResourceLocation.tryParse(path);
        if (loc != null) {
            REGISTERED_TEXTURES.add(loc);
        }
        return loc;
    }

    //? if <1.21.1 {
    public static void putFixedBuffers(Map<RenderType, BufferBuilder> map) {
        for (ResourceLocation texture : REGISTERED_TEXTURES) {
            map.put(CustomRenderTypes.getCustomGlint(texture), new BufferBuilder(256));
            map.put(CustomRenderTypes.getCustomGlintDirect(texture), new BufferBuilder(256));
            map.put(CustomRenderTypes.getCustomEntityGlint(texture), new BufferBuilder(256));
            map.put(CustomRenderTypes.getCustomEntityGlintDirect(texture), new BufferBuilder(256));
            map.put(CustomRenderTypes.getCustomArmorEntityGlint(texture), new BufferBuilder(256));
    //?} else {
    
    /*@EventBusSubscriber(modid = "invasioncodered", value = Dist.CLIENT)
    public static final class ClientBuffers {
        @SubscribeEvent
        public static void register(RegisterRenderBuffersEvent event) {
            for (ResourceLocation texture : REGISTERED_TEXTURES) {
                event.registerRenderBuffer(CustomRenderTypes.getCustomGlint(texture));
                event.registerRenderBuffer(CustomRenderTypes.getCustomGlintDirect(texture));
                event.registerRenderBuffer(CustomRenderTypes.getCustomEntityGlint(texture));
                event.registerRenderBuffer(CustomRenderTypes.getCustomEntityGlintDirect(texture));
                event.registerRenderBuffer(CustomRenderTypes.getCustomArmorEntityGlint(texture));
            }
    
    *///?}
        }
    }
}
