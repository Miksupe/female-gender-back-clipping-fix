import net.fabricmc.api.EnvType;
import net.fabricmc.loader.impl.launch.knot.Knot;

public final class KnotProbe {
    public static void main(String[] args) throws Exception {
        ClassLoader loader = new Knot(EnvType.CLIENT).init(args);
        Class.forName("local.fgmbackclip.test.RenderProbe", true, loader)
            .getMethod("run").invoke(null);
    }
}