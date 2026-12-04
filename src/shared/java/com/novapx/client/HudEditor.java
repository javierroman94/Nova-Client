package com.novapx.client;


import java.util.ArrayList;
import java.util.List;

import static com.novapx.client.NovaUi.*;

/**
 * Editor del HUD: se ve la partida y cada elemento (FPS, CPS, coordenadas, teclas, armadura) se arrastra con el ratón.
 * Se pega a los bordes, al centro y a los bordes de los demás elementos. La posición se guarda como fracción
 * de la pantalla, así sigue en su sitio aunque cambie el tamaño de la ventana o la escala de la interfaz.
 */
public final class HudEditor implements Canvas {
    private static final int SNAP = 4, MARGIN = 2;

    private final ModuleManager modules;
    private final Runnable parent;
    private Module dragging;
    private int offX, offY;
    private final List<int[]> guides = new ArrayList<>(); // {vertical?1:0, posición}
    private NovaUi.Rect reset, done, saveProfile;
    private final NovaUi.Rect[] slotRects = new NovaUi.Rect[HudProfiles.SLOTS];

    /** «parent» abre la pantalla a la que se vuelve con Esc o «Listo». */
    public HudEditor(ModuleManager modules, Runnable parent) { this.modules = modules; this.parent = parent; }

    @Override public boolean showWorld() { return true; }

    @Override
    public void back() {
        Config.save(modules);
        parent.run();
    }

