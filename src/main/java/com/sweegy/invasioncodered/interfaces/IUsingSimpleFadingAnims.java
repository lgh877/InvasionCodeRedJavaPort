package com.sweegy.invasioncodered.interfaces;

import javax.annotation.Nullable;

public interface IUsingSimpleFadingAnims extends IUsingCustomVanillaAnimations {
    @Nullable
    SimpleFadingOutAnimation getFadingOutAnimation();

    void setFadingOutAnimation(@Nullable SimpleFadingOutAnimation animation);

    float getFadeInTime(float partialTicks);

    default void triggerFadeOut(float finalTime, float fadeOutTime,
                                int animIdx, float fadeOutSpeed) {
        setFadingOutAnimation(new SimpleFadingOutAnimation(
                finalTime, fadeOutTime, animIdx, fadeOutSpeed));
    }

    default void triggerFadeOut(float finalTime, float fadeOutTime, int animIdx) {
        triggerFadeOut(finalTime, fadeOutTime, animIdx, 1.0F);
    }

    default void triggerFadeOut(float finalTime, int animIdx) {
        triggerFadeOut(finalTime, SimpleFadingOutAnimation.DEFAULT_FADE_OUT, animIdx);
    }

    default void tickFadingAnim() {
        SimpleFadingOutAnimation animation = getFadingOutAnimation();
        if (animation == null) return;
        animation.tick();
        if (animation.isFinished()) {
            setFadingOutAnimation(null);
        }
    }

    default void clearFadingAnim() {
        setFadingOutAnimation(null);
    }
}
