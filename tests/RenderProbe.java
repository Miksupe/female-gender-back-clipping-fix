package local.fgmbackclip.test;

import com.wildfire.main.config.Configuration;
import com.wildfire.main.entitydata.Breasts;
import com.wildfire.render.BreastSide;
import com.wildfire.render.GenderLayer;
import com.wildfire.render.GenderArmorLayer;
import com.wildfire.render.WildfireModelRenderer.ModelBox;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10055;
import net.minecraft.class_155;
import net.minecraft.class_2966;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_5605;
import net.minecraft.class_5607;
import net.minecraft.class_591;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RenderProbe extends GenderLayer<class_10055, class_591> {
    private static final float BACK_Z = 2f / 16;
    private static final float EPSILON = 0.00002f;

    private RenderProbe(class_591 model) {
        super(() -> model);
    }

    public static void run() {
        class_155.method_36208();
        class_2966.method_12851();
        Breasts settings = new Breasts();
        float max = Configuration.BUST_SIZE.getMaxInclusive();
        if (max != 2f) {
            throw new AssertionError("Expected So Big to set the limit to 2.0, got " + max);
        }

        class_591 model = new class_591(
            class_5607.method_32110(class_591.method_32028(new class_5605(0f), true), 64, 64)
                .method_32109(), true);
        RenderProbe skin = new RenderProbe(model);
        ArmorProbe armor = new ArmorProbe(model);
        class_10055 state = new class_10055();
        state.field_53544 = true;
        int clipped = 0;
        float worst = Float.NEGATIVE_INFINITY;
        int scenarios = 0;

        for (boolean unified : new boolean[] {false, true}) {
            settings.updateUniboob(unified);
            for (float size : new float[] {0.15f, 0.96202534f, max}) {
                for (boolean animated : new boolean[] {false, true}) {
                    for (float offsetZ : new float[] {0f, 2f}) {
                        skin.pose(settings, size, offsetZ, animated);
                        armor.pose(settings, size, offsetZ, animated);
                        class_4587 matrices = new class_4587();
                        matrices.method_46416(2.4f, -0.3f, 1.1f);
                        matrices.method_22907(new Quaternionf().rotateY(0.7f));
                        matrices.method_22905(-1.3f, -1.3f, 1.3f);
                        model.field_3391.field_3656 = animated ? 3.2f : 0f;
                        model.field_3391.field_3654 = animated ? 0.5f : 0f;
                        Matrix4f inverseTorso = new Matrix4f(matrices.method_23760().method_23761())
                            .translate(0f, model.field_3391.field_3656 / 16, 0f)
                            .rotateX(model.field_3391.field_3654).invertAffine();
                        TexturePass[] passes = {
                            new TexturePass("skin", skin, false),
                            new TexturePass("jacket", skin, true),
                            new TexturePass("armor", armor, false),
                            new TexturePass("trim", armor, true)
                        };
                        for (TexturePass pass : passes) {
                            List<Vector3f> original = draw(pass, state, model, matrices, false);
                            List<Vector3f> actual = draw(pass, state, model, matrices, true);
                            if (original.size() != actual.size() || actual.isEmpty()) {
                                throw new AssertionError("Vertex count changed in " + pass.name());
                            }
                            for (int i = 0; i < original.size(); i++) {
                                Vector3f before = inverseTorso.transformPosition(original.get(i));
                                Vector3f after = inverseTorso.transformPosition(actual.get(i));
                                worst = Math.max(worst, after.z);
                                if (before.z > BACK_Z) {
                                    clipped++;
                                }
                                if (after.z >= BACK_Z + EPSILON
                                    || Math.abs(before.x - after.x) > EPSILON
                                    || Math.abs(before.y - after.y) > EPSILON
                                    || (before.z < BACK_Z - 0.001f && Math.abs(before.z - after.z) > EPSILON)) {
                                    throw new AssertionError(String.format(
                                        "%s size %.3f, unified=%s, animated=%s, Z offset %.1f: torso Z %.5f -> %.5f (back %.5f)",
                                        pass.name(), size, unified, animated, offsetZ, before.z, after.z, BACK_Z));
                                }
                            }
                            scenarios++;
                        }
                    }
                }
            }
        }
        if (clipped == 0) {
            throw new AssertionError("The fixtures never reproduced the protrusion");
        }
        System.out.printf("PASS: %d layer scenarios, %d originally protruding vertices, max Z %.5f, So Big limit %.1f%n",
            scenarios, clipped, worst, max);
    }

    private static List<Vector3f> draw(
        TexturePass pass, class_10055 state, class_591 model, class_4587 matrices, boolean scoped
    ) {
        List<Vector3f> vertices = new ArrayList<>();
        class_4588 sink = (class_4588) Proxy.newProxyInstance(RenderProbe.class.getClassLoader(),
            new Class<?>[] {class_4588.class}, (proxy, method, args) -> {
                if (method.getName().equals("method_23919")) {
                    vertices.add(new Vector3f((float) args[0], (float) args[1], (float) args[2]));
                }
                return null;
            });
        if (pass.layer() instanceof RenderProbe skin) {
            skin.draw(state, model, matrices, pass.extra(), scoped, sink);
        } else {
            ((ArmorProbe) pass.layer()).draw(state, model, matrices, pass.extra(), scoped, sink);
        }
        return vertices;
    }

    private void pose(Breasts settings, float size, float offsetZ, boolean animated) {
        setSettings(this, settings);
        breastOffsetZ = offsetZ;
        resizeBox(size);
        breastSize = renderSize(size);
        zOffset = (1f - size) / 16;
        outwardAngle = 10f;
        bounceEnabled = animated;
        lPhysBounceRotation = 35f;
        rPhysBounceRotation = -35f;
        lPhysPositionY = -0.45f;
        rPhysPositionY = 0.25f;
    }

    private void draw(class_10055 state, class_591 model, class_4587 matrices, boolean jacket,
                      boolean scoped, class_4588 sink) {
        java.util.function.Consumer<BreastSide> draw = side -> {
            if (jacket) {
                matrices.method_46416(0f, 0f, -0.015f);
                matrices.method_22905(1.05f, 1.05f, 1.05f);
            }
            String field = (side.isLeft ? "l" : "r") + (jacket ? "BreastWear" : "Breast");
            renderBox((ModelBox) getField(GenderLayer.class, field, this), matrices, sink, 0, 0, -1);
        };
        if (scoped) {
            renderSides(state, model, matrices, draw);
        } else {
            for (BreastSide side : BreastSide.values()) {
                matrices.method_22903();
                setupTransformations(state, model, matrices, side);
                draw.accept(side);
                matrices.method_22909();
            }
        }
    }

    private static float renderSize(float size) {
        float base = size > 0.7f ? size : Math.min(size * 1.5f, 0.7f);
        return base + Math.abs(size - 0.7f);
    }

    private static void setSettings(GenderLayer<?, ?> layer, Breasts settings) {
        try {
            Field field = GenderLayer.class.getDeclaredField("breasts");
            field.setAccessible(true);
            field.set(layer, settings);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    private static Object getField(Class<?> owner, String name, Object instance) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(instance);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    private record TexturePass(String name, GenderLayer<?, ?> layer, boolean extra) {}

    private static final class ArmorProbe extends GenderArmorLayer<class_10055, class_591> {
        private ArmorProbe(class_591 model) {
            super(() -> model, null, null);
        }

        private void pose(Breasts settings, float size, float offsetZ, boolean animated) {
            setSettings(this, settings);
            breastOffsetZ = offsetZ;
            breastSize = renderSize(size);
            zOffset = (1f - size) / 16;
            outwardAngle = 10f;
            isChestplateOccupied = true;
            bounceEnabled = animated;
            lPhysBounceRotation = 35f;
            rPhysBounceRotation = -35f;
            lPhysPositionY = -0.45f;
            rPhysPositionY = 0.25f;
        }

        private void draw(class_10055 state, class_591 model, class_4587 matrices, boolean trim,
                          boolean scoped, class_4588 sink) {
            java.util.function.Consumer<BreastSide> draw = side -> {
                ModelBox box = trim ? (side.isLeft ? lTrim : rTrim) : (side.isLeft ? lBoobArmor : rBoobArmor);
                renderBox(box, matrices, sink, 0, 0, -1);
            };
            if (scoped) {
                renderSides(state, model, matrices, draw);
            } else {
                for (BreastSide side : BreastSide.values()) {
                    matrices.method_22903();
                    setupTransformations(state, model, matrices, side);
                    draw.accept(side);
                    matrices.method_22909();
                }
            }
        }
    }
}

