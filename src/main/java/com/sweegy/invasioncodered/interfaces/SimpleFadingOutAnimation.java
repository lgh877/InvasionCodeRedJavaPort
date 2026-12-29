package com.sweegy.invasioncodered.interfaces;

import net.minecraft.util.Mth;

public final class SimpleFadingOutAnimation {
    public static final float DEFAULT_FADE_OUT = 5.0F;

    public final int animIdx;
    public final float finalTime;
    public final float maxFadeOutTime;
    public final float fadeOutSpeed;

    private float remainingFadeOutTime;

    public SimpleFadingOutAnimation(float finalTime, float fadeOutTime,
                                    int animIdx, float fadeOutSpeed) {
        if (!Float.isFinite(finalTime) || !Float.isFinite(fadeOutTime)
                || !Float.isFinite(fadeOutSpeed) || fadeOutSpeed <= 0.0F) {
            throw new IllegalArgumentException("Animation times must be finite; fadeOutSpeed must be positive");
        }
        this.finalTime = Math.max(0.0F, finalTime);
        this.animIdx = animIdx;
        this.maxFadeOutTime = Math.max(0.0F, fadeOutTime);
        this.remainingFadeOutTime = this.maxFadeOutTime;
        this.fadeOutSpeed = fadeOutSpeed;
    }

    public SimpleFadingOutAnimation(float finalTime, float fadeOutTime, int animIdx) {
        this(finalTime, fadeOutTime, animIdx, 1.0F);
    }

    public SimpleFadingOutAnimation(float finalTime, int animIdx) {
        this(finalTime, DEFAULT_FADE_OUT, animIdx);
    }

    public void tick() {
        remainingFadeOutTime = Math.max(0.0F, remainingFadeOutTime - fadeOutSpeed);
    }

    public boolean isFinished() {
        return remainingFadeOutTime <= 0.0F;
    }

    public float getFadeProgress(float partialTicks) {
        if (maxFadeOutTime <= 0.0F) return 0.0F;
        float remaining = remainingFadeOutTime - Mth.clamp(partialTicks, 0.0F, 1.0F) * fadeOutSpeed;
        return Mth.clamp(remaining / maxFadeOutTime, 0.0F, 1.0F);
    }

    public float getRemainingFadeOutTime() {
        return remainingFadeOutTime;
    }
}
