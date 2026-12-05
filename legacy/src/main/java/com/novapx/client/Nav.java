package com.novapx.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SettingsScreen;
import net.minecraft.client.gui.screen.options.SkinOptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

import java.util.ArrayList;
import java.util.List;

/** Puente entre la interfaz compartida (src/shared) y Minecraft 1.8.9. */
public final class Nav {
    private Nav() {}

    private static MinecraftClient mc() { return MinecraftClient.getInstance(); }

    public static void warn(String msg) { NovaClient.LOG.warn(msg); }

    public static void openMenu(ModuleManager modules) { mc().setScreen(new NovaMenuScreen(modules)); }
    public static void openCanvas(Canvas canvas) { mc().setScreen(new NovaCanvasScreen(canvas)); }
    public static void closeScreen() { mc().setScreen(null); }

    public static boolean canvasOpen(Class<?> type) {
        Screen s = mc().currentScreen;
        return s instanceof NovaCanvasScreen && type.isInstance(((NovaCanvasScreen) s).canvas);
    }

    public static boolean mouseDown(int button) { return org.lwjgl.input.Mouse.isButtonDown(button); }

    public static boolean inWorld() { return mc().world != null; }

    public static void options() { mc().setScreen(new SettingsScreen(mc().currentScreen, mc().options)); }
    public static void singleplayer() { mc().setScreen(new SelectWorldScreen(mc().currentScreen)); }
    public static void multiplayer() { mc().setScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(mc().currentScreen)); }
    public static void skin() { mc().setScreen(new SkinOptionsScreen(mc().currentScreen)); }
    public static void vanillaTitle() { mc().setScreen(new net.minecraft.client.gui.screen.TitleScreen()); }
    public static void titleFailed(Throwable t) { NovaClient.LOG.warn("No se pudo abrir la pantalla de inicio de Nova", t); vanillaTitle(); }
    public static void quit() { mc().scheduleStop(); }

    public static String userName() {
        try { return mc().getSession().getUsername(); } catch (Throwable t) { return "Jugador"; }
    }

    public static List<String> resourcePacks() { return new ArrayList<String>(mc().options.resourcePacks); }
}
