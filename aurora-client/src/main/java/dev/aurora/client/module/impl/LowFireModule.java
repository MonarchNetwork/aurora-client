package dev.aurora.client.module.impl;

import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.SliderSetting;

public class LowFireModule extends Module {
    public final SliderSetting lower = add(new SliderSetting("Lower by", 0.3, 0, 0.6, 0.05));

    public LowFireModule() {
        super("Low Fire", Category.VISUAL, true);
    }
}
