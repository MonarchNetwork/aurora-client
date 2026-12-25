package dev.aurora.client.module.impl;

import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.SliderSetting;

public class FullbrightModule extends Module {
    public final SliderSetting gamma = add(new SliderSetting("Gamma", 10, 1, 16, 0.5));

    public FullbrightModule() {
        super("Fullbright", Category.VISUAL, false);
    }
}
