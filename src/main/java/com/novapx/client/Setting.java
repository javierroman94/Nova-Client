package com.novapx.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Ajuste de un módulo: un interruptor o una lista de opciones. Se guarda en config/nova-client.json. */
public abstract class Setting {
    public final String id;
    public final String name;

    protected Setting(String id, String name) { this.id = id; this.name = name; }

    /** Pasa a la opción siguiente (dir = 1) o anterior (dir = -1). */
    public abstract void cycle(int dir);
    public abstract String display();
    public abstract void reset();
    abstract JsonElement save();
    abstract void load(JsonElement e);

    /** Sí / No. */
    public static final class Toggle extends Setting {
        private final boolean def;
        private boolean value;

        public Toggle(String id, String name, boolean def) { super(id, name); this.def = def; this.value = def; }

        public boolean get() { return value; }
        @Override public void cycle(int dir) { value = !value; }
        @Override public String display() { return value ? "Sí" : "No"; }
        @Override public void reset() { value = def; }
        @Override JsonElement save() { return new JsonPrimitive(value); }
        @Override void load(JsonElement e) { if (e.isJsonPrimitive()) value = e.getAsBoolean(); }
    }

    /** Una opción de una lista (se guarda por su texto, así añadir opciones no rompe la configuración). */
    public static final class Choice extends Setting {
        private final String[] options;
        private final int def;
        private int index;

        public Choice(String id, String name, int def, String... options) {
            super(id, name);
            this.options = options;
            this.def = def;
            this.index = def;
        }

        public int index() { return index; }
        @Override public void cycle(int dir) { index = Math.floorMod(index + dir, options.length); }
        @Override public String display() { return options[index]; }
        @Override public void reset() { index = def; }
        @Override JsonElement save() { return new JsonPrimitive(options[index]); }
        @Override void load(JsonElement e) {
            if (!e.isJsonPrimitive()) return;
            String s = e.getAsString();
            for (int i = 0; i < options.length; i++) if (options[i].equals(s)) index = i;
        }
    }

    // ---------- Estilos compartidos por los elementos del HUD ----------

    public static final String[] COLOR_NAMES = {"Blanco", "Cian", "Azul", "Verde", "Amarillo", "Naranja", "Rojo", "Rosa", "Morado"};
    public static final int[] COLORS = {0xFFFFFFFF, 0xFF00D9FF, 0xFF4FAEFF, 0xFF5FD38D, 0xFFFFD54A, 0xFFFF9F43, 0xFFFF5C6C, 0xFFFF7AD9, 0xFFB18CFF};

    public static Choice color(String id, String name, int def) { return new Choice(id, name, def, COLOR_NAMES); }
    public static int colorOf(Choice c) { return COLORS[c.index()]; }

    public static final String[] BG_NAMES = {"Oscuro", "Nova", "Sin fondo"};

    public static Choice background(int def) { return new Choice("background", "Fondo", def, BG_NAMES); }

    /** Pinta el fondo elegido para un elemento del HUD. */
    public static void paintBackground(Gfx g, Choice bg, int x1, int y1, int x2, int y2) {
        switch (bg.index()) {
            case 0: g.fill(x1, y1, x2, y2, 0x88000000); break;
            case 1:
                g.fill(x1, y1, x2, y2, 0xB0101318);
                g.fill(x1, y1, x1 + 1, y2, 0xFF00D9FF);
                break;
            default: break;
        }
    }
}
