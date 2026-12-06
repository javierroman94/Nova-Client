package com.novapx.client;

import net.minecraft.client.gui.screen.Screen;

/** Menú de Nova Client (Shift derecho) en 1.8.9: panel de mods con pestañas, buscador y tarjetas. */
public class NovaMenuScreen extends Screen {
    private final ModuleManager modules;
    private final String version;
    private final long openedAt = System.currentTimeMillis();
    private MenuPainter.Layout layout;
    private boolean searchFocused;

    public NovaMenuScreen(ModuleManager modules) {
        this.modules = modules;
        this.version = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(NovaClient.ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("").split("\\+")[0];
    }

    @Override
    public void init() { layout = MenuPainter.layout(modules, width, height, new Gfx()::width); }

    @Override
    public void render(int mouseX, int mouseY, float delta) {
        if (layout == null) init();
        MenuPainter.draw(new Gfx(), modules, layout, version, width, height, mouseX, mouseY, searchFocused, openedAt);
    }

    private void relayout() { layout = MenuPainter.layout(modules, width, height, new Gfx()::width); }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        if (button != 0 || layout == null) return;
        searchFocused = layout.search.in(mx, my);
        if (layout.close.in(mx, my)) { client.setScreen(null); return; }
        if (layout.options.in(mx, my)) { Nav.options(); return; }
        if (layout.hud.in(mx, my)) { Nav.openCanvas(new HudEditor(modules, () -> Nav.openMenu(modules))); return; }
        for (int i = 0; i < layout.tabs.size(); i++) {
            if (layout.tabs.get(i).in(mx, my)) { MenuPainter.category = layout.tabIds.get(i); relayout(); return; }
        }
        java.util.List<Module> all = modules.all();
        for (int i = 0; i < all.size(); i++) {
            NovaUi.Rect gr = layout.gears[i];
            if (gr != null && gr.in(mx, my)) { Nav.openCanvas(new SettingsCanvas(modules, all.get(i))); return; }
        }
        for (int i = 0; i < all.size(); i++) {
            NovaUi.Rect r = layout.cards[i];
            if (r != null && r.in(mx, my)) { all.get(i).toggle(); Config.save(modules); return; }
        }
    }

    @Override
    protected void keyPressed(char c, int key) {
        if (key == 1 || key == org.lwjgl.input.Keyboard.KEY_RSHIFT) { client.setScreen(null); return; }
        if (!searchFocused) return;
        String q = MenuPainter.query;
        if (key == 14) { if (!q.isEmpty()) MenuPainter.query = q.substring(0, q.length() - 1); relayout(); }
        else if (c >= 32 && c != 127 && q.length() < 32) { MenuPainter.query = q + c; relayout(); }
    }

    @Override public boolean shouldPauseGame() { return false; }
}
