package dev.aurora.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String... modes) {
        super(name);
        this.modes = modes;
    }

    public String get() {
        return modes[index];
    }

    public boolean is(String mode) {
        return modes[index].equals(mode);
    }

    public void cycle() {
        index = (index + 1) % modes.length;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        String saved = json.getAsString();
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(saved)) {
                index = i;
            }
        }
    }
}
