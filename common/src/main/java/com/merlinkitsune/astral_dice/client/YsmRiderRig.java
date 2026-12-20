package com.merlinkitsune.astral_dice.client;

import java.lang.reflect.Method;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Maps the exported motorcycle tracks onto the standard YSM humanoid skeleton.
 * All distances here are model pixels. Read pivots once per mesh, never hold the
 * player, model or its animation state in the cache.
 */
final class YsmRiderRig {
    static final int STRIDE = 12; // local rotation, position, scale, YSM flags
    private static final Map<Object, YsmRiderRig> CACHE = new WeakHashMap<>();
    private static final YsmRiderRig UNSUPPORTED = new YsmRiderRig();
    private static final System.Logger LOG = System.getLogger("AstralDice/YSM");

    private record Bone(int offset, Vector3f pivot) {
        void reset(FloatBuffer out) {
            for (int i = 0; i < 6; i++) out.put(offset + i, 0);
            scale(out, 1);
        }

        void scale(FloatBuffer out, float scale) {
            for (int i = 6; i < 9; i++) out.put(offset + i, scale);
        }

        void rotation(FloatBuffer out, Quaternionf rotation) {
            Vector3f angles = rotation.getEulerAnglesZYX(new Vector3f());
            out.put(offset, angles.x).put(offset + 1, angles.y).put(offset + 2, angles.z);
        }

        void translate(FloatBuffer out, float x, float y, float z) {
            out.put(offset + 3, -x).put(offset + 4, y).put(offset + 5, z);
        }
    }

    /** Only the YSM 2.6.5 Java bridge knows the public getter names on its loader. */
    static YsmRiderRig lookup(Object mesh, String names, String x, String y, String z) {
        YsmRiderRig rig = CACHE.get(mesh);
        if (rig == null) {
            try {
                List<?> bones = (List<?>) mesh.getClass().getMethod(names).invoke(mesh);
                rig = bones.isEmpty() ? UNSUPPORTED : new YsmRiderRig(bones, names, x, y, z);
                if (!rig.supported()) rig = UNSUPPORTED;
            } catch (ReflectiveOperationException | RuntimeException failure) {
                LOG.log(System.Logger.Level.WARNING, "Unsupported YSM mesh, keeping its own ride pose", failure);
                rig = UNSUPPORTED;
            }
            CACHE.put(mesh, rig);
        }
        return rig == UNSUPPORTED ? null : rig;
    }

    private final Map<String, Bone> bones = new HashMap<>();
    private final int count;
    private final Bone body;
    private final Bone head;
    private final Bone[] neutral;
    private final Limb[] limbs;
    private final float modelScale;
    private final float torsoScale;

    private YsmRiderRig() {
        body = head = null;
        count = 0;
        neutral = new Bone[0];
        limbs = new Limb[0];
        modelScale = torsoScale = 1;
    }

    private YsmRiderRig(List<?> list, String names, String x, String y, String z)
            throws ReflectiveOperationException {
        count = list.size();
        Class<?> type = list.get(0).getClass();
        Method name = type.getMethod(names);
        Method px = type.getMethod(x), py = type.getMethod(y), pz = type.getMethod(z);
        for (int i = 0; i < count; i++) {
            Object b = list.get(i);
            Vector3f pivot = new Vector3f((float) px.invoke(b), (float) py.invoke(b), (float) pz.invoke(b));
            if (pivot.isFinite()) bones.put((String) name.invoke(b), new Bone(i * STRIDE, pivot));
        }
        body = bones.get("UpBody");
        head = bones.get("Head");
        // Clear only structural parents. Hair, expression, attachments, visibility and flags
        // stay on the source model. Do not reset cosmetic descendants of the mapped bones.
        neutral = List.of("GuiRoot", "MRoot", "Root", "MAllBody", "MAllbody", "AllBody", "MUpBody",
                "UpBody", "MUpperBody", "UpperBody", "MDownBody", "DownBody", "AllHead", "MHead",
                "Head", "MArm", "Arm", "Leg", "LeftShoulder", "RightShoulder",
                "MLeftArm", "MRightArm", "MLeftLeg", "MRightLeg", "RootAll", "AllRoot",
                "Player_Size", "CarRoot", "PlaneRoot", "LeftArm_size", "RightArm_size",
                "LeftArm_length", "RightArm_length", "LeftLeg_size", "RightLeg_size")
                .stream().filter(bones::containsKey).map(bones::get).toArray(Bone[]::new);
        modelScale = head == null ? 0 : 24 / head.pivot.y;
        torsoScale = head == null || body == null ? 0 : 12 / (head.pivot.y - body.pivot.y);
        limbs = new Limb[] {limb(true, true), limb(false, true), limb(true, false), limb(false, false)};
    }