    @Override
    public void render(Gfx g, int sw, int sh, int mx, int my, Mouse mouse) {
        g.fill(0, 0, sw, sh, 0x48000000);
        // Líneas del centro, muy suaves.
        g.fill(sw / 2, 0, sw / 2 + 1, sh, 0x14FFFFFF);
        g.fill(0, sh / 2, sw, sh / 2 + 1, 0x14FFFFFF);

        // Barra de arriba: ayuda y botones.
        int bw = 70, gap = 4, tbW = bw * 2 + gap + 12, tbH = 58;
        int tbX = sw / 2 - tbW / 2, tbY = 6;
        // Fila de perfiles: tres huecos y «Guardar» (guarda la distribución actual en el hueco elegido).
        int sw3 = 26, saveW = 52, rowW = HudProfiles.SLOTS * (sw3 + gap) + saveW;
        int rx = sw / 2 - rowW / 2;
        for (int i = 0; i < HudProfiles.SLOTS; i++) slotRects[i] = new NovaUi.Rect(rx + i * (sw3 + gap), tbY + 18, sw3, 16);
        saveProfile = new NovaUi.Rect(rx + HudProfiles.SLOTS * (sw3 + gap), tbY + 18, saveW, 16);
        reset = new NovaUi.Rect(tbX + 6, tbY + 38, bw, 16);
        done = new NovaUi.Rect(tbX + 6 + bw + gap, tbY + 38, bw, 16);
        boolean overBar = mx >= tbX && mx < tbX + tbW && my >= tbY && my < tbY + tbH;

        List<ModuleManager.Placed> items = modules.layout(g, sw, sh, true);

        if (mouse.clicked) {
            int slotHit = -1;
            for (int i = 0; i < HudProfiles.SLOTS; i++) if (slotRects[i].in(mx, my)) slotHit = i;
            if (slotHit >= 0) {
                HudProfiles.select(modules, slotHit);
                Config.save(modules);
            } else if (saveProfile.in(mx, my)) {
                HudProfiles.saveActive(modules);
                Config.save(modules);
            } else if (reset.in(mx, my)) {
                for (Module m : modules.all()) { m.hudX = -1; m.hudY = -1; }
                Config.save(modules);
            } else if (done.in(mx, my)) {
                back();
                return;
            } else if (!overBar) {
                for (int i = items.size() - 1; i >= 0; i--) {
                    ModuleManager.Placed p = items.get(i);
                    if (mx >= p.x && mx < p.x + p.w && my >= p.y && my < p.y + p.h) {
                        // Al mover el primero, todos pasan a posición fija: así los demás no saltan de sitio.
                        for (ModuleManager.Placed q : items) fix(q, sw, sh, q.x, q.y);
                        dragging = p.module;
                        offX = mx - p.x;
                        offY = my - p.y;
                        break;
                    }
                }
            }
        }

        guides.clear();
        if (dragging != null) {
            if (mouse.down) {
                ModuleManager.Placed self = find(items, dragging);
                if (self != null) {
                    int nx = clampI(mx - offX, 0, sw - self.w), ny = clampI(my - offY, 0, sh - self.h);
                    nx = snapX(nx, self.w, sw, items);
                    ny = snapY(ny, self.h, sh, items);
                    fix(self, sw, sh, nx, ny);
                }
            } else {
                dragging = null;
                Config.save(modules);
            }
            items = modules.layout(g, sw, sh, true);
        }

        // Elementos con su marco.
        ModuleManager.Placed hovered = null;
        for (ModuleManager.Placed p : items) {
            p.module.drawHud(g, p.x, p.y, true);
            boolean over = mx >= p.x && mx < p.x + p.w && my >= p.y && my < p.y + p.h && !overBar;
            if (over) hovered = p;
            float a = anim("hud." + p.module.id, over || p.module == dragging);
            dashed(g, p.x - 2, p.y - 2, p.x + p.w + 2, p.y + p.h + 2, mix(0x66FFFFFF, CYAN, a));
        }
        for (int[] gd : guides) {
            if (gd[0] == 1) g.fill(gd[1], 0, gd[1] + 1, sh, 0xAA00D9FF);
            else g.fill(0, gd[1], sw, gd[1] + 1, 0xAA00D9FF);
        }
        ModuleManager.Placed tag = dragging != null ? find(items, dragging) : hovered;
        if (tag != null) {
            String label = tag.module.name;
            int lw = g.width(label) + 8;
            int lx = clampI(tag.x, 2, sw - lw - 2), ly = tag.y - 16 >= 2 ? tag.y - 16 : tag.y + tag.h + 4;
            round(g, lx, ly, lx + lw, ly + 12, 0xE0101318);
            outline(g, lx, ly, lx + lw, ly + 12, alpha(CYAN, 0.8f));
            g.text(label, lx + 4, ly + 2, WHITE);
        }

        // Barra de herramientas.
        round(g, tbX, tbY, tbX + tbW, tbY + tbH, 0xE6101318);
        outline(g, tbX, tbY, tbX + tbW, tbY + tbH, LINE);
        accentLine(g, tbX + 2, tbY, tbX + tbW - 2, 0.9f);
        textCentered(g, items.isEmpty() ? "No hay elementos activos" : "Arrastra para colocar", sw / 2, tbY + 5, items.isEmpty() ? MUTED : WHITE);
        for (int i = 0; i < HudProfiles.SLOTS; i++) {
            NovaUi.Rect r = slotRects[i];
            boolean act = HudProfiles.active() == i;
            float hv = anim("hudslot." + i, r.in(mx, my));
            if (act) roundGrad(g, r.x, r.y, r.x2(), r.y2(), BLUE, CYAN); else glass(g, r.x, r.y, r.x2(), r.y2(), hv);
            textCentered(g, String.valueOf(i + 1), r.x + r.w / 2, r.y + 4, WHITE);
            // Punto cian: ese hueco ya tiene un perfil guardado.
            if (HudProfiles.filled(i) && !act) g.fill(r.x2() - 5, r.y + 3, r.x2() - 3, r.y + 5, CYAN);
        }
        glass(g, saveProfile.x, saveProfile.y, saveProfile.x2(), saveProfile.y2(), anim("hudslot.save", saveProfile.in(mx, my)));
        textCentered(g, "Guardar", saveProfile.x + saveProfile.w / 2, saveProfile.y + 4, WHITE);
        barButton(g, reset, I_RESET, "Reiniciar", false, mx, my);
        barButton(g, done, I_PLAY, "Listo", true, mx, my);
    }

