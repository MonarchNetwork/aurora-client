package dev.aurora.client.module.impl;

import dev.aurora.client.module.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsModule extends HudModule {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();

    public CpsModule() {
        super("CPS", 0.01, 0.09);
    }

    public void click(int button) {
        if (button == 0) {
            left.addLast(System.currentTimeMillis());
            count(left);
        } else if (button == 1) {
            right.addLast(System.currentTimeMillis());
            count(right);
        }
    }

    private static int count(Deque<Long> clicks) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
            clicks.removeFirst();
        }
        return clicks.size();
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
        drawLabel(context, count(left) + " | " + count(right) + " CPS", x, y);
    }
}
