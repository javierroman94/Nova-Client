package com.novapx.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerWarningScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.SkinOptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.novapx.client.NovaUi.*;

/**
 * Pantalla de inicio de Nova Client: fondo de Minecraft desenfocado, barra superior con navegación,
 * logo NOVA PX, botón JUGAR, versión y perfil (modo), cuenta y notificaciones.
 * Todo se dibuja con rectángulos y texto; los clics los recogen botones invisibles de Minecraft
 * (así funcionan el teclado, el sonido y la navegación con Tab en todas las versiones).
 */
public class NovaTitleScreen extends NovaScreenBase {
    private static final int TOP = 24, BOTTOM = 20;
    private static boolean noticesSeen;

    private final ModuleManager modules;
    private final String version, mcVersion;
    private final long openedAt = System.currentTimeMillis();
    private final List<Hit> hits = new ArrayList<>();
    private final List<Notice> notices = new ArrayList<>();
    private boolean backgroundDone, noticesOpen;
    private ButtonWidget catcher;

    private Rect navHome, navMods, navOptions, bell, account, play, single, mods, chipVersion, chipProfile, quit, vanilla;
    private int logoPx, logoTop;

    /** Zona clicable: su botón invisible y lo que se muestra al pasar el ratón. */
    private static final class Hit {
        final Rect r; final ButtonWidget b; final String tip;
        Hit(Rect r, ButtonWidget b, String tip) { this.r = r; this.b = b; this.tip = tip; }
    }

    /** Aviso real del estado del cliente (no hay avisos inventados). */
    private static final class Notice {
        final String[] icon; final String title, body; final int color;
        Notice(String[] icon, String title, String body, int color) { this.icon = icon; this.title = title; this.body = body; this.color = color; }
    }

