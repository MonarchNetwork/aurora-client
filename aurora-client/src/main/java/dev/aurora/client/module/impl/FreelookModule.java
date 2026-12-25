package dev.aurora.client.module.impl;

import dev.aurora.client.input.Keys;
import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.ModeSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FreelookModule extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Hold", "Toggle"));
    private boolean active;
    private boolean keyWasDown;
    private float yaw;
    private float pitch;
    private Perspective previousPerspective;

    public FreelookModule() {
        super("Freelook", Category.CAMERA, true);
    }

    public void tick(MinecraftClient client) {
        if (client.player == null || !isEnabled()) {
            stop(client);
            keyWasDown = false;
            return;
        }
        // F3 + F4 is the vanilla game mode switcher, so ignore F4 while F3 is held.
        boolean down = Keys.isDown(Keys.freelook)
                && !InputUtil.isKeyPressed(client.getWindow().getHandle(), GLFW.GLFW_KEY_F3);
        boolean inGame = client.currentScreen == null;

        if (mode.is("Hold")) {
            if (down && inGame) {
                start(client);
            } else {
                stop(client);
            }
        } else if (down && !keyWasDown && inGame) {
            if (active) {
                stop(client);
            } else {
                start(client);
            }
        }
        keyWasDown = down;
    }

    private void start(MinecraftClient client) {
        if (active) {
            return;
        }
        active = true;
        yaw = client.player.getYaw();
        pitch = client.player.getPitch();
        previousPerspective = client.options.getPerspective();
        client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }

    private void stop(MinecraftClient client) {
        if (!active) {
            return;
        }
        active = false;
        client.options.setPerspective(previousPerspective);
    }

    public void rotate(double cursorDeltaX, double cursorDeltaY) {
        yaw += (float) cursorDeltaX * 0.15F;
        pitch = Math.max(-90F, Math.min(90F, pitch + (float) cursorDeltaY * 0.15F));
    }

    public boolean isActive() {
        return active;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }
}
