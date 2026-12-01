package com.novapx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.glfw.GLFW;

import java.util.Collections;
import java.util.List;

/**
 * Puente entre la interfaz compartida (src/shared) y Minecraft en este proyecto (1.15.2 a 1.21.11).
 * El proyecto de 26.x tiene su propia clase Nav con los mismos métodos.
 */
public final class Nav {
    private Nav() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    public static void warn(String msg) { Env.warn(msg); }

    public static void openMenu(ModuleManager modules) { Env.open(mc(), new NovaMenuScreen(modules)); }
    public static void openCanvas(Canvas canvas) { Env.open(mc(), new NovaCanvasScreen(canvas)); }
    public static void closeScreen() { Env.open(mc(), null); }

    /** true si la pantalla abierta es un Canvas de ese tipo. */
    public static boolean canvasOpen(Class<?> type) {
        Screen s = mc().currentScreen;
        return s instanceof NovaCanvasScreen && type.isInstance(((NovaCanvasScreen) s).canvas);
    }

    public static boolean mouseDown(int button) {
        try {
            long h = mc().getWindow().getHandle();
            return GLFW.glfwGetMouseButton(h, button == 1 ? GLFW.GLFW_MOUSE_BUTTON_RIGHT : GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean inWorld() { return mc().world != null; }

    // ---------- Pantalla de inicio ----------

    public static void singleplayer() { Env.open(mc(), Env.worldsScreen(mc().currentScreen)); }
    public static void multiplayer() { Env.open(mc(), Env.multiplayerScreen(mc().currentScreen, mc())); }
    public static void options() { Env.open(mc(), Env.optionsScreen(mc().currentScreen, mc())); }
    public static void skin() { Env.open(mc(), Env.skinScreen(mc().currentScreen, mc())); }
    public static void quit() { mc().scheduleStop(); }
    public static void vanillaTitle() { NovaTitle.showVanilla(mc()); }
    public static void titleFailed(Throwable t) { NovaTitle.fallback(mc(), t); }

    public static String userName() {
        try { return Env.userName(mc()); } catch (Throwable t) { return "Jugador"; }
    }

    public static List<String> resourcePacks() {
        try { return Env.resourcePacks(mc()); } catch (Throwable t) { return Collections.emptyList(); }
    }
}
