package com.novapx.client;

import static com.novapx.client.NovaUi.*;

/** Ajustes de un mod: activarlo, cada uno de sus ajustes, su posición en el HUD y una vista previa en directo. */
public final class SettingsCanvas implements Canvas {
    private static final int HEADER = 34, ROW = 20, FOOTER = 26;

    private final ModuleManager modules;
    private final Module module;
    private final long openedAt = System.currentTimeMillis();

    public SettingsCanvas(ModuleManager modules, Module module) { this.modules = modules; this.module = module; }

    @Override public boolean showWorld() { return false; }

    @Override
    public void back() { Nav.openMenu(modules); }

    private void close() { Nav.closeScreen(); }

    @Override
    public void render(Gfx g, int sw, int sh, int mx, int my, Mouse mouse) {
        int rows = 1 + module.settings().size() + (module.hasHud() ? 1 : 0) + (module.actionLabel() != null ? 1 : 0);
        int W = Math.min(sw - 16, 420);
        boolean preview = module.hasHud() && W >= 360;
        int rowsW = preview ? W - 150 : W;
        int H = Math.min(sh - 12, Math.max(HEADER + 8 + rows * ROW + 8 + FOOTER, preview ? HEADER + 110 + FOOTER : 0));
        int x = (sw - W) / 2, y = (sh - H) / 2;
        float intro = easeOut((System.currentTimeMillis() - openedAt) / 300f);
        y += Math.round((1 - intro) * 8);

        g.fill(0, 0, sw, sh, 0x78000000);
        round(g, x, y, x + W, y + H, 0xE6101318);
        outline(g, x, y, x + W, y + H, LINE);
        accentLine(g, x + 2, y, x + W - 2, 0.95f);

        // Cabecera: volver, icono, nombre y descripción, cerrar.
        NovaUi.Rect backR = new NovaUi.Rect(x + 6, y + 9, 16, 16), closeR = new NovaUi.Rect(x + W - 22, y + 9, 16, 16);
        iconButton(g, backR, I_BACK, "set.back", mx, my);
        iconButton(g, closeR, I_CLOSE, "set.close", mx, my);
        icon(g, moduleIcon(module.id), x + 28, y + 8, 2, module.isEnabled() ? CYAN : DIM);
        String title = "§l" + module.name.replaceFirst("^[^\\p{L}\\p{N}]+\\s*", "");
        g.text(title, x + 50, y + 8, WHITE);
        int pillX = x + 50 + g.width(title) + 6;
        round(g, pillX, y + 6, pillX + g.width("AJUSTES") + 8, y + 18, alpha(BLUE, 0.28f));
        outline(g, pillX, y + 6, pillX + g.width("AJUSTES") + 8, y + 18, alpha(BLUE, 0.9f));
        g.text("AJUSTES", pillX + 4, y + 8, CYAN);
        g.text(fit(g, module.description, W - 80), x + 50, y + 20, DIM);
        g.fill(x + 1, y + HEADER, x + W - 1, y + HEADER + 1, LINE);

        // Filas.
        int ry = y + HEADER + 8;
        int right = x + rowsW - 10;
        row(g, x, ry, rowsW, "Activado", mx, my, "row.enabled");
        toggleSwitch(g, right - 22, ry + 4, anim("set.on." + module.id, module.isEnabled()), rowHit(x, ry, rowsW, mx, my) ? 1 : 0);
        if (mouse.clicked && rowHit(x, ry, rowsW, mx, my)) { module.toggle(); module.refresh(); Config.save(modules); }
        ry += ROW;

        for (Setting s : module.settings()) {
            boolean over = rowHit(x, ry, rowsW, mx, my);
            row(g, x, ry, rowsW, s.name, mx, my, "row." + s.id);
            if (s instanceof Setting.Toggle) {
                toggleSwitch(g, right - 22, ry + 4, anim("set.t." + module.id + s.id, ((Setting.Toggle) s).get()), over ? 1 : 0);
                if (over && (mouse.clicked || mouse.rightClicked)) { s.cycle(1); module.refresh(); Config.save(modules); }
            } else {
                String v = s.display();
                int pw = Math.max(74, g.width(v) + 26), px = right - pw;
                round(g, px, ry + 3, right, ry + 16, over ? GLASS_HOVER : OFF);
                outline(g, px, ry + 3, right, ry + 16, over ? alpha(BLUE, 0.8f) : LINE);
                g.text("‹", px + 5, ry + 5, over && mx < px + pw / 3 ? CYAN : MUTED);
                g.text("›", right - 9, ry + 5, over && mx >= px + pw / 3 ? CYAN : MUTED);
                textCentered(g, v, px + pw / 2, ry + 5, WHITE);
                if (s.id.equals("color") || s.id.equals("pressed")) g.fill(px + 12, ry + 7, px + 17, ry + 12, Setting.colorOf((Setting.Choice) s));
                if (over && mouse.clicked) { s.cycle(mx < px + pw / 3 ? -1 : 1); module.refresh(); Config.save(modules); }
                if (over && mouse.rightClicked) { s.cycle(-1); module.refresh(); Config.save(modules); }
            }
            ry += ROW;
        }

        if (module.hasHud()) {
            row(g, x, ry, rowsW, "Posición en pantalla", mx, my, "row.pos");
            String lbl = "Editar HUD";
            NovaUi.Rect b = new NovaUi.Rect(right - g.width(lbl) - 20, ry + 2, g.width(lbl) + 20, 15);
            float hb = anim("set.edit", b.in(mx, my));
            glass(g, b.x, b.y, b.x2(), b.y2(), hb);
            icon(g, I_MOVE, b.x + 4, b.y + 3, 1, mix(CYAN, WHITE, hb));
            g.text(lbl, b.x + 16, b.y + 4, WHITE);
            if (mouse.clicked && rowHit(x, ry, rowsW, mx, my)) {
                Nav.openCanvas(new HudEditor(modules, () -> Nav.openCanvas(new SettingsCanvas(modules, module))));
                return;
            }
        }

        if (module.actionLabel() != null) {
            row(g, x, ry, rowsW, module.actionTitle(), mx, my, "row.action");
            String lbl = module.actionLabel();
            NovaUi.Rect b = new NovaUi.Rect(right - g.width(lbl) - 20, ry + 2, g.width(lbl) + 20, 15);
            float hb = anim("set.action", b.in(mx, my));
            glass(g, b.x, b.y, b.x2(), b.y2(), hb);
            icon(g, I_BOLT, b.x + 4, b.y + 3, 1, mix(CYAN, WHITE, hb));
            g.text(lbl, b.x + 16, b.y + 4, WHITE);
            if (mouse.clicked && rowHit(x, ry, rowsW, mx, my)) {
                module.action(() -> Nav.openCanvas(new SettingsCanvas(modules, module)));
                return;
            }
            ry += ROW;
        }

        // Vista previa en directo del elemento del HUD.
        if (preview) {
            int px1 = x + rowsW, py1 = y + HEADER + 8, px2 = x + W - 10, py2 = y + H - FOOTER - 6;
            round(g, px1, py1, px2, py2, 0x50000000);
            outline(g, px1, py1, px2, py2, LINE);
            textCentered(g, "Vista previa", (px1 + px2) / 2, py1 + 4, DIM);
            int[] size = module.hudSize(g, true);
            module.drawHud(g, (px1 + px2) / 2 - size[0] / 2, (py1 + 14 + py2) / 2 - size[1] / 2, true);
            if (!module.isEnabled()) textCentered(g, "(desactivado)", (px1 + px2) / 2, py2 - 12, DIM);
        }

        // Pie: restablecer y listo.
        g.fill(x + 1, y + H - FOOTER, x + W - 1, y + H - FOOTER + 1, LINE);
        NovaUi.Rect resetR = new NovaUi.Rect(x + 8, y + H - FOOTER + 5, g.width("Restablecer") + 22, 16);
        NovaUi.Rect doneR = new NovaUi.Rect(x + W - 8 - 70, y + H - FOOTER + 5, 70, 16);
        float hr = anim("set.reset", resetR.in(mx, my)), hd = anim("set.done", doneR.in(mx, my));
        glass(g, resetR.x, resetR.y, resetR.x2(), resetR.y2(), hr);
        icon(g, I_RESET, resetR.x + 5, resetR.y + 4, 1, mix(MUTED, CYAN, hr));
        g.text("Restablecer", resetR.x + 18, resetR.y + 4, mix(MUTED, WHITE, hr));
        roundGrad(g, doneR.x, doneR.y, doneR.x2(), doneR.y2(), mix(BLUE, 0xFF4FAEFF, hd), mix(CYAN, 0xFF7CEBFF, hd));
        textCentered(g, "Listo", doneR.x + doneR.w / 2, doneR.y + 4, WHITE);

        if (mouse.clicked) {
            if (backR.in(mx, my) || doneR.in(mx, my)) back();
            else if (closeR.in(mx, my)) close();
            else if (resetR.in(mx, my)) { module.resetSettings(); module.refresh(); Config.save(modules); }
        }
    }

    private static boolean rowHit(int x, int ry, int rowsW, int mx, int my) {
        return mx >= x + 6 && mx < x + rowsW - 6 && my >= ry && my < ry + ROW;
    }

    private static void row(Gfx g, int x, int ry, int rowsW, String label, int mx, int my, String key) {
        float hv = anim("set." + key, rowHit(x, ry, rowsW, mx, my));
        round(g, x + 6, ry, x + rowsW - 6, ry + ROW - 1, alpha(GLASS_HOVER, hv));
        g.text(label, x + 12, ry + 6, mix(MUTED, WHITE, hv));
    }

    private static void iconButton(Gfx g, NovaUi.Rect r, String[] ic, String key, int mx, int my) {
        float hv = anim(key, r.in(mx, my));
        round(g, r.x, r.y, r.x2(), r.y2(), alpha(GLASS_HOVER, hv));
        if (hv > 0.01f) outline(g, r.x, r.y, r.x2(), r.y2(), alpha(BLUE, hv * 0.8f));
        icon(g, ic, r.x + (r.w - 9) / 2, r.y + (r.h - 9) / 2, 1, mix(MUTED, WHITE, hv));
    }
}
