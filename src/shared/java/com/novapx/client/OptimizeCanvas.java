package com.novapx.client;

import static com.novapx.client.NovaUi.*;

/** Mods de optimización: lista con su estado y un botón para instalar los que faltan (ver Optimizer). */
public final class OptimizeCanvas implements Canvas {
    private static final int HEADER = 34, FOOTER = 38;

    private final Runnable parent;
    private final long openedAt = System.currentTimeMillis();

    /** «parent» abre la pantalla a la que se vuelve. */
    public OptimizeCanvas(Runnable parent) {
        this.parent = parent;
        Optimizer.checkOnce();
    }

    @Override public boolean showWorld() { return false; }
    @Override public void back() { parent.run(); }

    private static int stateColor(Optimizer.Item i) {
        switch (i.state) {
            case INSTALLED: return 0xFF5FD38D;
            case RESTART: return CYAN;
            case MISSING: return 0xFFFFB547;
            case WORKING: return BLUE;
            case ERROR: return 0xFFFF5C6C;
            default: return DIM;
        }
    }

    @Override
    public void render(Gfx g, int sw, int sh, int mx, int my, Mouse mouse) {
        java.util.List<Optimizer.Item> items = Optimizer.items();
        int W = Math.min(sw - 16, 420);
        // Si la pantalla es baja, las filas se acortan (hasta 16) para que quepa todo.
        int ROW = Math.max(16, Math.min(26, (sh - 12 - HEADER - 16 - FOOTER) / items.size()));
        boolean compact = ROW < 24;
        int H = Math.min(sh - 12, HEADER + 8 + items.size() * ROW + 8 + FOOTER);
        int x = (sw - W) / 2, y = (sh - H) / 2;
        float intro = easeOut((System.currentTimeMillis() - openedAt) / 300f);
        y += Math.round((1 - intro) * 8);

        g.fill(0, 0, sw, sh, 0x78000000);
        round(g, x, y, x + W, y + H, 0xE6101318);
        outline(g, x, y, x + W, y + H, LINE);
        accentLine(g, x + 2, y, x + W - 2, 0.95f);

        Rect backR = new Rect(x + 6, y + 9, 16, 16), closeR = new Rect(x + W - 22, y + 9, 16, 16);
        iconButton(g, backR, I_BACK, "opt.back", mx, my);
        iconButton(g, closeR, I_CLOSE, "opt.close", mx, my);
        icon(g, I_BOLT, x + 30, y + 8, 2, CYAN);
        String title = "§lMods de optimización";
        g.text(title, x + 52, y + 8, WHITE);
        g.text(fit(g, "Mucho más FPS en ordenadores modestos", W - 80), x + 52, y + 20, DIM);
        g.fill(x + 1, y + HEADER, x + W - 1, y + HEADER + 1, LINE);

        int ry = y + HEADER + 8;
        for (Optimizer.Item it : items) {
            round(g, x + 6, ry, x + W - 6, ry + ROW - 2, 0x14FFFFFF);
            g.fill(x + 6, ry + 3, x + 8, ry + ROW - 5, stateColor(it));
            String lbl = it.detail.isEmpty() ? Optimizer.label(it) : it.detail;
            int pw = Math.min(110, g.width(lbl) + 14), px = x + W - 10 - pw;
            if (compact) {
                // Una sola línea: el nombre y, a continuación, para qué sirve.
                g.text(it.name, x + 14, ry + 5, WHITE);
                int nx = x + 14 + g.width(it.name) + 8;
                g.text(fit(g, it.why, px - nx - 8), nx, ry + 5, MUTED);
            } else {
                g.text(it.name, x + 14, ry + 3, WHITE);
                g.text(fit(g, it.why, W - 150), x + 14, ry + 13, MUTED);
            }
            int py = ry + (ROW - 2 - 13) / 2;
            round(g, px, py, px + pw, py + 13, alpha(stateColor(it), 0.22f));
            outline(g, px, py, px + pw, py + 13, alpha(stateColor(it), 0.8f));
            textCentered(g, fit(g, lbl, pw - 6), px + pw / 2, py + 3, WHITE);
            ry += ROW;
        }

        // Pie: mensaje y botón.
        g.fill(x + 1, y + H - FOOTER, x + W - 1, y + H - FOOTER + 1, LINE);
        int missing = Optimizer.missing();
        boolean can = missing > 0 && !Optimizer.busy();
        String btn = Optimizer.busy() ? "Un momento…" : (missing > 0 ? "Instalar " + missing + (missing == 1 ? " mod" : " mods") : "Todo al día");
        int bw = Math.max(110, g.width(btn) + 24);
        Rect btnR = new Rect(x + W - 8 - bw, y + H - FOOTER + 8, bw, 18);
        float hv = can ? anim("opt.btn", btnR.in(mx, my)) : 0;
        if (can) roundGrad(g, btnR.x, btnR.y, btnR.x2(), btnR.y2(), mix(BLUE, 0xFF4FAEFF, hv), mix(CYAN, 0xFF7CEBFF, hv));
        else glass(g, btnR.x, btnR.y, btnR.x2(), btnR.y2(), 0);
        textCentered(g, btn, btnR.x + btnR.w / 2, btnR.y + 5, can ? WHITE : MUTED);

        String msg = Optimizer.message();
        if (msg.isEmpty() && Optimizer.anyRestart()) msg = "Reinicia el juego para activarlos.";
        if (msg.isEmpty()) msg = "Se descargan de Modrinth y se comprueba su huella.";
        g.text(fit(g, msg, W - bw - 30), x + 12, y + H - FOOTER + 9, Optimizer.anyRestart() ? CYAN : MUTED);
        g.text(fit(g, "Minecraft " + mcLabel(), W - bw - 30), x + 12, y + H - FOOTER + 22, DIM);

        if (mouse.clicked) {
            if (backR.in(mx, my)) back();
            else if (closeR.in(mx, my)) Nav.closeScreen();
            else if (can && btnR.in(mx, my)) Optimizer.installMissing();
        }
    }

    private static String mcLabel() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
    }

    private static void iconButton(Gfx g, Rect r, String[] ic, String key, int mx, int my) {
        float hv = anim(key, r.in(mx, my));
        round(g, r.x, r.y, r.x2(), r.y2(), alpha(GLASS_HOVER, hv));
        if (hv > 0.01f) outline(g, r.x, r.y, r.x2(), r.y2(), alpha(BLUE, hv * 0.8f));
        icon(g, ic, r.x + (r.w - 9) / 2, r.y + (r.h - 9) / 2, 1, mix(MUTED, WHITE, hv));
    }
}
