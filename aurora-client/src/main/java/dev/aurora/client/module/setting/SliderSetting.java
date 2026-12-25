package dev.aurora.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class SliderSetting extends Setting {
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public SliderSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = defaultValue;
    }

    public double get() {
        return value;
    }

    public float getFloat() {
        return (float) value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public void set(double newValue) {
        if (Double.isNaN(newValue)) {
            return;
        }
        double snapped = Math.round(newValue / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }

    /** Position of the value on the slider, from 0 to 1. */
    public double getFraction() {
        return (value - min) / (max - min);
    }

    public void setFraction(double fraction) {
        set(min + (max - min) * Math.max(0, Math.min(1, fraction)));
    }

    public String format() {
        return step >= 1 ? String.valueOf(getInt()) : String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement json) {
        set(json.getAsDouble());
    }
}