    private Limb limb(boolean left, boolean arm) {
        String side = left ? "Left" : "Right";
        Bone upper = bones.get(side + (arm ? "Arm" : "Leg"));
        Bone lower = bones.get(side + (arm ? "ForeArm" : "LowerLeg"));
        Bone end = bones.get(side + (arm ? "Hand" : "Foot"));
        float sole = 0;
        if (!arm && lower != null && end != null) {
            // Only YSM's vanilla Alex/Steve shin rig has these knee and locator
            // pivots. Its rotated 4x6x4 shin meets the peg at a 1.788 px offset.
            boolean shinBoot = Math.abs(lower.pivot.y - 6.07942f) < 0.001f
                    && Math.abs(end.pivot.y - 1.07942f) < 0.001f
                    && Math.abs(Math.abs(end.pivot.x) - 2) < 0.001f;
            sole = shinBoot ? 1.788f : Math.max(1, Math.min(2.6f, end.pivot.y * modelScale));
        }
        return new Limb(upper, lower, end, left, arm, sole);
    }

    private boolean supported() {
        if (modelScale <= 0 || torsoScale <= 0 || !Float.isFinite(modelScale + torsoScale)
                || !bones.containsKey("Root")) return false;
        for (Limb limb : limbs) if (!limb.valid()) return false;
        return true;
    }

    int floats() {
        return count * STRIDE;
    }

    void apply(FloatBuffer out, Clip clip) {
        for (Bone bone : neutral) bone.reset(out);
        Vector3f root = clip.seat;
        bones.get("Root").translate(out, root.x - body.pivot.x, root.y - body.pivot.y, root.z - body.pivot.z);
        body.rotation(out, clip.body);
        body.scale(out, torsoScale);
        head.rotation(out, clip.head);
        head.scale(out, modelScale / torsoScale);
        for (Limb limb : limbs) limb.apply(out, clip, body.pivot, limb.arm ? torsoScale : 1, modelScale);
    }

    /** Retarget both segments, preserving the steering grip and footrest positions on
     * rigs with different shoulder widths, limb lengths and elbow/knee offsets. */
    private record Limb(Bone upper, Bone lower, Bone end, boolean left, boolean arm, float sole) {
        boolean valid() {
            return upper != null && lower != null && end != null
                    && upper.pivot.distanceSquared(lower.pivot) > 0.01f
                    && lower.pivot.distanceSquared(end.pivot) > 0.01f;
        }

