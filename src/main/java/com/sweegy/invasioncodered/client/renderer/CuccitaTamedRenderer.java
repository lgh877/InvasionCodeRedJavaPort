package com.sweegy.invasioncodered.client.renderer;

import com.sweegy.invasioncodered.client.model.CuccitaTamedAnimatedModel;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelCuccita;
import com.sweegy.invasioncodered.entity.cuccita.CuccitaTamedEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CuccitaTamedRenderer extends MobRenderer<CuccitaTamedEntity, CuccitaTamedAnimatedModel> {
    private static final ResourceLocation ENTITY_TEXTURE =
            ResourceLocation.tryParse("invasioncodered:textures/entities/cuccita.png");

    public CuccitaTamedRenderer(EntityRendererProvider.Context context) {
        super(context,
                new CuccitaTamedAnimatedModel(context.bakeLayer(ModelCuccita.LAYER_LOCATION)),
                0.5F);
    }

    @Override
    protected void setupRotations(CuccitaTamedEntity entity, PoseStack poseStack,
                                  //? if <1.21.1 {
                                  float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
                                  //?} else {
                                  
                                  /*float ageInTicks, float rotationYaw, float partialTicks, float scale) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks, scale);
                                  
                                  *///?}
        float pitch = entity.getPouncePitch(partialTicks);
        if (Math.abs(pitch) > 0.001F) {
            float centerY = entity.getBbHeight() * 0.5F;
            poseStack.translate(0.0D, centerY, 0.0D);
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
            poseStack.translate(0.0D, -centerY, 0.0D);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CuccitaTamedEntity entity) {
        return ENTITY_TEXTURE;
    }
}
