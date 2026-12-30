package com.sweegy.invasioncodered.client.model.animations;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.util.function.UnaryOperator;

/** Loads packaged numeric Bedrock keyframes into vanilla client animation definitions. */
public final class ICRAnimationLoader {
    private static final String ROOT = "/assets/invasioncodered/invasioncodred_animations/";

    private ICRAnimationLoader() {}

    public static Map<String, AnimationDefinition> load(String fileName) {
        return load(fileName, UnaryOperator.identity());
    }

    public static Map<String, AnimationDefinition> load(String fileName, UnaryOperator<String> boneMapper) {
        Objects.requireNonNull(fileName, "fileName");
        Objects.requireNonNull(boneMapper, "boneMapper");
        if (!fileName.matches("[a-z0-9_./-]+\\.json") || fileName.startsWith("/") || fileName.contains("..")) {
            throw new IllegalArgumentException("Invalid animation resource: " + fileName);
        }
        String resource = ROOT + fileName;
        try (InputStream input = ICRAnimationLoader.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IOException("Missing packaged animation resource");
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return parse(reader, boneMapper);
            }
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException("Unable to load animations from " + resource, ex);
        }
    }

    private static Map<String, AnimationDefinition> parse(Reader reader, UnaryOperator<String> boneMapper) {
        JsonObject clips = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations");
        Map<String, AnimationDefinition> result = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : clips.entrySet()) {
            try {
                result.put(entry.getKey(), parseClip(entry.getValue().getAsJsonObject(), boneMapper));
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("Invalid animation '" + entry.getKey() + "'", ex);
            }
        }
        return Map.copyOf(result);
    }

    private record Track(String bone, Kind kind, List<Frame> frames) {}
    private record Frame(float time, Vector3f pre, Vector3f post, boolean catmullRom) {}

    private static AnimationDefinition parseClip(JsonObject clip, UnaryOperator<String> boneMapper) {
        boolean looping = false;
        if (clip.has("loop")) {
            JsonElement loop = clip.get("loop");
            if (loop.isJsonPrimitive() && loop.getAsJsonPrimitive().isBoolean()) {
                looping = loop.getAsBoolean();
            } else if (!loop.isJsonPrimitive() || !loop.getAsJsonPrimitive().isString()
                    || !"hold_on_last_frame".equals(loop.getAsString())) {
                throw new IllegalArgumentException("Unsupported loop value: " + loop);
            }
        }

        List<Track> tracks = new ArrayList<>();
        Set<String> mappedTracks = new HashSet<>();
        float lastKey = 0.0F;
        for (Map.Entry<String, JsonElement> bone : clip.getAsJsonObject("bones").entrySet()) {
            String modelBone = Objects.requireNonNull(boneMapper.apply(bone.getKey()), "Mapped bone name");
            if (modelBone.isBlank()) throw new IllegalArgumentException("Empty mapped bone name");
            for (Map.Entry<String, JsonElement> channel : bone.getValue().getAsJsonObject().entrySet()) {
                Kind kind = Kind.fromName(channel.getKey());
                if (!mappedTracks.add(modelBone + "/" + kind)) {
                    throw new IllegalArgumentException("Duplicate mapped animation channel: " + modelBone + "/" + kind);
                }
                List<Frame> frames = parseFrames(channel.getValue(), kind);
                lastKey = Math.max(lastKey, frames.get(frames.size() - 1).time());
                tracks.add(new Track(modelBone, kind, frames));
            }
        }

        float length = clip.has("animation_length") ? number(clip.get("animation_length")) : lastKey;
        if (length < lastKey || length < 0.0F) {
            throw new IllegalArgumentException("Animation length " + length + " precedes final key " + lastKey);
        }
        AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(length);
        // Vanilla computes elapsedTime % length for loops; static poses must not loop at length zero.
        // Non-looping definitions (including hold_on_last_frame) hold their endpoint until the
        // existing action/fade controller stops applying that definition.
        if (looping && length > 0.0F) builder.looping();
        for (Track track : tracks) {
            builder.addAnimation(track.bone(), new AnimationChannel(track.kind().target, toKeyframes(track.frames())));
        }
        return builder.build();
    }

    private enum Kind {
        ROTATION(AnimationChannel.Targets.ROTATION),
        POSITION(AnimationChannel.Targets.POSITION),
        SCALE(AnimationChannel.Targets.SCALE);

        private final AnimationChannel.Target target;
        Kind(AnimationChannel.Target target) { this.target = target; }

        static Kind fromName(String name) {
            return switch (name) {
                case "rotation" -> ROTATION;
                case "position" -> POSITION;
                case "scale" -> SCALE;
                default -> throw new IllegalArgumentException("Unsupported animation channel: " + name);
            };
        }

        Vector3f convert(float x, float y, float z) {
            // Use the same coordinate and scale conventions as the existing Java exports:
            // degrees -> radians, Bedrock position Y -> model Y-down, and scale -> additive offset.
            return switch (this) {
                case ROTATION -> KeyframeAnimations.degreeVec(x, y, z);
                case POSITION -> KeyframeAnimations.posVec(x, y, z);
                case SCALE -> KeyframeAnimations.scaleVec(x, y, z);
            };
        }
    }

    private static List<Frame> parseFrames(JsonElement channel, Kind kind) {
        List<Frame> frames = new ArrayList<>();
        if (channel.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : channel.getAsJsonObject().entrySet()) {
                float time = Float.parseFloat(entry.getKey());
                if (!Float.isFinite(time) || time < 0.0F) {
                    throw new IllegalArgumentException("Invalid keyframe time: " + entry.getKey());
                }
                frames.add(parseFrame(time, entry.getValue(), kind));
            }
            frames.sort(Comparator.comparingDouble(Frame::time));
        } else {
            frames.add(parseFrame(0.0F, channel, kind));
        }
        if (frames.isEmpty()) throw new IllegalArgumentException("Empty animation channel");
        for (int i = 1; i < frames.size(); i++) {
            if (frames.get(i).time() <= frames.get(i - 1).time()) {
                throw new IllegalArgumentException("Duplicate animation keyframe time");
            }
        }
        // A first key with a discontinuity and a positive timestamp needs an incoming pose at t=0.
        Frame first = frames.get(0);
        if (first.time() > 0.0F && !first.pre().equals(first.post())) {
            frames.add(0, new Frame(0.0F, first.pre(), first.pre(), false));
        }
        return frames;
    }

    private static Frame parseFrame(float time, JsonElement value, Kind kind) {
        if (!value.isJsonObject()) {
            Vector3f v = vector(value, kind);
            return new Frame(time, v, v, false);
        }
        JsonObject key = value.getAsJsonObject();
        if (!key.has("pre") && !key.has("post")) {
            throw new IllegalArgumentException("A keyframe object requires pre or post");
        }
        Vector3f pre = vector(key.has("pre") ? key.get("pre") : key.get("post"), kind);
        Vector3f post = vector(key.has("post") ? key.get("post") : key.get("pre"), kind);
        String mode = key.has("lerp_mode") ? key.get("lerp_mode").getAsString() : "linear";
        boolean catmull = switch (mode) {
            case "linear" -> false;
            case "catmullrom" -> true;
            default -> throw new IllegalArgumentException("Unsupported interpolation: " + mode);
        };
        return new Frame(time, pre, post, catmull);
    }

    private static Vector3f vector(JsonElement value, Kind kind) {
        if (value.isJsonArray()) {
            JsonArray array = value.getAsJsonArray();
            if (array.size() != 3) throw new IllegalArgumentException("Expected a three-component vector");
            return kind.convert(number(array.get(0)), number(array.get(1)), number(array.get(2)));
        }
        if (kind == Kind.SCALE) {
            float scale = number(value);
            return kind.convert(scale, scale, scale);
        }
        throw new IllegalArgumentException("Expected a numeric vector (Molang expressions are not supported)");
    }

    private static float number(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Expected a numeric value: " + value);
        }
        float result = value.getAsFloat();
        if (!Float.isFinite(result)) throw new IllegalArgumentException("Non-finite animation value");
        return result;
    }

    private static Keyframe[] toKeyframes(List<Frame> frames) {
        int size = frames.size();
        Keyframe[] keys = new Keyframe[size];
        boolean hasDiscontinuity = frames.stream().anyMatch(frame -> !frame.pre().equals(frame.post()));
        Vector3f[] incoming = hasDiscontinuity ? new Vector3f[size] : null;
        if (incoming != null) {
            for (int i = 0; i < size; i++) incoming[i] = frames.get(i).pre();
        }
        for (int i = 0; i < size; i++) {
            Frame frame = frames.get(i);
            AnimationChannel.Interpolation interpolation = incoming != null
                    ? splitInterpolation(incoming, frame.catmullRom())
                    : frame.catmullRom() ? AnimationChannel.Interpolations.CATMULLROM
                    : AnimationChannel.Interpolations.LINEAR;
            keys[i] = new Keyframe(frame.time(), frame.post(), interpolation);
        }
        return keys;
    }

    /**
     * Bedrock can jump at a timestamp: interpolate from the previous post to the
     * next pre, then use the next post at the timestamp itself. Vanilla channels
     * have a single vector per key, so preserve the incoming vectors in the
     * interpolation instead of inventing extra timestamps or discarding pre.
     */
    private static AnimationChannel.Interpolation splitInterpolation(Vector3f[] incoming, boolean catmull) {
        return (dest, progress, keys, start, end, weight) -> {
            Vector3f from = keys[start].target();
            if (start == end || progress <= 0.0F) return dest.set(from).mul(weight);
            if (progress >= 1.0F) return dest.set(keys[end].target()).mul(weight);
            Vector3f to = incoming[end];
            if (!catmull) return dest.set(from).lerp(to, progress).mul(weight);

            Vector3f before = keys[Math.max(0, start - 1)].target();
            Vector3f after = incoming[Math.min(keys.length - 1, end + 1)];
            return dest.set(
                    catmullRom(progress, before.x, from.x, to.x, after.x),
                    catmullRom(progress, before.y, from.y, to.y, after.y),
                    catmullRom(progress, before.z, from.z, to.z, after.z)
            ).mul(weight);
        };
    }

    private static float catmullRom(float t, float a, float b, float c, float d) {
        return 0.5F * (2.0F * b + (c - a) * t
                + (2.0F * a - 5.0F * b + 4.0F * c - d) * t * t
                + (3.0F * b - a - 3.0F * c + d) * t * t * t);
    }

}
