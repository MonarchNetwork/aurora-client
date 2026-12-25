package dev.aurora.client;

import dev.aurora.client.config.ConfigManager;
import dev.aurora.client.gui.ClickGuiScreen;
import dev.aurora.client.hud.HudRenderer;
import dev.aurora.client.input.Keys;
import dev.aurora.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

public class AuroraClient implements ClientModInitializer {
    private boolean guiKeyWasDown;

    @Override
    public void onInitializeClient() {
        Keys.register();
        ModuleManager.init();
        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> HudRenderer.render(context));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
    }

    private void onTick(MinecraftClient client) {
        boolean guiDown = Keys.isDown(Keys.gui);
        if (guiDown && !guiKeyWasDown && client.currentScreen == null) {
            client.setScreen(new ClickGuiScreen());
        }
        guiKeyWasDown = guiDown;
        ModuleManager.FREELOOK.tick(client);
    }
}