        void apply(FloatBuffer out, Clip clip, Vector3f hip, float parentScale, float modelScale) {
            upper.reset(out);
            lower.reset(out);
            end.reset(out);
            Chain chain = arm ? (left ? clip.leftArm : clip.rightArm) : (left ? clip.leftLeg : clip.rightLeg);
            float sign = left ? -1 : 1;
            Vector3f shoulder = new Vector3f(upper.pivot).sub(hip).mul(parentScale);
            Vector3f upperRest = new Vector3f(lower.pivot).sub(upper.pivot);
            Vector3f lowerRest = new Vector3f(end.pivot).sub(lower.pivot);
            float upperLength = upperRest.length(), lowerLength = lowerRest.length();
            Vector3f first = new Vector3f(0, arm ? -4.62f : -6, 0).rotate(chain.upper);
            Vector3f second;
            // Contact points relative to the moving seat (0, 16.15, 3.5). Keep the
            // authored elbows and knees, then aim the entire distal segment at contact.
            // Moving just the hand locator leaves meshes skinned to the forearm behind.
            if (arm) {
                first.add(sign * 6, 10, 0).sub(shoulder);
                // Grip centre (6.72, 18.37, -7.07). A relatively long forearm puts
                // more of the visible palm below its pivot. Bound the fit for custom rigs.
                float lift = Math.max(0.65f, Math.min(1.75f, 1.5f * lowerLength / upperLength - 0.25f));
                second = new Vector3f(sign * 6.72f, 2.22f + lift, -10.57f);
                clip.body.transformInverse(second).sub(shoulder).sub(first);
            } else {
                Vector3f origin = new Vector3f(chain.offset).add(sign * 2, 0, 0);
                upper.translate(out, origin.x - shoulder.x, origin.y - shoulder.y, origin.z - shoulder.z);
                // Peg top is at y=6.295. Keep the sole on it even with an offset ankle.
                float ankle = Math.max(-0.8f, Math.min(0.8f, end.pivot.z * modelScale));
                second = new Vector3f(sign * 5.95f, sole - 9.855f, 0.5f + ankle).sub(origin).sub(first);
            }
            Quaternionf fore = new Quaternionf(chain.upper).mul(chain.lower);
            if (first.lengthSquared() < 0.01f || second.lengthSquared() < 0.01f) return;
            float a = first.length() / upperLength;
            float b = second.length() / lowerLength;
            Quaternionf u = align(upperRest, first, chain.upper);
            Quaternionf v = align(lowerRest, second, fore);
            upper.rotation(out, u);
            lower.rotation(out, new Quaternionf(u).invert().mul(v));
            end.rotation(out, new Quaternionf(v).invert().mul(fore).mul(chain.end));
            upper.scale(out, a / parentScale);
            lower.scale(out, b / a);
            end.scale(out, modelScale / b);
        }

        private static Quaternionf align(Vector3f rest, Vector3f target, Quaternionf planned) {
            return new Quaternionf().rotationTo(rest.rotate(planned), target).mul(planned);
        }
    }

    private static final class Chain {
        final Quaternionf upper = new Quaternionf();
        final Quaternionf lower = new Quaternionf();
        final Quaternionf end = new Quaternionf();
        final Vector3f offset = new Vector3f();
    }

    /** One sample per rider, shared by all texture and shader passes for this draw. */
    static final class Clip implements MotorcyclePose.Sink {
        private final Quaternionf body = new Quaternionf(), head = new Quaternionf();
        private final Chain leftArm = new Chain(), rightArm = new Chain();
        private final Chain leftLeg = new Chain(), rightLeg = new Chain();
        private final Vector3f seat = new Vector3f(0, 12, 0);

        @Override
        public void apply(String name, boolean rotation, float x, float y, float z) {
            if (!rotation) {
                switch (name) {
                    case "rider_root" -> seat.set(-x, 12 + y, z);
                    case "rider_left_thigh" -> leftLeg.offset.set(-x, y, z);
                    case "rider_right_thigh" -> rightLeg.offset.set(-x, y, z);
                }
                return;
            }
            Quaternionf joint = switch (name) {
                case "rider_body" -> body;
                case "rider_head" -> head;
                case "rider_left_arm" -> leftArm.upper;
                case "rider_left_forearm" -> leftArm.lower;
                case "rider_left_hand" -> leftArm.end;
                case "rider_right_arm" -> rightArm.upper;
                case "rider_right_forearm" -> rightArm.lower;
                case "rider_right_hand" -> rightArm.end;
                case "rider_left_thigh" -> leftLeg.upper;
                case "rider_left_shin" -> leftLeg.lower;
                case "rider_left_boot" -> leftLeg.end;
                case "rider_right_thigh" -> rightLeg.upper;
                case "rider_right_shin" -> rightLeg.lower;
                case "rider_right_boot" -> rightLeg.end;
                default -> null;
            };
            if (joint != null) joint.rotationZYX(z, y, x);
        }
    }
}
