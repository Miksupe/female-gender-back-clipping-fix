package local.fgmbackclip.mixin;

import com.wildfire.render.BreastSide;
import com.wildfire.render.GenderLayer;
import java.util.function.Consumer;
import local.fgmbackclip.TorsoBackPlane;
import net.minecraft.class_10034;
import net.minecraft.class_4587;
import net.minecraft.class_572;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GenderLayer.class, remap = false)
abstract class GenderLayerMixin {
    @Unique
    private static final ThreadLocal<TorsoBackPlane> fgmBackClip$activePlane = new ThreadLocal<>();

    @Unique
    private TorsoBackPlane fgmBackClip$torsoPlane;

    @Inject(method = "setupTransformations", at = @At(value = "FIELD",
        target = "Lcom/wildfire/render/GenderLayer;bounceEnabled:Z", ordinal = 0))
    private void fgmBackClip$captureTorso(
        class_10034 state, class_572<?> model, class_4587 matrices, BreastSide side, CallbackInfo callback
    ) {
        fgmBackClip$torsoPlane = new TorsoBackPlane(matrices.method_23760().method_23761());
    }

    @Redirect(method = "renderSides", at = @At(value = "INVOKE",
        target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"), require = 2, allow = 2)
    private void fgmBackClip$drawSide(Consumer<BreastSide> draw, Object side) {
        TorsoBackPlane previous = fgmBackClip$activePlane.get();
        fgmBackClip$activePlane.set(fgmBackClip$torsoPlane);
        try {
            draw.accept((BreastSide) side);
        } finally {
            if (previous == null) {
                fgmBackClip$activePlane.remove();
            } else {
                fgmBackClip$activePlane.set(previous);
            }
        }
    }

    @Redirect(method = "renderBox", at = @At(value = "INVOKE",
        target = "Lorg/joml/Vector4f;mul(Lorg/joml/Matrix4fc;)Lorg/joml/Vector4f;"))
    private static Vector4f fgmBackClip$clipVertex(Vector4f vertex, Matrix4fc transform) {
        vertex.mul(transform);
        TorsoBackPlane plane = fgmBackClip$activePlane.get();
        if (plane != null) {
            plane.clip(vertex);
        }
        return vertex;
    }
}