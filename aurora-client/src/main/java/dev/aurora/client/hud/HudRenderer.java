package dev.aurora.client.hud;

import dev.aurora.client.gui.HudEditorScreen;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class HudRenderer {
    private HudRenderer() {
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden
                || client.inGameHud.getDebugHud().shouldShowDebugHud()
                || client.currentScreen instanceof HudEditorScreen) {
            return;
        }
        for (Module module : ModuleManager.all()) {
            if (module instanceof HudModule hud && hud.isEnabled()) {
                hud.draw(context, hud.getX(context.getScaledWindowWidth()), hud.getY(context.getScaledWindowHeight()));
            }
        }
    }
}
