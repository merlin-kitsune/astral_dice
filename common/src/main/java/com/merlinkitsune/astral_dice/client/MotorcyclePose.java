package com.merlinkitsune.astral_dice.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.merlinkitsune.astral_dice.entity.AbstractMotorcycle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;

/**
 * Distance clock for the two Blockbench exports. Sample the same phase in both render passes
 * so stopping, reversing or switching between first and third person never desynchronises them.
 * Only the position and rotation channels and the two easings used by these clips are needed.
 */
final class MotorcyclePose {
    // Outer skin cubes follow their own animated parent and the player's synced layer flags.
    static final Map<String, PlayerModelPart> OVERLAYS = Map.ofEntries(
            Map.entry("rider_head_overlay", PlayerModelPart.HAT),
            Map.entry("rider_body_overlay", PlayerModelPart.JACKET),
            Map.entry("rider_root_overlay", PlayerModelPart.JACKET),
            Map.entry("rider_left_arm_overlay", PlayerModelPart.LEFT_SLEEVE),
            Map.entry("rider_left_forearm_overlay", PlayerModelPart.LEFT_SLEEVE),
            Map.entry("rider_left_hand_overlay", PlayerModelPart.LEFT_SLEEVE),
            Map.entry("rider_left_thigh_overlay", PlayerModelPart.LEFT_PANTS_LEG),
            Map.entry("rider_left_shin_overlay", PlayerModelPart.LEFT_PANTS_LEG),
            Map.entry("rider_left_boot_overlay", PlayerModelPart.LEFT_PANTS_LEG),
            Map.entry("rider_right_arm_overlay", PlayerModelPart.RIGHT_SLEEVE),
            Map.entry("rider_right_forearm_overlay", PlayerModelPart.RIGHT_SLEEVE),
            Map.entry("rider_right_hand_overlay", PlayerModelPart.RIGHT_SLEEVE),
            Map.entry("rider_right_thigh_overlay", PlayerModelPart.RIGHT_PANTS_LEG),
            Map.entry("rider_right_shin_overlay", PlayerModelPart.RIGHT_PANTS_LEG),
            Map.entry("rider_right_boot_overlay", PlayerModelPart.RIGHT_PANTS_LEG));

    static int visibleLayers(Player player) {
        int flags = 0;
        for (PlayerModelPart part : PlayerModelPart.values()) {
            if (player.isModelPartShown(part)) flags |= part.getMask();
        }
        return flags;
    }

    // Apply after yaw. Rotating about the axle keeps the two tyre centres at
    // equal distances from the frame origin while the chassis follows a slope.
    record Slope(float pitch, float lift) {
        static final Slope FLAT = new Slope(0, 0);

        static Slope sample(AbstractMotorcycle bike, float partial) {
            float pitch = bike.slopePitch(partial), lift = bike.slopeLift(partial);
            return pitch == 0 && lift == 0 ? FLAT : new Slope(pitch, lift);
        }

        void apply(PoseStack stack) {
            if (pitch == 0 && lift == 0) return;
            stack.translate(0, lift + AbstractMotorcycle.TYRE_RADIUS, 0);
            stack.mulPose(Axis.XP.rotation(pitch));
            stack.translate(0, -AbstractMotorcycle.TYRE_RADIUS, 0);
        }
    }

    interface Sink {
        void apply(String bone, boolean rotation, float x, float y, float z);
    }

    private record Key(float time, boolean ease, float x, float y, float z) {
        static Key read(float time, boolean rotation, JsonObject key) {
            JsonArray v = key.getAsJsonArray("vector");
            float factor = rotation ? (float)Math.PI / 180 : 1;
            float xy = rotation ? -factor : factor; // GeckoLib converts Bedrock X/Y rotation signs.
            boolean ease = key.has("easing") && "easeInOutSine".equals(key.get("easing").getAsString());
            return new Key(time, ease, xy * v.get(0).getAsFloat(), xy * v.get(1).getAsFloat(),
                    factor * v.get(2).getAsFloat());
        }
    }

    private record Track(String name, boolean rotation, Key[] keys) {
        void sample(float time, Sink sink) {
            Key a = keys[0];
            for (int i = 1; i < keys.length; i++) {
                Key b = keys[i];
                if (time <= b.time) {
                    float t = Math.max(0, (time - a.time) / (b.time - a.time));
                    if (b.ease) t = (float)(0.5 - 0.5 * Math.cos(Math.PI * t));
                    sink.apply(name, rotation, a.x + (b.x - a.x) * t,
                            a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
                    return;
                }
                a = b;
            }
            sink.apply(name, rotation, a.x, a.y, a.z);
        }
    }

    private final List<Track> tracks = new ArrayList<>();
    private final float length;

    // Entity renderers are rebuilt on resource reload. Never parse JSON during a render.
    MotorcyclePose(Reader input, String clip) {
        try (input) {
            JsonObject animation = JsonParser.parseReader(input).getAsJsonObject()
                    .getAsJsonObject("animations").getAsJsonObject(clip);
            length = animation.get("animation_length").getAsFloat();
            animation.getAsJsonObject("bones").entrySet().forEach(entry -> {
                JsonObject bone = entry.getValue().getAsJsonObject();
                if (bone.has("rotation")) add(entry.getKey(), true, bone.getAsJsonObject("rotation"));
                if (bone.has("position")) add(entry.getKey(), false, bone.getAsJsonObject("position"));
            });
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void add(String bone, boolean rotation, JsonObject channel) {
        List<Key> keys = new ArrayList<>();
        if (channel.has("vector")) {
            keys.add(Key.read(0, rotation, channel));
        } else {
            channel.entrySet().forEach(e -> keys.add(Key.read(Float.parseFloat(e.getKey()), rotation, e.getValue().getAsJsonObject())));
            keys.sort(Comparator.comparingDouble(Key::time));
        }
        tracks.add(new Track(bone, rotation, keys.toArray(Key[]::new)));
    }

    void sample(float phase, Sink sink) {
        for (Track track : tracks) track.sample(phase * length, sink);
    }
}