    public NovaTitleScreen(ModuleManager modules) {
        super(Text.literal("Nova Client"));
        this.modules = modules;
        this.version = FabricLoader.getInstance().getModContainer(NovaClient.ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("").split("\\+")[0];
        this.mcVersion = FabricLoader.getInstance().getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");
    }

    // ---------- Montaje ----------

    @Override
    protected void init() {
        hits.clear();
        noticesOpen = false;
        buildNotices();
        int w = this.width, h = this.height, cx = w / 2;

        // Barra superior: navegación en el centro, notificaciones y cuenta a la derecha.
        int navW = 22, navGap = 4, navX = cx - (3 * navW + 2 * navGap) / 2;
        navHome = new Rect(navX, 3, navW, 18);
        navMods = new Rect(navX + navW + navGap, 3, navW, 18);
        navOptions = new Rect(navX + 2 * (navW + navGap), 3, navW, 18);
        String user = userName();
        int accW = Math.min(130, 30 + this.textRenderer.getWidth(user));
        account = new Rect(w - 8 - accW, 3, accW, 18);
        bell = new Rect(account.x - 24, 3, 20, 18);

        // Bloque central.
        logoPx = Math.max(2, Math.min(5, h / 80));
        while (logoPx > 2 && wordmarkWidth(logoPx) > w - 40) logoPx--;
        int contentH = 7 * logoPx + 13 + 12 + 26 + 6 + 20 + 10 + 16;
        logoTop = TOP + Math.max(6, (h - TOP - BOTTOM - contentH) / 2);
        int y = logoTop + 7 * logoPx + 13 + 12;
        play = new Rect(cx - 90, y, 180, 26);
        y += 26 + 6;
        single = new Rect(cx - 90, y, 87, 20);
        mods = new Rect(cx + 3, y, 87, 20);
        y += 20 + 10;
        String verLabel = versionLabel(), profLabel = "Perfil: " + profileName();
        int vw = 26 + this.textRenderer.getWidth(verLabel), pw = 34 + this.textRenderer.getWidth(profLabel);
        int chipsX = cx - (vw + 6 + pw) / 2;
        chipVersion = new Rect(chipsX, y, vw, 16);
        chipProfile = new Rect(chipsX + vw + 6, y, pw, 16);

        // Barra inferior.
        quit = new Rect(6, h - BOTTOM + 2, 16 + this.textRenderer.getWidth("Salir") + 8, 16);
        vanilla = new Rect(quit.x2() + 4, h - BOTTOM + 2, 16 + this.textRenderer.getWidth("Menú de Minecraft") + 8, 16);

        hit(navHome, "Inicio", () -> {});
        hit(navMods, "Mods de Nova", () -> this.client.setScreen(new NovaMenuScreen(modules)));
        hit(navOptions, "Opciones", () -> this.client.setScreen(new OptionsScreen(this, this.client.options)));
        hit(bell, "Notificaciones", () -> { noticesOpen = !noticesOpen; noticesSeen = true; updateActive(); });
        hit(account, "Cuenta: personaliza tu aspecto", () -> this.client.setScreen(new SkinOptionsScreen(this, this.client.options)));
        hit(play, null, this::openMultiplayer);
        hit(single, null, () -> this.client.setScreen(new SelectWorldScreen(this)));
        hit(mods, null, () -> this.client.setScreen(new NovaMenuScreen(modules)));
        hit(chipProfile, "Cambia de modo en el panel de mods", () -> {
            MenuPainter.category = "modes";
            this.client.setScreen(new NovaMenuScreen(modules));
        });
        hit(quit, null, () -> this.client.scheduleStop());
        hit(vanilla, null, () -> {
            TitleScreen v = new TitleScreen();
            NovaTitle.allowedVanilla = v;
            this.client.setScreen(v);
        });
        // Mientras el panel de notificaciones está abierto, un clic fuera lo cierra.
        catcher = invisible(new Rect(0, 0, w, h), () -> { noticesOpen = false; updateActive(); });
        updateActive();
    }

    private void openMultiplayer() {
        this.client.setScreen(this.client.options.skipMultiplayerWarning ? new MultiplayerScreen(this) : new MultiplayerWarningScreen(this));
    }

    private ButtonWidget invisible(Rect r, Runnable action) {
        ButtonWidget b = ButtonWidget.builder(Text.empty(), x -> action.run()).dimensions(r.x, r.y, r.w, r.h).build();
        b.setAlpha(0f);
        addDrawableChild(b);
        return b;
    }

    private void hit(Rect r, String tip, Runnable action) { hits.add(new Hit(r, invisible(r, action), tip)); }

    private void updateActive() {
        for (Hit hi : hits) hi.b.active = !noticesOpen || hi.r == bell;
        catcher.visible = noticesOpen;
        catcher.active = noticesOpen;
    }

    private String userName() {
        try { return this.client.getSession().getUsername(); } catch (Throwable t) { return "Jugador"; }
    }

    private String versionLabel() { return "Minecraft " + (mcVersion.isEmpty() ? "?" : mcVersion) + " · Fabric"; }

    private String profileName() {
        for (Module m : modules.all()) {
            if (m.isEnabled() && m.id.equals("mode_pvp")) return "PvP";
            if (m.isEnabled() && m.id.equals("mode_classic")) return "Clásico";
        }
        return "Personalizado";
    }

    /** Avisos reales: versión y módulos activos, y estado del texture pack Nova. */
    private void buildNotices() {
        notices.clear();
        int on = 0;
        for (Module m : modules.all()) if (m.isEnabled()) on++;
        notices.add(new Notice(I_STAR, "Nova Client v" + version, on + " de " + modules.all().size() + " mods activos", CYAN));
        boolean enabled = false;
        try { for (String p : this.client.options.resourcePacks) if (p.contains("Nova-Pack")) enabled = true; } catch (Throwable ignored) {}
        boolean installed = false;
        try (Stream<Path> s = Files.list(FabricLoader.getInstance().getGameDir().resolve("resourcepacks"))) {
            installed = s.anyMatch(p -> p.getFileName().toString().contains("Nova-Pack"));
        } catch (Exception ignored) {}
        if (enabled) notices.add(new Notice(I_CUBE, "Texture pack Nova activo", "Menús y bloques con estilo Nova", BLUE));
        else if (installed) notices.add(new Notice(I_CUBE, "Texture pack Nova sin activar", "Opciones → Paquetes de recursos", 0xFFFFB547));
        else notices.add(new Notice(I_CUBE, "Descarga el texture pack Nova", "Nova-Pack.zip en las releases de GitHub", BLUE));
    }

    // ---------- Dibujo ----------

    // Fondo: unas versiones lo piden desde render() y otras por separado; se pinta una sola vez por fotograma
    // (desde 1.21.6 Minecraft no deja desenfocar dos veces en el mismo fotograma).
    public void renderBackground(DrawContext ctx) { paintBackground(ctx, 0, 0, 0); }
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) { paintBackground(ctx, mouseX, mouseY, delta); }

