package com.novapx.client;

import java.util.HashMap;
import java.util.Map;

/**
 * Kit visual de Nova PX: paneles de cristal, degradados, iconos de píxeles, logo y animaciones.
 * Solo usa Gfx (rectángulos y texto), así se ve igual en todas las versiones de Minecraft.
 */
public final class NovaUi {
    // Identidad Nova PX.
    public static final int BLACK = 0xFF101318, BLUE = 0xFF168BFF, CYAN = 0xFF00D9FF, WHITE = 0xFFFFFFFF;
    public static final int GLASS = 0xC4101318, GLASS_HOVER = 0xD81A2130, LINE = 0x26FFFFFF, MUTED = 0xFF9AA4B5, DIM = 0xFF5F6878, OFF = 0xE0252B35;

    private NovaUi() {}

    /** Zona rectangular de la interfaz (posición y tamaño). */
    public static final class Rect {
        public final int x, y, w, h;
        public Rect(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        public int x2() { return x + w; }
        public int y2() { return y + h; }
        public boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    // ---------- Color y animación ----------

    public static float clamp(float v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }

    /** Cambia la opacidad de un color (a = 0..1 sobre la que ya tenía). */
    public static int alpha(int c, float a) {
        int al = Math.round(((c >>> 24) & 0xFF) * clamp(a));
        return (al << 24) | (c & 0xFFFFFF);
    }

    /** Mezcla dos colores ARGB (t = 0 da a, t = 1 da b). */
    public static int mix(int a, int b, float t) {
        t = clamp(t);
        int r = 0;
        for (int s = 0; s <= 24; s += 8) {
            int ca = (a >>> s) & 0xFF, cb = (b >>> s) & 0xFF;
            r |= (Math.round(ca + (cb - ca) * t) & 0xFF) << s;
        }
        return r;
    }

    public static float easeOut(float t) { t = clamp(t); float u = 1 - t; return 1 - u * u * u; }

    /** Segundos desde que arrancó el juego (para animaciones continuas). */
    public static float time() { return (System.nanoTime() / 1_000_000L % 3_600_000L) / 1000f; }

    private static final class Anim { float v; long at; }
    private static final Map<String, Anim> ANIM = new HashMap<>();

    /** Valor 0..1 que se acerca suavemente a 1 mientras «on» es true (hover, activado...). */
    public static float anim(String key, boolean on) {
        long now = System.nanoTime();
        float target = on ? 1 : 0;
        Anim a = ANIM.get(key);
        if (a == null) { a = new Anim(); a.v = target; a.at = now; ANIM.put(key, a); }
        float dt = Math.min(0.1f, (now - a.at) / 1e9f);
        a.at = now;
        a.v += (target - a.v) * Math.min(1, dt * 14);
        if (Math.abs(target - a.v) < 0.004f) a.v = target;
        return a.v;
    }

    // ---------- Formas ----------

    /** Rectángulo con esquinas redondeadas (radio 2). Las piezas no se solapan, así el color translúcido queda uniforme. */
    public static void round(Gfx g, int x1, int y1, int x2, int y2, int c) {
        if (x2 - x1 < 5 || y2 - y1 < 5) { g.fill(x1, y1, x2, y2, c); return; }
        g.fill(x1 + 2, y1, x2 - 2, y2, c);
        g.fill(x1 + 1, y1 + 1, x1 + 2, y2 - 1, c);
        g.fill(x1, y1 + 2, x1 + 1, y2 - 2, c);
        g.fill(x2 - 2, y1 + 1, x2 - 1, y2 - 1, c);
        g.fill(x2 - 1, y1 + 2, x2, y2 - 2, c);
    }

    /** Borde de 1 px que sigue las esquinas redondeadas de round(). */
    public static void outline(Gfx g, int x1, int y1, int x2, int y2, int c) {
        g.fill(x1 + 2, y1, x2 - 2, y1 + 1, c);
        g.fill(x1 + 2, y2 - 1, x2 - 2, y2, c);
        g.fill(x1, y1 + 2, x1 + 1, y2 - 2, c);
        g.fill(x2 - 1, y1 + 2, x2, y2 - 2, c);
        g.fill(x1 + 1, y1 + 1, x1 + 2, y1 + 2, c);
        g.fill(x2 - 2, y1 + 1, x2 - 1, y1 + 2, c);
        g.fill(x1 + 1, y2 - 2, x1 + 2, y2 - 1, c);
        g.fill(x2 - 2, y2 - 2, x2 - 1, y2 - 1, c);
    }

    /** Degradado horizontal con esquinas redondeadas. */
    public static void roundGrad(Gfx g, int x1, int y1, int x2, int y2, int c1, int c2) {
        int w = Math.max(1, x2 - x1);
        for (int x = x1; x < x2; x++) {
            int inset = (x == x1 || x == x2 - 1) ? 2 : ((x == x1 + 1 || x == x2 - 2) ? 1 : 0);
            g.fill(x, y1 + inset, x + 1, y2 - inset, mix(c1, c2, (x - x1) / (float) w));
        }
    }

    /** Degradado vertical (en franjas de 2 px). */
    public static void vgrad(Gfx g, int x1, int y1, int x2, int y2, int top, int bottom) {
        int h = Math.max(1, y2 - y1);
        for (int y = y1; y < y2; y += 2) g.fill(x1, y, x2, Math.min(y2, y + 2), mix(top, bottom, (y - y1) / (float) h));
    }

    /** Línea horizontal de 1 px con degradado (acento de identidad). */
    public static void accentLine(Gfx g, int x1, int y, int x2, float a) {
        int w = Math.max(1, x2 - x1);
        for (int x = x1; x < x2; x += 2) g.fill(x, y, Math.min(x2, x + 2), y + 1, alpha(mix(BLUE, CYAN, (x - x1) / (float) w), a));
    }

    /** Panel de cristal: fondo translúcido, borde suave y brillo arriba. «hover» (0..1) lo aclara y le da borde azul. */
    public static void glass(Gfx g, int x1, int y1, int x2, int y2, float hover) {
        round(g, x1, y1, x2, y2, mix(GLASS, GLASS_HOVER, hover));
        outline(g, x1, y1, x2, y2, mix(LINE, alpha(BLUE, 0.85f), hover));
        g.fill(x1 + 2, y1 + 1, x2 - 2, y1 + 2, 0x14FFFFFF);
    }

    /** Resplandor azul alrededor de un rectángulo (para el botón principal y el foco). */
    public static void glow(Gfx g, int x1, int y1, int x2, int y2, float a) {
        if (a <= 0.01f) return;
        outline(g, x1 - 1, y1 - 1, x2 + 1, y2 + 1, alpha(CYAN, 0.55f * a));
        outline(g, x1 - 2, y1 - 2, x2 + 2, y2 + 2, alpha(BLUE, 0.28f * a));
        outline(g, x1 - 3, y1 - 3, x2 + 3, y2 + 3, alpha(BLUE, 0.12f * a));
    }

    /** Interruptor (encendido = degradado de la marca con la bola a la derecha). «on» va de 0 a 1 para animarlo. */
    public static void toggleSwitch(Gfx g, int x, int y, float on, float hover) {
        int w = 22, h = 11;
        round(g, x, y, x + w, y + h, mix(OFF, GLASS_HOVER, hover * 0.5f));
        if (on > 0.01f) roundGrad(g, x, y, x + w, y + h, alpha(BLUE, on), alpha(CYAN, on));
        int kx = x + 2 + Math.round((w - 11) * on);
        round(g, kx, y + 2, kx + 7, y + h - 2, mix(MUTED, WHITE, on));
    }

    // ---------- Texto ----------

    public static void textCentered(Gfx g, String s, int cx, int y, int color) { g.text(s, cx - g.width(s) / 2, y, color); }

    public static String fit(Gfx g, String s, int max) {
        if (g.width(s) <= max) return s;
        return g.trim(s, Math.max(0, max - g.width("…"))) + "…";
    }

    // ---------- Iconos (9x9) ----------

    public static final String[] I_HOME = {"000010000", "000111000", "001111100", "011111110", "111111111", "011111110", "011101110", "011101110", "011101110"};
    public static final String[] I_GRID = {"111101111", "111101111", "111101111", "111101111", "000000000", "111101111", "111101111", "111101111", "111101111"};
    public static final String[] I_GEAR = {"000111000", "010111010", "111111111", "011000110", "111000111", "011000110", "111111111", "010111010", "000111000"};
    public static final String[] I_USER = {"000111000", "001111100", "001111100", "000111000", "000000000", "001111100", "011111110", "111111111", "111111111"};
    public static final String[] I_POWER = {"000010000", "010010010", "100010001", "100010001", "100000001", "100000001", "010000010", "001111100", "000000000"};
    public static final String[] I_SEARCH = {"011110000", "100001000", "100001000", "100001000", "100001000", "011110000", "000001100", "000000110", "000000011"};
    public static final String[] I_CLOSE = {"100000001", "010000010", "001000100", "000101000", "000010000", "000101000", "001000100", "010000010", "100000001"};
    public static final String[] I_PLAY = {"100000000", "111000000", "111110000", "111111100", "111111111", "111111100", "111110000", "111000000", "100000000"};
    public static final String[] I_BELL = {"000010000", "000111000", "001111100", "001111100", "001111100", "011111110", "111111111", "000000000", "000111000"};
    public static final String[] I_CUBE = {"000111000", "011111110", "111111111", "100111001", "110010011", "111010111", "111010111", "011010110", "000111000"};
    public static final String[] I_BACK = {"000010000", "000110000", "001110000", "011111111", "111111111", "011111111", "001110000", "000110000", "000010000"};
    public static final String[] I_WORLD = {"001111100", "010101010", "101010101", "111111111", "101010101", "111111111", "101010101", "010101010", "001111100"};
    public static final String[] I_MOVE = {"000010000", "000111000", "000010000", "010010010", "111111111", "010010010", "000010000", "000111000", "000010000"};
    public static final String[] I_RESET = {"001111100", "010000010", "100000001", "100000000", "100000000", "100000111", "010000011", "001111101", "000000001"};
    public static final String[] I_BOLT = {"000011100", "000111000", "001110000", "011111110", "000011100", "000111000", "001110000", "011100000", "010000000"};
    public static final String[] I_STAR = {"000010000", "000010000", "000111000", "001111100", "111111111", "001111100", "000111000", "000010000", "000010000"};
    // Iconos de los módulos.
    public static final String[] I_SWORD = {"000000011", "000000111", "000001110", "000011100", "100111000", "011110000", "001100000", "011010000", "110001000"};
    public static final String[] I_FPS = {"111111111", "100000001", "100000101", "101001001", "100110001", "100000001", "111111111", "000111000", "001111100"};
    public static final String[] I_MOUSE = {"001111100", "010010010", "100010001", "100010001", "111111111", "100000001", "100000001", "010000010", "001111100"};
    public static final String[] I_PIN = {"001111100", "011111110", "111000111", "111000111", "011111110", "001111100", "000111000", "000010000", "000010000"};
    public static final String[] I_KEYS = {"000111000", "000111000", "000111000", "000000000", "110111011", "110111011", "110111011", "000000000", "111111111"};
    public static final String[] I_ARMOR = {"110000011", "111000111", "111111111", "011111110", "011111110", "011111110", "011111110", "011101110", "011000110"};
    public static final String[] I_POTION = {"000111000", "000010000", "000111000", "001000100", "010000010", "011111110", "011111110", "011111110", "001111100"};
    public static final String[] I_SIGNAL = {"000000011", "000000011", "000001111", "000001111", "000111111", "000111111", "011111111", "011111111", "111111111"};
    public static final String[] I_CLOCK = {"001111100", "010000010", "100010001", "100010001", "100011101", "100000001", "100000001", "010000010", "001111100"};
    public static final String[] I_CHIP = {"010101010", "111111111", "010000010", "110111011", "010111010", "110111011", "010000010", "111111111", "010101010"};
    public static final String[] I_SPRINT = {"110001100", "011000110", "001100011", "000110001", "000011000", "000110001", "001100011", "011000110", "110001100"};
    public static final String[] I_FLAG = {"110000000", "111110000", "111111110", "111111110", "111110000", "100000000", "100000000", "100000000", "100000000"};
    public static final String[] I_RUN = {"000001100", "000001100", "000111000", "001011100", "010011010", "000010000", "000101000", "001000100", "010000010"};

    public static void icon(Gfx g, String[] p, int x, int y, int px, int color) {
        for (int r = 0; r < p.length; r++) {
            String row = p[r];
            int c = 0;
            while (c < row.length()) {
                if (row.charAt(c) != '1') { c++; continue; }
                int start = c;
                while (c < row.length() && row.charAt(c) == '1') c++;
                g.fill(x + start * px, y + r * px, x + c * px, y + (r + 1) * px, color);
            }
        }
    }

    /** Icono de cada módulo según su id. */
    public static String[] moduleIcon(String id) {
        switch (id) {
            case "mode_pvp": return I_SWORD;
            case "mode_classic": return I_HOME;
            case "mode_perf": return I_BOLT;
            case "fps": return I_FPS;
            case "cps": return I_MOUSE;
            case "coords": return I_PIN;
            case "keystrokes": return I_KEYS;
            case "armor": return I_ARMOR;
            case "zoom": return I_SEARCH;
            case "smooth_anim": return I_RUN;
            case "potions": return I_POTION;
            case "ping": return I_SIGNAL;
            case "clock": return I_CLOCK;
            case "memory": return I_CHIP;
            case "autosprint": return I_SPRINT;
            case "markers": return I_FLAG;
            default: return I_CUBE;
        }
    }

    // ---------- Logo NOVA PX ----------

    private static final String[][] LETTERS = {
        {"10001", "11001", "10101", "10011", "10001", "10001", "10001"}, // N
        {"01110", "10001", "10001", "10001", "10001", "10001", "01110"}, // O
        {"10001", "10001", "10001", "10001", "01010", "01010", "00100"}, // V
        {"01110", "10001", "10001", "11111", "10001", "10001", "10001"}, // A
        {"11110", "10001", "10001", "11110", "10000", "10000", "10000"}, // P
        {"10001", "10001", "01010", "00100", "01010", "10001", "10001"}  // X
    };

    public static int wordmarkWidth(int px) { return 6 * 5 * px + 4 * 2 * px + 6 * px; }

    /** Logo «NOVA PX» de bloques. «PX» lleva el degradado azul-cian de la marca. */
    public static void wordmark(Gfx g, int left, int top, int px, float shine) {
        int x = left;
        for (int i = 0; i < 6; i++) {
            if (i == 4) x += 4 * px; // espacio entre NOVA y PX
            boolean px2 = i >= 4;
            String[] rows = LETTERS[i];
            for (int r = 0; r < 7; r++) for (int c = 0; c < 5; c++) {
                if (rows[r].charAt(c) != '1') continue;
                int bx = x + c * px, by = top + r * px;
                g.fill(bx + 1, by + 1, bx + px + 1, by + px + 1, 0xAA0B3A73);
                int col = px2 ? mix(BLUE, CYAN, r / 6f) : WHITE;
                // Brillo que recorre las letras de izquierda a derecha.
                float d = Math.abs((bx - left) / (float) Math.max(1, wordmarkWidth(px)) - shine);
                if (d < 0.08f) col = mix(col, 0xFFE6FBFF, (0.08f - d) / 0.08f * 0.8f);
                g.fill(bx, by, bx + px, by + px, col);
                if (px >= 3) g.fill(bx, by, bx + px, by + 1, px2 ? 0x55FFFFFF : 0xFFCFF6FF);
            }
            x += 5 * px + 2 * px;
        }
    }

    /** Estrella de Nova (marca pequeña). */
    public static void mark(Gfx g, int x, int y, int px, float pulse) {
        icon(g, I_STAR, x, y, px, mix(BLUE, CYAN, 0.5f + 0.5f * pulse));
        g.fill(x + 3 * px, y + 3 * px, x + 6 * px, y + 6 * px, WHITE);
        g.fill(x + 4 * px, y + 2 * px, x + 5 * px, y + 7 * px, WHITE);
        g.fill(x + 2 * px, y + 4 * px, x + 7 * px, y + 5 * px, WHITE);
    }

    // ---------- Fondo propio (versiones sin panorama desenfocado) ----------

    /** Paisaje de bloques desenfocado y luces bokeh, en azul noche. Se usa cuando Minecraft no ofrece fondo con desenfoque. */
    public static void backdrop(Gfx g, int w, int h) {
        vgrad(g, 0, 0, w, h, 0xFF070C16, 0xFF123457);
        float t = time();
        long seed = 7_331L;
        for (int i = 0; i < 16; i++) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int bx = (int) ((seed >>> 33) % Math.max(1, w));
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int by = (int) ((seed >>> 33) % Math.max(1, h * 3 / 4));
            int r = 10 + (int) ((seed >>> 20) & 15);
            bx += (int) (Math.sin(t * 0.15 + i) * 12);
            int col = (i % 3 == 0) ? CYAN : BLUE;
            for (int k = 3; k >= 1; k--) {
                int rr = r * k / 3;
                round(g, bx - rr, by - rr, bx + rr, by + rr, alpha(col, 0.05f));
            }
        }
        // Colinas de bloques (dos capas) con bordes suaves.
        hills(g, w, h, 0.58f, 22, 0xFF0D2236, 11);
        hills(g, w, h, 0.72f, 16, 0xFF0A1A26, 29);
    }

    private static void hills(Gfx g, int w, int h, float base, int block, int color, int seedOff) {
        for (int x = -block; x < w + block; x += block) {
            int n = (x / block) + seedOff;
            double v = Math.sin(n * 0.55) * 1.6 + Math.sin(n * 1.7 + seedOff) * 0.8;
            int top = (int) (h * base - v * block);
            top -= top % 4;
            g.fill(x, top + 3, x + block, h, color);
            g.fill(x - 2, top + 1, x + block + 2, top + 3, alpha(color, 0.5f));
            g.fill(x - 4, top, x + block + 4, top + 1, alpha(color, 0.25f));
        }
    }
}
