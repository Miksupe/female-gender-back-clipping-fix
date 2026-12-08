package local.fgmbackclip;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class TorsoBackPlane {
    // The vanilla torso spans -2 to +2 model pixels in Z. Leave a small depth margin.
    private static final float BACK_Z = 1.99f / 16f;

    private final Matrix4fc toTorso;
    private final float backX;
    private final float backY;
    private final float backZ;

    public TorsoBackPlane(Matrix4fc fromTorso) {
        toTorso = new Matrix4f(fromTorso).invertAffine();
        backX = fromTorso.m20();
        backY = fromTorso.m21();
        backZ = fromTorso.m22();
    }

    public void clip(Vector4f vertex) {
        float torsoZ = toTorso.m02() * vertex.x + toTorso.m12() * vertex.y
            + toTorso.m22() * vertex.z + toTorso.m32();
        float excess = torsoZ - BACK_Z;
        if (excess > 0f) {
            vertex.x -= backX * excess;
            vertex.y -= backY * excess;
            vertex.z -= backZ * excess;
        }
    }
}