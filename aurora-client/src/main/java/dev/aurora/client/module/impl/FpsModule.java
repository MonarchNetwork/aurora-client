package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsModule extends HudModule {
    public FpsModule() {
        super("FPS", 0.01, 0.02);
    }

    @Override
    public int getWidth() {
        return 56;
    }

    @Override
    public int getHeight() {
        return 14;
    }

    @Override
    public void draw(DrawContext context, int x, int y) {
        drawLabel(context, MinecraftClient.getInstance().getCurrentFps() + " FPS", x, y);
    }
}
