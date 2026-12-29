

package com.sweegy.invasioncodered.util.animation;

import org.joml.Vector3f;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationDefinition;

public class AnimUtil {
	public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

	public static void animateWalkAmplitude(HierarchicalModel<?> model, AnimationDefinition animDef, float limbSwing, float speed, float amplitude) {
		long i = (long) (limbSwing * 50.0F * speed);
		float f = amplitude;
		KeyframeAnimations.animate(model, animDef, i, f, ANIMATION_VECTOR_CACHE);
	}
}