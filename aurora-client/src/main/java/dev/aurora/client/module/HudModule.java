package dev.aurora.client.module;

import dev.aurora.client.gui.Render2D;
import dev.aurora.client.module.setting.BooleanSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    private final BooleanSetting background;
    /** Position as a fraction of the free screen space, so it survives resizing. */
    private double posX;
    private double posY;

    protected HudModule(String name, double defaultX, double defaultY) {
        super(name, Category.HUD, true);
        this.posX = defaultX;
        this.posY = defaultY;
        this.background = add(new BooleanSetting("Background", true));
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void draw(DrawContext context, int x, int y);

    public int getX(int screenWidth) {
        return (int) Math.round(posX * Math.max(0, screenWidth - getWidth()));
    }

    public int getY(int screenHeight) {
        return (int) Math.round(posY * Math.max(0, screenHeight - getHeight()));
    }

    public void moveTo(int x, int y, int screenWidth, int screenHeight) {
        setPosition((double) x / Math.max(1, screenWidth - getWidth()),
                (double) y / Math.max(1, screenHeight - getHeight()));
    }

    public void setPosition(double x, double y) {
        posX = Math.max(0, Math.min(1, x));
        posY = Math.max(0, Math.min(1, y));
    }

    public double getPosX() {
        return posX;
    }

    public double getPosY() {
        return posY;
    }

    protected void drawBox(DrawContext context, int x, int y, int width, int height, boolean active) {
        if (background.get()) {
            Render2D.roundedRect(context, x, y, width, height, 3, active ? 0xC0E8E8F0 : 0x90101014);
        }
    }

    protected void drawCentered(DrawContext context, String text, int x, int y, int width, int height, boolean active) {
        MinecraftClient client = MinecraftClient.getInstance();
        int textX = x + (width - client.textRenderer.getWidth(text)) / 2;
        int textY = y + (height - 8) / 2;
        context.drawText(client.textRenderer, text, textX, textY, active ? 0xFF101014 : 0xFFFFFFFF, !active);
    }

    protected void drawLabel(DrawContext context, String text, int x, int y) {
        drawBox(context, x, y, getWidth(), getHeight(), false);
        drawCentered(context, text, x, y, getWidth(), getHeight(), false);
    }
}