    private static void barButton(Gfx g, NovaUi.Rect r, String[] ic, String label, boolean primary, int mx, int my) {
        float hv = anim("hudbar." + label, r.in(mx, my));
        if (primary) roundGrad(g, r.x, r.y, r.x2(), r.y2(), mix(BLUE, 0xFF4FAEFF, hv), mix(CYAN, 0xFF7CEBFF, hv));
        else glass(g, r.x, r.y, r.x2(), r.y2(), hv);
        int lw = g.width(label) + 13, x = r.x + (r.w - lw) / 2;
        icon(g, ic, x, r.y + 4, 1, primary ? WHITE : mix(CYAN, WHITE, hv));
        g.text(label, x + 13, r.y + 4, WHITE);
    }

    private static ModuleManager.Placed find(List<ModuleManager.Placed> items, Module m) {
        for (ModuleManager.Placed p : items) if (p.module == m) return p;
        return null;
    }

    private static void fix(ModuleManager.Placed p, int sw, int sh, int x, int y) {
        p.module.hudX = sw - p.w <= 0 ? 0 : clampF(x / (float) (sw - p.w));
        p.module.hudY = sh - p.h <= 0 ? 0 : clampF(y / (float) (sh - p.h));
    }

    private int snapX(int x, int w, int sw, List<ModuleManager.Placed> items) {
        List<int[]> c = new ArrayList<>(); // {posición del elemento, línea guía}
        c.add(new int[]{MARGIN, MARGIN});
        c.add(new int[]{sw - w - MARGIN, sw - MARGIN});
        c.add(new int[]{sw / 2 - w / 2, sw / 2});
        for (ModuleManager.Placed o : items) {
            if (o.module == dragging) continue;
            c.add(new int[]{o.x, o.x});
            c.add(new int[]{o.x + o.w - w, o.x + o.w});
        }
        for (int[] k : c) if (Math.abs(x - k[0]) <= SNAP) { guides.add(new int[]{1, k[1]}); return k[0]; }
        return x;
    }

    private int snapY(int y, int h, int sh, List<ModuleManager.Placed> items) {
        List<int[]> c = new ArrayList<>();
        c.add(new int[]{MARGIN, MARGIN});
        c.add(new int[]{sh - h - MARGIN, sh - MARGIN});
        c.add(new int[]{sh / 2 - h / 2, sh / 2});
        for (ModuleManager.Placed o : items) {
            if (o.module == dragging) continue;
            c.add(new int[]{o.y, o.y});
            c.add(new int[]{o.y + o.h - h, o.y + o.h});
            c.add(new int[]{o.y + o.h + 2, o.y + o.h + 1}); // justo debajo de otro
        }
        for (int[] k : c) if (Math.abs(y - k[0]) <= SNAP) { guides.add(new int[]{0, k[1]}); return k[0]; }
        return y;
    }

    /** Marco discontinuo. */
    private static void dashed(Gfx g, int x1, int y1, int x2, int y2, int c) {
        for (int x = x1; x < x2; x += 4) { g.fill(x, y1, Math.min(x2, x + 2), y1 + 1, c); g.fill(x, y2 - 1, Math.min(x2, x + 2), y2, c); }
        for (int y = y1; y < y2; y += 4) { g.fill(x1, y, x1 + 1, Math.min(y2, y + 2), c); g.fill(x2 - 1, y, x2, Math.min(y2, y + 2), c); }
    }

    private static int clampI(int v, int lo, int hi) { return Math.max(lo, Math.min(Math.max(lo, hi), v)); }
    private static float clampF(float v) { return v < 0 ? 0 : (v > 1 ? 1 : v); }
}
