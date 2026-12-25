package dev.aurora.client.gui;

import dev.aurora.client.config.ConfigManager;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudModule dragging;
    private double grabX;
    private double grabY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x60000000);
        String help = "Drag widgets to move them. Press Esc when done.";
        context.drawTextWithShadow(textRenderer, help, (width - textRenderer.getWidth(help)) / 2, 8, 0xFFFFFFFF);

        for (Module module : ModuleManager.all()) {
            if (module instanceof HudModule hud && hud.isEnabled()) {
                int x = hud.getX(width);
                int y = hud.getY(height);
                context.fill(x - 1, y - 1, x + hud.getWidth() + 1, y + hud.getHeight() + 1, 0x807C6CFF);
                hud.draw(context, x, y);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        for (Module module : ModuleManager.all()) {
            if (module instanceof HudModule hud && hud.isEnabled()) {
                int x = hud.getX(width);
                int y = hud.getY(height);
                if (mouseX >= x && mouseX < x + hud.getWidth() && mouseY >= y && mouseY < y + hud.getHeight()) {
                    dragging = hud;
                    grabX = mouseX - x;
                    grabY = mouseY - y;
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null) {
            return false;
        }
        dragging.moveTo((int) (mouseX - grabX), (int) (mouseY - grabY), width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        ConfigManager.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
