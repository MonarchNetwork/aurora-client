package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

public class PingModule extends HudModule {
    public PingModule() {
        super("Ping", 0.01, 0.16);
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
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayNetworkHandler handler = client.getNetworkHandler();
        int ping = 0;
        if (handler != null && client.player != null) {
            PlayerListEntry entry = handler.getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }
        drawLabel(context, ping + " ms", x, y);
    }
}
