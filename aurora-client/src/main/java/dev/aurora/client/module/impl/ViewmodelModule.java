package dev.aurora.client.module.impl;

import dev.aurora.client.module.Category;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.setting.SliderSetting;

public class ViewmodelModule extends Module {
    public final SliderSetting scaleX = add(new SliderSetting("Scale X", 1, 0.1, 2, 0.05));
    public final SliderSetting scaleY = add(new SliderSetting("Scale Y", 1, 0.1, 2, 0.05));
    public final SliderSetting scaleZ = add(new SliderSetting("Scale Z", 1, 0.1, 2, 0.05));
    public final SliderSetting offsetX = add(new SliderSetting("Offset X", 0, -1, 1, 0.05));
    public final SliderSetting offsetY = add(new SliderSetting("Offset Y", 0, -1, 1, 0.05));
    public final SliderSetting offsetZ = add(new SliderSetting("Offset Z", 0, -1, 1, 0.05));

    public ViewmodelModule() {
        super("Viewmodel", Category.VISUAL, false);
    }
}
