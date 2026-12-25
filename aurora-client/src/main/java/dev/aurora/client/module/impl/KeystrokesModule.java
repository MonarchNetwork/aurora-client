package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

public class KeystrokesModule extends HudModule {
    public KeystrokesModule() {
        super("Keystrokes", 0.01, 0.35);
    }

    @Override
    public int getWidth() {
        return 64;
    }

    @Override
    public int getHeight() {
        return 62;
    }

    @Override
    public void draw(DrawContext context, int x, int y) {
        GameOptions options = MinecraftClient.getInstance().options;
        key(context, "W", x + 22, y, 20, 20, options.forwardKey.isPressed());
        key(context, "A", x, y + 22, 20, 20, options.leftKey.isPressed());
        key(context, "S", x + 22, y + 22, 20, 20, options.backKey.isPressed());
        key(context, "D", x + 44, y + 22, 20, 20, options.rightKey.isPressed());
        key(context, "LMB", x, y + 44, 31, 18, options.attackKey.isPressed());
        key(context, "RMB", x + 33, y + 44, 31, 18, options.useKey.isPressed());
    }

    private void key(DrawContext context, String label, int x, int y, int width, int height, boolean pressed) {
        drawBox(context, x, y, width, height, pressed);
        drawCentered(context, label, x, y, width, height, pressed);
    }
}
