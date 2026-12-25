package dev.aurora.client.module.setting;

import com.google.gson.JsonElement;

public abstract class Setting {
    private final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract JsonElement toJson();

    public abstract void fromJson(JsonElement json);
}
