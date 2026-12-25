package dev.aurora.client.input;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    public static KeyBinding freelook;
    public static KeyBinding zoom;
    public static KeyBinding gui;

    private Keys() {
    }

    public static void register() {
        freelook = create("key.aurora.freelook", GLFW.GLFW_KEY_F4);
        zoom = create("key.aurora.zoom", GLFW.GLFW_KEY_C);
        gui = create("key.aurora.gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    private static KeyBinding create(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(id, InputUtil.Type.KEYSYM, code, "category.aurora"));
    }

    /**
     * Reads the physical key state. Vanilla only updates one binding per key,
     * so this keeps C working even though vanilla also binds C.
     */
    public static boolean isDown(KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        if (key.getCode() < 0) {
            return false;
        }
        if (key.getCategory() == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, key.getCode()) == GLFW.GLFW_PRESS;
        }
        if (key.getCategory() == InputUtil.Type.KEYSYM) {
            return InputUtil.isKeyPressed(window, key.getCode());
        }
        return binding.isPressed();
    }
}
