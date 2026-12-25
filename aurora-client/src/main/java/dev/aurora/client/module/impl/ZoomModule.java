package dev.aurora.client.module.impl;

import dev.aurora.client.input.Keys;
import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.BooleanSetting;
import dev.aurora.client.module.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;

public class ZoomModule extends Module {
    private final SliderSetting level = add(new SliderSetting("Default zoom", 4, 1.5, 10, 0.5));
    private final SliderSetting speed = add(new SliderSetting("Smoothness speed", 12, 3, 30, 1));
    private final BooleanSetting scroll = add(new BooleanSetting("Scroll to adjust", true));
    private final BooleanSetting slowMouse = add(new BooleanSetting("Slower mouse", true));

    private double target = 4;
    private double current = 1;
    private boolean wasZooming;
    private long lastFrame = System.nanoTime();

    public ZoomModule() {
        super("Smooth Zoom", Category.CAMERA, true);
    }

    public boolean isZooming() {
        return isEnabled()
                && MinecraftClient.getInstance().currentScreen == null
                && Keys.isDown(Keys.zoom);
    }

    /** Called once per frame by the FOV mixin. Returns the current zoom factor. */
    public double update() {
        long now = System.nanoTime();
        double seconds = Math.min(0.1, (now - lastFrame) / 1_000_000_000.0);
        lastFrame = now;

        boolean zooming = isZooming();
        if (zooming && !wasZooming) {
            target = level.get();
        }
        wasZooming = zooming;

        double goal = zooming ? target : 1;
        current += (goal - current) * (1 - Math.exp(-speed.get() * seconds));
        if (Math.abs(goal - current) < 0.001) {
            current = goal;
        }
        return current;
    }

    public boolean onScroll(double amount) {
        if (!scroll.get() || !isZooming() || amount == 0) {
            return false;
        }
        target = Math.max(1.5, Math.min(30, target * Math.pow(1.2, Math.signum(amount))));
        return true;
    }

    public double getMouseMultiplier() {
        return slowMouse.get() && isZooming() ? 1 / Math.max(1, current) : 1;
    }
}
