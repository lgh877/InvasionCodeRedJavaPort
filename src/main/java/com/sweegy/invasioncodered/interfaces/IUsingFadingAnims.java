

package com.sweegy.invasioncodered.interfaces;

import java.util.List;

public interface IUsingFadingAnims extends IUsingCustomVanillaAnimations {
	List<FadingOutAnimation> getFadingAnims();

	float getFadeInTime(float partialTicks);
}