    private void paintBackground(DrawContext ctx, int mx, int my, float delta) {
        if (backgroundDone) return;
        backgroundDone = true;
        Gfx g = new Gfx(ctx);
        if (!vanillaBlurBackground(ctx, mx, my, delta)) backdrop(g, this.width, this.height);
        vgrad(g, 0, 0, this.width, this.height, 0x40101318, 0xA8101318);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        try {
            paintBackground(ctx, mouseX, mouseY, delta);
            super.render(ctx, mouseX, mouseY, delta);
            paintUi(new Gfx(ctx), mouseX, mouseY);
        } catch (Throwable t) {
            NovaTitle.fallback(this.client, t);
        } finally {
            backgroundDone = false;
        }
    }

    private float hover(String key, Rect r, int mx, int my) {
        boolean on = r.in(mx, my) && !noticesOpen;
        for (Hit hi : hits) if (hi.r == r && hi.b.isFocused()) on = true;
        if (r == bell && noticesOpen) on = true;
        return anim("title." + key, on);
    }

    private void paintUi(Gfx g, int mx, int my) {
        int w = this.width, h = this.height, cx = w / 2;
        float t = time();
        float intro = easeOut((System.currentTimeMillis() - openedAt) / 700f);

        // Barra superior.
        g.fill(0, 0, w, TOP, 0xB0101318);
        g.fill(0, TOP - 1, w, TOP, LINE);
        accentLine(g, 0, TOP - 1, Math.round(w * intro), 0.7f);
        mark(g, 8, 3, 2, (float) Math.sin(t * 2.2) * 0.5f + 0.5f);
        g.text("§lNOVA PX", 32, 4, WHITE);
        g.text("v" + version, 32, 14, MUTED);

        navButton(g, navHome, I_HOME, "home", true, mx, my);
        navButton(g, navMods, I_GRID, "mods", false, mx, my);
        navButton(g, navOptions, I_GEAR, "options", false, mx, my);

        float hb = hover("bell", bell, mx, my);
        round(g, bell.x, bell.y, bell.x2(), bell.y2(), alpha(GLASS_HOVER, hb));
        icon(g, I_BELL, bell.x + 6, bell.y + 5, 1, mix(MUTED, WHITE, hb));
        if (!noticesSeen) {
            int bx = bell.x2() - 8, by = bell.y - 1;
            round(g, bx - 1, by - 1, bx + 10, by + 11, BLACK);
            round(g, bx, by, bx + 9, by + 10, CYAN);
            g.plain(String.valueOf(notices.size()), bx + 2, by + 1, BLACK);
        }

        float ha = hover("account", account, mx, my);
        glass(g, account.x, account.y, account.x2(), account.y2(), ha);
        String user = userName();
        roundGrad(g, account.x + 3, account.y + 3, account.x + 15, account.y + 15, BLUE, CYAN);
        g.centered(user.isEmpty() ? "?" : user.substring(0, 1).toUpperCase(), account.x + 9, account.y + 5, WHITE);
        g.text(fit(g, user, account.w - 24), account.x + 19, account.y + 5, WHITE);

        // Logo y subtítulo (caen suavemente al abrir).
        int drop = Math.round((1 - intro) * -10);
        int lw = wordmarkWidth(logoPx);
        float shine = ((t % 4f) / 4f) * 1.6f - 0.3f;
        wordmark(g, cx - lw / 2, logoTop + drop, logoPx, shine);
        textCentered(g, "§bC L I E N T", cx, logoTop + 7 * logoPx + 5 + drop, CYAN);

        // JUGAR (botón principal).
        int rise = Math.round((1 - easeOut((System.currentTimeMillis() - openedAt - 120) / 700f)) * 8);
        Rect p = play;
        float hp = hover("play", p, mx, my);
        int py = p.y + rise;
        glow(g, p.x, py, p.x2(), py + p.h, 0.35f + 0.65f * hp);
        roundGrad(g, p.x, py, p.x2(), py + p.h, mix(BLUE, 0xFF4FAEFF, hp), mix(CYAN, 0xFF7CEBFF, hp));
        int band = p.x + Math.round(((t % 3f) / 3f) * (p.w + 40)) - 20;
        for (int i = 0; i < 10; i++) {
            int bx = band + i;
            if (bx > p.x + 2 && bx < p.x2() - 2) g.fill(bx, py + 2, bx + 1, py + p.h - 2, alpha(WHITE, 0.16f * (1 - Math.abs(i - 5) / 5f)));
        }
        g.fill(p.x + 2, py + 1, p.x2() - 2, py + 2, 0x40FFFFFF);
        String jugar = "§lJUGAR";
        int jw = g.width(jugar) + 13;
        icon(g, I_PLAY, cx - jw / 2, py + 9, 1, WHITE);
        g.text(jugar, cx - jw / 2 + 13, py + 9, WHITE);

        secondary(g, single, I_WORLD, "Un jugador", "single", rise, mx, my);
        secondary(g, mods, I_GRID, "Mods", "modsbtn", rise, mx, my);

        // Versión (informativa) y perfil (modo de Nova).
        Rect v = chipVersion;
        glass(g, v.x, v.y + rise, v.x2(), v.y2() + rise, 0);
        icon(g, I_CUBE, v.x + 5, v.y + 4 + rise, 1, CYAN);
        g.text(versionLabel(), v.x + 18, v.y + 4 + rise, MUTED);
        Rect pr = chipProfile;
        float hpr = hover("profile", pr, mx, my);
        glass(g, pr.x, pr.y + rise, pr.x2(), pr.y2() + rise, hpr);
        icon(g, "PvP".equals(profileName()) ? I_SWORD : ("Personalizado".equals(profileName()) ? I_STAR : I_HOME), pr.x + 5, pr.y + 4 + rise, 1, mix(BLUE, CYAN, hpr));
        g.text("Perfil: §f" + profileName(), pr.x + 18, pr.y + 4 + rise, MUTED);
        g.text("▾", pr.x2() - 11, pr.y + 4 + rise, mix(MUTED, WHITE, hpr));

        // Barra inferior.
        g.fill(0, h - BOTTOM, w, h, 0x90101318);
        g.fill(0, h - BOTTOM, w, h - BOTTOM + 1, LINE);
        smallButton(g, quit, I_POWER, "Salir", "quit", mx, my);
        smallButton(g, vanilla, I_BACK, "Menú de Minecraft", "vanilla", mx, my);
        String legal = "No afiliado con Mojang ni Microsoft.";
        if (vanilla.x2() + 8 + g.width(legal) < w - 6) g.text(legal, w - g.width(legal) - 8, h - 14, DIM);

        // Ayuda al pasar el ratón por los iconos de la barra.
        for (Hit hi : hits) {
            if (hi.tip == null || noticesOpen || !hi.r.in(mx, my) || hi.r.y > TOP) continue;
            int tw = g.width(hi.tip) + 10;
            int tx = Math.max(4, Math.min(w - tw - 4, hi.r.x + hi.r.w / 2 - tw / 2));
            glass(g, tx, TOP + 3, tx + tw, TOP + 17, 0);
            g.text(hi.tip, tx + 5, TOP + 6, WHITE);
        }
        Hit hpHit = hitFor(chipProfile);
        if (hpHit != null && chipProfile.in(mx, my) && !noticesOpen) {
            int tw = g.width(hpHit.tip) + 10;
            int tx = Math.max(4, Math.min(w - tw - 4, cx - tw / 2));
            glass(g, tx, chipProfile.y2() + 4, tx + tw, chipProfile.y2() + 18, 0);
            g.text(hpHit.tip, tx + 5, chipProfile.y2() + 7, WHITE);
        }

        if (noticesOpen) paintNotices(g);
    }

