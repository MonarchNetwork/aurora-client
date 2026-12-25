package dev.aurora.client.gui;

import dev.aurora.client.config.ConfigManager;
import dev.aurora.client.input.Keys;
import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.module.setting.BooleanSetting;
import dev.aurora.client.module.setting.ModeSetting;
import dev.aurora.client.module.setting.Setting;
import dev.aurora.client.module.setting.SliderSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int BACKGROUND = 0xF0121217;
    private static final int PANEL = 0xFF1B1B23;
    private static final int SELECTED = 0xFF2A2A37;
    private static final int ACCENT = 0xFF7C6CFF;
    private static final int TEXT = 0xFFECECF2;
    private static final int MUTED = 0xFF8A8A99;
    private static final int ROW = 22;

    private record Hit(int x, int y, int width, int height, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + width && my >= y && my < y + height;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Category category = Category.CAMERA;
    private Module selected = ModuleManager.FREELOOK;
    private SliderSetting dragging;
    private int dragX;
    private int dragWidth;
    private int moduleScroll;
    private int settingScroll;
    private int settingsX;
    private int listTop;

    public ClickGuiScreen() {
        super(Text.literal("Aurora Client"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        hits.clear();
        context.fill(0, 0, width, height, 0x70000000);

        int w = Math.min(420, width - 16);
        int h = Math.min(250, height - 16);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        int side = 82;
        int list = 138;
        Render2D.roundedRect(context, x, y, w, h, 8, BACKGROUND);
        context.drawText(textRenderer, "AURORA", x + 12, y + 11, ACCENT, false);

        listTop = y + 28;
        int listHeight = h - 36;
        settingsX = x + side + list + 8;

        // Categories
        int cy = listTop;
        for (Category c : Category.values()) {
            if (c == category) {
                Render2D.roundedRect(context, x + 6, cy, side - 12, 18, 5, SELECTED);
            }
            context.drawText(textRenderer, c.label, x + 14, cy + 5, c == category ? TEXT : MUTED, false);
            hits.add(new Hit(x + 6, cy, side - 12, 18, () -> {
                category = c;
                selected = ModuleManager.in(c).get(0);
                moduleScroll = 0;
                settingScroll = 0;
            }));
            cy += 21;
        }

        int editY = y + h - 26;
        Render2D.roundedRect(context, x + 6, editY, side - 12, 18, 5, ACCENT);
        context.drawText(textRenderer, "Edit HUD", x + 17, editY + 5, TEXT, false);
        hits.add(new Hit(x + 6, editY, side - 12, 18, () -> client.setScreen(new HudEditorScreen(this))));

        // Module list
        List<Module> modules = ModuleManager.in(category);
        moduleScroll = clamp(moduleScroll, modules.size() * (ROW + 3) - listHeight);
        context.enableScissor(x + side, listTop, x + side + list, listTop + listHeight);
        int my = listTop - moduleScroll;
        for (Module module : modules) {
            Render2D.roundedRect(context, x + side, my, list, ROW, 6, module == selected ? SELECTED : PANEL);
            context.drawText(textRenderer, module.getName(), x + side + 7, my + 7, TEXT, false);
            int sx = x + side + list - 27;
            drawSwitch(context, sx, my + 5, module.isEnabled());
            // The switch is added first so it wins over the row behind it.
            addClipped(sx - 2, my, 24, ROW, listTop, listHeight, module::toggle);
            addClipped(x + side, my, list, ROW, listTop, listHeight, () -> {
                selected = module;
                settingScroll = 0;
            });
            my += ROW + 3;
        }
        context.disableScissor();

        // Settings of the selected module
        int sw = x + w - settingsX - 8;
        Render2D.roundedRect(context, settingsX, listTop, sw, listHeight, 6, PANEL);
        settingScroll = clamp(settingScroll, selected.getSettings().size() * ROW + 6 - listHeight);
        context.enableScissor(settingsX, listTop, settingsX + sw, listTop + listHeight);
        int sy = listTop + 4 - settingScroll;
        for (Setting setting : selected.getSettings()) {
            context.drawText(textRenderer, setting.getName(), settingsX + 8, sy + 3, TEXT, false);
            if (setting instanceof BooleanSetting bool) {
                drawSwitch(context, settingsX + sw - 28, sy + 1, bool.get());
                addClipped(settingsX, sy, sw, ROW, listTop, listHeight, bool::toggle);
            } else if (setting instanceof ModeSetting mode) {
                int tw = textRenderer.getWidth(mode.get());
                context.drawText(textRenderer, mode.get(), settingsX + sw - tw - 8, sy + 3, ACCENT, false);
                addClipped(settingsX, sy, sw, ROW, listTop, listHeight, mode::cycle);
            } else if (setting instanceof SliderSetting slider) {
                String value = slider.format();
                context.drawText(textRenderer, value,
                        settingsX + sw - textRenderer.getWidth(value) - 8, sy + 3, MUTED, false);
                int tx = settingsX + 8;
                int tw = sw - 16;
                Render2D.roundedRect(context, tx, sy + 14, tw, 4, 2, SELECTED);
                int filled = (int) (tw * slider.getFraction());
                Render2D.roundedRect(context, tx, sy + 14, filled, 4, 2, ACCENT);
                Render2D.roundedRect(context, tx + filled - 3, sy + 13, 6, 6, 3, TEXT);
                addClipped(tx - 3, sy + 10, tw + 6, 11, listTop, listHeight, () -> {
                    dragging = slider;
                    dragX = tx;
                    dragWidth = tw;
                });
            }
            sy += ROW;
        }
        context.disableScissor();
    }

    private void addClipped(int x, int y, int w, int h, int top, int visibleHeight, Runnable action) {
        int from = Math.max(y, top);
        int to = Math.min(y + h, top + visibleHeight);
        if (to > from) {
            hits.add(new Hit(x, from, w, to - from, action));
        }
    }

    private void drawSwitch(DrawContext context, int x, int y, boolean on) {
        Render2D.roundedRect(context, x, y, 20, 11, 5, on ? ACCENT : 0xFF44444F);
        Render2D.roundedRect(context, on ? x + 10 : x + 1, y + 1, 9, 9, 4, TEXT);
    }

    private static int clamp(int scroll, int max) {
        return Math.max(0, Math.min(scroll, Math.max(0, max)));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        for (Hit hit : hits) {
            if (hit.contains(mouseX, mouseY)) {
                hit.action().run();
                if (dragging != null) {
                    dragging.setFraction((mouseX - dragX) / dragWidth);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null) {
            return false;
        }
        dragging.setFraction((mouseX - dragX) / dragWidth);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int amount = (int) (verticalAmount * 14);
        if (mouseX >= settingsX) {
            settingScroll -= amount;
        } else {
            moduleScroll -= amount;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Keys.gui.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
