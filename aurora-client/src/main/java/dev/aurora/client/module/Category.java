package dev.aurora.client.module;

public enum Category {
    CAMERA("Camera"),
    VISUAL("Visual"),
    HUD("HUD");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
