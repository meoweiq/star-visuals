package com.starvisuals.cfg;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starvisuals.StarVisuals;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private Config() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("starvisuals.json"); }

    public static void load() {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            for (Module m : Mods.ALL) {
                if (!root.has(m.id)) continue;
                JsonObject o = root.getAsJsonObject(m.id);
                if (o.has("enabled") && !m.alwaysOn) { m.enabled = o.get("enabled").getAsBoolean(); m.tAnim = m.enabled ? 1f : 0f; }
                for (Setting s : m.settings) {
                    if (!o.has(s.id)) continue;
                    try { s.load(o.get(s.id)); } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            StarVisuals.LOG.warn("Не удалось прочитать конфиг, используются значения по умолчанию", e);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module m : Mods.ALL) {
                JsonObject o = new JsonObject();
                o.addProperty("enabled", m.enabled);
                for (Setting s : m.settings) o.add(s.id, s.save());
                root.add(m.id, o);
            }
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) {
            StarVisuals.LOG.warn("Не удалось сохранить конфиг", e);
        }
    }
}
