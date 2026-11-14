package com.sweegy.invasioncodered.client.renderer;

import com.sweegy.invasioncodered.client.model.CuccitaTamedAnimatedModel;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelCuccita;
import com.sweegy.invasioncodered.entity.cuccita.CuccitaTamedEntity;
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
    public ResourceLocation getTextureLocation(CuccitaTamedEntity entity) {
        return ENTITY_TEXTURE;
    }
}
