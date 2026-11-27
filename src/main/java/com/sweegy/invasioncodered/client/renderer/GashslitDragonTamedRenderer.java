package com.sweegy.invasioncodered.client.renderer;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.HierarchicalModel;

import com.sweegy.invasioncodered.entity.gashslit.GashslitDragonTamedEntity;
import com.sweegy.invasioncodered.client.model.animations.GashslitDragonAnimation;
import com.sweegy.invasioncodered.client.model.unprocessed.ModelGashslitDragon;

public class GashslitDragonTamedRenderer extends MobRenderer<GashslitDragonTamedEntity, ModelGashslitDragon<GashslitDragonTamedEntity>> {
    private final ResourceLocation entityTexture = ResourceLocation.tryParse("invasioncodered:textures/entities/gashslitdragon.png");

	public GashslitDragonTamedRenderer(EntityRendererProvider.Context context) {
		super(context, new AnimatedModel(context.bakeLayer(ModelGashslitDragon.LAYER_LOCATION)), 0.5f);
	}

	@Override
	public ResourceLocation getTextureLocation(GashslitDragonTamedEntity entity) {
		return entityTexture;
	}

	private static final class AnimatedModel extends ModelGashslitDragon<GashslitDragonTamedEntity> {
		private final ModelPart root;
		private final HierarchicalModel<GashslitDragonTamedEntity> animator = new HierarchicalModel<GashslitDragonTamedEntity>() {
			@Override
			public ModelPart root() {
				return root;
			}

			@Override
			public void setupAnim(GashslitDragonTamedEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
				this.root().getAllParts().forEach(ModelPart::resetPose);
				float partialTicks = net.minecraft.util.Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
				this.animateWalk(GashslitDragonAnimation.fly, entity.getAnimationTicks(partialTicks), 0.5f, 1f, 1f);
				this.animateWalk(GashslitDragonAnimation.shoot, 1f, entity.getShootAnimation(partialTicks), 1f, 1f);
			}
		};

		public AnimatedModel(ModelPart root) {
			super(root);
			this.root = root;
		}

		@Override
		public void setupAnim(GashslitDragonTamedEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
			animator.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
			super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks,
                    entity.isHovering() && !entity.isReturningToHover() && !entity.getShootingState() ? 0.0F : netHeadYaw,
                    entity.isHovering() && !entity.isReturningToHover() && !entity.getShootingState() ? 0.0F : headPitch);
		}
	}
}