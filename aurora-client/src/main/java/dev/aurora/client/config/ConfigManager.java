package dev.aurora.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aurora.client.module.HudModule;
import dev.aurora.client.module.Module;
import dev.aurora.client.module.ModuleManager;
import dev.aurora.client.module.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("aurora");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("aurora.json");
    }

    public static void load() {
        if (!Files.exists(file())) {
            return;
        }
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            for (Module module : ModuleManager.all()) {
                if (!root.has(module.getName())) {
                    continue;
                }
                JsonObject data = root.getAsJsonObject(module.getName());
                if (data.has("enabled")) {
                    module.setEnabled(data.get("enabled").getAsBoolean());
                }
                for (Setting setting : module.getSettings()) {
                    if (data.has(setting.getName())) {
                        setting.fromJson(data.get(setting.getName()));
                    }
                }
                if (module instanceof HudModule hud && data.has("x") && data.has("y")) {
                    hud.setPosition(data.get("x").getAsDouble(), data.get("y").getAsDouble());
                }
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read aurora.json, using defaults for unread values", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module module : ModuleManager.all()) {
            JsonObject data = new JsonObject();
            data.addProperty("enabled", module.isEnabled());
            for (Setting setting : module.getSettings()) {
                data.add(setting.getName(), setting.toJson());
            }
            if (module instanceof HudModule hud) {
                data.addProperty("x", hud.getPosX());
                data.addProperty("y", hud.getPosY());
            }
            root.add(module.getName(), data);
        }
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(root));
        } catch (IOException e) {
            LOGGER.warn("Could not save aurora.json", e);
        }
    }
}
