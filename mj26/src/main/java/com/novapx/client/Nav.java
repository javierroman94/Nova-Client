package com.novapx.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

import java.util.Collections;
import java.util.List;

/** Puente entre la interfaz compartida (src/shared) y Minecraft 26.x. El proyecto principal tiene su propia Nav con los mismos métodos. */
public final class Nav {
    private Nav() {}

    private static Minecraft mc() { return Minecraft.getInstance(); }
    private static Screen current() { return Compat.screen(mc()); }

    public static void warn(String msg) { NovaClient.LOG.warn(msg); }

    public static void openMenu(ModuleManager modules) { Compat.open(mc(), new NovaMenuScreen(modules)); }
    public static void openCanvas(Canvas canvas) { Compat.open(mc(), new NovaCanvasScreen(canvas)); }
    public static void closeScreen() { Compat.open(mc(), null); }

    public static boolean canvasOpen(Class<?> type) {
        Screen s = current();
        return s instanceof NovaCanvasScreen && type.isInstance(((NovaCanvasScreen) s).canvas);
    }

    /** Botones pulsados según los eventos de la pantalla de Nova (26.3 ya no usa GLFW, así que no se lee la ventana). */
    static final boolean[] held = new boolean[2];

    public static boolean mouseDown(int button) { return button >= 0 && button < 2 && held[button]; }

    public static boolean inWorld() { return mc().level != null; }

    // ---------- Pantalla de inicio ----------

    public static void singleplayer() { Compat.open(mc(), new SelectWorldScreen(current())); }
    public static void multiplayer() {
        Compat.open(mc(), mc().options.skipMultiplayerWarning ? new JoinMultiplayerScreen(current()) : new SafetyScreen(current()));
    }
    public static void options() { Compat.open(mc(), Compat.optionsScreen(current(), mc())); }
    public static void skin() { Compat.open(mc(), new SkinCustomizationScreen(current(), mc().options)); }
    public static void quit() { mc().stop(); }
    public static void vanillaTitle() { NovaTitle.showVanilla(mc()); }
    public static void titleFailed(Throwable t) { NovaTitle.fallback(mc(), t); }

    public static String userName() {
        try { return mc().getUser().getName(); } catch (Throwable t) { return "Jugador"; }
    }

    public static List<String> resourcePacks() {
        try { return mc().options.resourcePacks; } catch (Throwable t) { return Collections.emptyList(); }
    }
}
