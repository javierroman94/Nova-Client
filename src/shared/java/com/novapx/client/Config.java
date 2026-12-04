package com.novapx.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Guarda en config/nova-client.json qué módulos están activados, sus ajustes y su posición en el HUD. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("nova-client.json"); }

    public static void load(ModuleManager modules) {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            JsonObject root = new JsonParser().parse(new String(Files.readAllBytes(f), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject mods = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            JsonObject settings = root.has("settings") ? root.getAsJsonObject("settings") : new JsonObject();
            JsonObject hud = root.has("hud") ? root.getAsJsonObject("hud") : new JsonObject();
            HudProfiles.load(root);
            for (Module m : modules.all()) {
                if (mods.has(m.id)) m.setEnabled(mods.get(m.id).getAsBoolean());
                if (settings.has(m.id)) {
                    JsonObject o = settings.getAsJsonObject(m.id);
                    for (Setting st : m.settings()) if (o.has(st.id)) st.load(o.get(st.id));
                }
                if (hud.has(m.id)) {
                    JsonObject o = hud.getAsJsonObject(m.id);
                    m.hudX = clamp(o.get("x").getAsFloat());
                    m.hudY = clamp(o.get("y").getAsFloat());
                }
            }
        } catch (Exception e) {
            Nav.warn("No se pudo leer la configuración de Nova Client: " + e);
        }
    }

    private static float clamp(float v) { return v < 0 ? -1 : Math.min(1, v); }

    public static void save(ModuleManager modules) {
        try {
            JsonObject mods = new JsonObject(), settings = new JsonObject(), hud = new JsonObject();
            for (Module m : modules.all()) {
                mods.addProperty(m.id, m.isEnabled());
                if (!m.settings().isEmpty()) {
                    JsonObject o = new JsonObject();
                    for (Setting st : m.settings()) o.add(st.id, st.save());
                    settings.add(m.id, o);
                }
                if (m.hudX >= 0 && m.hudY >= 0) {
                    JsonObject o = new JsonObject();
                    o.addProperty("x", m.hudX);
                    o.addProperty("y", m.hudY);
                    hud.add(m.id, o);
                }
            }
            JsonObject root = new JsonObject();
            root.add("modules", mods);
            root.add("settings", settings);
            root.add("hud", hud);
            HudProfiles.save(root);
            Files.write(file(), GSON.toJson(root).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception e) {
            Nav.warn("No se pudo guardar la configuración de Nova Client: " + e);
        }
    }
}
