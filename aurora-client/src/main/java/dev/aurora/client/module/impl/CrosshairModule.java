package dev.aurora.client.module.impl;

import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.SliderSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.AttackIndicator;

public class CrosshairModule extends Module {
    private final SliderSetting size = add(new SliderSetting("Size", 4, 1, 20, 1));
    private final SliderSetting thickness = add(new SliderSetting("Thickness", 1, 1, 6, 1));
    private final SliderSetting gap = add(new SliderSetting("Gap", 2, 0, 12, 1));
    private final SliderSetting red = add(new SliderSetting("Red", 255, 0, 255, 1));
    private final SliderSetting green = add(new SliderSetting("Green", 255, 0, 255, 1));
    private final SliderSetting blue = add(new SliderSetting("Blue", 255, 0, 255, 1));

    public CrosshairModule() {
        super("Custom Crosshair", Category.VISUAL, false);
    }

    public void draw(DrawContext context) {
        int cx = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int s = size.getInt();
        int t = thickness.getInt();
        int g = gap.getInt();
        int color = 0xFF000000 | red.getInt() << 16 | green.getInt() << 8 | blue.getInt();
        int left = cx - t / 2;
        int top = cy - t / 2;

        context.fill(left - g - s, top, left - g, top + t, color);
        context.fill(left + t + g, top, left + t + g + s, top + t, color);
        context.fill(left, top - g - s, left + t, top - g, color);
        context.fill(left, top + t + g, left + t, top + t + g + s, color);

        // Replaces the vanilla attack cooldown indicator, which is hidden with the vanilla crosshair.
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.options.getAttackIndicator().getValue() == AttackIndicator.CROSSHAIR) {
            float progress = client.player.getAttackCooldownProgress(0);
            if (progress < 1) {
                int y = top + t + g + s + 3;
                context.fill(cx - 8, y, cx + 8, y + 2, 0x80000000);
                context.fill(cx - 8, y, cx - 8 + (int) (16 * progress), y + 2, color);
            }
        }
    }
}
