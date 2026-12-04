package com.novapx.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

/**
 * Perfiles del HUD: guardan qué elementos están encendidos y dónde está cada uno, para cambiar de distribución con un
 * clic (por ejemplo, una para jugar y otra para grabar). Hay {@link #SLOTS} huecos; se guardan en config/nova-client.json.
 */
public final class HudProfiles {
    public static final int SLOTS = 3;

    private static final JsonObject[] slots = new JsonObject[SLOTS];
    private static int active = -1;

    private HudProfiles() {}

    public static boolean filled(int slot) { return slot >= 0 && slot < SLOTS && slots[slot] != null; }
    public static int active() { return active; }

    /** Elige un hueco y, si ya tiene un perfil guardado, lo aplica. */
    public static void select(ModuleManager modules, int slot) {
        if (slot < 0 || slot >= SLOTS) return;
        active = slot;
        if (slots[slot] != null) apply(modules, slots[slot]);
    }

    /** Guarda la distribución actual en el hueco activo (el primero si no hay ninguno). */
    public static void saveActive(ModuleManager modules) {
        if (active < 0) active = 0;
        slots[active] = capture(modules);
    }

    static JsonObject capture(ModuleManager modules) {
        JsonObject o = new JsonObject();
        for (Module m : modules.all()) {
            if (!m.hasHud()) continue;
            JsonObject e = new JsonObject();
            e.addProperty("on", m.isEnabled());
            e.addProperty("x", m.hudX);
            e.addProperty("y", m.hudY);
            o.add(m.id, e);
        }
        return o;
    }

    static void apply(ModuleManager modules, JsonObject profile) {
        for (Module m : modules.all()) {
            if (!m.hasHud() || !profile.has(m.id)) continue;
            JsonObject e = profile.getAsJsonObject(m.id);
            if (e.has("on")) m.setEnabled(e.get("on").getAsBoolean());
            if (e.has("x") && e.has("y")) { m.hudX = clamp(e.get("x").getAsFloat()); m.hudY = clamp(e.get("y").getAsFloat()); }
        }
    }

    private static float clamp(float v) { return v < 0 ? -1 : Math.min(1, v); }

    // ---------- Guardado ----------

    static void load(JsonObject root) {
        for (int i = 0; i < SLOTS; i++) slots[i] = null;
        active = -1;
        if (root.has("hudProfiles") && root.get("hudProfiles").isJsonArray()) {
            JsonArray a = root.getAsJsonArray("hudProfiles");
            for (int i = 0; i < SLOTS && i < a.size(); i++) {
                JsonElement e = a.get(i);
                if (e != null && e.isJsonObject()) slots[i] = e.getAsJsonObject();
            }
        }
        if (root.has("hudActive")) {
            int v = root.get("hudActive").getAsInt();
            if (v >= 0 && v < SLOTS) active = v;
        }
    }

    static void save(JsonObject root) {
        JsonArray a = new JsonArray();
        for (JsonObject s : slots) a.add(s == null ? JsonNull.INSTANCE : s);
        root.add("hudProfiles", a);
        root.addProperty("hudActive", active);
    }
}