    private Hit hitFor(Rect r) { for (Hit hi : hits) if (hi.r == r) return hi; return null; }

    private void navButton(Gfx g, Rect r, String[] ic, String key, boolean active, int mx, int my) {
        float hv = hover(key, r, mx, my);
        if (active) round(g, r.x, r.y, r.x2(), r.y2(), alpha(BLUE, 0.30f));
        else round(g, r.x, r.y, r.x2(), r.y2(), alpha(GLASS_HOVER, hv));
        icon(g, ic, r.x + (r.w - 9) / 2, r.y + 4, 1, active ? WHITE : mix(MUTED, WHITE, hv));
        if (active) g.fill(r.x + 5, TOP - 2, r.x2() - 5, TOP - 1, CYAN);
    }

    private void secondary(Gfx g, Rect r, String[] ic, String label, String key, int rise, int mx, int my) {
        float hv = hover(key, r, mx, my);
        int y = r.y + rise;
        glass(g, r.x, y, r.x2(), y + r.h, hv);
        int lw = g.width(label) + 13;
        int x = r.x + (r.w - lw) / 2;
        icon(g, ic, x, y + 6, 1, mix(CYAN, WHITE, hv));
        g.text(label, x + 13, y + 6, WHITE);
    }

    private void smallButton(Gfx g, Rect r, String[] ic, String label, String key, int mx, int my) {
        float hv = hover(key, r, mx, my);
        round(g, r.x, r.y, r.x2(), r.y2(), alpha(GLASS_HOVER, hv));
        icon(g, ic, r.x + 4, r.y + 4, 1, mix(MUTED, CYAN, hv));
        g.text(label, r.x + 17, r.y + 4, mix(MUTED, WHITE, hv));
    }

    private void paintNotices(Gfx g) {
        int pw = Math.min(210, this.width - 16);
        int x2 = Math.min(this.width - 8, bell.x2() + 40), x1 = x2 - pw, y = TOP + 4;
        int ph = 18 + notices.size() * 30 + 4;
        round(g, x1, y, x2, y + ph, 0xF2101318);
        outline(g, x1, y, x2, y + ph, alpha(BLUE, 0.6f));
        accentLine(g, x1 + 2, y, x2 - 2, 0.9f);
        g.text("§lNotificaciones", x1 + 8, y + 6, WHITE);
        int iy = y + 18;
        for (Notice n : notices) {
            round(g, x1 + 4, iy, x2 - 4, iy + 27, 0x10FFFFFF);
            g.fill(x1 + 4, iy + 3, x1 + 6, iy + 24, n.color);
            icon(g, n.icon, x1 + 11, iy + 9, 1, n.color);
            g.text(fit(g, n.title, pw - 36), x1 + 26, iy + 4, WHITE);
            g.text(fit(g, n.body, pw - 36), x1 + 26, iy + 15, MUTED);
            iy += 30;
        }
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
