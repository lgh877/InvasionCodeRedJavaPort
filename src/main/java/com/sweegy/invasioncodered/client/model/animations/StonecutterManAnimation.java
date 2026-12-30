package com.sweegy.invasioncodered.client.model.animations;

import net.minecraft.client.animation.AnimationDefinition;
import java.util.Map;

/**
 * StoneCutterMan's Bedrock keyframes, converted once to vanilla animation
 * definitions on the client. This is not a GeckoLib resource or animation loader.
 */
public final class StonecutterManAnimation {
    private static final Map<String, AnimationDefinition> DEFINITIONS =
            ICRAnimationLoader.load("stonecutterman.animation.json", StonecutterManAnimation::modelBone);

    private StonecutterManAnimation() {}

    public static AnimationDefinition get(String name) {
        AnimationDefinition definition = DEFINITIONS.get(name);
        if (definition == null) {
            throw new IllegalArgumentException("Unknown StoneCutterMan animation: " + name);
        }
        return definition;
    }

    private static String modelBone(String name) {
        // Match the actual ModelStonecutterMan hierarchy, not the Bedrock bone names.
        return switch (name) {
            case "Main" -> "whole";
            case "Body" -> "bone3";
            case "Chainsaw_Hat" -> "ChainsawHat";
            // stun1 also names LeftSaw; stun2 also names RightSaw.
            case "saw" -> "RightSaw";
            case "saw2" -> "LeftSaw";
            case "whole", "bone3", "ChainsawHat", "trueHead", "head", "nose",
                    "RightArm", "LeftArm", "RightSaw", "LeftSaw", "bone", "LeftLeg", "RightLeg" -> name;
            default -> throw new IllegalArgumentException("Unknown StoneCutterMan bone: " + name);
        };
    }

    // Preserve existing public names and expose all imported clips.
    public static final AnimationDefinition dead = get("dead");
    public static final AnimationDefinition pose = get("pose");
    public static final AnimationDefinition idle = get("idle");
    public static final AnimationDefinition runningpose = get("runningpose");
    public static final AnimationDefinition running = get("running");
    public static final AnimationDefinition running_no_arms = get("running_no_arms");
    public static final AnimationDefinition attack = get("attack");
    public static final AnimationDefinition attack2 = get("attack2");
    public static final AnimationDefinition attack3 = get("attack3");
    public static final AnimationDefinition ram = get("ram");
    public static final AnimationDefinition air = get("air");
    public static final AnimationDefinition spam = get("spam");
    public static final AnimationDefinition spin = get("spin");
    public static final AnimationDefinition intro = get("intro");
    public static final AnimationDefinition intro_ram = get("intro_ram");
    public static final AnimationDefinition knocked = get("knocked");
    public static final AnimationDefinition knocked2 = get("knocked2");
    public static final AnimationDefinition knocked3 = get("knocked3");
    public static final AnimationDefinition sidemove = get("sidemove");
    public static final AnimationDefinition sidemove2 = get("sidemove2");
    public static final AnimationDefinition sidemoveair = get("sidemoveair");
    public static final AnimationDefinition sidemoveair2 = get("sidemoveair2");
    public static final AnimationDefinition airland = get("airland");
    public static final AnimationDefinition digattack = get("digattack");
    public static final AnimationDefinition uppercut = get("uppercut");
    public static final AnimationDefinition explode = get("explode");
    public static final AnimationDefinition roll = get("roll");
    public static final AnimationDefinition prepare_spin = get("prepare_spin");
    public static final AnimationDefinition kick = get("kick");
    public static final AnimationDefinition doubleattack = get("doubleattack");
    public static final AnimationDefinition doubleattack2 = get("doubleattack2");
    public static final AnimationDefinition dirtattack = get("dirtattack");
    public static final AnimationDefinition divedown = get("divedown");
    public static final AnimationDefinition dig = get("dig");
    public static final AnimationDefinition upperprep = get("upperprep");
    public static final AnimationDefinition combo2 = get("combo2");
    public static final AnimationDefinition stun1 = get("stun1");
    public static final AnimationDefinition stun2 = get("stun2");
    public static final AnimationDefinition stun3 = get("stun3");
    public static final AnimationDefinition Explode = explode; // Legacy name
}
