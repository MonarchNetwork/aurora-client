package dev.aurora.client.module;

import dev.aurora.client.module.impl.CpsModule;
import dev.aurora.client.module.impl.CrosshairModule;
import dev.aurora.client.module.impl.FpsModule;
import dev.aurora.client.module.impl.FreelookModule;
import dev.aurora.client.module.impl.FullbrightModule;
import dev.aurora.client.module.impl.KeystrokesModule;
import dev.aurora.client.module.impl.LowFireModule;
import dev.aurora.client.module.impl.PingModule;
import dev.aurora.client.module.impl.ViewmodelModule;
import dev.aurora.client.module.impl.ZoomModule;

import java.util.List;

public final class ModuleManager {
    public static final FreelookModule FREELOOK = new FreelookModule();
    public static final ZoomModule ZOOM = new ZoomModule();
    public static final ViewmodelModule VIEWMODEL = new ViewmodelModule();
    public static final LowFireModule LOW_FIRE = new LowFireModule();
    public static final CrosshairModule CROSSHAIR = new CrosshairModule();
    public static final FullbrightModule FULLBRIGHT = new FullbrightModule();
    public static final FpsModule FPS = new FpsModule();
    public static final CpsModule CPS = new CpsModule();
    public static final PingModule PING = new PingModule();
    public static final KeystrokesModule KEYSTROKES = new KeystrokesModule();

    private static final List<Module> MODULES = List.of(
            FREELOOK, ZOOM, VIEWMODEL, LOW_FIRE, CROSSHAIR, FULLBRIGHT, FPS, CPS, PING, KEYSTROKES);

    private ModuleManager() {
    }

    /** Forces class loading before the config is read. */
    public static void init() {
    }

    public static List<Module> all() {
        return MODULES;
    }

    public static List<Module> in(Category category) {
        return MODULES.stream().filter(m -> m.getCategory() == category).toList();
    }
}
